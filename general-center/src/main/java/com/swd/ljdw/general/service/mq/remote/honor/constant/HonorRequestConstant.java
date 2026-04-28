package com.swd.ljdw.general.service.mq.remote.honor.constant;

public class HonorRequestConstant {

    /**
     * OAuth 2.0 授权服务器地址
     */
    public static final String HONOR_OAUTH2_BASE_URL = "https://iam.developer.honor.com";

    /**
     * 获取token
     */
    public static final String HONOR_OAUTH2_GET_TOKEN = "/auth/token";

    /**
     * 下行消息请求地址V1，参数1：APPID
     */
    public static final String HONOR_PUSH_MESSAGE_SEND_V1 = "/api/v1/%s/sendMessage";
}
