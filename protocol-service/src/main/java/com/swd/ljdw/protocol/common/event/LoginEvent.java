package com.swd.ljdw.protocol.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Data
@AllArgsConstructor
public class LoginEvent {
    private String imei;
    private String protocolName;
}
