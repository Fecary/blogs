# JDK 17 升级说明

## 概述

本项目已从 JDK 11 升级到 JDK 17，同时更新了所有相关依赖以兼容 Spring Boot 3.x。

## 主要变更

### 1. Java 版本升级

所有模块的 Java 版本已从 11 升级到 17：

- **父 pom.xml**: `java.version` = 17
- **ai-helper**: `maven.compiler.source/target` = 17
- **blog-framwork**: `maven.compiler.source/target` = 17
- **blog**: `maven.compiler.source/target` = 17
- **blog-admin**: `maven.compiler.source/target` = 17

### 2. Spring Boot 版本升级

- **旧版本**: Spring Boot 2.5.0
- **新版本**: Spring Boot 3.2.0

Spring Boot 3.x 需要 JDK 17 或更高版本，并带来了以下改进：
- 更好的性能
- 虚拟线程支持（Project Loom）
- 更新的依赖版本
- Jakarta EE 10 支持

### 3. MyBatis-Plus 依赖更新

由于 Spring Boot 3 使用 Jakarta EE，MyBatis-Plus 需要使用专门的 Spring Boot 3 starter：

**旧依赖：**
```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.4.3</version>
</dependency>
```

**新依赖：**
```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
    <version>3.5.5</version>
</dependency>
```

### 4. Spring AI Alibaba 依赖修复

修复了 `spring-ai-alibaba-starter` 依赖问题：

**旧配置（错误）：**
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-alibaba-starter</artifactId>
</dependency>
```

**新配置（正确）：**
```xml
<dependency>
    <groupId>com.alibaba.cloud.ai</groupId>
    <artifactId>spring-ai-alibaba-starter</artifactId>
    <version>1.0.0-M6.1</version>
</dependency>
```

### 5. Redis 向量存储依赖调整

**旧配置：**
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-store-spring-boot-starter</artifactId>
</dependency>
```

**新配置：**
```xml
<!-- Spring AI Core -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-core</artifactId>
</dependency>

<!-- Spring AI Redis Vector Store -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-store</artifactId>
</dependency>

<!-- Jedis for Redis -->
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```

### 6. 其他依赖版本更新

- **FastJSON**: 1.2.33 → 2.0.40
- **JJWT**: 0.9.0 → 0.9.1

## 环境要求

### 必需软件

1. **JDK 17 或更高版本**
   ```bash
   # 检查 Java 版本
   java -version
   
   # 应该显示类似：
   # openjdk version "17.0.x" 202x-xx-xx
   ```

2. **Maven 3.6+**
   ```bash
   # 检查 Maven 版本
   mvn -version
   ```

3. **MySQL 5.7+ 或 8.0+**

4. **Redis 6.2+**

## 构建和运行

### 1. 清理并重新构建

```bash
cd D:\Aprogram\blogs
mvn clean install
```

### 2. 运行 ai-helper 模块

```bash
cd ai-helper
mvn spring-boot:run
```

## 注意事项

### 1. Jakarta EE 命名空间变更

Spring Boot 3 使用 Jakarta EE 10，包名从 `javax.*` 变更为 `jakarta.*`：

- `javax.servlet` → `jakarta.servlet`
- `javax.persistence` → `jakarta.persistence`
- `javax.validation` → `jakarta.validation`

如果您的代码中有直接使用这些包的地方，需要相应更新。

### 2. 配置文件兼容性

大部分 Spring Boot 2.x 的配置文件可以直接在 3.x 中使用，但某些属性可能已弃用或更名。

### 3. 第三方库兼容性

确保所有第三方库都支持 Spring Boot 3 和 JDK 17。

### 4. 安全配置

Spring Security 6.x（包含在 Spring Boot 3 中）有一些 breaking changes：
- WebSecurityConfigurerAdapter 已被移除
- 需要使用新的 SecurityFilterChain 配置方式

## 测试建议

升级后建议进行以下测试：

1. **单元测试**: 运行所有单元测试确保基本功能正常
2. **集成测试**: 测试数据库连接、Redis 连接等
3. **API 测试**: 测试所有 REST API 接口
4. **AI 功能测试**: 测试 Qwen 模型调用和 RAG 功能

## 回滚方案

如果遇到问题需要回滚到 JDK 11：

1. 恢复 Git 提交到升级前的版本
2. 或者手动将所有配置改回 JDK 11 对应的版本

## 常见问题

### Q1: 编译时出现 "无效的目标发行版: 17"

**解决方案：**
- 确保安装了 JDK 17
- 检查 `JAVA_HOME` 环境变量指向 JDK 17
- 在 IDE 中配置项目 SDK 为 JDK 17

### Q2: Maven 依赖下载失败

**解决方案：**
```bash
# 清理本地仓库缓存
mvn dependency:purge-local-repository

# 重新下载依赖
mvn clean install -U
```

### Q3: Spring AI Alibaba 依赖找不到

**解决方案：**
- 确保使用了正确的 groupId: `com.alibaba.cloud.ai`
- 检查版本号: `1.0.0-M6.1`
- 确认 Maven 中央仓库可访问

## 参考资源

- [Spring Boot 3.0 迁移指南](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [JDK 17 新特性](https://openjdk.java.net/projects/jdk/17/)
- [MyBatis-Plus Spring Boot 3 支持](https://baomidou.com/)
- [Spring AI 文档](https://spring.io/projects/spring-ai)

## 更新日期

2026-05-27
