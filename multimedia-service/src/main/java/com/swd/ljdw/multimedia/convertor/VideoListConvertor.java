package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.device.RemoteVideoResDto;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface VideoListConvertor {


    VideoListConvertor INSTANCE = Mappers.getMapper(VideoListConvertor.class);

    VideoList remoteDtoToDto(RemoteVideoResDto remoteVideoResDto);

}
