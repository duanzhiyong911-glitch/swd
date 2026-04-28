package com.swd.ljdw.protocol.protoS288.entity.request;

import lombok.Data;

@Data
public class DelPhoneReplyMsg {

    /**
     * 结果回复
     */
    private Integer result;

    /**
     * 删除类型:0:普通号码已被删除，1管理员号码已被删除
     */
    private Integer delType;

    private String imei;

}
