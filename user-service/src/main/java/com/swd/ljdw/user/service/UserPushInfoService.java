package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
public interface UserPushInfoService {

    UserPushInfo getPushInfo(Integer userType, Long userId);

}
