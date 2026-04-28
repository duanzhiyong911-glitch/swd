package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.api.*;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description OpenApiCarGroupConvertor
 * @Author wangyi
 * @Date 2025-02-20
 */
@Mapper
public interface OpenApiCarGroupConvertor {
    OpenApiCarGroupConvertor INSTANCE = Mappers.getMapper(OpenApiCarGroupConvertor.class);
    
    RemoteTreeCarGroup treeCarGroupToRemote(TreeCarGroup carGroup);
    
    List<OpenApiCarGroupDto> carGroupListToRemote(List<CarGroupDto> carGroup);
    @Mappings(@Mapping(target = "userId", source = "entId"))
    OpenApiCarGroupDto carGroupToRemote(CarGroupDto carGroup);
    
    List<CarAllMessage> carMessageToRemote(List<com.swd.ljdw.device.entity.pojo.CarAllMessage> carMessage);
    
    List<OpenApiCarStatusDto> carStatusToRemote(List<CarStatusDto> carStatus);
    
    List<CarPathPlanAlarmPopUpVo> carPathToRemote(List<com.swd.ljdw.device.entity.pojo.vo.pathplan.CarPathPlanAlarmPopUpVo> carPath);
}
