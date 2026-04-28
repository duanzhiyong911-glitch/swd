package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserConfig {
    private Long fkId;
    private Integer fkIdType;
    private Integer popKeepStill; //车辆弹窗保持不动
    private Integer poiSub; // 可查看下级POI
    private Integer speedColorShow;
    private String speedColorValue; // 类型;速度1,速度2
}
