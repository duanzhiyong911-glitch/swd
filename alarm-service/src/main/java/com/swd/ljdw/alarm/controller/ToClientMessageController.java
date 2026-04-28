package com.swd.ljdw.alarm.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.swd.ljdw.alarm.entity.dto.mid.ToClientReadAllDto;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;

import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * C端APP-消息
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 09:59:01
 */
@Api(tags = "C端APP-消息")
@RestController
@RequestMapping("toClient/message")
@Slf4j
public class ToClientMessageController extends AbstractController {

    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private CarAlarmService carAlarmService;
    @Autowired
    private UserPushInfoService userPushInfoService;
    @Autowired
    private AppPushService appPushService;
    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private ToClientMessageService toClientMessageService;
    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;
    @Autowired
    private UserService userService;

    @Value("${demo.userId:1425}")
    private Long demoUserId;
    /**
     * Gets user receiving car alarm message.
     *
     * @param params the params
     * @return the user receiving car alarm message
     */
    @ApiOperation("获取报警消息（包括报警详细信息）")
    @PostMapping("/getUserReceivingCarAlarmMessage")
    public JsonResult<List<ToClientCarAlarmVo>> getUserReceivingCarAlarmMessage(@RequestBody AlarmReqDto params) {
        ToClientUser toClientUser = getToClientUser();
        params.setFkId(toClientUser.getUserId());
        params.setFkIdType(FkIdType.fromUserType(toClientUser.getUserType()));
        List<Long> carIdsByUserId = toClientUserCarBoundService.getCarIdsByUserId(toClientUser.getUserId());
        String join = CollUtil.join(carIdsByUserId, StrPool.COMMA);
        params.setBoundCarIds(join);
        Integer allByPageCount =  carAlarmService.getAllByPageCountFeign(params);
        List<CarAlarm> allByPage = new ArrayList<>();
        if (allByPageCount > 0) {
            allByPage = carAlarmService.getAllByPageFeign(params);
        }
        List<ToClientCarAlarmVo> list = BeanUtil.copyToList(allByPage, ToClientCarAlarmVo.class);
        JsonResult<List<ToClientCarAlarmVo>> result = JsonResponseUtil.succ(list);
        result.setTotal(allByPageCount);
        result.setPageSize(params.getPageSize());
        result.setPageIndex(params.getPageIndex());
        return result;
    }

