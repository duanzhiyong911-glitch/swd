package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Data
@AllArgsConstructor
public class AuthenticateMsg {
    String imei;
    String authCode;
}
