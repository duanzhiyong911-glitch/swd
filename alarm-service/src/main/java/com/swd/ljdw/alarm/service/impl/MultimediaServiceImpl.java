package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.feign.BatchAttachmentService;
import com.swd.ljdw.alarm.service.MultimediaService;
import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/30
 */
@Service
public class MultimediaServiceImpl implements MultimediaService {

    @Autowired
    private BatchAttachmentService batchAttachmentService;

    @Override
    public List<AttachmentVo> getByAttachBatchId(String attachmentBatchId) {
        return batchAttachmentService.getByAttachBatchId(attachmentBatchId);
    }
}
