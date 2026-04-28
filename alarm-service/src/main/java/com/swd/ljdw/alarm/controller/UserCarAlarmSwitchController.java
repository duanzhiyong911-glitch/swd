package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.convertor.UserCarAlarmSwitchConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.api.feign.alarm.RemoteUserCarAlarmSwitchService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteUserCarAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.RemoteUserCarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchVo;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Api(tags = "用户车辆告警")
@RestController
@RequestMapping("/userCarAlarmSwitch")
public class UserCarAlarmSwitchController extends AbstractController implements RemoteUserCarAlarmSwitchService {

    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthService authService;


    @RequestMapping(value = "/getByUserIdFeign", method = {RequestMethod.GET})
    public JsonResult<List<UserCarAlarmSwitchVo>> getByUserIdFeign(@RequestParam("userId") Long userId){
        return this.getAllByUserId(userId);
    }

    /**
     * 查询用户告警开关
     * 新方法getAllByUserId
     */
    @ApiOperation(value = "查询用户告警开关", notes = "查询用户告警开关")
    @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", paramType = "query")
    @RequestMapping(value = "/getByUserId",method = {RequestMethod.POST,RequestMethod.GET})
    @Deprecated
    public JsonResult<List<UserCarAlarmSwitchVo>> getByUserId(Long userId) {
        User userToken = getUser();
        if (userId == null) {
            userId = userToken.getUserId();
        }

        /** 用户间权限判断 */
        authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);

        List<UserCarAlarmSwitch> userCarAlarmSwitchList = userCarAlarmSwitchService.getByUser(userToken.getUserType(), userId);
        return JsonResponseUtil.succ(UserCarAlarmSwitchConvertor.INSTANCE.toVoList(userCarAlarmSwitchList));
    }

    @RequestMapping(value = "/getAllByUserIdFeign", method = {RequestMethod.GET})
    public JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserIdFeign(@RequestParam("userId") Long userId){
        return this.getAllByUserId(userId);
    }

    /* 根据用户id查询所有，国际化由客户端处理 */
    @ApiOperation("APP 获取用户报警开关详情 第三方")
    @ApiImplicitParam(name = "userId", value = "默认获取当前用户的设置， userId不为空则获取指定的用户的开关设置详情", required = false)
    @RequestMapping(value = "/getAllByUserId",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<UserCarAlarmSwitchVo>> getAllByUserId(Long userId) {
        TokenUser userToken = getTokenUser();
        Integer fkIdType = null;
        if (userId == null) {
            userId = userToken.getUserId();
            fkIdType = FkIdType.fromUserType(userToken.getUserType());
        } else {
            UserVo userDB = userService.getByUserId(userId);
            fkIdType = FkIdType.fromUserType(userDB.getUserType());
        }
        /* 用户间权限判断 */
//        authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);
        // 3 1815932023580131330
        List<UserCarAlarmSwitch> userAlarmSwitches = userCarAlarmSwitchService.getPushSwitchByUser(fkIdType, userId);
        return JsonResponseUtil.succ(UserCarAlarmSwitchConvertor.INSTANCE.toVoList(userAlarmSwitches));
    }

    @ApiOperation("获取当前用户报警开关详情")
    @GetMapping("/query")
    public JsonResult<List<UserCarAlarmSwitchVo>> query() {
        TokenUser userToken = getTokenUser();
        List<UserCarAlarmSwitch> userAlarmSwitches = userCarAlarmSwitchService.getPushSwitchByUser(FkIdType.fromUserType(userToken.getUserType()), userToken.getUserId());
        return JsonResponseUtil.succ(UserCarAlarmSwitchConvertor.INSTANCE.toVoList(userAlarmSwitches));
    }


    @RequestMapping(value = "/addOrUpdateFeign", method = {RequestMethod.POST})
    public JsonResult<Void> addOrUpdateFeign(@RequestBody com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitch userCarAlarmSwitchDto){
        UserCarAlarmSwitch userCarAlarmSwitch = BeanUtil.copyToEntity(userCarAlarmSwitchDto, UserCarAlarmSwitch.class);
        return this.addOrUpdate(userCarAlarmSwitch);
    }

    /* 添加 */
    @ApiOperation(value = "添加数据（APP端使用）")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "UserCarAlarmSwitch", value = "用户车辆平台告警开关", required = false)
    })
    @RequestMapping(value = "/addOrUpdate", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> addOrUpdate(UserCarAlarmSwitch userCarAlarmSwitch) {
        TokenUser userToken = getTokenUser();

        /* 校验 */
        Assert.notNull(userCarAlarmSwitch.getType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userCarAlarmSwitch.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);
        userCarAlarmSwitch.setFkIdType(FkIdType.fromUserType(userToken.getUserType()));
        userCarAlarmSwitch.setFkId(userToken.getUserId());
        userCarAlarmSwitchService.addOrUpdate(userCarAlarmSwitch);
        return JsonResponseUtil.succ();
    }


    @RequestMapping(value = "/addOrUpdateBatchFeign", method = {RequestMethod.GET})
    public JsonResult<Void> addOrUpdateBatchFeign(@RequestParam("userId") Long userId,
                                                  @RequestParam("openTypes") String openTypes,
                                                  @RequestParam("closeTypes") String closeTypes){
       return this.addOrUpdateBatch(userId,openTypes,closeTypes);
    }

    /* 批量添加或者更新 */
    @ApiOperation(value = "批量添加或者更新用户车辆告警开关（网页端使用）", notes = "批量添加或者更新用户车辆告警开关")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "openTypes", value = "开启类型列表，多个类型以英文逗号隔开", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "closeTypes", value = "关闭类型列表，多个类型以英文逗号隔开", required = false, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/addOrUpdateBatch",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<Void> addOrUpdateBatch(Long userId, String openTypes, String closeTypes) {
        TokenUser userToken = getTokenUser();

        /** 体验用户判断 */
        userService.demoCheck(userToken.getUserId());

        Integer userType = null;
        if (userId == null) {
            userId = userToken.getUserId();
            userType = userToken.getUserType();
        } else {
            UserVo userDB = userService.getByUserId(userId);
            if (userDB == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            userType = userDB.getUserType();
        }

        /** 权限判断 */
        // authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);

        List<Integer> openTypeArray = StringUtil.getIntegerList(openTypes);
        List<Integer> closeTypeArray = StringUtil.getIntegerList(closeTypes);

        if (openTypeArray.size() > 0 || closeTypeArray.size() > 0) {
            userCarAlarmSwitchService.addOrUpdateBatch(FkIdType.fromUserType(userToken.getUserType()), userId, openTypeArray, closeTypeArray);
        }

        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping(value = "/getUserVideoCarAlarmSwitchDtosFeign")
    public JsonResult<List<RemoteUserCarAlarmSwitchDto>> getUserVideoCarAlarmSwitchDtosFeign() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(BeanUtil.copyToList(
                userCarAlarmSwitchService.getVideoByUser(FkIdType.fromUserType(user.getUserType()), user.getUserId()),
                RemoteUserCarAlarmSwitchDto.class));
    }

    @Override
    @PostMapping(value = "/update")
    public JsonResult<Void> updateFeign(@RequestBody RemoteEventCenterToastConfigReq configReq) {
        userCarAlarmSwitchService.updateEventCenterToastConfig(getTokenUser(), configReq);
        return JsonResponseUtil.succ();
    }

}
