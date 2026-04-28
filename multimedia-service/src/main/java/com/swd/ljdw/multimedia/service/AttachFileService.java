package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.pojo.video.FtpUploadMsg;

/**
 * @author LSY
 * @since 2022/11/10
 */
public interface AttachFileService {
    void processFileBatchMsg(AttachBatchInfoMsg attachBatchINfoMsg);

    void processFileDataMsg(AttachDataMsg attachBatchMsg);

    void processFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachBatchMsg);

    void processFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg);

    void processFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileUploadFinishedMsg);
    
    void processVideoUploadMsg(FtpUploadMsg ftpUploadMsg);
}
