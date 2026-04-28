package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.general.enums.OpenSourceType;
import com.swd.ljdw.general.service.openapi.AuthorizeRequest;
import com.swd.ljdw.general.service.openapi.OpenApiOAuth2Service;
import com.swd.ljdw.general.service.openapi.impl.AuthorizeClientCredentialsRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.oltu.oauth2.as.issuer.MD5Generator;
import org.apache.oltu.oauth2.as.issuer.OAuthIssuer;
import org.apache.oltu.oauth2.as.issuer.OAuthIssuerImpl;
import org.apache.oltu.oauth2.as.request.OAuthTokenRequest;
import org.apache.oltu.oauth2.as.response.OAuthASResponse;
import org.apache.oltu.oauth2.common.OAuth;
import org.apache.oltu.oauth2.common.exception.OAuthProblemException;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.OAuthResponse;
import org.apache.oltu.oauth2.common.message.types.GrantType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

/**
 * @Description OpenApiOauth2
 * @Author wangyi
 * @Date 2025-02-21
 */
@Api("开放api免登陆用户登录鉴权")
@RestController
@RequestMapping("/openapi/oauth2")
@Slf4j
public class OpenApiOauth2Controller {
    @Autowired
    private OpenApiOAuth2Service oAuth2Service;
    
    
    /**
     * 申请访问令牌
     */
    @RequestMapping("/accessToken")
    @Deprecated
    public HttpEntity<String> token(HttpServletRequest request) throws OAuthSystemException {
        try {
            // 构建OAuth请求
            OAuthTokenRequest oAuthRequest = new OAuthTokenRequest(request);
            String clientId = oAuthRequest.getClientId();
            String secret = oAuthRequest.getClientSecret();
            // 免登录需求专用，其他情况不用理会
            String autoLoginUser = oAuthRequest.getParam("auto_login_user");
            
            // 校验客户端id和客户端秘钥是否正确
            OAuthResponse response = oAuth2Service.checkClient(clientId, secret, autoLoginUser);
            // 如果response不为null则参数异常
            if (Objects.nonNull(response)) {
                return new ResponseEntity<>(response.getBody(), HttpStatus.valueOf(response.getResponseStatus()));
            }
            
            // 根据申请访问令牌方式的不同进行响应的校验
            String grantType = oAuthRequest.getParam(OAuth.OAUTH_GRANT_TYPE);
            if (GrantType.CLIENT_CREDENTIALS.toString().equals(grantType)) {
                // 客户端凭证授权模式
                AuthorizeRequest authorizeClientCredentialsRequest = new AuthorizeClientCredentialsRequest();
                OAuthResponse clientCredentialsResponse = authorizeClientCredentialsRequest.check(oAuthRequest);
                if (Objects.nonNull(clientCredentialsResponse)) {
                    return new ResponseEntity<>(clientCredentialsResponse.getBody()
                            , HttpStatus.valueOf(clientCredentialsResponse.getResponseStatus()));
                }
            }
            
            // 生成访问令牌
            OAuthIssuer oAuthIssuer = new OAuthIssuerImpl(new MD5Generator());
            final String accessToken = oAuthIssuer.accessToken();
            oAuth2Service.addAccessToken(accessToken, clientId, autoLoginUser);
            
            // 生成OAuth响应
            OAuthResponse successResponse = OAuthASResponse
                    .tokenResponse(HttpServletResponse.SC_OK)
                    .setAccessToken(accessToken)
                    // 根据不同的开放资源需求设置不同的过期时间
                    .setExpiresIn(String.valueOf(oAuth2Service.getExpireIn(OpenSourceType.AUTO_LOGIN)))
                    .buildJSONMessage();
            return new ResponseEntity<>(successResponse.getBody(), HttpStatus.valueOf(successResponse.getResponseStatus()));
        } catch (OAuthProblemException e) {
            // 构建错误响应
            OAuthResponse res = OAuthResponse
                    .errorResponse(HttpServletResponse.SC_BAD_REQUEST).error(e)
                    .buildJSONMessage();
            return new ResponseEntity<>(res.getBody(), HttpStatus.valueOf(res.getResponseStatus()));
        }
    }
    
    /**
     * 申请访问令牌 v2
     */
    @RequestMapping("/v2/accessToken")
    @ApiOperation(value = "单点登录", notes = "免登录用户的接口")
    public HttpEntity<String> tokenV2(HttpServletRequest request) throws OAuthSystemException {
        try {
            // 构建OAuth请求
            OAuthTokenRequest oAuthRequest = new OAuthTokenRequest(request);
            String clientId = oAuthRequest.getClientId();
            String secret = oAuthRequest.getClientSecret();
            // 免登录需求专用，其他情况不用理会
            //String autoLoginUser = oAuthRequest.getParam("auto_login_user");
            
            // 校验客户端id和客户端秘钥是否正确
            OAuthResponse response = oAuth2Service.checkClientV2(clientId, secret);
            // 如果response不为null则参数异常
            if (Objects.nonNull(response)) {
                return new ResponseEntity<>(response.getBody(), HttpStatus.valueOf(response.getResponseStatus()));
            }
            
            // 根据申请访问令牌方式的不同进行响应的校验
            String grantType = oAuthRequest.getParam(OAuth.OAUTH_GRANT_TYPE);
            if (GrantType.CLIENT_CREDENTIALS.toString().equals(grantType)) {
                // 客户端凭证授权模式
                AuthorizeRequest authorizeClientCredentialsRequest = new AuthorizeClientCredentialsRequest();
                OAuthResponse clientCredentialsResponse = authorizeClientCredentialsRequest.check(oAuthRequest);
                if (Objects.nonNull(clientCredentialsResponse)) {
                    return new ResponseEntity<>(clientCredentialsResponse.getBody()
                            , HttpStatus.valueOf(clientCredentialsResponse.getResponseStatus()));
                }
            }
            
            // 生成访问令牌
            OAuthIssuer oAuthIssuer = new OAuthIssuerImpl(new MD5Generator());
            final String accessToken = oAuthIssuer.accessToken();
            oAuth2Service.addAccessToken(accessToken, clientId, null);
            
            // 生成OAuth响应
            OAuthResponse successResponse = OAuthASResponse
                    .tokenResponse(HttpServletResponse.SC_OK)
                    .setAccessToken(accessToken)
                    // 根据不同的开放资源需求设置不同的过期时间
                    .setExpiresIn(String.valueOf(oAuth2Service.getExpireIn(OpenSourceType.AUTO_LOGIN)))
                    .buildJSONMessage();
            return new ResponseEntity<>(successResponse.getBody(), HttpStatus.valueOf(successResponse.getResponseStatus()));
        } catch (OAuthProblemException e) {
            // 构建错误响应
            OAuthResponse res = OAuthResponse
                    .errorResponse(HttpServletResponse.SC_BAD_REQUEST).error(e)
                    .buildJSONMessage();
            return new ResponseEntity<>(res.getBody(), HttpStatus.valueOf(res.getResponseStatus()));
        }
    }
}
