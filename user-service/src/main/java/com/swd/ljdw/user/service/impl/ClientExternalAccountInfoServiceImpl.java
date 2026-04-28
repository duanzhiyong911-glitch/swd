package com.swd.ljdw.user.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
//import com.swd.ljdw.user.elasticjob.SaasOrderProfitUnfreezeRetryJob;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.*;
import com.swd.ljdw.user.enums.ExternalAccountTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.ClientExternalAccountInfoDao;
import com.swd.ljdw.user.service.ClientExternalAccountInfoService;
import com.swd.ljdw.user.service.ToClientTokenService;
import com.swd.ljdw.user.service.ToClientUserService;
import com.swd.ljdw.user.util.AppleLoginUtils;
import com.swd.ljdw.user.util.StringUtil;
import com.swd.ljdw.user.util.WxLoginUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * <p>
 * c端第三方登录用户信息 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Slf4j
@Service
public class ClientExternalAccountInfoServiceImpl extends ServiceImpl<ClientExternalAccountInfoDao, ClientExternalAccountInfo> implements ClientExternalAccountInfoService {

    @Autowired
    private WxLoginUtil wxLoginUtil;
    @Autowired
    private ToClientTokenService tokenService;
    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private ToClientUserService toClientUserServiceImpl;

    @Autowired
    private JointLoginCommonServiceImpl jointLoginCommonServiceImpl;
//    @Autowired
//    private SaasOrderProfitUnfreezeRetryJob saasOrderProfitUnfreezeRetryJob;


    @Override
    public ExternalUserInfoVO loginByWx(BindWeChatAccountDto bindExternalAccountDto) {
        String code = bindExternalAccountDto.getCode();
        //通过code 获取到用户的微信信息
        WxUserInfoDTO wxUserInfoDTO = wxLoginUtil.toWxLogin(code);
        String unionid = wxUserInfoDTO.getUnionid();
        String headimgurl = wxUserInfoDTO.getHeadimgurl();
        String nickname = wxUserInfoDTO.getNickname();
        ExternalUserInfoVO externalUserInfoVO = jointLoginCommonServiceImpl.loginProcess(unionid, headimgurl, nickname,
                ExternalAccountTypeEnum.WECHAT.getType(), null);
        return externalUserInfoVO;
    }


    @Override
    public ExternalUserInfoVO loginByApple(BindAppleAccountDto bindAppleAccountDto) {
        String sub = AppleLoginUtils.verifyToken(bindAppleAccountDto.getIdentityToken());
        if (StringUtil.isEmpty(sub)) {
            log.error("苹果信息认证失败！");
            throw new BaseException(SourceErrorType.THIRD_PARTY);
        }
        String nickName = bindAppleAccountDto.getFullName();
        String email = bindAppleAccountDto.getEmail();
        ExternalUserInfoVO externalUserInfoVO = jointLoginCommonServiceImpl.loginProcess(sub, null, nickName,
                ExternalAccountTypeEnum.APPLE.getType(), email);
        return externalUserInfoVO;
    }

