package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.device.RemoteValidImeiReqDto;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description ValidImeiConvertor
 * @Author wangyi
 * @Date 2024-11-27
 */
@Mapper
public interface ValidImeiConvertor {
    ValidImeiConvertor INSTANCE = Mappers.getMapper(ValidImeiConvertor.class);
    
    RemoteValidImeiReqDto basePayReq2Remote(BasePayOrderDTO basePayOrderDTO);
}
