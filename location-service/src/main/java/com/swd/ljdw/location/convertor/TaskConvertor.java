package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.position.RemoteTaskDto;
import com.swd.ljdw.location.feign.dto.TaskDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description TaskConvertor
 * @Author wangyi
 * @Date 2025-02-17
 */
@Mapper
public interface TaskConvertor {
    
    TaskConvertor INSTANCE = Mappers.getMapper(TaskConvertor.class);
    
    TaskDto remoteToLocal(RemoteTaskDto remoteTaskDto);
}
