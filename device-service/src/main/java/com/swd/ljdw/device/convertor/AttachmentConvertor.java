package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentDto;
import com.swd.ljdw.device.entity.dto.mid.AttachmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:31
 */
@Mapper
public interface AttachmentConvertor {

    AttachmentConvertor INSTANCE = Mappers.getMapper(AttachmentConvertor.class);

    List<AttachmentDto> remoteDtoListToDtoList(List<RemoteAttachmentDto> remoteAttachmentDtoList);

}
