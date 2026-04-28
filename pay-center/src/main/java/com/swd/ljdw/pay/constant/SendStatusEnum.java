package com.swd.ljdw.pay.constant;

/**
 * @ClassName SendStatusEnum
 * @Author wuyz
 * @Date 2022/11/9 14:26
 **/
public enum SendStatusEnum {

    NOT_SEND(0),
    SEND_SUCCESS(1),
    SEND_FAIL(2),
    ;

    private Integer sendStatus;

    SendStatusEnum(Integer sendStatus){
        this.sendStatus = sendStatus;
    }

    public Integer getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(Integer sendStatus) {
        this.sendStatus = sendStatus;
    }
}
