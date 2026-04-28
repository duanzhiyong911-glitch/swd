package com.swd.ljdw.alarm.feign.impl;

import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.feign.BatchAttachmentService;
import com.swd.ljdw.api.feign.multimedia.RemoteAttachmentService;
import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BatchAttachmentImpl implements BatchAttachmentService {

    @Autowired
    private RemoteAttachmentService remoteAttachmentService;

    @Override
    public List<AttachmentVo> getByAttachBatchId(String attachmentBatchId) {
        RemoteAttachmentReqDto remoteAttachmentReqDto = new RemoteAttachmentReqDto();
        remoteAttachmentReqDto.setAttachmentBatchId(attachmentBatchId);
        JsonResult<RemoteAttachmentResDto> jsonResult = remoteAttachmentService.getByAttachBatchId(remoteAttachmentReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteAttachmentResDto::getRemoteAttachmentDto)
                .map(dto->BeanUtil.copyToList(dto, AttachmentVo.class))
                .orElse(Collections.emptyList());
    }


}
