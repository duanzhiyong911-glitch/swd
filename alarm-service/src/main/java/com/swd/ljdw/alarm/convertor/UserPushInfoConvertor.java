package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.PushInfoDto;
import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface UserPushInfoConvertor {
    UserPushInfoConvertor INSTANCE = Mappers.getMapper(UserPushInfoConvertor.class);


    UserPushInfo fromDto(PushInfoDto pushInfoVo);

}