    @Override
    public PhoneBindStatusVO verifyPhoneNumber(String phoneNumber, Integer type) {
        PhoneBindStatusVO phoneBindStatusVO = new PhoneBindStatusVO();
        // 查询手机号码是否被注册过
        LambdaQueryWrapper<ToClientUser> queryWrapper = Wrappers.lambdaQuery(ToClientUser.class);
        queryWrapper.eq(ToClientUser::getPhone, phoneNumber);
        ToClientUser toClientUser = toClientUserService.getOne(queryWrapper);
        if (Objects.isNull(toClientUser)) {
            phoneBindStatusVO.setRegisterVerify(YesOrNoConstant.NO);
            phoneBindStatusVO.setCheckExist(YesOrNoConstant.NO);
            return phoneBindStatusVO;
        } else {
            phoneBindStatusVO.setRegisterVerify(YesOrNoConstant.YES);
        }
        // 查询三方登录用户
        LambdaQueryWrapper<ClientExternalAccountInfo> externalQueryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        externalQueryWrapper.eq(ClientExternalAccountInfo::getUserId, toClientUser.getUserId());
        externalQueryWrapper.eq(ClientExternalAccountInfo::getType, type);
        ClientExternalAccountInfo externalAccountInfo = getOne(externalQueryWrapper);

        if (Objects.isNull(externalAccountInfo)) {
            phoneBindStatusVO.setCheckExist(YesOrNoConstant.NO);
        } else {
            phoneBindStatusVO.setCheckExist(YesOrNoConstant.YES);
        }
        return phoneBindStatusVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BindPhoneNumberVo bindPhoneNumber(BindPhoneNumberDto numberDto) {
        // 校验
        jointLoginCommonServiceImpl.validate(numberDto.getPhoneNumber(), numberDto.getUuid(), numberDto.getVerificationCode());
        // 校验验证码
        String unionid = numberDto.getUnionid();
        // 验证三方账号是否绑定手机账号
        ClientExternalAccountInfo externalAccountInfo = jointLoginCommonServiceImpl.verifyWhetherAnAccountIsBound(unionid);
        // 验证手机号是否注册
        PhoneBindStatusVO phoneBindStatusVO = verifyPhoneNumber(numberDto.getPhoneNumber(), externalAccountInfo.getType());
        ToClientUser toClientUser = null;
        // 手机号未注册
        if (phoneBindStatusVO.getRegisterVerify().equals(YesOrNoConstant.NO)) {
            ToClientUserDto toClientUserDto = new ToClientUserDto();
            toClientUserDto.setPhone(numberDto.getPhoneNumber());
            toClientUserDto.setVerificationCode(numberDto.getVerificationCode());
            toClientUserDto.setUuid(numberDto.getUuid());
            Integer timeZoneSecond = numberDto.getTimeZoneSecond() == null ? 8 * 3600 : numberDto.getTimeZoneSecond();
            // 注册手机用户
            toClientUser = jointLoginCommonServiceImpl.register(timeZoneSecond, numberDto.getPhoneNumber(), numberDto.getLang(), externalAccountInfo);
        } else {
            // 查询手机用户
            toClientUser = toClientUserServiceImpl.getByUserName(numberDto.getPhoneNumber());
        }
        // 绑定手机账号
        if (phoneBindStatusVO.getCheckExist().equals(YesOrNoConstant.YES)) {
            if (externalAccountInfo.getType().equals(ExternalAccountTypeEnum.WECHAT.getType())) {
                log.error("该微信已绑定过手机账户");
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            } else if (externalAccountInfo.getType().equals(ExternalAccountTypeEnum.APPLE.getType())) {
                log.error("该苹果账号已绑定过手机账户");
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }

        Long userId = toClientUser.getUserId();
        LambdaUpdateWrapper<ClientExternalAccountInfo> lambdaUpdateWrapper = Wrappers.lambdaUpdate(ClientExternalAccountInfo.class);
        lambdaUpdateWrapper.set(ClientExternalAccountInfo::getUserId, userId)
                .eq(ClientExternalAccountInfo::getUnionid, unionid);
        boolean update = update(lambdaUpdateWrapper);
        if (update) {
            log.info("绑定成功");
        } else {
            log.error("绑定失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        BindPhoneNumberVo bindPhoneNumberVo = new BindPhoneNumberVo();
        if (StringUtil.isEmpty(toClientUser.getPassword())) {
            bindPhoneNumberVo.setSetPasswordFlag(YesOrNoConstant.NO);
        } else {
            bindPhoneNumberVo.setSetPasswordFlag(YesOrNoConstant.YES);
        }

        // 设置微信，apple用户名
        jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);

        /** 生成token */
        String token = StringUtil.getUUID();
        toClientUser.setToken(token);
        /** 放到内存中  */
        tokenService.setToClientUser(token, toClientUser);
        bindPhoneNumberVo.setToken(token);
        return bindPhoneNumberVo;
    }

    @Override
    public boolean setPassword(SetPassWrodDto setPassWrodDto, ToClientUser toClientUser) {
        Long userId = toClientUser.getUserId();
        LambdaUpdateWrapper<ToClientUser> updateWrapper = Wrappers.lambdaUpdate(ToClientUser.class);
        String password = MD5PasswordUtil.MD5(setPassWrodDto.getPassword());
        updateWrapper.set(ToClientUser::getPassword, password)
                .set(ToClientUser::getUpdateTime, DateTimeUtil.getUTCDate())
                .eq(ToClientUser::getUserId, userId);
        boolean update = toClientUserService.update(updateWrapper);
        if (update && !StringUtil.isEmpty(setPassWrodDto.getPassword())) {
            toClientUser.setPassword(password);
            // 设置微信，apple用户名
            jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);
            tokenService.setToClientUser(toClientUser.getToken(), toClientUser);
            return update;
        }
        return false;
    }

    @Override
    public boolean bindWeChatAccount(BindWeChatAccountDto bindExternalAccountDto, ToClientUser toClientUser) {
        Long userId = toClientUser.getUserId();
        String code = bindExternalAccountDto.getCode();
        //通过code 获取到用户的微信信息
        WxUserInfoDTO wxUserInfoDTO = wxLoginUtil.toWxLogin(code);
        String unionid = wxUserInfoDTO.getUnionid();
        String headimgurl = wxUserInfoDTO.getHeadimgurl();
        String nickname = wxUserInfoDTO.getNickname();
        // 查询手机用户
        ToClientUser byUserId = toClientUserServiceImpl.getByUserId(userId);
        toClientUser.setPassword(byUserId.getPassword());
        toClientUser.setWeChatNickname(nickname);
        toClientUser.setImageUrl(headimgurl);
        boolean res = jointLoginCommonServiceImpl.saveAndUpdateAccount(userId, unionid, headimgurl, nickname, null,
                ExternalAccountTypeEnum.WECHAT);
        // 设置三方登录信息
        jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);
        if (res) {
            tokenService.setToClientUser(toClientUser.getToken(), toClientUser);
        }
        return res;
    }

    @Override
    public boolean bindAppleAccount(BindAppleAccountDto bindAppleAccountDto, ToClientUser toClientUser) {
        Long userId = toClientUser.getUserId();
        String identityToken = bindAppleAccountDto.getIdentityToken();
        String sub = AppleLoginUtils.verifyToken(identityToken);
        if (StringUtil.isEmpty(sub)) {
            log.error("苹果信息认证失败！");
            throw new BaseException(SourceErrorType.THIRD_PARTY);
        }
        String nickName = bindAppleAccountDto.getFullName();
        String email = bindAppleAccountDto.getEmail();
        // 查询手机用户
        ToClientUser byUserId = toClientUserServiceImpl.getByUserId(userId);
        toClientUser.setPassword(byUserId.getPassword());

        boolean res = jointLoginCommonServiceImpl.saveAndUpdateAccount(userId, sub, null, nickName, email,
                ExternalAccountTypeEnum.APPLE);
        // 设置三方登录信息
        jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);
        if (res) {
            tokenService.setToClientUser(toClientUser.getToken(), toClientUser);
        }
        return res;
    }

