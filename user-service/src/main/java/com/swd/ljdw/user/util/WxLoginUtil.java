package com.swd.ljdw.user.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.user.config.WeChatConfig;
import com.swd.ljdw.user.entity.pojo.user.GetWxUserInfoDTO;
import com.swd.ljdw.user.entity.pojo.user.WxUserInfoDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;


/**
 * <p>
 * 微信登录工具包
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Slf4j
@Component
public class WxLoginUtil {

    @Autowired
    private WeChatConfig weChatConfig;

    /**
     * 微信登录
     *
     * @param code 前端请求获取=>微信code
     * @return void
     * @author zhangjunrong
     * @date 2022/10/30 20:16
     */
    public WxUserInfoDTO toWxLogin(String code) {
        WxUserInfoDTO userInfo = null;
        try {
            //1.通过前端给的code获取openid和access_token
            String getTokenOpenidUrl = weChatConfig.getTokenOpenidUrl;
            HashMap<String, Object> tokenMap = new HashMap<>();
            tokenMap.put("appid", weChatConfig.getAppid());
            tokenMap.put("secret", weChatConfig.getSecret());
            tokenMap.put("code", code);
            tokenMap.put("grant_type", "authorization_code");
            String data = HttpUtil.get(getTokenOpenidUrl, tokenMap);
            log.info("微信获取获取openid和access_token,返回结果======{}=====", data);
            //json=>bean
            GetWxUserInfoDTO getWxUserInfoDTO = JSONUtil.toBean(data, GetWxUserInfoDTO.class);

            //2.通过access_token和openid获取用户信息
            HashMap<String, Object> userinfoMap = new HashMap<>();
            userinfoMap.put("access_token", getWxUserInfoDTO.getAccessToken());
            userinfoMap.put("openid", getWxUserInfoDTO.getOpenid());
            String getWeChatUserinfoUrl = weChatConfig.getGetWeChatUserinfoUrl();
            String userInfoJson = HttpUtil.get(getWeChatUserinfoUrl, userinfoMap);
            log.info("微信获取用户信息====未转换对象===={}====", userInfoJson);
            userInfo = JSONUtil.toBean(userInfoJson, WxUserInfoDTO.class);
            log.info("微信获取用户信息===={}====", userInfo);
        } catch (Exception e) {
            log.error("请求用户微信账户信息失败！");
            throw new BaseException(SourceErrorType.THIRD_PARTY);
        }
        if (!StringUtil.isEmpty(userInfo.getErrcode())) {
            log.error("获取微信用户信息失败，错误码：{}，错误原因：{}", userInfo.getErrcode(), userInfo.getErrmsg());
            throw new BaseException(SourceErrorType.THIRD_PARTY);
        }
        return userInfo;
    }

}
