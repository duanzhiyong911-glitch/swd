package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Data
public class AttachFileChunkUploadFinishedMsg extends AttachFileUploadFinishedMsg{
    
    private Integer chunkNum;
}
