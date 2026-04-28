package com.swd.ljdw.user.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.*;

/**
 * <p>
 * c端第三方登录用户信息 服务类
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
public interface ClientExternalAccountInfoService extends IService<ClientExternalAccountInfo> {

    /**
     * 微信登录验证
     *
     * @param bindExternalAccountDto
     * @return
     */
    ExternalUserInfoVO loginByWx(BindWeChatAccountDto bindExternalAccountDto);

    /**
     * 苹果登录验证
     *
     * @param bindAppleAccountDto
     * @return
     */
    ExternalUserInfoVO loginByApple(BindAppleAccountDto bindAppleAccountDto);

    /**
     * 校验手机号是否已经绑定
     *
     * @param phoneNumber
     * @return
     */
    PhoneBindStatusVO verifyPhoneNumber(String phoneNumber, Integer type);

    /**
     * 绑定手机号
     *
     * @param bindPhoneNumberDto
     * @return
     */
    BindPhoneNumberVo bindPhoneNumber(BindPhoneNumberDto bindPhoneNumberDto);

    /**
     * 设置密码
     *
     * @param setPassWrodDto
     * @return
     */
    boolean setPassword(SetPassWrodDto setPassWrodDto, ToClientUser toClientUser);

    /**
     * 绑定微信
     *
     * @param bindExternalAccountDto
     * @return
     */
    boolean bindWeChatAccount(BindWeChatAccountDto bindExternalAccountDto, ToClientUser toClientUser);

    /**
     * 绑定苹果
     *
     * @param bindAppleAccountDto
     * @param toClientUser
     * @return
     */
    boolean bindAppleAccount(BindAppleAccountDto bindAppleAccountDto, ToClientUser toClientUser);

    /**
     * 解绑三方账户
     *
     * @param unBindExternalAccountDto
     * @param toClientUser
     * @return
     */
    boolean unbundExternalAccount(UnBindExternalAccountDto unBindExternalAccountDto, ToClientUser toClientUser);


}
