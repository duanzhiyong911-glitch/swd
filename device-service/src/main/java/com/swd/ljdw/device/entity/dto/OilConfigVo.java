package com.swd.ljdw.device.entity.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OilConfigVo {

    /**
     * 油箱参数配置
     */
    private List<CarOilDto> carOils;

    /**
     * 副油箱开关
     */
    private Integer auxTankSwitch;
}
