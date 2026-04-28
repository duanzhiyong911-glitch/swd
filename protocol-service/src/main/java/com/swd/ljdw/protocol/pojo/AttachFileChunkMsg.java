package com.swd.ljdw.protocol.pojo;

/**
 * @author LSY
 * @since 2022/11/30
 */
public class AttachFileChunkMsg {
    private String fileName;
    private Integer chunk;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getChunk() {
        return chunk;
    }

    public void setChunk(Integer chunk) {
        this.chunk = chunk;
    }
}
