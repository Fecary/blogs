package com.fecary.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fecary.entity.ChatMessage;
import com.fecary.entity.ChatSession;
import com.fecary.mapper.ChatMessageMapper;
import com.fecary.mapper.ChatSessionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AI问答服务
 * 提供基于Qwen模型的聊天和RAG增强问答功能
 */
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    @Value("${rag.top-k:5}")
    private int topK;

    /**
     * 普通聊天（不使用RAG）
     *
     * @param question 用户问题
     * @return AI回答
     */
    public String chat(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    /**
     * 带会话历史的聊天（持久化到数据库）
     *
     * @param sessionId 会话ID（如果为空则创建新会话）
     * @param userId 用户ID（可选）
     * @param question 用户问题
     * @return AI回答
     */
    @Transactional
    public ChatResult chatWithHistory(String sessionId, String userId, String question) {
        // 1. 获取或创建会话
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
            ChatSession session = new ChatSession();
            session.setSessionId(sessionId);
            session.setUserId(userId);
            session.setTitle(question.length() > 50 ? question.substring(0, 50) + "..." : question);
            session.setModel("qwen-plus");
            session.setTotalMessages(0);
            session.setCreatedAt(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            chatSessionMapper.insert(session);
        }

        // 2. 保存用户消息
        String userMessageId = UUID.randomUUID().toString();
        ChatMessage userMessage = new ChatMessage();
        userMessage.setMessageId(userMessageId);
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(question);
        userMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(userMessage);

        // 3. 调用AI模型
        String answer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        // 4. 保存AI回答
        String assistantMessageId = UUID.randomUUID().toString();
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setMessageId(assistantMessageId);
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(answer);
        assistantMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(assistantMessage);

        // 5. 更新会话消息总数
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>().eq(ChatSession::getSessionId, sessionId)
        );
        if (session != null) {
            session.setTotalMessages(session.getTotalMessages() + 2);
            session.setUpdatedAt(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }

        return new ChatResult(sessionId, answer);
    }

    /**
     * RAG增强问答
     * 从向量库中检索相关文档，然后结合上下文回答问题
     *
     * @param question 用户问题
     * @return AI回答
     */
    public String ragChat(String question) {
        // 1. 从向量库中检索相关文档
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(topK)
                        .build()
        );

        // 2. 构建上下文
        String context = documents.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n\n"));

        // 3. 构建增强提示词
        String prompt = buildRagPrompt(question, context);

        // 4. 调用AI模型生成回答
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    /**
     * 带会话历史的RAG问答（持久化到数据库）
     *
     * @param sessionId 会话ID（如果为空则创建新会话）
     * @param userId 用户ID（可选）
     * @param question 用户问题
     * @return AI回答
     */
    @Transactional
    public ChatResult ragChatWithHistory(String sessionId, String userId, String question) {
        // 1. 获取或创建会话
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
            ChatSession session = new ChatSession();
            session.setSessionId(sessionId);
            session.setUserId(userId);
            session.setTitle("[RAG] " + (question.length() > 45 ? question.substring(0, 45) + "..." : question));
            session.setModel("qwen-plus");
            session.setTotalMessages(0);
            session.setCreatedAt(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            chatSessionMapper.insert(session);
        }

        // 2. 保存用户消息
        String userMessageId = UUID.randomUUID().toString();
        ChatMessage userMessage = new ChatMessage();
        userMessage.setMessageId(userMessageId);
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(question);
        userMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(userMessage);

        // 3. RAG增强问答
        String answer = ragChat(question);

        // 4. 保存AI回答
        String assistantMessageId = UUID.randomUUID().toString();
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setMessageId(assistantMessageId);
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(answer);
        assistantMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(assistantMessage);

        // 5. 更新会话消息总数
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>().eq(ChatSession::getSessionId, sessionId)
        );
        if (session != null) {
            session.setTotalMessages(session.getTotalMessages() + 2);
            session.setUpdatedAt(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }

        return new ChatResult(sessionId, answer);
    }

    /**
     * 构建RAG提示词
     *
     * @param question 用户问题
     * @param context  检索到的上下文
     * @return 增强后的提示词
     */
    private String buildRagPrompt(String question, String context) {
        return String.format(
                "你是一个智能助手。请根据以下参考信息来回答问题。如果参考信息中没有相关内容，请根据你的知识回答。\n\n" +
                "参考信息：\n%s\n\n" +
                "问题：%s\n\n" +
                "回答：",
                context.isEmpty() ? "无参考信息" : context,
                question
        );
    }

    /**
     * 添加文档到知识库
     *
     * @param content 文档内容
     * @param metadata 元数据（可选）
     */
    public void addDocument(String content, java.util.Map<String, Object> metadata) {
        Document document = new Document(content, metadata != null ? metadata : new java.util.HashMap<>());
        vectorStore.add(List.of(document));
    }

    /**
     * 批量添加文档到知识库
     *
     * @param documents 文档列表
     */
    public void addDocuments(List<Document> documents) {
        vectorStore.add(documents);
    }

    /**
     * 删除文档
     *
     * @param documentIds 文档ID列表
     */
    public void deleteDocuments(List<String> documentIds) {
        vectorStore.delete(documentIds);
    }

    /**
     * 获取会话历史消息
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    public List<ChatMessage> getSessionHistory(String sessionId) {
        return chatMessageMapper.selectList(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getCreatedAt)
        );
    }

    /**
     * 获取用户的所有会话
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    public List<ChatSession> getUserSessions(String userId) {
        return chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUserId, userId)
                        .orderByDesc(ChatSession::getCreatedAt)
        );
    }

    /**
     * 聊天结果DTO
     */
    @Data
    public static class ChatResult {
        private final String sessionId;
        private final String answer;
    }
}
