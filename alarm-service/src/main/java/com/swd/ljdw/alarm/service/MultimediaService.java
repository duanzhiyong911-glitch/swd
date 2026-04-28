package com.swd.ljdw.alarm.service;

import com.swd.ljdw.api.pojo.alarm.AttachmentVo;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/30
 */
public interface MultimediaService {
    List<AttachmentVo> getByAttachBatchId(String attachmentBatchId);
}
