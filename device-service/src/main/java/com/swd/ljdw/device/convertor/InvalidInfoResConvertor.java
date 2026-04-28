package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.RemoteInvalidInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidRefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidUpgradeInfoResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description InvalidInfoResConvertor
 * @Author wangyi
 * @Date 2024-11-27
 */
@Mapper
public interface InvalidInfoResConvertor {
    InvalidInfoResConvertor INSTANCE = Mappers.getMapper(InvalidInfoResConvertor.class);
    
    RemoteInvalidInfoResDto importValidInfo2Remote(InvalidImportInfoResDto resDto);
    RemoteInvalidInfoResDto upgradeValidInfo2Remote(InvalidUpgradeInfoResDto resDto);
    RemoteInvalidInfoResDto refillValidInfo2Remote(InvalidRefillInfoResDto resDto);
}
