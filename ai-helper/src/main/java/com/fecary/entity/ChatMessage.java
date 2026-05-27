package com.fecary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对话消息实体类
 */
@Data
@TableName("chat_message")
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 消息唯一标识(UUID)
     */
    @TableField("message_id")
    private String messageId;

    /**
     * 会话ID
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 角色(user-用户, assistant-AI助手, system-系统)
     */
    @TableField("role")
    private String role;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * Token数量
     */
    @TableField("tokens")
    private Integer tokens;

    /**
     * 使用的模型
     */
    @TableField("model")
    private String model;

    /**
     * 元数据(JSON格式，存储额外信息)
     */
    @TableField("metadata")
    private String metadata;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 逻辑删除标志(0-未删除,1-已删除)
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
