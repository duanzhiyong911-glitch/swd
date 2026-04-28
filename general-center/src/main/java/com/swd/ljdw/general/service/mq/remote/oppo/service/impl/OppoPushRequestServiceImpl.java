package com.swd.ljdw.general.service.mq.remote.oppo.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.oppo.push.server.*;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.common.RemoteCommonConstant;
import com.swd.ljdw.general.service.mq.remote.common.RequestDTO;
import com.swd.ljdw.general.service.mq.remote.common.ResponseDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.client.OppoPushClient;
import com.swd.ljdw.general.service.mq.remote.oppo.config.OppoConfig;
import com.swd.ljdw.general.service.mq.remote.oppo.factory.OppoRequestFactory;
import com.swd.ljdw.general.service.mq.remote.oppo.request.OppoMessagePushRequestDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.service.IOppoPushRequestService;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseRequestExecutingServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class OppoPushRequestServiceImpl extends BaseRequestExecutingServiceImpl<OppoConfig> implements IOppoPushRequestService {

//    private static final String OPPO_PUSH_CALLBACK_URL = "https://test-internal.gpsnow.net/oppo/callback/push.do";

    @Resource
    private OppoRequestFactory oppoRequestFactory;


    @Override
    protected ApiClient<OppoConfig> createClient(OppoConfig apiConfig, String configName) {
        OppoConfig.OppoAccountConfig oppoAccountConfig = apiConfig.getClients().get(configName);
        if (oppoAccountConfig == null) {
            throw new IllegalArgumentException("OPPO 配置不存在，请检查配置文件");
        }
        return new OppoPushClient(oppoAccountConfig.getAppKey(), oppoAccountConfig.getMasterSecret(), configName, oppoAccountConfig.getCallbackUrl(), createSender(oppoAccountConfig), oppoAccountConfig.getChannelId());
    }

    @Override
    public ResponseDTO pushMessage(OppoPushDTO pushDTO) {

        RequestDTO<OppoMessagePushRequestDTO> request = oppoRequestFactory.createPushMessageRequest(pushDTO);

        OppoMessagePushRequestDTO payload = request.getPayload();
        String apiUri = request.getApiUri();

        OppoPushClient oppoPushClient = (OppoPushClient) getClient(PushTypeEnum.OPPO.getName(), request.getConfigName());

        log.info("即将调用 OPPO 接口 {}", apiUri);

        Notification notification = getNotification(payload.getTitle(), payload.getBody(), pushDTO, oppoPushClient.getChannelId());
        notification.setCallBackUrl(oppoPushClient.getCallbackUrl()); //回执URL

        Result result;
        try {
            result = oppoPushClient.invoke(payload, notification);
        } catch (ApiInvocationException e) {
            log.warn("OPPO 接口 {} 调用失败。错误码：{}，错误消息：{}", apiUri, e.getErrorCode(), e.getErrorMessage());
            throw e;
        } catch (Exception e) {
            log.error("执行 OPPO 接口时出现预期外异常：{}", e.getMessage(), e);
            throw e;
        }

        log.info("OPPO 接口 {} 调用成功，返回结果：{}", apiUri, JSON.toJSONString(result));
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setRawOutput(JSON.toJSONString(result));

        ReturnCode returnCode = result.getReturnCode();

        if (returnCode == null) {
            log.warn("OPPO 接口 {} 调用成功，但返回结果中没有返回码", apiUri);
            responseDTO.setSuccess(false);
            responseDTO.setErrMessage("返回结果中没有返回码");
            return responseDTO;
        }

        if (returnCode.getCode() == 0) {
            responseDTO.setSuccess(true);
        } else {
            responseDTO.setSuccess(false);
            responseDTO.setErrMessage(returnCode.getMessage());
        }

        return responseDTO;
    }

    /**
     * 这是构造一个通知栏消息体Notification对象的实例方法。
     * 请注意，后续的例子会调用这个getNotification()方法
     */
    private Notification getNotification(String title, String body, OppoPushDTO pushDTO, String channelId) {
        Map<String, Object> extraParam = pushDTO.getExtraParam();
        extraParam.put("pushType", "oppo");

        Notification notification = new Notification();

        // 标题，内容是必填项
        notification.setTitle(title);
        notification.setContent(body);

        /*
         * 以下参数非必填项，参考OPPO push服务端api文档进行设置，本示例选取部分参数进行示范
         */
        //通知栏样式 1. 标准样式  2. 长文本样式  3. 大图样式 【非必填，默认1-标准样式】
        notification.setStyle(1);
        // App开发者自定义消息Id，OPPO推送平台根据此ID做去重处理，对于广播推送相同appMessageId只会保存一次，对于单推相同appMessageId只会推送一次
        notification.setAppMessageId(UUID.randomUUID().toString());
        // 应用接收消息到达回执的回调URL，字数限制200以内，中英文均以一个计算
//        notification.setCallBackUrl(OPPO_PUSH_CALLBACK_URL);
        // App开发者自定义回执参数，字数限制50以内，中英文均以一个计算
        notification.setCallBackParameter(String.valueOf(pushDTO.getBiTag()));
        /*
            点击动作类型0，启动应用；1，打开应用内页（activity的intent action）；2，打开网页；4，打开应用内页（activity）；【非必填，默认值为0】;5,Intent scheme URL
            应用内页地址【click_action_type为1或4时必填，长度500】
         */
        if (RemoteCommonConstant.CONFIG_NAME_CLIENT1.equals(pushDTO.getConfigName())) {
            notification.setClickActionType(1);
            notification.setClickActionActivity("com.ljdw.push");
        } else if (RemoteCommonConstant.CONFIG_NAME_CLIENT7.equals(pushDTO.getConfigName())) {
            notification.setClickActionType(1);
            notification.setClickActionActivity("com.here.push");
        } else {
            log.error(String.format("OPPO未知的配置名称：%s", pushDTO.getConfigName()));
        }
        // 网页地址【click_action_type为2必填，长度2000】
//        notification.setClickActionUrl(String.format(pushDTO.getIntentUrl(), extraParamString));
        // 动作参数，打开应用内页或网页时传递给应用或网页【JSON格式，非必填】，字符数不能超过4K，示例：{"key1":"value1","key2":"value2"}
        notification.setActionParameters(JSONObject.toJSONString(extraParam));
        // 展示类型 (0, “即时”),(1, “定时”)
        notification.setShowTimeType(0);
        // 定时展示开始时间（根据time_zone转换成当地时间），时间的毫秒数
//        notification.setShowStartTime(System.currentTimeMillis() + 1000 * 60 * 3);
        // 定时展示结束时间（根据time_zone转换成当地时间），时间的毫秒数
//        notification.setShowEndTime(System.currentTimeMillis() + 1000 * 60 * 5);
        // 是否进离线消息,【非必填，默认为True】
        notification.setOffLine(true);
        // 离线消息的存活时间(time_to_live) (单位：秒), 【off_line值为true时，必填，最长3天】
        notification.setOffLineTtl(24 * 3600);
        // 时区，默认值：（GMT+08:00）北京，香港，新加坡
        notification.setTimeZone("GMT+08:00");
        // 0：不限联网方式, 1：仅wifi推送
        notification.setNetworkType(0);
        notification.setChannelId(channelId); // 私信通道ID

        return notification;
    }

    private Sender createSender(OppoConfig.OppoAccountConfig oppoAccountConfig) {
        try {
            return Sender.newBuilder()
                    .appKey(oppoAccountConfig.getAppKey()) // 设置appKey
                    .masterSecret(oppoAccountConfig.getMasterSecret()) // 设置masterSecret
                    .env(Environment.CHINA_PRODUCTION)  // 中国
                    .httpMaxConnection(64) // 设置http最大连接数
                    .httpMaxRoute(64)   // 设置最大http路由连接数
                    .httpConnectionTimeout(5000) // http连接超时时间
                    .httpConnectRequestTimeout(5000) // 等待连接超时时间
                    .httpSocketTimeout(5000) // socket超时时间
                    .build();
        } catch (Exception e) {
            log.error("OPPO Sender 创建异常: {}", e.getMessage(), e);
        }
        return null;
    }
}
