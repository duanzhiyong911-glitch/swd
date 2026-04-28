package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.entity.po.CarPowerStatistics;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/9/5
 */
@Mapper
public interface CarPowerStatisticsConvertor {
    CarPowerStatisticsConvertor INSTANCE = Mappers.getMapper(CarPowerStatisticsConvertor.class);
    
    @Mappings({
            @Mapping(target = "accumPowerPercent", source = "accumulatePowerPercent"),
            @Mapping(target = "accumChargingTime", source = "accumulateChargingTime", resultType = Integer.class)
    })
    CarPowerStatisticsVo toVo(CarPowerStatistics record);
    
    List<CarPowerStatisticsVo> toVoList(List<CarPowerStatistics> records);

}
