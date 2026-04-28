package com.swd.ljdw.multimedia.entity.dto;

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
