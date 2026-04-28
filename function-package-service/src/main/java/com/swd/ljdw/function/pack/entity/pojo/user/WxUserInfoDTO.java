package com.swd.ljdw.function.pack.entity.pojo.user;

import lombok.Data;


/**
 * <p>
 * 微信用户基础信息
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Data
public class WxUserInfoDTO {
    /**
     * 用户昵称
     */
    private String nickname;
    /**
     * 用户头像
     */
    private String headimgurl;
    /**
     * 用户微信统一标识
     */
    private String unionid;

    /**
     * 错误码
     */
    private String errcode;

    /**
     * 错误原因
     */
    private String errmsg;
}
