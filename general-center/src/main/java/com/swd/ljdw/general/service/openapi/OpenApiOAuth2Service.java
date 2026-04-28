package com.swd.ljdw.general.service.openapi;

import com.swd.ljdw.general.enums.OpenSourceType;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.OAuthResponse;

/**
 * @Description OpenApiOAuth2Service
 * @Author wangyi
 * @Date 2025-02-21
 */
public interface OpenApiOAuth2Service {
    
    
    /**
     * 添加访问令牌access_token至Redis
     * @param accessToken   访问令牌
     * @param clientId      客户端id
     * @param username      用户名
     */
    void addAccessToken(String accessToken, String clientId, String username);
    
    /**
     * 校验access_token的合法性
     * @param accessToken   访问令牌
     * @return  TRUE or FALSE
     */
    boolean checkAccessToken(String accessToken);
    
    
    String getClientNameByAccessToken(String accessToken);// 根据access token获取用户名
    
    /**
     * 获取过期时间，根据不同的业务需求设置不同的过期时间
     * @param openSourceType   业务类型
     * @return  过期时间（单位：s）
     */
    long getExpireIn(OpenSourceType openSourceType);
    
    /**
     * 校验客户端id的合法性
     * @param clientId  客户端id
     * @return  TRUE or FALSE
     */
    boolean checkClientId(String clientId);
    
    /**
     * 校验客户端秘钥的合法性
     * @param clientId      客户端id
     * @param clientSecret  客户端秘钥
     * @return  TRUE or FALSE
     */
    boolean checkClientSecret(String clientId, String clientSecret);
    
    /**
     * 校验客户端的信息是否合法
     * @param clientId      客户端id
     * @param clientSecret  客户端秘钥
     * @param autoLoginUser
     * @return  异常返回OAuthResponse or 正常返回null
     */
    OAuthResponse checkClient(String clientId, String clientSecret, String autoLoginUser) throws OAuthSystemException;
    
    OAuthResponse checkClientV2(String clientId, String clientSecret) throws OAuthSystemException;
}
