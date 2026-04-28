package com.swd.ljdw.protocol.protoC26.entity;

public class MsgHeader {
    //消息ID(协议号)
    private int msgId;
    /// //====消息体属性
    private int msgBodyLength;
    ////////===消息体属性
    private int encodeType;
    //流水号
    private int flowId;

    public int getMsgId() {
        return msgId;
    }

    public void setMsgId(int msgId) {
        this.msgId = msgId;
    }

    public int getMsgBodyLength() {
        return msgBodyLength;
    }

    public void setMsgBodyLength(int msgBodyLength) {
        this.msgBodyLength = msgBodyLength;
    }

    public int getFlowId() {
        return flowId;
    }

    public void setFlowId(int flowId) {
        this.flowId = flowId;
    }

    public int getEncodeType() {
        return encodeType;
    }

    public void setEncodeType(int encodeType) {
        this.encodeType = encodeType;
    }

    @Override
    public String toString() {
        return "MsgHeader [msgId=" + msgId + ", msgBodyLength=" + msgBodyLength + ", encodeType=" + encodeType
                + ", flowId=" + flowId + "]";
    }

}
