package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.userdto.GeoKeyDto;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface GeoKeyConvertor {

    GeoKeyConvertor INSTANCE = Mappers.getMapper(GeoKeyConvertor.class);

    GeoKeyDto toDto(GeoKey geoKey);

}
