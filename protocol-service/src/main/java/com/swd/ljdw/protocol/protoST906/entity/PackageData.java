package com.swd.ljdw.protocol.protoST906.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;

import java.util.Arrays;

public class PackageData {

    private MsgHeader msgHeader;

    private String msgBodyStr;
    // 消息体字节数组
    @JSONField(serialize=false)
    protected byte[] msgBodyBytes;
    //原始报文
    @JSONField(serialize=false)
    private byte[] originalBytes;

    private Session session;

    public MsgHeader getMsgHeader() {
        return msgHeader;
    }

    public void setMsgHeader(MsgHeader msgHeader) {
        this.msgHeader = msgHeader;
    }

    public String getMsgBodyStr() {
        return msgBodyStr;
    }

    public void setMsgBodyStr(String msgBodyStr) {
        this.msgBodyStr = msgBodyStr;
    }

    public byte[] getMsgBodyBytes() {
        return msgBodyBytes;
    }

    public void setMsgBodyBytes(byte[] msgBodyBytes) {
        this.msgBodyBytes = msgBodyBytes;
    }

    public byte[] getOriginalBytes() {
        return originalBytes;
    }

    public void setOriginalBytes(byte[] originalBytes) {
        this.originalBytes = originalBytes;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    @Override
    public String toString() {
        return "PackageData{" +
                "msgHeader=" + msgHeader +
                ", msgBodyStr='" + msgBodyStr + '\'' +
                ", msgBodyBytes=" + Arrays.toString(msgBodyBytes) +
                ", originalBytes=" + Arrays.toString(originalBytes) +
                ", session=" + session +
                '}';
    }
}
