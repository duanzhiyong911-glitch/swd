package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.mid.CarMaintenanceExportDto;
import com.swd.ljdw.device.entity.dto.mid.CarMaintenanceListByPageDto;
import com.swd.ljdw.device.entity.dto.req.CarMaintenanceListReqDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/3/27
 */
@Mapper
public interface CarMaintenanceConvertor {
    CarMaintenanceConvertor INSTANCE = Mappers.getMapper(CarMaintenanceConvertor.class);

    CarMaintenanceListByPageDto listByPageReqDtoToCarMaintenanceListByPageDto(CarMaintenanceListReqDto reqDto);

    CarMaintenanceExportDto toCarMaintenanceExportDto(CarMaintenance record);
}
