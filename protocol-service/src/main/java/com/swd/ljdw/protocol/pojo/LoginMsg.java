package com.swd.ljdw.protocol.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/12/8
 */
@Data
@Builder
@AllArgsConstructor
public class LoginMsg {
    private String imei;
}
