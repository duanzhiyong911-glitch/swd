package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.dto.req.BoundPushVo;
import com.swd.ljdw.alarm.entity.dto.req.PushInfoDto;
import com.swd.ljdw.alarm.entity.dto.res.PushInfoVo;
import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.AppPushService;
import com.swd.ljdw.alarm.service.UserPushInfoService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import java.util.Objects;
/**
 * @author LSY
 * @since 2023/8/7
 */
@Api(tags = "APP推送")
@RestController
@RequestMapping(RemoteAppPushService.PATH)
public class AppPushController extends AbstractController implements RemoteAppPushService {

    @Autowired
    private AppPushService appPushService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserPushInfoService userPushInfoService;

    /* 绑定APP推送 */
    @ApiOperation("APP推送绑定 极光")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "clientType", value = "客户端类型（1:安卓;2:苹果;3:S3DZ;4:RaioGPS;5:hidrotrack;6:samtrack）", required = true, dataType = "Boolean"),
            @ApiImplicitParam(name = "clientId", value = "客户端编号", required = true, dataType = "String"),
            @ApiImplicitParam(name = "lang", value = "默认 zh_cn", required = false, dataType = "String"),
            @ApiImplicitParam(name = "pushType", value = "推送类型（0：极光 1：apns 2：fcm）", required = false, dataType = "String")
    })
    @RequestMapping(value = "/bound", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> bound(Integer clientType, String clientId, @RequestParam(defaultValue = "zh_CN" ,required = false) String lang,Integer pushType, HttpServletRequest request) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.notNull(clientType, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(clientId, DetailedErrorType.PARAM_IS_NULL);
        /* 忽略体验用户和管理员*/
        if(!userService.demoCheck(user.getUserId()) && !userService.isSwdAdmin(user.getEntId())){
            String appId      = Objects.nonNull(request.getHeader("appId")) ? request.getHeader("appId") : null;
            String appVersion = Objects.nonNull(request.getHeader("appVersion")) ? request.getHeader("appVersion") : null;

            AppPush appPush = new AppPush();
            appPush.setFkIdType(FkIdType.fromUserType(user.getUserType()));
            appPush.setFkId(user.getUserId());
            appPush.setClientType(clientType);
            appPush.setClientId(clientId);
            appPush.setLang(user.getLang());
            // todo 换成tokenUser后少个token字段，需要时再补，暂时没有地方发现用到token，暂时先不设置
//            appPush.setToken(user.getToken());
            appPush.setAppId(appId);
            appPush.setAppVersion(appVersion);
            appPush.setPushType(pushType);
            appPush.setUpdateTime(System.currentTimeMillis());
            appPushService.replaceInto(appPush);
        }
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("APP推送绑定")
    @PostMapping("/boundBody")
    public JsonResult boundBody(@RequestBody BoundPushVo boundPushVo,HttpServletRequest request) {
        return bound(boundPushVo.getClientType(), boundPushVo.getClientId(), boundPushVo.getLang(),boundPushVo.getPushType(),request);
    }
    
    @ApiOperation("取消绑定APP推送")
    @PostMapping("/unBoundBody")
    public JsonResult unBoundBody(@RequestBody BoundPushVo boundPushVo) {
        return unBound(boundPushVo.getClientId());
    }

    /* 取消绑定APP推送 */
    @ApiOperation("取消绑定APP推送")
    @ApiImplicitParam(name = "clientId", value = "客户端编号", required = true, dataType = "String")
    @RequestMapping(value = "/unBound", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> unBound(String clientId) {
        appPushService.del(clientId);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> invalidBound(String clientId) {
        appPushService.del(clientId);
        return JsonResponseUtil.succ();
    }
    @Override
    public JsonResult<Void> invalidBoundByParams(String clientId, Integer fkIdType, Long fkId) {
        appPushService.delByIdAndTypeAndClientId(clientId, fkIdType, fkId);
        return JsonResponseUtil.succ();
    }



    @ApiOperation("获取APP推送消息")
    @RequestMapping(value = "/getPushInfo", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<PushInfoVo> getPushInfo() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(userPushInfoService.getPushInfo(user));
    }

    /**
     * 更新推送 设置
     * @author: saiuna
     * @Date: 2020/10/19  11:12
     */
    @ApiOperation("更新推送 设置")
    @ApiImplicitParam(name = "params", value = "推送信息实体")
    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updateSwitch(@RequestBody PushInfoDto params) {
        TokenUser user = getTokenUser();
        userPushInfoService.updatePushInfo(params,user);
        return JsonResponseUtil.succ();
    }

    /* 更新铃声 */
    @ApiOperation("更新铃声")
    @ApiImplicitParam(name = "ring", value = "默认 0", required = false, dataType = "Integer")
    @RequestMapping(value = "/updateRing", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updateRing(@RequestParam(defaultValue = "0", required = false) Integer ring) {
        TokenUser user = getTokenUser();
        UserPushInfo userPushInfo = BeanUtil.copyToEntity(user, UserPushInfo.class);
        userPushInfo.setRing(ring);
        userPushInfoService.updatePushInfo(userPushInfo, user);
        return JsonResponseUtil.succ();
    }

    /* 更新打扰开关 */
    /**
     * 免打扰 ： 不接收通知
     * @author: saiuna
     * @Date: 2020/10/19  9:40
     */
    @ApiOperation("APP推送免打扰设置 推荐使用'APP 消息推送设置'接口")
    @ApiImplicitParam(name = "disturb", value = "默认 true", required = false, dataType = "Boolean")
    @RequestMapping(value = "/updateDisturb", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<Void> updateDisturb(@RequestParam(defaultValue = "true", required = false) Boolean disturb) {
        TokenUser user = getTokenUser();
        UserPushInfo userPushInfo = BeanUtil.copyToEntity(user, UserPushInfo.class);
        userPushInfo.setDisturb(disturb);
        userPushInfo.setFkId(user.getUserId());
        userPushInfo.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        userPushInfoService.updatePushInfo(userPushInfo, user);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/delByIdAndType")
    public JsonResult<Void> delByIdAndType(@RequestParam("id") Long id, @RequestParam("type") Integer type) {
        appPushService.delByIdAndType(id, type);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/getBatchByStartId")
    public JsonResult<List<com.swd.ljdw.commons.pojo.AppPush>> getBatchByStartId(@RequestParam("id") Long id) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(appPushService.getBatchByStartId(id), com.swd.ljdw.commons.pojo.AppPush.class));
    }

    @Override
    @PostMapping("/getByFkIdDtos")
    public JsonResult<List<com.swd.ljdw.commons.pojo.AppPush>> getByFkIdDtos(@RequestBody List<RemoteFkIdResDto> fkIdDtos) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(appPushService.getByFkIdDtos(fkIdDtos), com.swd.ljdw.commons.pojo.AppPush.class));
    }
}
