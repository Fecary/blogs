package com.fecary.service;

import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.Info;

public interface InfoService {
    ResponseResult list();

    ResponseResult update(Info info);
}
