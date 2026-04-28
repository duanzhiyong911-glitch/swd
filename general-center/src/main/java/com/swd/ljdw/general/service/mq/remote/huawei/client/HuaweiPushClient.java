package com.swd.ljdw.general.service.mq.remote.huawei.client;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.enums.ContentTypeEnum;
import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.exception.InvalidAccessTokenException;
import com.swd.ljdw.general.service.mq.remote.huawei.config.HuaweiConfig;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiErrorCodeConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.request.BaseHuaweiRequest;
import com.swd.ljdw.general.service.mq.remote.huawei.response.BaseHuaweiResponse;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

/**
 * 华为调用服务客户端
 * 考虑到华为每一块业务的接口Host都不同，这里区分不同业务的客户端
 */
@Slf4j
public class HuaweiPushClient implements ApiClient<HuaweiConfig> {

    private final String baseUrl;
    private final String projectId;
    private final String clientSecret;
    private final String clientId;
//    private final Proxy proxy; //如果有代理，invoke调用接口时会用上

    public HuaweiPushClient(String baseUrl, String projectId, String clientSecret, String clientId) {
        this.baseUrl = baseUrl;
        this.projectId = projectId;
        this.clientSecret = clientSecret;
        this.clientId = clientId;
    }

    public <U extends BaseHuaweiResponse> U execute(BaseHuaweiRequest<U> request) {
        String url = baseUrl + request.getApiUri();
        String response;
        try {
            response = invokeApi(url, request);
            log.info("调用API接口返回响应: {}", response);
        } catch (IOException e) {
            log.error("调用API接口时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        //处理错误码
        U resp = JSONObject.parseObject(response, request.getResponseType());
        if (resp == null) {
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "无法解析响应报文");
        }

        if (Objects.equals(resp.getCode(), HuaweiErrorCodeConstant.INVALID_OAUTH_TOKEN_CODE)) {
            throw new InvalidAccessTokenException(resp.getMsg());
        }

        if (!Objects.equals(resp.getCode(), HuaweiErrorCodeConstant.SUCCESS_CODE)) {
            throw new ApiInvocationException(resp.getCode(), resp.getMsg());
        }

        return resp;
    }

    private <T extends BaseHuaweiResponse> String invokeApi(String url, BaseHuaweiRequest<T> request) throws IOException {
        //原本区分method和contentType，但现在整体区分Push业务后，这一块都统一用POST的了，以及统一是JSON的传参
        if (request.getContentType() == ContentTypeEnum.APPLICATION_FORM_URLENCODED) {
            Map<String, String> params = request.toFormParams();
            return HttpClientUtils.post(url, params, request.getHeaders());
        } else if (request.getContentType() == ContentTypeEnum.APPLICATION_JSON) {
            return HttpClientUtils.postJson(url, JSONObject.toJSONString(request), request.getHeaders());
        } else {
            throw new UnsupportedOperationException("不支持的请求类型: " + request.getContentType());
        }
    }
}
