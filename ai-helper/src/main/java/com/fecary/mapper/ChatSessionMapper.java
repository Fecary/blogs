package com.fecary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fecary.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对话会话Mapper接口
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}
