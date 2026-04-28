package com.swd.ljdw.general.service.mq.remote.xiaomi.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseRequestExecutingServiceImpl;
import com.swd.ljdw.general.service.mq.remote.xiaomi.client.XiaomiPushClient;
import com.swd.ljdw.general.service.mq.remote.xiaomi.config.XiaomiConfig;
import com.swd.ljdw.general.service.mq.remote.xiaomi.factory.XiaomiRequestFactory;
import com.swd.ljdw.general.service.mq.remote.xiaomi.request.XiaomiMessagePushRequestDTO;
import com.swd.ljdw.general.service.mq.remote.xiaomi.service.IXiaomiPushRequestService;
import com.xiaomi.xmpush.server.Constants;
import com.xiaomi.xmpush.server.Message;
import com.xiaomi.xmpush.server.Result;
import com.xiaomi.xmpush.server.Sender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class XiaomiPushRequestServiceImpl extends BaseRequestExecutingServiceImpl<XiaomiConfig> implements IXiaomiPushRequestService {

//    private static final String XIAOMI_PUSH_CALLBACK_URL = "https://test-internal.gpsnow.net/xiaomi/callback/push.do";
//    private static final String IOT_CHANNEL_ID = "122798"; //设备提醒通知类别ID，已审核通过

    @Resource
    private XiaomiRequestFactory xiaomiRequestFactory;
    @Autowired
    private XiaomiConfig xiaomiConfig;

    @Override
    protected ApiClient<XiaomiConfig> createClient(XiaomiConfig apiConfig, String configName) {
        XiaomiConfig.XiaomiAccountConfig xiaomiAccountConfig = apiConfig.getClients().get(configName);
        if (xiaomiAccountConfig == null) {
            throw new IllegalArgumentException("XIAOMI 配置不存在，请检查配置文件");
        }
        return new XiaomiPushClient(xiaomiAccountConfig.getClientSecret(), configName, xiaomiAccountConfig.getCallbackUrl(), createSender(xiaomiAccountConfig), xiaomiAccountConfig.getChannelId());
    }

    @Override
    public ResponseDTO pushMessage(XiaomiPushDTO pushDTO) {

        RequestDTO<XiaomiMessagePushRequestDTO> request = xiaomiRequestFactory.createPushMessageRequest(pushDTO);

        XiaomiMessagePushRequestDTO payload = request.getPayload();
        String apiUri = request.getApiUri();

        XiaomiPushClient xiaomiPushClient = (XiaomiPushClient) getClient(PushTypeEnum.XIAOMI.getName(), request.getConfigName());

        log.info("即将调用 XIAOMI 接口 {}", apiUri);

        Map<String, Object> extraParam = pushDTO.getExtraParam();
        extraParam.put("pushType", "xiaomi");
        String extraParamString = extraParam.entrySet().stream()
                .map(entry -> "S." + entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(";"));

        Message message = new Message.Builder()
                .title(payload.getTitle())
                .description(payload.getBody())
//                .payload(pushDTO.getPayload())
//                .restrictedPackageName(pushDTO.getPackageName())
                .notifyType(1)     // 使用默认提示音提示
                .extra("callback", xiaomiPushClient.getCallbackUrl())
                .extra("callback.param", String.valueOf(pushDTO.getBiTag()))
                .extra(Constants.EXTRA_PARAM_NOTIFY_EFFECT, Constants.NOTIFY_ACTIVITY) //预定义通知栏通知的点击行为
                .extra(Constants.EXTRA_PARAM_INTENT_URI, String.format(pushDTO.getIntentUrl(), extraParamString))
                .extra("channel_id", StrUtil.isNotBlank(xiaomiPushClient.getChannelId()) ? xiaomiPushClient.getChannelId() : "")
                .timeToLive(24 * 60 * 60 * 1000) // 消息可以暂存服务器的时间，不传默认10天，实时性消息不应该屯这么久
                .build();

        Result result;
        try {
            result = xiaomiPushClient.invoke(payload, message);
        } catch (ApiInvocationException e) {
            log.warn("XIAOMI 接口 {} 调用失败。错误码：{}，错误消息：{}", apiUri, e.getErrorCode(), e.getErrorMessage());
            throw e;
        } catch (Exception e) {
            log.error("执行 XIAOMI 接口时出现预期外异常：{}", e.getMessage(), e);
            throw e;
        }

        log.info("XIAOMI 接口 {} 调用成功", apiUri);
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setSuccess(result.getErrorCode() != null && result.getErrorCode().getValue() == 0);
        responseDTO.setErrMessage(result.getErrorCode() != null ? result.getErrorCode().getDescription() : "调用失败: " + JSON.toJSONString(result));
        responseDTO.setRawOutput(JSON.toJSONString(result));
        return responseDTO;
    }

    private Sender createSender(XiaomiConfig.XiaomiAccountConfig config) {
        return new Sender(config.getClientSecret());
    }
}
