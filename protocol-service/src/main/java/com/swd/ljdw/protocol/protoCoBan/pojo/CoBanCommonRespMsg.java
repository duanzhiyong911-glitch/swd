package com.swd.ljdw.protocol.protoCoBan.pojo;

import lombok.Builder;
import lombok.Data;

/**
 * @author ch
 * @since 2024/8/12
 */
@Data
@Builder
public class CoBanCommonRespMsg {
    private String imei;
    private String msg;
    private boolean isCommonResp;
}
