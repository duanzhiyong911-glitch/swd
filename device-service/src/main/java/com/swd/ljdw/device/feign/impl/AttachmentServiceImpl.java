package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.multimedia.RemoteAttachmentService;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.AttachmentConvertor;
import com.swd.ljdw.device.entity.dto.mid.AttachmentDto;
import com.swd.ljdw.device.feign.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:12
 */
@Service
public class AttachmentServiceImpl implements AttachmentService {

    @Autowired
    private RemoteAttachmentService remoteAttachmentService;

    @Override
    public List<AttachmentDto> getByAttachBatchId(String attachmentBatchId) {
        RemoteAttachmentReqDto reqDto = new RemoteAttachmentReqDto();
        reqDto.setAttachmentBatchId(attachmentBatchId);
        JsonResult<RemoteAttachmentResDto> jsonResult = remoteAttachmentService.getByAttachBatchId(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteAttachmentResDto::getRemoteAttachmentDto)
                .map(AttachmentConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(null);
    }

}
