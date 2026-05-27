# AI Helper - 基于Spring AI和Qwen的AI问答机器人

这是一个基于Spring AI和阿里云通义千问（Qwen）模型的AI问答机器人，支持RAG（检索增强生成）功能，可以通过文档知识库增强回答质量。

## 功能特性

- ✅ 基于Qwen模型的智能对话
- ✅ RAG增强问答（检索相关文档后回答）
- ✅ 文档知识库管理（添加、删除文档）
- ✅ 使用Redis进行向量存储和相似度搜索
- ✅ RESTful API接口

## 前置要求

1. **Java 11+**
2. **Redis 6.2+**（需要安装并运行）
3. **阿里云DashScope API Key**（用于访问Qwen模型）

## 环境配置

### 1. 获取DashScope API Key

访问 [阿里云DashScope控制台](https://dashscope.console.aliyun.com/) 获取API Key。

### 2. 配置Redis

确保Redis已安装并正在运行：

```bash
# Windows - 下载并运行Redis服务器
# Linux/Mac
sudo systemctl start redis
# 或
redis-server
```

默认连接地址：`localhost:6379`

### 3. 配置环境变量

在运行应用前，设置以下环境变量：

```bash
# Windows PowerShell
$env:DASHSCOPE_API_KEY="sk-70e7437a26f74f419824f2c1c1525781"
$env:REDIS_HOST="localhost"
$env:REDIS_PORT="6379"
$env:REDIS_PASSWORD=""  # 如果有密码则填写

# Linux/Mac
export DASHSCOPE_API_KEY="sk-70e7437a26f74f419824f2c1c1525781"
export REDIS_HOST="localhost"
export REDIS_PORT="6379"
export REDIS_PASSWORD=""
```

或者直接在 `application.yml` 中修改配置。

## 构建和运行

### 编译项目

```bash
cd D:\Aprogram\blogs
mvn clean install
```

### 运行应用

```bash
cd ai-helper
mvn spring-boot:run
```

应用将在 `http://localhost:8085` 启动。

## API接口说明

### 1. 健康检查

```
GET /api/ai/health
```

**响应示例：**
```json
{
  "status": "UP",
  "service": "AI Helper"
}
```

### 2. 普通聊天（不使用RAG）

```
POST /api/ai/chat
Content-Type: application/json

{
  "question": "你好，请介绍一下你自己"
}
```

**响应示例：**
```json
{
  "answer": "你好！我是一个基于通义千问模型的AI助手..."
}
```

### 3. RAG增强问答

```
POST /api/ai/rag-chat
Content-Type: application/json

{
  "question": "什么是Spring AI？"
}
```

**响应示例：**
```json
{
  "answer": "Spring AI是一个用于构建AI应用的框架..."
}
```

### 4. 添加文档到知识库

```
POST /api/ai/document
Content-Type: application/json

{
  "content": "Spring AI是一个用于构建AI应用的Java框架...",
  "metadata": {
    "source": "spring-ai-docs",
    "category": "framework"
  }
}
```

**响应示例：**
```json
{
  "message": "文档添加成功"
}
```

### 5. 批量添加文档

```
POST /api/ai/documents
Content-Type: application/json

[
  {
    "id": "doc-1",
    "content": "文档内容1",
    "metadata": {}
  },
  {
    "id": "doc-2",
    "content": "文档内容2",
    "metadata": {}
  }
]
```

### 6. 删除文档

```
DELETE /api/ai/document
Content-Type: application/json

["doc-1", "doc-2"]
```

**响应示例：**
```json
{
  "message": "文档删除成功"
}
```

## 项目结构

```
ai-helper/
├── src/main/java/com/fecary/
│   ├── AiHelperApplication.java          # 启动类
│   ├── config/
│   │   └── RagConfig.java                # RAG配置类
│   ├── service/
│   │   └── AiChatService.java            # AI问答服务
│   └── controller/
│       └── AiChatController.java         # REST控制器
├── src/main/resources/
│   └── application.yml                   # 配置文件
└── pom.xml                               # Maven配置
```

## 配置说明

主要配置项在 `application.yml` 中：

```yaml
spring:
  ai:
    alibaba:
      dashscope:
        api-key: ${DASHSCOPE_API_KEY}  # DashScope API Key
        chat:
          options:
            model: qwen-plus            # 使用的模型
            temperature: 0.7            # 温度参数
            top-p: 0.8
        
        embedding:
          options:
            model: text-embedding-v3    # 嵌入模型
    
    vectorstore:
      redis:
        initialize-schema: true         # 自动初始化schema
        prefix: fkq_rag_prefix          # Redis键前缀
        index: fkq_rag_index            # 向量索引名称
  
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      database: ${REDIS_DATABASE:0}

rag:
  document-path: ./documents            # 文档存储路径
  auto-index: true                      # 是否自动索引
  chunk-size: 1000                      # 分块大小
  chunk-overlap: 200                    # 分块重叠
  top-k: 5                              # 检索返回的文档数量
```

## 使用示例

### 使用curl测试

```bash
# 健康检查
curl http://localhost:8085/api/ai/health

# 普通聊天
curl -X POST http://localhost:8085/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "什么是人工智能？"}'

# RAG问答
curl -X POST http://localhost:8085/api/ai/rag-chat \
  -H "Content-Type: application/json" \
  -d '{"question": "Spring AI有什么特点？"}'

# 添加文档
curl -X POST http://localhost:8085/api/ai/document \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Spring AI是Spring生态系统中的AI应用开发框架",
    "metadata": {"source": "docs"}
  }'
```

## 注意事项

1. **API Key安全**：不要将API Key硬编码在代码中，建议使用环境变量或配置中心管理。
2. **Redis服务**：确保Redis已安装并正在运行，默认端口6379。
3. **模型选择**：可以根据需求选择不同的Qwen模型（qwen-turbo、qwen-plus、qwen-max等）。
4. **文档格式**：当前支持文本格式的文档，如需支持PDF、Word等格式，需要添加相应的文档加载器。
5. **向量索引**：首次启动时会自动创建Redis向量索引，后续启动会复用已有索引。

## 扩展建议

1. **支持更多文档格式**：添加PDF、Word、Markdown等格式的文档加载器
2. **用户会话管理**：实现多轮对话和上下文记忆
3. **流式响应**：支持SSE流式输出，提升用户体验
4. **文档分类和标签**：为文档添加更丰富的元数据
5. **权限控制**：添加API认证和授权机制
6. **监控和日志**：添加请求日志和性能监控

## 技术栈

- Spring Boot 2.5.0
- Spring AI 1.0.0-M6
- Spring AI Alibaba (DashScope)
- Redis + Spring AI Redis Vector Store
- Lombok

## 许可证

MIT License
