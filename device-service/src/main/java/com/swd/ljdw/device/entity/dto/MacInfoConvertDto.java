package com.swd.ljdw.device.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/11/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MacInfoConvertDto {
    private Integer bluetoothType;
    private Long carId;
    private Integer bluetoothBizType;
    private String mac;
    private Integer doorContactNumber;
    private String doorName;

    /**
     * 是否需要更新数据库、缓存
     */
    private Boolean needUpdate;
}
