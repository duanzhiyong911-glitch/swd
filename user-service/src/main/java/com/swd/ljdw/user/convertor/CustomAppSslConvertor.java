package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.customapp.CustomAppSslDTO;
import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * @author 20438
 */
@Mapper
public interface CustomAppSslConvertor {

    CustomAppSslConvertor INSTANCE = Mappers.getMapper(CustomAppSslConvertor.class);

    CustomAppSsl customAppSslDTOtoCustomAppSsl(CustomAppSslDTO customAppSslDTO);

}
