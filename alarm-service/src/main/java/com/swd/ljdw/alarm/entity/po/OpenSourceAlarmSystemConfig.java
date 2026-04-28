package com.swd.ljdw.alarm.entity.po;

/**
 * 告警消息推送客户平台的配置类
 * @author LiuYadai
 */
public class OpenSourceAlarmSystemConfig {

    /**
     * 对接的平台对应基础平台的用户id
     */
    private Long userId;

    /**
     * 对接的平台提供的推送告警消息的url
     */
    private String url;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return "OpenSourceAlarm{" +
                "userId=" + userId +
                ", url='" + url + '\'' +
                '}';
    }
}
