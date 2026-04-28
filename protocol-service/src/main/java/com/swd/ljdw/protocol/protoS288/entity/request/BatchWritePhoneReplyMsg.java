package com.swd.ljdw.protocol.protoS288.entity.request;

import lombok.Data;

@Data
public class BatchWritePhoneReplyMsg {

    private String imei;

    private Integer result;

}
