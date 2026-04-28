package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.general.LoginLogVo;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.general.entity.po.LoginLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/28
 */
@Mapper
public interface LoginLogConvertor {
    LoginLogConvertor INSTANCE = Mappers.getMapper(LoginLogConvertor.class);

    LoginLogVo toVo(LoginLog loginLog);

    List<LoginLogVo> toVoList(List<LoginLog> loginLogList);

    LoginLog fromDto(LoginLogMsg dto);
}
