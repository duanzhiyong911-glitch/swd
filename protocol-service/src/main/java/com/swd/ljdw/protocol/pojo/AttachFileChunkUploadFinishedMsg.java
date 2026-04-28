package com.swd.ljdw.protocol.pojo;

/**
 * @author LSY
 * @since 2022/11/9
 */
public class AttachFileChunkUploadFinishedMsg extends AttachFileUploadFinishedMsg{
    
    private Integer chunkNum;

    public Integer getChunkNum() {
        return chunkNum;
    }

    public void setChunkNum(Integer chunkNum) {
        this.chunkNum = chunkNum;
    }
}
