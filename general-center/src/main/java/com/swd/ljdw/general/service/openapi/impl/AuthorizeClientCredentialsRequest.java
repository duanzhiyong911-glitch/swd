package com.swd.ljdw.general.service.openapi.impl;

import com.swd.ljdw.general.service.openapi.AuthorizeRequest;
import org.apache.oltu.oauth2.as.request.OAuthTokenRequest;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.OAuthResponse;
import org.springframework.stereotype.Component;

/**
 * 客户端凭证模式请求
 * @author LiuYadai 2022年12月20日16:30:57
 */
@Component
public class AuthorizeClientCredentialsRequest implements AuthorizeRequest {

    @Override
    public OAuthResponse check(OAuthTokenRequest oAuthRequest) throws OAuthSystemException {
        // 无需校验
        return null;
    }

}
