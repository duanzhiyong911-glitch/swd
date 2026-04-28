package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

/**
 * @author LSY
 * @since 2022/11/9
 */
public class AttachFileInfoMsg {
    private String fileName;
    /**
     * 0x00：图片
     * 0x01：音频
     * 0x02：视频
     * 0x03：文本
     * 0x04：其它
     */
    private short fileType;
    private Long fileSize;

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

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}