    /**
     * Gets app push setting info.
     *
     * @return the app push setting info
     */
    @ApiOperation("获取消息通知设置")
    @GetMapping("/getAppPushSettingInfo")
    public JsonResult<PushInfoVo> getAppPushSettingInfo() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(userPushInfoService.getPushInfo(user));
    }

    /**
     * Gets user receiving car alarm switch info.
     *
     * @param userId the user id
     * @return the user receiving car alarm switch info
     */
    @ApiOperation("获取报警类型设置")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "long")})
    @GetMapping("/getUserReceivingCarAlarmSwitchInfo")
    public JsonResult<List<UserCarAlarmSwitch>> getUserReceivingCarAlarmSwitchInfo(Long userId) {
        ToClientUser userToken = getToClientUser();
        Integer userType = null;
        if (userId == null) {
            userId = userToken.getUserId();
            userType = userToken.getUserType();
        } else {
            ToClientUser userDB = toClientUserService.getByUserId(userId);
            if (userDB == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            userType = userDB.getUserType();
        }
        List<UserCarAlarmSwitch> userAlarmSwitches = userCarAlarmSwitchService.getPushSwitchByUser(userType, userId);
        return JsonResponseUtil.succ(userAlarmSwitches);
    }

    /**
     * 修改消息通知设置
     *
     * @param params the params
     * @return the json result
     */
    @ApiOperation("修改消息通知设置")
    @PostMapping("/updateAppPushSetting")
    public JsonResult<String> updateSwitch(@RequestBody PushInfoDto params) {
        ToClientUser toClientUser = getToClientUser();
        TokenUser user = BeanUtil.copyToEntity(toClientUser, TokenUser.class);
        userPushInfoService.updatePushInfo(params, user);
        return JsonResponseUtil.succ();
    }

    /**
     * Update user receiving car alarm switch json result.
     *
     * @param carAlarmSwitchEditVO the car alarm switch edit vo
     * @return the json result
     */
    @ApiOperation("修改报警类型设置")
    @PostMapping("/updateUserReceivingCarAlarmSwitch")
    public JsonResult updateUserReceivingCarAlarmSwitch(@RequestBody CarAlarmSwitchEditVO carAlarmSwitchEditVO) {
        TokenUser userToken = getTokenUser();
        RemoteFkIdResDto configFkId = userService.getConfigFkId(userToken);
        /* 校验 */
        Assert.notNull(carAlarmSwitchEditVO.getType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carAlarmSwitchEditVO.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);

        carAlarmSwitchEditVO.setUserType(userToken.getUserType());
        carAlarmSwitchEditVO.setUserId(userToken.getUserId());

        /** 判断是否已经存在 */
        UserCarAlarmSwitch userCarAlarmSwitchDB = userCarAlarmSwitchService.getByFkIdAndType(configFkId.getFkIdType(), configFkId.getFkId(), carAlarmSwitchEditVO.getType());
        if (userCarAlarmSwitchDB != null) {
            userCarAlarmSwitchDB.setIsOpen(carAlarmSwitchEditVO.getIsOpen());
            userCarAlarmSwitchService.update(userCarAlarmSwitchDB);
        } else {
            UserCarAlarmSwitch userCarAlarmSwitch= BeanUtil.copyToEntity(carAlarmSwitchEditVO, UserCarAlarmSwitch.class);
            userCarAlarmSwitchService.insert(userCarAlarmSwitch);
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据车辆id和时间获取报警次数和报警类型总数")
    @PostMapping("/getAlarmAndTypeCount")
    public JsonResult<ToClientCarAlarmCountVo> getAlarmAndTypeCount(@RequestBody AlarmDetailDto req) {
        TokenUser user = getTokenUser();
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);

        ToClientCarAlarmCountVo carAlarmCountVo = toClientMessageService.getAlarmAndTypeCount(req, user);
        return JsonResponseUtil.succ(carAlarmCountVo);
    }

    @ApiOperation("绑定APP推送")
    @PostMapping("/appPushBound")
    public JsonResult bound(@RequestBody ToClientAppPushBoundDto toClientAppPushBoundDto) {
        ToClientUser user = getToClientUser();
//        User user = getUser();
        /* 校验 */
        Assert.notNull(toClientAppPushBoundDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientAppPushBoundDto.getClientType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientAppPushBoundDto.getClientId(), DetailedErrorType.PARAM_IS_NULL);
        String lang=toClientAppPushBoundDto.getLang();
        if (lang == null) {
            lang = "zh_CN";
        }

        /* 忽略体验用户和管理员*/
        if(!demoUserId.equals(user.getUserId())&&!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
            AppPush appPush = new AppPush();
            appPush.setFkIdType(user.getUserType());
            appPush.setFkId(user.getUserId());
            appPush.setClientType(toClientAppPushBoundDto.getClientType());
            appPush.setClientId(toClientAppPushBoundDto.getClientId());
            appPush.setLang(lang);
            appPush.setToken(user.getToken());
            appPush.setPushType(toClientAppPushBoundDto.getPushType());
            appPush.setUpdateTime(System.currentTimeMillis());
            appPushService.replaceInto(appPush);
        }

        return JsonResponseUtil.succ();
    }

    @ApiOperation("修改app推送绑定相关")
    @PostMapping("/updateAppPush")
    public JsonResult updateAppPush(@RequestBody ToClientAppUpdatePushDto toClientAppPushBoundDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(toClientAppPushBoundDto.getLang(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientAppPushBoundDto.getClientId(), DetailedErrorType.PARAM_IS_NULL);

        /* 判断是否有记录 */
        AppPush appPushDB = appPushService.getByClientId(toClientAppPushBoundDto.getClientId());
        /* 更新 */
        if(appPushDB == null ){
            log.error("--------appPushDB is null, user:{}", user.getUserId());
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        appPushDB.setLang(toClientAppPushBoundDto.getLang());
        appPushDB.setUpdateTime(System.currentTimeMillis());
        appPushService.update(appPushDB);
        return JsonResponseUtil.succ();
    }


    @ApiOperation("取消绑定APP推送")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "clientId", value = "客户端id", dataType = "String")})
    @PostMapping("/appPushUnBound")
    public JsonResult unBound(@RequestBody ToClientAppPushUnBoundDto toClientAppPushUnBoundDto) {
        appPushService.del(toClientAppPushUnBoundDto.getClientId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新铃声")
    @PostMapping(value ="/updateRingSetting", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult updateRing(@RequestBody ToClientUpdateRingDto toClientUpdateRingDto) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(toClientUpdateRingDto, DetailedErrorType.PARAM_IS_NULL);
        PushInfoDto pushInfoDto = new PushInfoDto();
        pushInfoDto.setRing(Optional.ofNullable(toClientUpdateRingDto.getRing()).orElse(0));
        userPushInfoService.updatePushInfo(pushInfoDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("获取车辆未读告警")
    @PostMapping("/getNotReadList")
    public JsonResult<List<ToClientCarAlarmVo>> getNotReadList(@RequestBody ToClientCarAlarmReqDto params) {
        ToClientUser user = getToClientUser();
        List<ToClientCarAlarmVo> carAlarms = toClientMessageService.getNotReadList(params, user);
        return JsonResponseUtil.succ(carAlarms);
    }

    @ApiOperation("告警消息批量更新已读")
    @PostMapping("/batchUpdateRead")
    public JsonResult updateReadByIds(@RequestBody ToClientUpdateIdsDto toClientUpdateIdsDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(toClientUpdateIdsDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientUpdateIdsDto.getIds(), DetailedErrorType.PARAM_IS_NULL);
        carAlarmService.updateReadBatch(toClientUpdateIdsDto.getIds(), user.getUserId(), user.getUserType());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("告警消息批量删除")
    @PostMapping("/batchDelete")
    public JsonResult deleteByIds(@RequestBody ToClientUpdateIdsDto toClientUpdateIdsDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(toClientUpdateIdsDto, DetailedErrorType.PARAM_IS_NULL);
        carAlarmService.deleteBatch(toClientUpdateIdsDto.getIds(), user.getUserId(), user.getUserType());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("告警消息全部更新已读")
    @PostMapping("/updateReadAll")
    public JsonResult<ToClientReadAllVo> updateReadAll(@RequestBody ToClientUpdateReadAllDto toClientUpdateReadAllDto) {
        ToClientUser user = getToClientUser();
        ToClientReadAllDto toClientReadAllDto = new ToClientReadAllDto(user.getUserId(), user.getUserType(), toClientUpdateReadAllDto.getAlarmType());
        Integer result = carAlarmService.updateReadAll(toClientReadAllDto.getUserId(), toClientReadAllDto.getUserType(), toClientReadAllDto.getAlarmType());
        ToClientReadAllVo toClientReadAllVo = new ToClientReadAllVo();
        toClientReadAllVo.setResult(result >= 1 ? ResponseCode.SUCC : ResponseCode.FAIL);
        return JsonResponseUtil.succ(toClientReadAllVo);
    }

    @ApiOperation("获取APP 消息状态")
    @GetMapping("/findMsgStatus")
    public JsonResult<ToClientUserMsgVo> getMsgStatus() {
        ToClientUser toClientUser = getToClientUser();
        ToClientUserMsgVo toClientUserMsgVo=toClientMessageService.getTop1UnRead(toClientUser);
        return JsonResponseUtil.succ(toClientUserMsgVo);
    }
}
