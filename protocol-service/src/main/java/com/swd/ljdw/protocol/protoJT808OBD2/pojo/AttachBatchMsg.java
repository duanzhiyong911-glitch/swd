package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
public class AttachBatchMsg {

    private String terminalId;
    private String alarmIdentity;
    private String platformAlarmId;
    private Short msgByte;
    private Short attachFileNum;
    private String imei;
    private List<AttachFileInfo> attachFileInfoList;

    public String getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    public String getAlarmIdentity() {
        return alarmIdentity;
    }

    public void setAlarmIdentity(String alarmIdentity) {
        this.alarmIdentity = alarmIdentity;
    }

    public String getPlatformAlarmId() {
        return platformAlarmId;
    }

    public void setPlatformAlarmId(String platformAlarmId) {
        this.platformAlarmId = platformAlarmId;
    }

    public Short getMsgByte() {
        return msgByte;
    }

    public void setMsgByte(Short msgByte) {
        this.msgByte = msgByte;
    }

    public Short getAttachFileNum() {
        return attachFileNum;
    }

    public void setAttachFileNum(Short attachFileNum) {
        this.attachFileNum = attachFileNum;
    }

    public List<AttachFileInfo> getAttachFileInfoList() {
        return attachFileInfoList;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public void setAttachFileInfoList(List<AttachFileInfo> attachFileInfoList) {
        this.attachFileInfoList = attachFileInfoList;
    }

    public static class AttachFileInfo {
        private String fileName;
        private Long fileSize;

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public Long getFileSize() {
            return fileSize;
        }

        public void setFileSize(Long fileSize) {
            this.fileSize = fileSize;
        }
    }
}
