package com.swd.ljdw.protocol.protoST906.entity.request;

import com.swd.ljdw.protocol.protoST906.entity.PackageData;

public class TerminalReplyMsg {

    private String imei;
    private Long downFlowId;// 对应的平台消息的流水号
    private String msgId;// 信息标识
    private String result;

    private PackageData pkgData;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Long getDownFlowId() {
        return downFlowId;
    }

    public void setDownFlowId(Long downFlowId) {
        this.downFlowId = downFlowId;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public PackageData getPkgData() {
        return pkgData;
    }

    public void setPkgData(PackageData pkgData) {
        this.pkgData = pkgData;
    }
}
