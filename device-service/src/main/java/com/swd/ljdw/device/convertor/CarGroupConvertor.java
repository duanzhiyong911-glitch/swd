package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupResDto;
import com.swd.ljdw.device.entity.dto.CarGroupDragUpdateSortReqDto;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarGroupUpdateReqDto;
import com.swd.ljdw.device.entity.po.CarGroup;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换器
 * @author ivanhuang
 */
@Mapper
public interface CarGroupConvertor {

    CarGroupConvertor INSTANCE = Mappers.getMapper(CarGroupConvertor.class);

    /**
     * po转dto
     *
     * @param carGroups po
     * @return dto
     */
    List<CarGroupDto> saveDtoListFromPo(List<CarGroup> carGroups);

    /**
     * dto转po
     * @param carGroups dto
     * @return po
     */
    List<CarGroup> savePoListFromDto(List<CarGroupDto> carGroups);

    /**
     * dto转po
     * @param carGroupDto dto
     * @return po
     */
    CarGroup savePoFromDto(CarGroupDto carGroupDto);

    /**
     * reqDto转dto
     * @param carGroupUpdateReqDto reqDto
     * @return dto
     */
    CarGroupDto saveDtoFromUpdateReqDto(CarGroupUpdateReqDto carGroupUpdateReqDto);

    /**
     * reqDto转dto
     * @param carGroupUpdateReqDto reqDto
     * @return dto
     */
    CarGroupDto saveDtoFromUpdateSortReqDto(CarGroupDragUpdateSortReqDto carGroupUpdateReqDto);
    
    RemoteGetCarGroupResDto saveRemoteDtoFromPo(CarGroupDto carGroup);
}
