package com.swd.ljdw.user.entity.pojo.vo;

import lombok.Data;

@Data
public class UserConfigVo {
    private Long userId;
    private Integer userType;
    private Integer popKeepStill; //车辆弹窗保持不动
    private Integer poiSub; // 可查看下级POI
    private Integer speedColorShow; // 轨迹速度颜色框是否展示
    private Integer speedColorType; // 0：默认， 1：自定义
    private String speedColorValue; // 速度区间 a,b
}
