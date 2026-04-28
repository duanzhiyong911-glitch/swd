package com.swd.ljdw.protocol.pojo;

import lombok.Data;

/**
 * @author LSY
 * @since 2021/12/20
 */
@Data
public class CmdReplyMsg {
    private String imei;
    private String downFlowId;
    private Integer controlRet;
    private String controlRspData;
}
