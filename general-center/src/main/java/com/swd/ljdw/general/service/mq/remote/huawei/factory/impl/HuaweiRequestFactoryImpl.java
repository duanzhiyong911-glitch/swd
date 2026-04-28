package com.swd.ljdw.general.service.mq.remote.huawei.factory.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.service.mq.remote.common.RemoteCommonConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.config.HuaweiConfig;
import com.swd.ljdw.general.service.mq.remote.huawei.factory.HuaweiRequestFactory;
import com.swd.ljdw.general.service.mq.remote.huawei.request.PushMessageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HuaweiRequestFactoryImpl implements HuaweiRequestFactory {

    @Resource
    private HuaweiConfig huaweiConfig;

    @Override
    public PushMessageRequest createPushMessageRequest(HuaweiPushDTO pushDTO) {
        PushMessageRequest request = new PushMessageRequest(getProjectId(pushDTO));
        PushMessageRequest.Message message = new PushMessageRequest.Message();
        request.setMessage(message);

        //自定义message
        message.setToken(new String[]{pushDTO.getClientId()});

        PushMessageRequest.Notification notification = new PushMessageRequest.Notification();
        message.setNotification(notification);

        //自定义notification
        notification.setTitle(pushDTO.getTitle());
        notification.setBody(pushDTO.getBody());

        PushMessageRequest.AndroidConfig androidConfig = new PushMessageRequest.AndroidConfig();

        // 传递给客户端
        Map<String, Object> extraParam = pushDTO.getExtraParam();
        extraParam.put("pushType", "huawei");
        String extraParamString = extraParam.entrySet().stream()
                .map(entry -> "S." + entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(";"));
        androidConfig.setData(JSONObject.toJSONString(extraParam));

        message.setAndroid(androidConfig);

        //自定义androidConfig

        PushMessageRequest.AndroidNotification androidNotification = new PushMessageRequest.AndroidNotification();
        androidConfig.setNotification(androidNotification);
        if (RemoteCommonConstant.CONFIG_NAME_CLIENT7.equals(pushDTO.getConfigName())) {
            androidConfig.setCategory("IM"); //设备提醒
        } else {
            androidConfig.setCategory("DEVICE_REMINDER"); //设备提醒
        }
//        androidConfig.setCategory("DEVICE_REMINDER"); //设备提醒
        androidConfig.setBi_tag(String.valueOf(pushDTO.getBiTag()));

        PushMessageRequest.ClickAction clickAction = new PushMessageRequest.ClickAction();

        //自定义androidNotification
        androidNotification.setClick_action(clickAction);
        androidNotification.setImportance("NORMAL"); //表示通知栏消息预期的提醒方式为强提醒，消息到达手机后，以铃声、震动提醒用户
//        androidNotification.setTitle(pushDTO.getTitle());
//        androidNotification.setBody(pushDTO.getBody());
        /*
            消息点击行为类型，取值如下：
            1：打开应用自定义页面
            2：点击后打开特定URL
            3：点击后打开应用
         */
        clickAction.setType(1);
        Assert.notNull(pushDTO.getIntentUrl(), "Intent url cannot be empty！");
        clickAction.setIntent(String.format(pushDTO.getIntentUrl(), extraParamString));

        return request;
    }

    private String getProjectId(HuaweiPushDTO pushDTO) {
        HuaweiConfig.HuaweiAccountConfig huaweiAccountConfig = huaweiConfig.getClients().get(pushDTO.getConfigName());
        if (huaweiAccountConfig == null) {
            throw new RuntimeException("configName:" + pushDTO.getConfigName() + " is not found");
        }
        return huaweiAccountConfig.getProjectId();
    }
}
