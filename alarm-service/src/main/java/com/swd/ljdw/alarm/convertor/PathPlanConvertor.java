package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.res.PathPlanVo;
import com.swd.ljdw.alarm.entity.po.PathPlan;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Mapper
public interface PathPlanConvertor {
    PathPlanConvertor INSTANCE = Mappers.getMapper(PathPlanConvertor.class);

    PathPlanVo toVo(PathPlan pathPlan);

    PathPlan fromDto(PathPlanAddDto pathPlanAddDto);
}
