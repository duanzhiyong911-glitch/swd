package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.general.RemoteVideoFormatCallBackDto;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoFormatCallBackDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description VideoFormatCallBackConvertor
 * @Author wangyi
 * @Date 2025-02-08
 */
@Mapper
public interface VideoFormatCallBackConvertor {
    
    VideoFormatCallBackConvertor INSTANCE = Mappers.getMapper(VideoFormatCallBackConvertor.class);
    
    VideoFormatCallBackDto remote2dto(RemoteVideoFormatCallBackDto dto);
}
