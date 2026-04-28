package com.swd.ljdw.user.config;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @Description 获取微信邀请链接
 * @Author ZhangQin
 * @Since 2023年7月3日
 */
@Slf4j
@Data
@Component
public class WeChatInviteUrl {

    @Autowired
    private Environment environment;

    private String inviteUrl;

    private String iconUrl;

    private String defaultAvatarUrl;


    @PostConstruct
    public void init(){
        this.inviteUrl = environment.getProperty("client.inviteUrl");
        this.iconUrl = environment.getProperty("client.iconUrl");
        this.defaultAvatarUrl = environment.getProperty("client.defaultAvatarUrl");
        if (CharSequenceUtil.isNotBlank(inviteUrl)) {
            log.info(CharSequenceUtil.format("配置文件获取微信邀请链接成功，链接为：{}", inviteUrl));
        } else {
            throw new IllegalArgumentException("配置文件获取微信邀请链接失败");
        }
        if (CharSequenceUtil.isNotBlank(iconUrl)) {
            log.info(CharSequenceUtil.format("配置文件获取微信邀请icon链接成功，链接为：{}", iconUrl));
        } else {
            throw new IllegalArgumentException("配置文件获取微信邀请icon链接失败");
        }
        if (CharSequenceUtil.isNotBlank(defaultAvatarUrl)) {
            log.info(CharSequenceUtil.format("配置文件获取微信邀请默认头像链接成功，链接为：{}", defaultAvatarUrl));
        } else {
            throw new IllegalArgumentException("配置文件获取微信邀请默认头像链接失败");
        }

    }
}
