package com.swd.ljdw.location.entity.dto.business;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description OilStatTaskMsg
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BluetoothOilStatTaskMsg {
    /**
     * imei
     */
    private String imei;

    /**
     * 开始时间
     */
    private String startTime;
    /**
     * 结束时间
     */
    private String endTime;
    /**
     * 地图类型
     */
    private Integer mapType;

    /**
     * 蓝牙mac
     */
    private List<FuelTankInfo> fuelTankInfos;

    @Data
    @AllArgsConstructor // 建议也加上这些注解以便内部类也能方便地创建对象
    @NoArgsConstructor
    @Builder // 如果内部类也需要使用构建器模式，可以加上@Builder
    public static class FuelTankInfo {
        /**
         * 油箱类型
         */
        private Integer bizType;
        /**
         * 蓝牙mac地址
         */
        private String mac;
    }
}

