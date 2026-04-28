package com.swd.ljdw.user.controller.cocr;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserDTO;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserLoginDTO;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserRegisterDTO;
import com.swd.ljdw.user.entity.pojo.cocr.SendEmailDTO;
import com.swd.ljdw.user.entity.vo.AccountEmailVo;
import com.swd.ljdw.user.service.cocr.CustomizeUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 定制用户表 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-08-22
 */
@Api(tags = "定制用户")
@RestController
@RequestMapping("/customer/user")
public class CustomizeUserController extends AbstractController {

    @Autowired
    private CustomizeUserService customizeUserService;

    /**
     * 发送邮箱验证码
     */
    @ApiOperation("发送邮箱验证码")
    @ApiParam(name = "SendEmailDTO", value = "发送邮箱验证码入参")
    @PostMapping("/sendEmailCode")
    public JsonResult<EmailUser> sendEmailCode(@RequestBody SendEmailDTO sendEmailDTO) {
        Assert.notNull(sendEmailDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(sendEmailDTO.getEmail(), DetailedErrorType.PARAM_IS_NULL);
        EmailUser emailUser = customizeUserService.sendEmailCode(sendEmailDTO);
        return JsonResponseUtil.succ(emailUser);
    }

    /**
     * 定制化用户注册
     *
     * @param customizeUserRegisterDTO 实体DTO
     * @return JsonResult 结果对象
     */
    @ApiOperation("定制化用户注册")
    @ApiParam(name = "customizeUserRegisterDTO", value = "实体VO")
    @PostMapping("register")
    public JsonResult<CustomizeUserDTO> register(@RequestBody CustomizeUserRegisterDTO customizeUserRegisterDTO) {
        Assert.notNull(customizeUserRegisterDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getEmail(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        CustomizeUserDTO customizeUserDTO = customizeUserService.register(customizeUserRegisterDTO);
        return JsonResponseUtil.succ(customizeUserDTO);
    }

    /**
     * 定制化用户登录
     *
     * @param customizeUserLoginDTO 实体DTO
     * @return JsonResult 结果对象
     */
    @ApiOperation("定制化用户登录")
    @ApiParam(name = "customizeUserLoginDTO", value = "实体VO")
    @PostMapping("login")
    public JsonResult<SaasUser> login(@RequestBody CustomizeUserLoginDTO customizeUserLoginDTO, HttpServletRequest request) {
        Assert.notNull(customizeUserLoginDTO.getName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserLoginDTO.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        SaasUser saasUser = customizeUserService.login(customizeUserLoginDTO, request);
        return JsonResponseUtil.succ(saasUser);
    }

    /**
     * 定制化用户忘记密码
     *
     * @param userNameOrImei 用户名称或IMEI
     * @return JsonResult 结果对象
     */
    @ApiOperation("定制化用户忘记密码")
    @ApiParam(name = "userNameOrImei", value = "用户名称或IMEI")
    @GetMapping("/findAccount")
    public JsonResult<AccountEmailVo> findAccount(@RequestParam String userNameOrImei) {
        return JsonResponseUtil.succ(customizeUserService.findAccount(userNameOrImei));
    }

    /**
     * 定制化用户重置密码
     *
     * @param customizeUserRegisterDTO 实体DTO
     * @return JsonResult 结果对象
     */
    @ApiOperation("定制化用户重置密码")
    @ApiParam(name = "customizeUserRegisterDTO", value = "实体VO")
    @PostMapping("captcha/resetPwdByEmail")
    public JsonResult<Void> resetPwdByEmail(@RequestBody CustomizeUserRegisterDTO customizeUserRegisterDTO) {
        Assert.notNull(customizeUserRegisterDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getEmail(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(customizeUserRegisterDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        customizeUserService.resetPwdByEmail(customizeUserRegisterDTO);
        return JsonResponseUtil.succ();
    }

}
