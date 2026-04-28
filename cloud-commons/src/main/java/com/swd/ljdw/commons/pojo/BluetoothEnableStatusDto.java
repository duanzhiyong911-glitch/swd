package com.swd.ljdw.commons.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/11/21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BluetoothEnableStatusDto {

    /**
     * 是否开启
     */
    private boolean enable;

    private String imei;

    private Integer bizType;

}
