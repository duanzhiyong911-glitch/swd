package com.swd.ljdw.protocol.pojo;

/**
 * @author LSY
 * @since 2022/11/9
 */
public class AttachFileUploadFinishedMsg {
    private String fileName;
    /**
     * 0x00：图片
     * 0x01：音频
     * 0x02：视频
     * 0x03：文本
     * 0x04：其它
     */
    private short fileType;
    private String attachBatchId;

    private String serialNo;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public short getFileType() {
        return fileType;
    }

    public void setFileType(short fileType) {
        this.fileType = fileType;
    }

    public String getAttachBatchId() {
        return attachBatchId;
    }

    public void setAttachBatchId(String attachBatchId) {
        this.attachBatchId = attachBatchId;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }
}
