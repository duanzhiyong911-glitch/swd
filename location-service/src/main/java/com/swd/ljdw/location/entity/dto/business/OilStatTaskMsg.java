package com.swd.ljdw.location.entity.dto.business;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description OilStatTaskMsg
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OilStatTaskMsg {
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
}
