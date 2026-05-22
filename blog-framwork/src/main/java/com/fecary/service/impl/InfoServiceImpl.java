package com.fecary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.Info;
import com.fecary.enums.AppHttpCodeEnum;
import com.fecary.exception.SystemException;
import com.fecary.mapper.InfoMapper;
import com.fecary.service.InfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class InfoServiceImpl implements InfoService {
    @Autowired
    private InfoMapper infoMapper;
    @Override
    public ResponseResult list() {
        List<Info> infos = infoMapper.selectList(null);
        return ResponseResult.okResult(infos);
    }

    @Override
    public ResponseResult update(Info info) {
        LambdaQueryWrapper<Info> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Info::getId, info.getId());
        Info info1 = infoMapper.selectOne(queryWrapper);
        if (Objects.isNull(info1)){
            throw new SystemException(AppHttpCodeEnum.INFO_NOT_EXIST);
        }
        infoMapper.updateById(info);
        return ResponseResult.okResult();
    }
}
