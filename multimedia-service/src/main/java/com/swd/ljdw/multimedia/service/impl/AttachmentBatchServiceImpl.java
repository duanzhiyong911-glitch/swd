package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.multimedia.entity.dto.AttachmentBatchDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import com.swd.ljdw.multimedia.mapper.core.AttachmentBatchMapper;
import com.swd.ljdw.multimedia.mapper.core.AttachmentDao;
import com.swd.ljdw.multimedia.service.AttachmentBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ljy
 */
@Service
public class AttachmentBatchServiceImpl implements AttachmentBatchService {
    @Autowired
    private AttachmentBatchMapper attachmentBatchDao;
    @Autowired
    private AttachmentDao attachmentDao;

    @Override
    public AttachmentBatchDto selectById(String attachmentBatchId) {
        return attachmentBatchDao.selectById(attachmentBatchId);
    }

    @Override
    public List<AttachmentPo> getByAttachBatchId(String attachmentBatchId) {
       return attachmentDao.getByAttachBatchId(attachmentBatchId);
    }

    @Override
    public List<AttachmentPo> listByAttachBatchIds(List<String> attachmentBatchIds) {
        return attachmentDao.listByAttachBatchIds(attachmentBatchIds);
    }
}
