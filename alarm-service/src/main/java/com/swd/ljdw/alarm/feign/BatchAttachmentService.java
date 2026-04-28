package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.api.pojo.alarm.AttachmentVo;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface BatchAttachmentService {

    List<AttachmentVo> getByAttachBatchId(String attachmentBatchId);

}
