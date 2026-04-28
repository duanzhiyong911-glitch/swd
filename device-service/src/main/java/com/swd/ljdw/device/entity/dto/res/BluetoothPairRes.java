package com.swd.ljdw.device.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/11/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BluetoothPairRes {

    /**
     * 设备是否在线
     */
    private Boolean online;

}
