package com.swd.ljdw.general.entity.api.hagao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 哈高里程返参
 * @Author ZCone
 * @Since 2022/5/21 11:02
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HaGaoCarAreaReqVo {

    /**
     * 里程（单位：m）
     */
    private Integer mileage;

    /**
     * 天
     */
    private String day;

    /**
     * 清洁面积
     */
    private Double area;
}