    @Override
    public boolean unbundExternalAccount(UnBindExternalAccountDto unBindExternalAccountDto, ToClientUser toClientUser) {
        boolean res = false;
        Long userId = toClientUser.getUserId();
        LambdaUpdateWrapper<ClientExternalAccountInfo> updateWrapper = Wrappers.lambdaUpdate(ClientExternalAccountInfo.class);
        updateWrapper.set(ClientExternalAccountInfo::getUserId, null)
                .eq(ClientExternalAccountInfo::getUserId, userId);
        if (unBindExternalAccountDto.getType().equals(ExternalAccountTypeEnum.WECHAT.getType())) {
            updateWrapper.eq(ClientExternalAccountInfo::getType, ExternalAccountTypeEnum.WECHAT.getType());
            toClientUser.setWeChatNickname(null);
            res = update(updateWrapper);
        } else if (unBindExternalAccountDto.getType().equals(ExternalAccountTypeEnum.APPLE.getType())) {
            updateWrapper.eq(ClientExternalAccountInfo::getType, ExternalAccountTypeEnum.APPLE.getType());
            toClientUser.setAppleAccount(null);
            res = update(updateWrapper);
        }
        if (res) {
            // 查询手机用户
            ToClientUser byUserId = toClientUserServiceImpl.getByUserId(userId);
            toClientUser.setPassword(byUserId.getPassword());
            // 设置三方登录信息
            jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);
            tokenService.setToClientUser(toClientUser.getToken(), toClientUser);
        }
        return res;
    }
}
