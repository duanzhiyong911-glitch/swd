package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.EntConstant;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.ClientExternalAccountInfo;
import com.swd.ljdw.user.entity.pojo.user.ExternalUserInfoVO;
import com.swd.ljdw.user.enums.ExternalAccountTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.ToClientTokenService;
import com.swd.ljdw.user.service.ToClientUserService;
import com.swd.ljdw.user.util.PhoneNumberUtil;
import com.swd.ljdw.user.util.RandomGeneratorUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;


@Slf4j
@Service
public class JointLoginCommonServiceImpl {
    @Autowired
    private RedisService redisService;
    @Autowired
    private ToClientTokenService tokenService;
    @Lazy
    @Autowired
    private ToClientUserService toClientUserServiceImpl;
    @Lazy
    @Autowired
    private ClientExternalAccountInfoServiceImpl clientExternalAccountInfoServiceImpl;

//    @Autowired
//    private ClientImageService clientImageService;

    @Transactional(rollbackFor = Exception.class)
    public ExternalUserInfoVO loginProcess(String unionid, String headimgurl, String nickname, Integer type, String email) {
        //数据库对比 unionid 是否已有信息 如果没有就保持数据库
        LambdaQueryWrapper<ClientExternalAccountInfo> queryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        queryWrapper.eq(ClientExternalAccountInfo::getUnionid, unionid);
        ClientExternalAccountInfo externalAccountInfo = clientExternalAccountInfoServiceImpl.getOne(queryWrapper);

        ExternalUserInfoVO externalUserInfoVO = new ExternalUserInfoVO();
        externalUserInfoVO.setUnionid(unionid);

        if (Objects.isNull(externalAccountInfo)) {
            Date time = DateTimeUtil.getUTCDate();
            ClientExternalAccountInfo clientExternalAccount = new ClientExternalAccountInfo();
            Long id = snowflakeId();
            clientExternalAccount.setId(id)
                    .setNickname(nickname)
                    .setHeadimgurl(headimgurl)
                    .setUnionid(unionid)
                    .setEmail(email)
                    .setType(type)
                    .setCreateTime(time)
                    .setUpdateTime(time);
            boolean save = clientExternalAccountInfoServiceImpl.save(clientExternalAccount);
            if (save) {
                externalAccountInfo = clientExternalAccount;
                log.info("微信登录三方账户信息保存成功");
            } else {
                log.error("三方账户信息保存失败！");
                throw new BaseException(SourceErrorType.THIRD_PARTY);
            }
        } else {
            LambdaUpdateWrapper<ClientExternalAccountInfo> updateWrapper = Wrappers.lambdaUpdate(ClientExternalAccountInfo.class);
            boolean flag = false;
            if (!StringUtil.isEmpty(headimgurl)) {
                flag = true;
                updateWrapper.set(ClientExternalAccountInfo::getHeadimgurl, headimgurl);
            }
            if (!StringUtil.isEmpty(nickname)) {
                flag = true;
                updateWrapper.set(ClientExternalAccountInfo::getNickname, nickname);
            }
            if (!StringUtil.isEmpty(email)) {
                flag = true;
                updateWrapper.set(ClientExternalAccountInfo::getEmail, email);
            }
            if (flag) {
                updateWrapper.eq(ClientExternalAccountInfo::getUnionid, unionid);
                clientExternalAccountInfoServiceImpl.update(updateWrapper);
            }
        }

        // 判断是否绑定手机号
        if (Objects.isNull(externalAccountInfo.getUserId())) {
            externalUserInfoVO.setBoundPhoneNumberFlag(YesOrNoConstant.NO);
        } else {
            ToClientUser toClientUser = toClientUserServiceImpl.getByUserId(externalAccountInfo.getUserId());
            if (StringUtil.isEmpty(toClientUser.getPassword())) {
                toClientUser.setSetPasswordFlag(YesOrNoConstant.NO);
            } else {
                toClientUser.setSetPasswordFlag(YesOrNoConstant.YES);
            }
            // 设置微信，apple用户名
            setExternalAccountInfo(toClientUser);
            /** 生成token */
            String token = StringUtil.getUUID();
            toClientUser.setToken(token);
            /** 放到内存中  */
            tokenService.setToClientUser(token, toClientUser);
            externalUserInfoVO.setToken(token);
            externalUserInfoVO.setBoundPhoneNumberFlag(YesOrNoConstant.YES);
        }
        return externalUserInfoVO;
    }

