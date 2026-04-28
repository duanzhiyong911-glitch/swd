package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.EditUserMsgPushReqDto;
import com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto;
import com.swd.ljdw.alarm.entity.dto.res.UserMsgPushRuleVo;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Mapper
public interface UserMsgPushRuleConvertor {
    UserMsgPushRuleConvertor INSTANCE = Mappers.getMapper(UserMsgPushRuleConvertor.class);

    UserMsgPushRuleVo toVo(UserMsgPushRule userMsgPushRule);

    UserMsgPushRule fromDto(UserMsgPushRuleDto userMsgPushRuleDto);

    UserMsgPushRule fromEditUserMsgPushReqDto(EditUserMsgPushReqDto reqDto);
}
