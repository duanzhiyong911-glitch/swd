package com.swd.ljdw.alarm.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * App推送
 *
 * @author Leon
 * 2017年8月19日 下午4:48:08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppPush {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 归属ID类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id
     */
    private Integer fkIdType;
    /**
     * 归属ID
     */
    private Long fkId;
    /**
     * 客户端类型（1：安卓；2：苹果）
     */
    private Integer clientType;
    /**
     * 客户端id
     */
    private String clientId;
    /**
     * 更新时间
     */
    private Long updateTime;

    /**
     * 客户端语言
     */
    private String lang;

    private String token;
    /**
     * 推送类型（0：极光 1：apns 2：fcm）
     */
    private Integer pushType;


    /**
     * 登录应用id
     */
    private String appId;

    /**
     * 登录app版本号
     */
    private String appVersion;
}
