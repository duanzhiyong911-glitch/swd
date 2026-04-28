package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.po.CarImportDetail;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换器
 * @author ivanhuang
 */
@Mapper
public interface CarImportDetailConvertor {

    CarImportDetailConvertor INSTANCE = Mappers.getMapper(CarImportDetailConvertor.class);

    /**
     * po转dto
     * @param carImportDetails po
     * @return dto
     */
    List<CarImportDetailResDto> saveDtoListFromPo(List<CarImportDetail> carImportDetails);

}
