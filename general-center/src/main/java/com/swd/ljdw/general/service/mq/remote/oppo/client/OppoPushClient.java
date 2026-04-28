package com.swd.ljdw.general.service.mq.remote.oppo.client;

import com.oppo.push.server.*;
import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.exception.InvalidAccessTokenException;
import com.swd.ljdw.general.service.mq.remote.oppo.config.OppoConfig;
import com.swd.ljdw.general.service.mq.remote.oppo.enums.ErrorCodeEnum;
import com.swd.ljdw.general.service.mq.remote.oppo.request.BaseOppoRequestDTO;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * OPPO调用服务客户端
 */
@Slf4j
@Getter
public class OppoPushClient implements ApiClient<OppoConfig> {
    private final String appKey;
    private final String masterSecret;
    private final String configName;
    private final String callbackUrl;
    private final Sender sender;
    private final String channelId;

    public OppoPushClient(String appKey, String masterSecret, String configName, String callbackUrl, Sender sender, String channelId) {
        this.appKey = appKey;
        this.masterSecret = masterSecret;
        this.configName = configName;
        this.callbackUrl = callbackUrl;
        this.sender = sender;
        this.channelId = channelId;
    }

    public <T extends BaseOppoRequestDTO> Result invoke(T request, Notification notification) {
        Result result;
        try {
            Target target = Target.build(request.getClientId()); // 默认regId推送
            result = sender.unicastNotification(notification, target);
        } catch (Exception e) {
            log.error("调用API接口时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        //处理错误码
        ReturnCode returnCode = result.getReturnCode();

        if (returnCode.getCode() == ErrorCodeEnum.INVALID_AUTH_TOKEN.getCode()) {
            throw new InvalidAccessTokenException(returnCode.getMessage());
        }

        if (returnCode.getCode() != ErrorCodeEnum.SUCCESS.getCode()) {
            throw new ApiInvocationException(String.valueOf(returnCode.getCode()), returnCode.getMessage());
        }

        return result;
    }
}
