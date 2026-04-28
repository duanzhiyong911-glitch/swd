package com.swd.ljdw.general.entity.api.hagao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description 哈高返参
 * @Author ZCone
 * @Since 2022/5/20 17:35
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HaGaoCarAreaVo {

    /**
     * imei号
     */
    private String imei;

    /**
     * 车型宽度（单位：mm）
     */
    private Integer width;

    /**
     * 清洁面积换算系数
     */
    private Double scale;

    /**
     * 设备名称
     */
    private String machineName;

    /**
     * 里程返参
     */
    List<HaGaoCarAreaReqVo> mileageList;

    public HaGaoCarAreaVo(String imei, String machineName, List<HaGaoCarAreaReqVo> mileageList) {
        this.imei = imei;
        this.machineName = machineName;
        this.mileageList = mileageList;
    }
}
