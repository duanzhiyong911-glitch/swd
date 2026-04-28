package com.swd.ljdw.protocol.protoS288.entity.request;

/**
 * @author LSY
 * @since 2022/11/30
 */
public class CameraDataMsg {
    private String fileId;
    private Integer chunk;
    private byte[] data;

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public Integer getChunk() {
        return chunk;
    }

    public void setChunk(Integer chunk) {
        this.chunk = chunk;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
