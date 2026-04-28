package com.swd.ljdw.protocol.protoS288.entity.request;

import lombok.Data;

@Data
public class BatchWriteManagerPhoneReplyMsg {

    private String imei;

    /**
     * 结果回复
     */
    private Integer result;

    /**
     * 已存入号码数
     */
    private Integer phoneNum;

}
