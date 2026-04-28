package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.*;
import com.swd.ljdw.user.service.ClientExternalAccountInfoService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@Api(tags = "C端APP-联合登陆（v1.7）")
@RestController
@RequestMapping("/toClient/jointLogin")
public class ToClientUserJointLoginController extends AbstractController {

    @Autowired
    private ClientExternalAccountInfoService ClientExternalAccountInfoServiceImpl;

    @ApiOperation("微信登录获取用户信息（v1.7）")
    @PostMapping(value = "/getWxLoginInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ExternalUserInfoVO> getWxLoginInfo(@RequestBody BindWeChatAccountDto bindWeChatAccountDto) {
        if (StringUtil.isBlank(bindWeChatAccountDto.getLang())) {
            bindWeChatAccountDto.setLang("cn");
        }
        Assert.notNull(bindWeChatAccountDto.getCode(), DetailedErrorType.PARAM_IS_NULL);
        ExternalUserInfoVO externalUserInfoVO = ClientExternalAccountInfoServiceImpl.loginByWx(bindWeChatAccountDto);
        return JsonResponseUtil.succ(externalUserInfoVO);
    }


    @ApiOperation("苹果登录获取用户信息（v1.7）")
    @PostMapping(value = "/getAppleLoginInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ExternalUserInfoVO> getAppleLoginInfo(@RequestBody BindAppleAccountDto bindAppleAccountDto) {
        if (StringUtil.isBlank(bindAppleAccountDto.getLang())) {
            bindAppleAccountDto.setLang("cn");
        }
        Assert.notNull(bindAppleAccountDto.getIdentityToken(), DetailedErrorType.PARAM_IS_NULL);
        ExternalUserInfoVO externalUserInfoVO = ClientExternalAccountInfoServiceImpl.loginByApple(bindAppleAccountDto);
        return JsonResponseUtil.succ(externalUserInfoVO);
    }


    @ApiOperation("手机号是否已绑定校验（v1.7）")
    @GetMapping(value = "/verifyPhoneNumber", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "phoneNumber", value = "手机号", required = true),
            @ApiImplicitParam(name = "type", value = "类型（0 微信，1Apple）", required = true),
            @ApiImplicitParam(name = "lang", value = "语言", required = false)})
    public JsonResult<PhoneBindStatusVO> verifyPhoneNumber(@RequestParam String phoneNumber,
                                                           @RequestParam Integer type,
                                                           @RequestParam(required = false) String lang) {
        if (StringUtil.isBlank(lang)) {
            lang = "cn";
        }
        Assert.notNull(phoneNumber, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL);
        PhoneBindStatusVO phoneBindStatusVO = ClientExternalAccountInfoServiceImpl.verifyPhoneNumber(phoneNumber, type);
        return JsonResponseUtil.succ(phoneBindStatusVO);
    }

    @ApiOperation("绑定手机号（v1.7）")
    @PostMapping(value = "/bindPhoneNumber", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<BindPhoneNumberVo> bindPhoneNumber(@RequestBody BindPhoneNumberDto bindPhoneNumberDto) {
        if (StringUtil.isBlank(bindPhoneNumberDto.getLang())) {
            bindPhoneNumberDto.setLang("cn");
        }
        Assert.notNull(bindPhoneNumberDto.getPhoneNumber(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(bindPhoneNumberDto.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(bindPhoneNumberDto.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(bindPhoneNumberDto.getUnionid(), DetailedErrorType.PARAM_IS_NULL);

        BindPhoneNumberVo bindPhoneNumberVo = ClientExternalAccountInfoServiceImpl.bindPhoneNumber(bindPhoneNumberDto);
        return JsonResponseUtil.succ(bindPhoneNumberVo);
    }

    @ApiOperation("设置密码（v1.7）")
    @PostMapping(value = "/setPassword", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult setPassword(@RequestBody SetPassWrodDto setPassWrodDto) {
        Assert.notNull(setPassWrodDto.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        ToClientUser toClientUser = getToClientUser();
        boolean res = ClientExternalAccountInfoServiceImpl.setPassword(setPassWrodDto, toClientUser);
        if (res) {
            return JsonResponseUtil.succ();
        } else {
            return JsonResponseUtil.fail();
        }
    }

    @ApiOperation("绑定微信账号（v1.7）")
    @PostMapping(value = "/bindWeChatAccount", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult bindWeChatAccount(@RequestBody BindWeChatAccountDto bindExternalAccountDto) {
        Assert.notNull(bindExternalAccountDto.getCode(), DetailedErrorType.PARAM_IS_NULL);
        ToClientUser toClientUser = getToClientUser();
        boolean res = ClientExternalAccountInfoServiceImpl.bindWeChatAccount(bindExternalAccountDto, toClientUser);
        if (res) {
            return JsonResponseUtil.succ();
        } else {
            return JsonResponseUtil.fail();
        }
    }

    @ApiOperation("绑定苹果账号（v1.7）")
    @PostMapping(value = "/bindAppleAccount", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult bindAppleAccount(@RequestBody BindAppleAccountDto bindAppleAccountDto) {
        Assert.notNull(bindAppleAccountDto.getIdentityToken(), DetailedErrorType.PARAM_IS_NULL);
        ToClientUser toClientUser = getToClientUser();
        boolean res = ClientExternalAccountInfoServiceImpl.bindAppleAccount(bindAppleAccountDto, toClientUser);
        if (res) {
            return JsonResponseUtil.succ();
        } else {
            return JsonResponseUtil.fail();
        }
    }

    @ApiOperation("解绑微信、苹果账号（v1.7）")
    @PostMapping(value = "/unbundExternalAccount", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult unbundExternalAccount(@RequestBody UnBindExternalAccountDto unBindExternalAccountDto) {
        ToClientUser toClientUser = getToClientUser();
        boolean res = ClientExternalAccountInfoServiceImpl.unbundExternalAccount(unBindExternalAccountDto, toClientUser);
        if (res) {
            return JsonResponseUtil.succ();
        } else {
            return JsonResponseUtil.fail();
        }
    }
}
