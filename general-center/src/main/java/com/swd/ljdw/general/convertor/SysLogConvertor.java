package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.general.SysLogResDto;
import com.swd.ljdw.commons.pojo.SysLogMsg;
import com.swd.ljdw.general.config.SnowFlakeComponent;
import com.swd.ljdw.general.entity.po.SysLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/28
 */
@Mapper(imports = SnowFlakeComponent.class)
public interface SysLogConvertor {
    SysLogConvertor INSTANCE = Mappers.getMapper(SysLogConvertor.class);

    SysLogResDto toVo(SysLog sysLog);

    List<SysLogResDto> toVoList(List<SysLog> sysLogList);

    @Mappings({
            @Mapping(target = "id", expression = "java(SnowFlakeComponent.getInstance().nextId())")
    })
    SysLog fromMsg(SysLogMsg dto);
}