    public void validate(String userName, String uuid, String verificationCode) {
        boolean isPhone = PhoneNumberUtil.checkPhoneNumber(userName);
        // 登录名是手机号
        if (isPhone) {
            // 验证码错误（通过手机号验证）
            String cacheVerificationCode = redisService.get(RedisConstant.getSmsUuidKey(uuid, userName));
            if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ToClientUser register(Integer timeZoneSecond, String phoneNumber, String lang, ClientExternalAccountInfo externalAccountInfo) {
        // 生成8位数唯一微信邀请码
        String invitationCode;
        do {
            invitationCode = RandomGeneratorUtil.generateRandomString(8);
        } while (toClientUserServiceImpl.isDuplicateInviteCode(invitationCode));
        Long userId = snowflakeId();
        String nickname = externalAccountInfo.getNickname();
        if (StringUtil.isEmpty(externalAccountInfo.getNickname())) {
            String nicknameSuffix = phoneNumber.substring(phoneNumber.length() - 4);
            //"here”+“#手机号后4位#".
            nickname = "here" + nicknameSuffix;
        }
        ToClientUser toClientUser = ToClientUser
                .builder()
                .userId(userId)
                .entId(EntConstant.ADMIN_CLIENT_ENT_ID)
                .userName(phoneNumber)
                .lang(lang)
                .timeZone(timeZoneSecond)
                .userType(UserConstant.ACCOUNT_CLIENT_USER)
                .nickName(nickname)
                .email(externalAccountInfo.getEmail())
                .phone(phoneNumber)
                .invitationCode(invitationCode)
                .deleted(YesOrNoConstant.NO)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        toClientUserServiceImpl.insert(toClientUser);

        /** 图片类型 */
        String headimgurl = externalAccountInfo.getHeadimgurl();
        if (!StringUtil.isEmpty(headimgurl)) {
            String imageType = "image/jpeg";
            // todo 待定服务
//            clientImageService.addAndBound(toClientUser.getUserType(), toClientUser.getUserId(), imageType, headimgurl);
        }

        //用户注册成功后的后续操作
        toClientUserServiceImpl.registerAfter(toClientUser.getUserId(), toClientUser.getPhone());
        return toClientUser;
    }

    public void setExternalAccountInfo(ToClientUser toClientUser) {
        if (StringUtil.isEmpty(toClientUser.getPassword())) {
            toClientUser.setSetPasswordFlag(YesOrNoConstant.NO);
        } else {
            toClientUser.setSetPasswordFlag(YesOrNoConstant.YES);
        }
        toClientUser.setPassword(null);
        // 苹果
        LambdaQueryWrapper<ClientExternalAccountInfo> appleExternalQueryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        appleExternalQueryWrapper.eq(ClientExternalAccountInfo::getUserId, toClientUser.getUserId());
        appleExternalQueryWrapper.eq(ClientExternalAccountInfo::getType, ExternalAccountTypeEnum.APPLE.getType());
        ClientExternalAccountInfo appleExternalAccount = clientExternalAccountInfoServiceImpl.getOne(appleExternalQueryWrapper);
        if (!Objects.isNull(appleExternalAccount)) {
            toClientUser.setAppleAccount(appleExternalAccount.getNickname());
        }

        // 微信
        LambdaQueryWrapper<ClientExternalAccountInfo> wxExternalQueryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        wxExternalQueryWrapper.eq(ClientExternalAccountInfo::getUserId, toClientUser.getUserId());
        wxExternalQueryWrapper.eq(ClientExternalAccountInfo::getType, ExternalAccountTypeEnum.WECHAT.getType());
        ClientExternalAccountInfo wxExternalAccount = clientExternalAccountInfoServiceImpl.getOne(wxExternalQueryWrapper);
        if (!Objects.isNull(wxExternalAccount)) {
            toClientUser.setWeChatNickname(wxExternalAccount.getNickname());
        }

    }

    @NotNull
    public ClientExternalAccountInfo verifyWhetherAnAccountIsBound(String unionid) {
        // 查询三方账号表
        LambdaQueryWrapper<ClientExternalAccountInfo> externalQueryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        externalQueryWrapper.eq(ClientExternalAccountInfo::getUnionid, unionid);
        ClientExternalAccountInfo externalAccountInfo = clientExternalAccountInfoServiceImpl.getOne(externalQueryWrapper);
        if (Objects.isNull(externalAccountInfo)) {
            log.error("无效用户统一标识");
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 判断该三方账户是否绑定过手机号
        if (!Objects.isNull(externalAccountInfo.getUserId())) {
            if (externalAccountInfo.getType().equals(ExternalAccountTypeEnum.WECHAT.getType())) {
                log.error("该微信已绑定过手机账户");
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            } else if (externalAccountInfo.getType().equals(ExternalAccountTypeEnum.APPLE.getType())) {
                log.error("该苹果账号已绑定过手机账户");
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }
        return externalAccountInfo;
    }


    @Transactional(rollbackFor = Exception.class)
    public boolean saveAndUpdateAccount(Long userId, String unionid, String headimgurl, String nickname,
                                        String email, ExternalAccountTypeEnum typeEnum) {
        boolean res = false;
        //数据库对比 unionid 是否已有信息 如果没有就保持数据库
        LambdaQueryWrapper<ClientExternalAccountInfo> queryWrapper = Wrappers.lambdaQuery(ClientExternalAccountInfo.class);
        queryWrapper.eq(ClientExternalAccountInfo::getUnionid, unionid);
        ClientExternalAccountInfo accountInfo = clientExternalAccountInfoServiceImpl.getOne(queryWrapper);
        if (Objects.isNull(accountInfo)) {
            Date time = DateTimeUtil.getUTCDate();
            ClientExternalAccountInfo clientExternalAccountInfo = new ClientExternalAccountInfo();
            clientExternalAccountInfo.setId(snowflakeId())
                    .setNickname(nickname)
                    .setHeadimgurl(headimgurl)
                    .setUnionid(unionid)
                    .setType(typeEnum.getType())
                    .setUserId(userId)
                    .setCreateTime(time)
                    .setUpdateTime(time);
            res = clientExternalAccountInfoServiceImpl.save(clientExternalAccountInfo);
            if (res) {
                log.info("{}登录三方账户信息绑定成功", typeEnum.getDesc());
                return res;
            } else {
                log.error("账户信息保存异常");
                throw new BaseException(SourceErrorType.THIRD_PARTY);
            }
        }
        // 如果为空，则代表库中已经存在此手机账户
        if (Objects.isNull(accountInfo.getUserId())) {
            LambdaUpdateWrapper<ClientExternalAccountInfo> updateWrapper = Wrappers.lambdaUpdate(ClientExternalAccountInfo.class);
            if (StringUtil.isNotEmpty(headimgurl)) {
                updateWrapper.set(ClientExternalAccountInfo::getHeadimgurl, headimgurl);
            }
            if (StringUtil.isNotEmpty(nickname)) {
                updateWrapper.set(ClientExternalAccountInfo::getNickname, nickname);
            }
            if (StringUtil.isNotEmpty(email)) {
                updateWrapper.set(ClientExternalAccountInfo::getEmail, email);
            }
            updateWrapper.set(ClientExternalAccountInfo::getUserId, userId)
                    .eq(ClientExternalAccountInfo::getUnionid, unionid);
            res = clientExternalAccountInfoServiceImpl.update(updateWrapper);
        } else {
            log.info("该手机号已绑定其他{}", typeEnum.getDesc());
            if (typeEnum.getType().equals(ExternalAccountTypeEnum.WECHAT.getType())) {
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
            if (typeEnum.getType().equals(ExternalAccountTypeEnum.APPLE.getType())) {
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }
        return res;
    }

    /**
     * 解绑用户所有三方账号
     *
     * @param userId
     */
    public void unbindAllAccount(Long userId) {
        LambdaUpdateWrapper<ClientExternalAccountInfo> updateWrapper = Wrappers.lambdaUpdate(ClientExternalAccountInfo.class);
        updateWrapper.set(ClientExternalAccountInfo::getUserId, null)
                .eq(ClientExternalAccountInfo::getUserId, userId);
        boolean res = clientExternalAccountInfoServiceImpl.update(updateWrapper);
        if (res) {
            log.info("解绑用户id：{}，所有三方账户成功！");
        }
    }


    /**
     * 雪花算法
     *
     * @return the string
     */
    public Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }
}
