package com.swd.ljdw.general.service.mq.remote.xiaomi.client;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.xiaomi.config.XiaomiConfig;
import com.swd.ljdw.general.service.mq.remote.xiaomi.request.BaseXiaomiRequestDTO;
import com.xiaomi.push.sdk.ErrorCode;
import com.xiaomi.xmpush.server.Constants;
import com.xiaomi.xmpush.server.Message;
import com.xiaomi.xmpush.server.Result;
import com.xiaomi.xmpush.server.Sender;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 小米调用服务客户端
 */
@Slf4j
@Getter
public class XiaomiPushClient implements ApiClient<XiaomiConfig> {
    private final String appSecretKey;
    private final String configName;
    private final String callbackUrl;
    private final Sender sender;
    private final String channelId;

    public XiaomiPushClient(String appSecretKey, String configName, String callbackUrl, Sender sender, String channelId) {
        this.appSecretKey = appSecretKey;
        this.configName = configName;
        this.callbackUrl = callbackUrl;
        this.sender = sender;
        this.channelId = channelId;
    }

    public <T extends BaseXiaomiRequestDTO> Result invoke(T request, Message message) {
        Result result;
        try {
            Constants.useOfficial(); //正式环境
            result = sender.send(message, request.getClientId(), 3);
            log.info("调用API接口返回响应: {}", JSONObject.toJSONString(result));
        } catch (IOException e) {
            log.error("调用API接口时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        //处理错误码
        ErrorCode errorCode = result.getErrorCode();

        if (errorCode != ErrorCode.Success) {
            throw new ApiInvocationException(String.valueOf(result.getErrorCode().getValue()), result.getReason());
        }

        return result;
    }
}
