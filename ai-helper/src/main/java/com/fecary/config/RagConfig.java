package com.fecary.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.RedisVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * RAG配置类
 * 配置Redis向量存储和文档加载
 */
@Configuration
public class RagConfig {

    @Value("${rag.document-path:./documents}")
    private String documentPath;

    @Value("${rag.auto-index:true}")
    private boolean autoIndex;

    /**
     * 创建Redis向量存储
     */
    @Bean
    public VectorStore vectorStore(JedisPooled jedisPooled, EmbeddingModel embeddingModel) {
        return RedisVectorStore.builder(jedisPooled, embeddingModel).build();
    }

    /**
     * 初始化文档目录并自动索引（如果启用）
     */
    @PostConstruct
    public void init() {
        try {
            // 创建文档目录
            Path path = Paths.get(documentPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            // 如果启用自动索引，加载文档
            if (autoIndex) {
                indexDocumentsFromDirectory(path.toFile());
            }
        } catch (Exception e) {
            System.err.println("初始化RAG配置时出错: " + e.getMessage());
        }
    }

    /**
     * 从目录加载文档到向量存储
     */
    private void indexDocumentsFromDirectory(File directory) {
        // 这里可以添加文档加载逻辑
        // 实际项目中可能需要根据文件类型使用不同的加载器
        System.out.println("文档目录: " + directory.getAbsolutePath());
    }
}
