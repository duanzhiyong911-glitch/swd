package com.swd.ljdw.general.entity.api.hagao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 哈高实体类
 * @Author ZCone
 * @Since 2022/5/20 19:42
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HaGaoCarArea {

    /**
     * imei号
     */
    private String imei;

    /**
     * 车型宽度(单位：mm)
     */
    private Integer width;

    /**
     * 清洁面积换算系数
     */
    private Double scale;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

}
