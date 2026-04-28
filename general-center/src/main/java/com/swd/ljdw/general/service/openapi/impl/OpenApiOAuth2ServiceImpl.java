package com.swd.ljdw.general.service.openapi.impl;

import com.swd.ljdw.base.core.exception.OAuth2AccessTokenException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.general.constant.OAuth2Constants;
import com.swd.ljdw.general.entity.openapi.pojo.OAuth2Client;
import com.swd.ljdw.general.entity.openapi.pojo.OAuth2User;
import com.swd.ljdw.general.enums.OpenSourceType;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.openapi.ClientService;
import com.swd.ljdw.general.service.openapi.OAuth2UserService;
import com.swd.ljdw.general.service.openapi.OpenApiOAuth2Service;
import lombok.extern.slf4j.Slf4j;
import org.apache.oltu.oauth2.common.error.OAuthError;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.OAuthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletResponse;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Description OpenApiOAuth2ServiceImpl
 * @Author wangyi
 * @Date 2025-02-21
 */
@Service
@Slf4j
public class OpenApiOAuth2ServiceImpl implements OpenApiOAuth2Service {
    
    private ClientService clientService;
    @Autowired
    public void setClientService(ClientService clientService) {
        this.clientService = clientService;
    }
    private OAuth2UserService userService;
    @Autowired
    public void setUserService(OAuth2UserService userService) {
        this.userService = userService;
    }
    private RedisService redisService;
    @Autowired
    public void setRedisService(RedisService redisService) {
        this.redisService = redisService;
    }
    
    @Override
    public void addAccessToken(String accessToken, String clientId, String username) {
        String entId = "";
        // if (StringUtils.hasText(username)) {
        //     OAuth2User user = userService.findUserByClientId(clientId, username);
        //     entId = user.getEmployeeId();
        // } else {
            OAuth2Client client = clientService.findActiveClient(clientId);
            entId = client.getEntId();
        // }
        if (StringUtils.hasText(entId)) {
            redisService.setNx(accessToken, entId, RedisConstant.AUTO_LOGIN_TOKEN_EXPIRE_TIME, TimeUnit.SECONDS);
            return;
        }
        throw new OAuth2AccessTokenException("user doesn't exist, please check your code!");
    }
    
    @Override
    public boolean checkAccessToken(String accessToken) {
        return false;
    }
    
    @Override
    public String getClientNameByAccessToken(String accessToken) {
        return null;
    }
    
    @Override
    public long getExpireIn(OpenSourceType openSourceType) {
        if (OpenSourceType.AUTO_LOGIN.equals(openSourceType)) {
            // 免登录需求的访问令牌有效期设置为10s
            return TimeUnit.SECONDS.toSeconds(RedisConstant.AUTO_LOGIN_TOKEN_EXPIRE_TIME);
        }
        throw new OAuth2AccessTokenException("open_source_type doesn't specified, please follow the rules");
    }
    
    @Override
    public boolean checkClientId(String clientId) {
        if (!StringUtils.hasText(clientId)) {
            return false;
        }
        OAuth2Client client = clientService.findActiveClient(clientId);
        return Objects.nonNull(client) && StringUtils.hasText(client.getClientSecret());
    }
    
    @Override
    public boolean checkClientSecret(String clientId, String clientSecret) {
        if (!StringUtils.hasText(clientId) || !StringUtils.hasText(clientSecret)) {
            return false;
        }
        OAuth2Client client = clientService.findActiveClient(clientId);
        return Objects.nonNull(client) && clientSecret.equals(client.getClientSecret());
    }
    
    @Override
    public OAuthResponse checkClient(String clientId, String clientSecret, String autoLoginUser) throws OAuthSystemException {
        OAuth2Client client = clientService.findActiveClient(clientId);
        
        //检查提交的客户端id是否正确
        if (!StringUtils.hasText(clientId) || Objects.isNull(client)) {
            return OAuthResponse
                    .errorResponse(HttpServletResponse.SC_BAD_REQUEST)
                    .setError(OAuthError.TokenResponse.INVALID_CLIENT)
                    .setErrorDescription(OAuthError.TokenResponse.INVALID_CLIENT)
                    .buildJSONMessage();
        }
        // 检查客户端安全KEY是否正确
        if (!StringUtils.hasText(clientSecret) || !clientSecret.equals(client.getClientSecret())) {
            return OAuthResponse
                    .errorResponse(HttpServletResponse.SC_UNAUTHORIZED)
                    .setError(OAuthError.TokenResponse.UNAUTHORIZED_CLIENT)
                    .setErrorDescription(OAuthError.TokenResponse.INVALID_CLIENT)
                    .buildJSONMessage();
        }
        
        // 免登录需求还需要校验传入的username是否有免登录的权限
        if (StringUtils.hasLength(autoLoginUser) && !autoLoginUser.equals("null")
                && !userService.checkUsername(autoLoginUser, clientId)) {
            return OAuthResponse
                    .errorResponse(HttpServletResponse.SC_UNAUTHORIZED)
                    .setError(OAuth2Constants.UNAUTHORIZED_USER)
                    .setErrorDescription(OAuth2Constants.UNAUTHORIZED_AUTO_LOGIN_USER)
                    .buildJSONMessage();
        }
        
        // 参数正常返回null
        return null;
    }
    
    @Override
    public OAuthResponse checkClientV2(String clientId, String clientSecret) throws OAuthSystemException {
        OAuth2Client client = clientService.findActiveClientV2(clientId,clientSecret);
        
        //检查提交的客户端id是否正确
        if (!StringUtils.hasText(clientId) || Objects.isNull(client)) {
            return OAuthResponse
                    .errorResponse(HttpServletResponse.SC_BAD_REQUEST)
                    .setError(OAuthError.TokenResponse.INVALID_CLIENT)
                    .setErrorDescription(OAuthError.TokenResponse.INVALID_CLIENT)
                    .buildJSONMessage();
        }
        // 检查客户端安全KEY是否正确
        if (!StringUtils.hasText(clientSecret) || !clientSecret.equals(client.getClientSecret())) {
            return OAuthResponse
                    .errorResponse(HttpServletResponse.SC_UNAUTHORIZED)
                    .setError(OAuthError.TokenResponse.UNAUTHORIZED_CLIENT)
                    .setErrorDescription(OAuthError.TokenResponse.INVALID_CLIENT)
                    .buildJSONMessage();
        }
        
        //        // 免登录需求还需要校验传入的username是否有免登录的权限
        //        if (StringUtils.hasLength(autoLoginUser) && !autoLoginUser.equals("null")
        //                && !userService.checkUsername(autoLoginUser, clientId)) {
        //            return OAuthResponse
        //                    .errorResponse(HttpServletResponse.SC_UNAUTHORIZED)
        //                    .setError(OAuth2Constants.UNAUTHORIZED_USER)
        //                    .setErrorDescription(OAuth2Constants.UNAUTHORIZED_AUTO_LOGIN_USER)
        //                    .buildJSONMessage();
        //        }
        
        // 参数正常返回null
        return null;
    }
}
