package com.swd.ljdw.general.service.mq.remote.huawei.constant;

public class HuaweiRequestConstant {

    /**
     * OAuth 2.0 授权服务器地址
     */
    public static final String HUAWEI_OAUTH2_BASE_URL = "https://oauth-login.cloud.huawei.com";

    /**
     * 下行消息请求地址V1，参数1：clientId
     */
    public static final String HUAWEI_PUSH_MESSAGE_SEND_V1 = "/v1/%s/messages:send";

    /**
     * 下行消息请求地址V2，参数1：projectId
     */
    public static final String HUAWEI_PUSH_MESSAGE_SEND_V2 = "/v2/%s/messages:send";

    /**
     * 获取token
     */
    public static final String HUAWEI_OAUTH2_GET_TOKEN = "/oauth2/v3/token";
}
