package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.req.PushInfoDto;
import com.swd.ljdw.alarm.entity.dto.res.PushInfoVo;
import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

/**
 * @author LSY
 * @since 2022/2/8
 */
public interface UserPushInfoService {

    PushInfoVo getPushInfo(TokenUser user);

    void updatePushInfo(UserPushInfo userPushInfo, TokenUser user);

    void updatePushInfo(PushInfoDto pushInfoVo, TokenUser user);

    UserPushInfo getPushInfo(Integer userType, Long userId);

    List<UserPushInfo> getPushInfos(List<GetByPushTypeDto> pushTypeDtos);
}
