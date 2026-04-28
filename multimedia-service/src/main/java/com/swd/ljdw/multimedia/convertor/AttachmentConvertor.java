package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface AttachmentConvertor {

    AttachmentConvertor INSTANCE = Mappers.getMapper(AttachmentConvertor.class);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    })
    RemoteAttachmentDto remoteDtoToDto(AttachmentPo attachmentPo);


}
