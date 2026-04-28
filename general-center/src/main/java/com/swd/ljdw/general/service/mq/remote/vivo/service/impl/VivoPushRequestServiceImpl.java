package com.swd.ljdw.general.service.mq.remote.vivo.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.service.AccessTokenManager;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseRequestExecutingServiceImpl;
import com.swd.ljdw.general.service.mq.remote.vivo.client.VivoPushClient;
import com.swd.ljdw.general.service.mq.remote.vivo.config.VivoConfig;
import com.swd.ljdw.general.service.mq.remote.vivo.factory.VivoRequestFactory;
import com.swd.ljdw.general.service.mq.remote.vivo.request.VivoGetTokenResponse;
import com.swd.ljdw.general.service.mq.remote.vivo.request.VivoMessagePushRequestDTO;
import com.swd.ljdw.general.service.mq.remote.vivo.service.IVivoPushRequestService;
import com.vivo.push.sdk.notofication.InvalidUser;
import com.vivo.push.sdk.notofication.Message;
import com.vivo.push.sdk.notofication.Result;
import com.vivo.push.sdk.server.Sender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VivoPushRequestServiceImpl extends BaseRequestExecutingServiceImpl<VivoConfig> implements IVivoPushRequestService {

    @Autowired
    private VivoRequestFactory vivoRequestFactory;

    @Autowired
    @Qualifier("vivoAccessTokenManagerImpl")
    private AccessTokenManager<VivoGetTokenResponse> accessTokenManager;

    @Override
    protected ApiClient<VivoConfig> createClient(VivoConfig apiConfig, String configName) {
        VivoConfig.VivoAccountConfig vivoAccountConfig = apiConfig.getClients().get(configName);
        Assert.notNull(vivoAccountConfig, "VIVO 推送配置不存在，请检查配置文件");

        Sender sender = createSender(vivoAccountConfig);
        Assert.notNull(sender, "VIVO Send 为空，请检查配置文件");
        return new VivoPushClient(vivoAccountConfig.getAppid(), vivoAccountConfig.getAppKey(), vivoAccountConfig.getAppSecret(), vivoAccountConfig.getCallbackId(), sender);
    }

    private void setAccessToken(Sender sender, Integer appid, String appKey, String configName) {
        String accessToken = accessTokenManager.getOrRefreshAccessToken(() -> {
            VivoGetTokenResponse vivoGetTokenResponse = new VivoGetTokenResponse();
            try {
                Result tokenResult = sender.getToken(appid, appKey);
                if (tokenResult.getResult() == 0) {
                    log.info("获取 VIVO 推送令牌成功");
                    vivoGetTokenResponse.setAuthToken(tokenResult.getAuthToken());
                } else {
                    log.error("获取 VIVO 推送令牌失败，错误码：{}，错误消息：{}", tokenResult.getResult(), tokenResult.getDesc());
                    throw new ApiInvocationException(String.valueOf(tokenResult.getResult()), tokenResult.getDesc());
                }
            } catch (Exception e) {
                log.error("获取 VIVO 推送令牌失败", e);
                throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "获取VIVO推送令牌出现预期外异常: " + e.getMessage());
            }
            return vivoGetTokenResponse;
        }, configName);

        sender.setAuthToken(accessToken);
    }

    @Override
    public ResponseDTO pushMessage(VivoPushDTO pushDTO) {

        RequestDTO<VivoMessagePushRequestDTO> request = vivoRequestFactory.createPushMessageRequest(pushDTO);

        VivoMessagePushRequestDTO payload = request.getPayload();
        String apiUri = request.getApiUri();

        VivoPushClient vivoPushClient = (VivoPushClient) getClient(PushTypeEnum.VIVO.getName(), request.getConfigName());

        setAccessToken(vivoPushClient.getSender(), vivoPushClient.getAppid(), vivoPushClient.getAppKey(), pushDTO.getConfigName());

        log.info("即将调用 VIVO 接口 {}", apiUri);

        Message message = getMessage(request, pushDTO, vivoPushClient);

        Result result;
        try {
            result = vivoPushClient.invoke(payload, message);
        } catch (ApiInvocationException e) {
            log.warn("VIVO 接口 {} 调用失败。错误码：{}，错误消息：{}", apiUri, e.getErrorCode(), e.getErrorMessage());
            throw e;
        } catch (Exception e) {
            log.error("执行 VIVO 接口时出现预期外异常：{}", e.getMessage(), e);
            throw e;
        }

        log.info("VIVO 接口 {} 调用成功，返回结果：{}", apiUri, JSON.toJSONString(result));
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setRawOutput(JSON.toJSONString(result));

        int resultCode = result.getResult();

        if (resultCode == 0) {
            responseDTO.setSuccess(true);
        } else {
            responseDTO.setSuccess(false);
            responseDTO.setErrMessage(result.getDesc());
        }

        // 处理无效用户
        InvalidUser invalidUser = result.getInvalidUser();
        if (invalidUser != null && Objects.equals(invalidUser.getUserid(), pushDTO.getClientId())) {
            responseDTO.setSuccess(false);
            responseDTO.setErrMessage("无效用户");
            responseDTO.setInvalidToken(Collections.singletonList(invalidUser.getUserid()));
        }

        return responseDTO;
    }

    private Message getMessage(RequestDTO<VivoMessagePushRequestDTO> request, VivoPushDTO pushDTO, VivoPushClient oppoPushClient) {
        Map<String, Object> extraParam = pushDTO.getExtraParam();
        extraParam.put("pushType", "vivo");
        String extraParamString = extraParam.entrySet().stream()
                .map(entry -> "S." + entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(";"));

        VivoMessagePushRequestDTO payload = request.getPayload();
        return new Message.Builder()
                .regId(request.getClientId())
                .notifyType(3) //通知类型 1:无，2:响铃，3:振动，4:响铃和振动
                .title(payload.getTitle())
                .content(payload.getBody())
//                .timeToLive(24 * 60 * 60) //消息缓存时间，单位是秒。在用户设备没有网络时，消息在Push服务器进行缓存,当值为空时，默认一天
                .skipType(4) //点击跳转类型 1：打开APP首页 2：打开链接 3：自定义 4:打开app内指定页面
                .skipContent(String.format(pushDTO.getIntentUrl(), extraParamString))
                .clientCustomMap(new HashMap<String, String>() {{
                    put("pushType", "vivo");
                }})
                .networkType(-1) //网络方式 -1：不限，1：wifi下发送，不填默认为-1
                .requestId(UUID.randomUUID().toString()) //用户请求唯一标识 最大64字符
                .pushMode(0) //推送模式 0：正式推送；1：测试推送，不填默认为0（测试推送，只能给web界面录入的测试用户推送；审核中应用，只能用测试推送）
                .extraV2(oppoPushClient.getCallbackId(), String.valueOf(pushDTO.getBiTag())) // 回执ID，自定义参数
                .classification(1) //消息类型 0：运营类消息，1：系统类消息。不填默认为0
                .category("DEVICE_REMINDER") //IOT设备发出的设备状态/信息/提示/告警等提醒消息。
                .build();
    }

    private Sender createSender(VivoConfig.VivoAccountConfig vivoAccountConfig) {
        Sender sender;
        try {
            sender = new Sender(vivoAccountConfig.getAppSecret());
            sender.initPool(20, 10);//设置连接池参数，可选项
//            sender.setAuthToken(authToken);//设置推送的必要参数authToken(调用鉴权方法获得)
            return sender;
        } catch (Exception e) {
            log.error("VIVO Sender 创建异常: {}", e.getMessage(), e);
        }
        return null;
    }
}
