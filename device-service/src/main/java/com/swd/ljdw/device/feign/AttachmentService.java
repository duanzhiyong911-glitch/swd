package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.dto.mid.AttachmentDto;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:12
 */
public interface AttachmentService {

    /**
     * 通过附件批次id查询附件
     * @param attachmentBatchId
     * @return
     */
    List<AttachmentDto> getByAttachBatchId(String attachmentBatchId);

}
