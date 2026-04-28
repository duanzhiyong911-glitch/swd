package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.CarOilDto;
import com.swd.ljdw.device.entity.po.CarOil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换器
 * @author ivanhuang
 */
@Mapper
public interface CarOilConvertor {

    CarOilConvertor INSTANCE = Mappers.getMapper(CarOilConvertor.class);

    /**
     * po转dto
     * @param carOil po
     * @return dto
     */
    CarOilDto saveDtoFromPo(CarOil carOil);

    /**
     * po转dto
     * @param carOils po
     * @return dto
     */
    List<CarOilDto> saveDtoListFromPo(List<CarOil> carOils);

    /**
     * dto转po
     * @param carOilDto dto
     * @return po
     */
    CarOil savePoFromDto(CarOilDto carOilDto);

}
