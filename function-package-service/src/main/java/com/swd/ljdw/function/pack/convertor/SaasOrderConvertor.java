package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description SaasOrderConvertor
 * @Author wangyi
 * @Date 2024-12-10
 */
@Mapper
public interface SaasOrderConvertor {
    SaasOrderConvertor INSTANCE = Mappers.getMapper(SaasOrderConvertor.class);
    
    RemoteSaasOrderResDto toRemoteSaasOrderResDto(SaasOrder saasOrderResDto);
}
