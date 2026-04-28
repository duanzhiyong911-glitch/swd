package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.entity.dto.VoiceDownloadTask;
import com.swd.ljdw.multimedia.entity.po.VoiceDownloadTaskPo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/21
 */
@Mapper
public interface VoiceDownloadTaskConvertor {
    VoiceDownloadTaskConvertor INSTANCE = Mappers.getMapper(VoiceDownloadTaskConvertor.class);

    @Mappings({
            @Mapping(target = "voiceStartTime", source = "voiceStartTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "voiceEndTime", source = "voiceEndTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "createTime", source = "createTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = DateTimeUtil.GENERAL_FORMAT)
    })
    VoiceDownloadTaskPo toPo(VoiceDownloadTask voiceDownloadTask);

    List<VoiceDownloadTask> fromPoList(List<VoiceDownloadTaskPo> voiceDownloadTask);

    @Mappings({
            @Mapping(target = "voiceStartTime", source = "voiceStartTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "voiceEndTime", source = "voiceEndTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "createTime", source = "createTime", dateFormat = DateTimeUtil.GENERAL_FORMAT),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = DateTimeUtil.GENERAL_FORMAT)
    })
    VoiceDownloadTask formPo(VoiceDownloadTaskPo voiceDownloadTask);
}
