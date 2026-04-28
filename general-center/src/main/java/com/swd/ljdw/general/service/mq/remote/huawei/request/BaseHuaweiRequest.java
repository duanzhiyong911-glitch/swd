package com.swd.ljdw.general.service.mq.remote.huawei.request;

import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.commons.enums.ContentTypeEnum;
import com.swd.ljdw.general.constant.HttpConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.response.BaseHuaweiResponse;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 华为推送请求基类
 * 原本区分method和contentType，但现在整体区分业务后，可以在业务中单独指定method和contentType
 * 例如：Push服务，这一块都统一用POST的了，以及统一是JSON的传参
 * @param <T>
 */
@Getter
public abstract class BaseHuaweiRequest<T extends BaseHuaweiResponse> {
    @JSONField(serialize = false)
    private final String apiUri;
    @JSONField(serialize = false)
    private final String method;
    @JSONField(serialize = false)
    private final ContentTypeEnum contentType;
    @JSONField(serialize = false)
    private final TypeReference<T> responseType;
    @Setter
    @JSONField(serialize = false)
    private Map<String, String> headers;

    protected BaseHuaweiRequest(String apiUri, TypeReference<T> responseType) {
        this.apiUri = apiUri;
        this.method = HttpConstant.METHOD_POST;
        this.contentType = ContentTypeEnum.APPLICATION_JSON;
        this.responseType = responseType;
    }

    protected BaseHuaweiRequest(String apiUri, ContentTypeEnum contentType, TypeReference<T> responseType) {
        this.apiUri = apiUri;
        this.method = HttpConstant.METHOD_POST;
        this.contentType = contentType;
        this.responseType = responseType;
    }

    protected BaseHuaweiRequest(String apiUri, String method, ContentTypeEnum contentType, TypeReference<T> responseType) {
        this.apiUri = apiUri;
        this.method = method;
        this.contentType = contentType;
        this.responseType = responseType;
    }

    // 将请求对象转换为Form参数的方法
    public Map<String, String> toFormParams() {
        if (getContentType() != ContentTypeEnum.APPLICATION_FORM_URLENCODED) {
            return null;
        }
        // 如果内容类型是FORM，则子类应该提供具体的实现
        throw new UnsupportedOperationException("Form params conversion not implemented.");
    }

}
