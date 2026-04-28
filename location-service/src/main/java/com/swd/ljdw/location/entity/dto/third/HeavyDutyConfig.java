package com.swd.ljdw.location.entity.dto.third;

import lombok.Data;

@Data
public class HeavyDutyConfig {
    /**
     * 电压（mV）
     **/
    private Double hdVoltageOne;
    /**
     * 载重（t）
     **/
    private Double heavyDutyOne;
    /**
     * 电压（mV）
     **/
    private Double hdVoltageTwo;
    /**
     * 载重（t）
     **/
    private Double heavyDutyTwo;

}
