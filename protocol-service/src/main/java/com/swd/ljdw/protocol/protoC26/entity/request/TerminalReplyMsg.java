package com.swd.ljdw.protocol.protoC26.entity.request;

import com.swd.ljdw.protocol.protoC26.entity.PackageData;

public class TerminalReplyMsg {
    private String imei;
    private int downFlowId; //对应的平台消息的流水号
    private int informationMark;
    private String result;

    private PackageData pkgData;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public int getDownFlowId() {
        return downFlowId;
    }

    public void setDownFlowId(int downFlowId) {
        this.downFlowId = downFlowId;
    }

    public int getInformationMark() {
        return informationMark;
    }

    public void setInformationMark(int informationMark) {
        this.informationMark = informationMark;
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

    @Override
    public String toString() {
        return "TerminalReplyMsg{" +
                "imei='" + imei + '\'' +
                ", downFlowId=" + downFlowId +
                ", informationMark=" + informationMark +
                ", result='" + result + '\'' +
                ", pkgData=" + pkgData +
                '}';
    }
}
