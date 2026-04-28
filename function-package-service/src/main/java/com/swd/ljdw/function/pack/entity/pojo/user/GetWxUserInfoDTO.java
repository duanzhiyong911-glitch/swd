package com.swd.ljdw.function.pack.entity.pojo.user;

import lombok.Data;


/**
 * <p>
 * 获取微信用户信息 参数
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Data
public class GetWxUserInfoDTO {
    /**
     * 调用接口凭证
     */
    private String accessToken;
    /**
     * 普通用户标识，对该公众帐号唯一
     */
    private String openid;
}
