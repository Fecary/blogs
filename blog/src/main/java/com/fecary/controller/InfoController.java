package com.fecary.controller;

import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.Info;
import com.fecary.mapper.InfoMapper;
import com.fecary.service.InfoService;
import io.swagger.models.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/info")
public class InfoController {

    @Autowired
    private InfoService infoService;

    @GetMapping("/list")
    public ResponseResult list() {

        return infoService.list();
    }
}
