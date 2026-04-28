package com.swd.ljdw.general.service.openapi;

import org.apache.oltu.oauth2.as.request.OAuthTokenRequest;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.OAuthResponse;

/**
 * 定义处理认证请求的通用接口
 * @author LiuYadai 2022年12月20日16:04:40
 */
public interface AuthorizeRequest {

    /**
     * 校验相关请求信息是否合法
     * @param oAuthRequest  request请求
     * @return  对应的异常信息
     */
    OAuthResponse check(OAuthTokenRequest oAuthRequest) throws OAuthSystemException;

}
