package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.alarm.service.UserPushInfoService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteUserPushInfoService;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "用户推送配置")
@RestController
@RequestMapping(RemoteUserPushInfoService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class UserPushInfoController implements RemoteUserPushInfoService {

    @Autowired
    private UserPushInfoService userPushInfoService;

    @Override
    @GetMapping(value = "/getPushInfo")
    public JsonResult<RemoteUserPushInfoVo> getPushInfo(@RequestParam("userType") Integer userType, @RequestParam("userId") Long userId) {
        UserPushInfo userPushInfo = userPushInfoService.getPushInfo(userType, userId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(userPushInfo, RemoteUserPushInfoVo.class));
    }

    @Override
    @GetMapping(value = "/getPushInfos")
    public JsonResult<List<RemoteUserPushInfoVo>> getPushInfos(@RequestBody List<GetByPushTypeDto> pushTypeDtos) {
        List<UserPushInfo> userPushInfos = userPushInfoService.getPushInfos(pushTypeDtos);
        return JsonResponseUtil.succ(BeanUtil.copyToList(userPushInfos, RemoteUserPushInfoVo.class));
    }

}
