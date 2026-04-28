package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import com.swd.ljdw.api.pojo.alarm.api.Attachment;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2025/1/6
 */
@Mapper
public interface AttachmentConvertor {
    AttachmentConvertor INSTANCE = Mappers.getMapper(AttachmentConvertor.class);

    List<Attachment> attachmentVoListToAttachmentList(List<AttachmentVo> byAttachBatchId);
}
