package com.fecary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.Article;
import com.fecary.domain.entity.User;
import com.fecary.enums.AppHttpCodeEnum;
import com.fecary.mapper.UserMapper;
import com.fecary.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Override
    public ResponseResult register(User user) {
        //构建查询条件，保证账号不能重复
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUserName,user.getUserName());
        User user1 = userMapper.selectOne(queryWrapper);
        if(user1 != null){
            return ResponseResult.errorResult(AppHttpCodeEnum.USERNAME_EXIST);
        }
        userMapper.insert(user);

        return ResponseResult.okResult();
    }
}
