package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.mid.ValidImportInfoDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author 50121
 * @since 2024/3/14
 */
@Mapper
public interface ValidImportInfoDtoConvertor {
    ValidImportInfoDtoConvertor INSTANCE = Mappers.getMapper(ValidImportInfoDtoConvertor.class);

    @Mapping(target = "imei", source = "imei")
    ValidImportInfoDto fromImei(String imei);

    List<ValidImportInfoDto> fromImeiList(List<String> imeiList);
}
