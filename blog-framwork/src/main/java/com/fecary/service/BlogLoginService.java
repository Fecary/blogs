package com.fecary.service;

import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.User;

public interface BlogLoginService {
    ResponseResult login(User user);

    ResponseResult logout();
}
