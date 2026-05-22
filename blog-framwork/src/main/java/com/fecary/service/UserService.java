package com.fecary.service;

import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.User;

public interface UserService {
    ResponseResult register(User user);
}
