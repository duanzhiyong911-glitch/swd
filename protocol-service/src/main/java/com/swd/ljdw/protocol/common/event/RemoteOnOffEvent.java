package com.swd.ljdw.protocol.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author ch
 */
@Data
@Builder
@AllArgsConstructor
public class RemoteOnOffEvent {
    private String imei;
    /**
     * 远程开关机: onOff=0/1 0:关闭，1:开启
     */
    private String onOff;
}
