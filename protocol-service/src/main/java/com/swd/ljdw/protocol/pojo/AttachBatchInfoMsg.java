package com.swd.ljdw.protocol.pojo;

import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
public class AttachBatchInfoMsg {

    private String imei;
    private String attachBatchId;
    private List<AttachFileInfo> attachFileInfoList;
    private Double lon;
    private Double lat;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getAttachBatchId() {
        return attachBatchId;
    }

    public void setAttachBatchId(String attachBatchId) {
        this.attachBatchId = attachBatchId;
    }

    public List<AttachFileInfo> getAttachFileInfoList() {
        return attachFileInfoList;
    }

    public void setAttachFileInfoList(List<AttachFileInfo> attachFileInfoList) {
        this.attachFileInfoList = attachFileInfoList;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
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
