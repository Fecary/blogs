-- ============================================
-- AI Helper 对话历史持久化数据库脚本
-- 数据库: MySQL 5.7+
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blog
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE blog;

-- ============================================
-- 1. 对话会话表 (chat_session)
-- 用于存储每次对话的会话信息
-- ============================================
DROP TABLE IF EXISTS chat_session;
CREATE TABLE chat_session (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    session_id VARCHAR(64) NOT NULL COMMENT '会话唯一标识(UUID)',
    user_id VARCHAR(64) DEFAULT NULL COMMENT '用户ID(可选，用于多用户场景)',
    title VARCHAR(255) DEFAULT NULL COMMENT '会话标题',
    model VARCHAR(64) DEFAULT 'qwen-plus' COMMENT '使用的模型名称',
    total_messages INT DEFAULT 0 COMMENT '消息总数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志(0-未删除,1-已删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_session_id (session_id),
    KEY idx_user_id (user_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话会话表';

-- ============================================
-- 2. 对话消息表 (chat_message)
-- 用于存储每条对话消息（包括用户问题和AI回答）
-- ============================================
DROP TABLE IF EXISTS chat_message;
CREATE TABLE chat_message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    message_id VARCHAR(64) NOT NULL COMMENT '消息唯一标识(UUID)',
    session_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    role VARCHAR(20) NOT NULL COMMENT '角色(user-用户, assistant-AI助手, system-系统)',
    content TEXT NOT NULL COMMENT '消息内容',
    tokens INT DEFAULT NULL COMMENT 'Token数量',
    model VARCHAR(64) DEFAULT NULL COMMENT '使用的模型(可为空，继承自会话)',
    metadata JSON DEFAULT NULL COMMENT '元数据(JSON格式，存储额外信息)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志(0-未删除,1-已删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_message_id (message_id),
    KEY idx_session_id (session_id),
    KEY idx_role (role),
    KEY idx_created_at (created_at),
    CONSTRAINT fk_message_session FOREIGN KEY (session_id) REFERENCES chat_session(session_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话消息表';

-- ============================================
-- 3. RAG文档知识库表 (rag_document)
-- 用于存储RAG文档的元数据和引用信息
-- ============================================
DROP TABLE IF EXISTS rag_document;
CREATE TABLE rag_document (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    document_id VARCHAR(64) NOT NULL COMMENT '文档唯一标识(UUID)',
    title VARCHAR(255) DEFAULT NULL COMMENT '文档标题',
    content LONGTEXT COMMENT '文档内容(如果Redis中存储向量，这里可以存储原文)',
    source VARCHAR(255) DEFAULT NULL COMMENT '文档来源',
    category VARCHAR(64) DEFAULT NULL COMMENT '文档分类',
    metadata JSON DEFAULT NULL COMMENT '元数据(JSON格式)',
    vector_id VARCHAR(64) DEFAULT NULL COMMENT 'Redis中的向量ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志(0-未删除,1-已删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_document_id (document_id),
    KEY idx_source (source),
    KEY idx_category (category),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='RAG文档知识库表';

-- ============================================
-- 插入测试数据（可选）
-- ============================================

-- 示例：插入一个测试会话
INSERT INTO chat_session (session_id, user_id, title, model, total_messages) 
VALUES ('test-session-001', 'user-001', '测试对话', 'qwen-plus', 0);

-- 示例：插入测试消息
INSERT INTO chat_message (message_id, session_id, role, content, tokens, model) 
VALUES 
('msg-001', 'test-session-001', 'user', '你好，请介绍一下你自己', 10, 'qwen-plus'),
('msg-002', 'test-session-001', 'assistant', '你好！我是一个基于通义千问模型的AI助手，可以帮助你解答问题、提供信息等。', 50, 'qwen-plus');

-- ============================================
-- 查询示例
-- ============================================

-- 查询某个会话的所有消息（按时间顺序）
-- SELECT * FROM chat_message WHERE session_id = 'test-session-001' AND deleted = 0 ORDER BY created_at ASC;

-- 查询某个用户的所有会话
-- SELECT * FROM chat_session WHERE user_id = 'user-001' AND deleted = 0 ORDER BY created_at DESC;

-- 统计每个会话的消息数量
-- SELECT s.session_id, s.title, COUNT(m.id) as message_count 
-- FROM chat_session s 
-- LEFT JOIN chat_message m ON s.session_id = m.session_id AND m.deleted = 0 
-- WHERE s.deleted = 0 
-- GROUP BY s.session_id, s.title;
