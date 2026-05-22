package com.fecary.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Info {
    //主键
    private Long id;
    //用户名
    private String name;
    //昵称
    private String description;

    private String avatar;

    private String location;

    private String position;
}
