package com.swd.ljdw.protocol.protoST906.entity;

public class MsgHeader {
    //消息ID(协议号)
    private String msgId;

    //imei
    private String imei;

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    @Override
    public String toString() {
        return "MsgHeader{" +
                "msgId='" + msgId + '\'' +
                ", imei='" + imei + '\'' +
                '}';
    }
}
