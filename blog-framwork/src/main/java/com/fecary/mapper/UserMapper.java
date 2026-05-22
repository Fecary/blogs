package com.fecary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fecary.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;


/**
 * 用户表(User)表数据库访问层
 *
 * @author makejava
 * @since 2026-05-19 19:59:30
 */
//@Mapper
public interface UserMapper extends BaseMapper<User> {

}

