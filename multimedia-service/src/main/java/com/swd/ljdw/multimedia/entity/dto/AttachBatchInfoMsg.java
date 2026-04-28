package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Data
public class AttachBatchInfoMsg {

    private String imei;
    private String attachBatchId;
    private List<AttachFileInfo> attachFileInfoList;
    private Double lon;
    private Double lat;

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
