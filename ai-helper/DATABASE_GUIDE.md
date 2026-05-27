# MySQL数据库配置和对话历史持久化说明

## 概述

AI Helper现在支持将对话历史持久化到MySQL数据库中，包括会话信息和每条消息的详细内容。

## 数据库表结构

### 1. chat_session（对话会话表）

存储每次对话的会话信息：
- `session_id`: 会话唯一标识（UUID）
- `user_id`: 用户ID（可选，支持多用户）
- `title`: 会话标题
- `model`: 使用的模型名称
- `total_messages`: 消息总数
- `created_at/updated_at`: 时间戳
- `deleted`: 逻辑删除标志

### 2. chat_message（对话消息表）

存储每条对话消息：
- `message_id`: 消息唯一标识（UUID）
- `session_id`: 关联的会话ID
- `role`: 角色（user/assistant/system）
- `content`: 消息内容
- `tokens`: Token数量
- `model`: 使用的模型
- `metadata`: 元数据（JSON格式）
- `created_at`: 创建时间
- `deleted`: 逻辑删除标志

### 3. rag_document（RAG文档知识库表）

存储RAG文档的元数据：
- `document_id`: 文档唯一标识
- `title`: 文档标题
- `content`: 文档内容
- `source`: 文档来源
- `category`: 文档分类
- `metadata`: 元数据（JSON格式）
- `vector_id`: Redis中的向量ID

## 初始化数据库

### 1. 安装MySQL

确保已安装MySQL 5.7或更高版本。

### 2. 执行建表脚本

```bash
# 连接到MySQL
mysql -u root -p

# 执行建表脚本
source D:\Aprogram\blogs\ai-helper\src\main\resources\db\schema.sql
```

或者直接在MySQL客户端中执行schema.sql文件的内容。

### 3. 配置数据库连接

在`application.yml`中配置MySQL连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_helper_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

或使用环境变量：

```bash
$env:MYSQL_HOST="localhost"
$env:MYSQL_PORT="3306"
$env:MYSQL_USERNAME="root"
$env:MYSQL_PASSWORD="your_password"
```

## API接口使用

### 1. 带会话历史的聊天

**请求：**
```bash
POST /api/ai/chat-with-history
Content-Type: application/json

{
  "sessionId": "",  // 可选，为空则创建新会话
  "userId": "user-001",  // 可选
  "question": "你好，请介绍一下你自己"
}
```

**响应：**
```json
{
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "answer": "你好！我是一个基于通义千问模型的AI助手..."
}
```

**说明：**
- 首次调用时，`sessionId`可以为空，系统会自动创建新会话并返回sessionId
- 后续调用时，传入返回的sessionId即可继续同一会话
- 所有对话都会自动保存到数据库

### 2. 带会话历史的RAG问答

**请求：**
```bash
POST /api/ai/rag-chat-with-history
Content-Type: application/json

{
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user-001",
  "question": "什么是Spring AI？"
}
```

**响应：**
```json
{
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "answer": "Spring AI是一个用于构建AI应用的框架..."
}
```

### 3. 获取会话历史

**请求：**
```bash
GET /api/ai/session/{sessionId}/history
```

**响应：**
```json
[
  {
    "id": 1,
    "messageId": "msg-001",
    "sessionId": "550e8400-e29b-41d4-a716-446655440000",
    "role": "user",
    "content": "你好",
    "tokens": null,
    "model": null,
    "metadata": null,
    "createdAt": "2024-01-01T10:00:00"
  },
  {
    "id": 2,
    "messageId": "msg-002",
    "sessionId": "550e8400-e29b-41d4-a716-446655440000",
    "role": "assistant",
    "content": "你好！有什么可以帮助你的吗？",
    "tokens": null,
    "model": null,
    "metadata": null,
    "createdAt": "2024-01-01T10:00:01"
  }
]
```

### 4. 获取用户的所有会话

**请求：**
```bash
GET /api/ai/user/{userId}/sessions
```

**响应：**
```json
[
  {
    "id": 1,
    "sessionId": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "user-001",
    "title": "你好，请介绍一下你自己",
    "model": "qwen-plus",
    "totalMessages": 10,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T11:00:00"
  }
]
```

## 完整使用流程示例

### 步骤1：开始新对话

```bash
curl -X POST http://localhost:8085/api/ai/chat-with-history \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-001",
    "question": "什么是人工智能？"
  }'
```

**响应：**
```json
{
  "sessionId": "abc123-def456-ghi789",
  "answer": "人工智能是..."
}
```

### 步骤2：继续同一对话

```bash
curl -X POST http://localhost:8085/api/ai/chat-with-history \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "abc123-def456-ghi789",
    "userId": "user-001",
    "question": "能举个例子吗？"
  }'
```

### 步骤3：查看对话历史

```bash
curl http://localhost:8085/api/ai/session/abc123-def456-ghi789/history
```

### 步骤4：查看用户的所有会话

```bash
curl http://localhost:8085/api/ai/user/user-001/sessions
```

## 数据库查询示例

### 查询某个会话的所有消息

```sql
SELECT * FROM chat_message 
WHERE session_id = 'abc123-def456-ghi789' 
  AND deleted = 0 
ORDER BY created_at ASC;
```

### 查询某个用户的所有会话

```sql
SELECT * FROM chat_session 
WHERE user_id = 'user-001' 
  AND deleted = 0 
ORDER BY created_at DESC;
```

### 统计每个会话的消息数量

```sql
SELECT s.session_id, s.title, COUNT(m.id) as message_count 
FROM chat_session s 
LEFT JOIN chat_message m ON s.session_id = m.session_id AND m.deleted = 0 
WHERE s.deleted = 0 
GROUP BY s.session_id, s.title;
```

### 搜索包含特定关键词的消息

```sql
SELECT * FROM chat_message 
WHERE content LIKE '%人工智能%' 
  AND deleted = 0 
ORDER BY created_at DESC;
```

## 特性说明

### 1. 自动会话管理
- 首次调用时自动创建会话
- 自动更新会话标题（使用前50个字符）
- 自动统计消息总数

### 2. 逻辑删除
- 使用`deleted`字段标记删除状态
- 不会物理删除数据，便于恢复和审计

### 3. 元数据支持
- `metadata`字段使用JSON格式存储额外信息
- 可以存储token使用情况、响应时间等

### 4. 多用户支持
- 通过`user_id`字段支持多用户场景
- 可以按用户隔离会话数据

## 注意事项

1. **数据库编码**：建议使用`utf8mb4`编码以支持完整的Unicode字符
2. **索引优化**：已为常用查询字段添加索引，可根据实际情况调整
3. **数据清理**：建议定期清理过期的对话数据或设置归档策略
4. **性能考虑**：对于高并发场景，可以考虑分库分表或使用缓存
5. **备份策略**：定期备份数据库以防止数据丢失

## 扩展建议

1. **实现多轮对话上下文**：从数据库加载历史消息作为上下文
2. **添加会话标题自动生成**：使用AI根据对话内容生成更准确的标题
3. **实现对话搜索功能**：支持全文搜索对话内容
4. **添加对话导出功能**：支持导出为JSON、TXT等格式
5. **实现对话统计分析**：统计用户活跃度、常见问题等
