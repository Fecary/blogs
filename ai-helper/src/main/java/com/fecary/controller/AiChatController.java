package com.fecary.controller;

import com.fecary.entity.ChatMessage;
import com.fecary.entity.ChatSession;
import com.fecary.service.AiChatService;
import com.fecary.service.CsvDocumentLoader;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI问答控制器
 * 提供聊天和RAG问答的REST API接口
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;
    private final CsvDocumentLoader csvDocumentLoader;

    /**
     * 普通聊天接口
     *
     * @param request 聊天请求
     * @return AI回答
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String answer = aiChatService.chat(request.getQuestion());
        return ResponseEntity.ok(new ChatResponse(answer));
    }

    /**
     * 带会话历史的聊天接口（持久化到数据库）
     *
     * @param request 聊天请求
     * @return AI回答和会话ID
     */
    @PostMapping("/chat-with-history")
    public ResponseEntity<ChatWithHistoryResponse> chatWithHistory(@RequestBody ChatWithHistoryRequest request) {
        AiChatService.ChatResult result = aiChatService.chatWithHistory(
                request.getSessionId(),
                request.getUserId(),
                request.getQuestion()
        );
        return ResponseEntity.ok(new ChatWithHistoryResponse(result.getSessionId(), result.getAnswer()));
    }

    /**
     * RAG增强问答接口
     *
     * @param request 聊天请求
     * @return AI回答
     */
    @PostMapping("/rag-chat")
    public ResponseEntity<ChatResponse> ragChat(@RequestBody ChatRequest request) {
        String answer = aiChatService.ragChat(request.getQuestion());
        return ResponseEntity.ok(new ChatResponse(answer));
    }

    /**
     * 带会话历史的RAG问答接口（持久化到数据库）
     *
     * @param request 聊天请求
     * @return AI回答和会话ID
     */
    @PostMapping("/rag-chat-with-history")
    public ResponseEntity<ChatWithHistoryResponse> ragChatWithHistory(@RequestBody ChatWithHistoryRequest request) {
        AiChatService.ChatResult result = aiChatService.ragChatWithHistory(
                request.getSessionId(),
                request.getUserId(),
                request.getQuestion()
        );
        return ResponseEntity.ok(new ChatWithHistoryResponse(result.getSessionId(), result.getAnswer()));
    }

    /**
     * 添加文档到知识库
     *
     * @param documentRequest 文档请求
     * @return 操作结果
     */
    @PostMapping("/document")
    public ResponseEntity<Map<String, String>> addDocument(@RequestBody DocumentRequest documentRequest) {
        Map<String, Object> metadata = documentRequest.getMetadata() != null 
                ? documentRequest.getMetadata() 
                : new HashMap<>();
        
        aiChatService.addDocument(documentRequest.getContent(), metadata);
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "文档添加成功");
        return ResponseEntity.ok(result);
    }

    /**
     * 批量添加文档到知识库
     *
     * @param documents 文档列表
     * @return 操作结果
     */
    @PostMapping("/documents")
    public ResponseEntity<Map<String, String>> addDocuments(@RequestBody List<Document> documents) {
        aiChatService.addDocuments(documents);
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "文档批量添加成功");
        return ResponseEntity.ok(result);
    }

    /**
     * 删除文档
     *
     * @param documentIds 文档ID列表
     * @return 操作结果
     */
    @DeleteMapping("/document")
    public ResponseEntity<Map<String, String>> deleteDocuments(@RequestBody List<String> documentIds) {
        aiChatService.deleteDocuments(documentIds);
        
        Map<String, String> result = new HashMap<>();
        result.put("message", "文档删除成功");
        return ResponseEntity.ok(result);
    }

    /**
     * 健康检查接口
     *
     * @return 服务状态
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "AI Helper");
        return ResponseEntity.ok(result);
    }

    /**
     * 获取会话历史消息
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @GetMapping("/session/{sessionId}/history")
    public ResponseEntity<List<ChatMessage>> getSessionHistory(@PathVariable String sessionId) {
        List<ChatMessage> history = aiChatService.getSessionHistory(sessionId);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取用户的所有会话
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    @GetMapping("/user/{userId}/sessions")
    public ResponseEntity<List<ChatSession>> getUserSessions(@PathVariable String userId) {
        List<ChatSession> sessions = aiChatService.getUserSessions(userId);
        return ResponseEntity.ok(sessions);
    }

    /**
     * 重新加载CSV知识库
     *
     * @return 操作结果
     */
    @PostMapping("/rag/reload-csv")
    public ResponseEntity<Map<String, Object>> reloadCsv() {
        try {
            csvDocumentLoader.reload();
            int count = csvDocumentLoader.getLoadedDocumentCount();
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "CSV文件重新加载成功");
            result.put("documentCount", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "加载失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取CSV知识库统计信息
     *
     * @return 统计信息
     */
    @GetMapping("/rag/csv-stats")
    public ResponseEntity<Map<String, Object>> getCsvStats() {
        int count = csvDocumentLoader.getLoadedDocumentCount();
        
        Map<String, Object> result = new HashMap<>();
        result.put("documentCount", count);
        result.put("csvFile", "data/blog_qa.csv");
        return ResponseEntity.ok(result);
    }

    /**
     * 聊天请求DTO
     */
    @Data
    public static class ChatRequest {
        private String question;
    }

    /**
     * 带会话历史的聊天请求DTO
     */
    @Data
    public static class ChatWithHistoryRequest {
        private String sessionId;  // 可选，为空则创建新会话
        private String userId;     // 可选
        private String question;
    }

    /**
     * 聊天响应DTO
     */
    @Data
    @RequiredArgsConstructor
    public static class ChatResponse {
        private final String answer;
    }

    /**
     * 带会话历史的聊天响应DTO
     */
    @Data
    @RequiredArgsConstructor
    public static class ChatWithHistoryResponse {
        private final String sessionId;
        private final String answer;
    }

    /**
     * 文档请求DTO
     */
    @Data
    public static class DocumentRequest {
        private String content;
        private Map<String, Object> metadata;
    }
}
