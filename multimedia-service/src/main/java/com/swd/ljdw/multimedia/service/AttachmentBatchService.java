package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.AttachmentBatchDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;

import java.util.List;

/**
 * @author ljy
 */
public interface AttachmentBatchService {
    /**
     * 通过Id查询附件批次
     *
     * @param attachmentBatchId 附件批次Id
     * @return AttachmentBatch
     */
    AttachmentBatchDto selectById(String attachmentBatchId);


    List<AttachmentPo> getByAttachBatchId(String attachmentBatchId);

    List<AttachmentPo> listByAttachBatchIds(List<String> attachmentBatchIds);

}
