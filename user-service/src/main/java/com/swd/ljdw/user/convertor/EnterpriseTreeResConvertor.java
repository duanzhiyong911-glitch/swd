package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseTreeResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description EnterpriseTreeResConvertor
 * @Author wangyi
 * @Date 2024-12-01
 */
@Mapper
public interface EnterpriseTreeResConvertor {
    EnterpriseTreeResConvertor INSTANCE = Mappers.getMapper(EnterpriseTreeResConvertor.class);
    RemoteEnterpriseTreeResDto dto2Remote(EnterpriseTreeResDto dto);
}
