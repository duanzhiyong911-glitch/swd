package com.swd.ljdw.general.service.mq.remote.honor.factory.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.service.mq.remote.honor.config.HonorConfig;
import com.swd.ljdw.general.service.mq.remote.honor.factory.HonorRequestFactory;
import com.swd.ljdw.general.service.mq.remote.honor.request.HonorPushMessageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HonorRequestFactoryImpl implements HonorRequestFactory {

    @Resource
    private HonorConfig honorConfig;

    @Override
    public HonorPushMessageRequest createPushMessageRequest(HonorPushDTO pushDTO) {
        String configName = pushDTO.getConfigName();
        HonorPushMessageRequest request = new HonorPushMessageRequest(honorConfig.getClients().get(configName).getAppid());

        //自定义message
        request.setToken(Collections.singletonList(pushDTO.getClientId()));

        HonorPushMessageRequest.Notification notification = new HonorPushMessageRequest.Notification();
        request.setNotification(notification);

        //自定义notification
        notification.setTitle(pushDTO.getTitle());
        notification.setBody(pushDTO.getBody());

        HonorPushMessageRequest.AndroidConfig androidConfig = new HonorPushMessageRequest.AndroidConfig();

        // 传递给客户端
        Map<String, Object> extraParam = pushDTO.getExtraParam();
        extraParam.put("pushType", "honor");
        String extraParamString = extraParam.entrySet().stream()
                .map(entry -> "S." + entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(";"));
        androidConfig.setData(JSONObject.toJSONString(extraParam));

        request.setAndroid(androidConfig);

        //自定义androidConfig

        HonorPushMessageRequest.AndroidNotification androidNotification = new HonorPushMessageRequest.AndroidNotification();
        androidConfig.setNotification(androidNotification);
//        androidConfig.setCategory("DEVICE_REMINDER"); //设备提醒
        androidNotification.setImportance("NORMAL"); //服务通讯类
        androidConfig.setBiTag(String.valueOf(pushDTO.getBiTag()));

        HonorPushMessageRequest.ClickAction clickAction = new HonorPushMessageRequest.ClickAction();

        //自定义androidNotification
        androidNotification.setClickAction(clickAction);
//        androidNotification.setTitle(pushDTO.getTitle());
//        androidNotification.setBody(pushDTO.getBody());
        /*
            1：打开应用自定义页面
            2：点击后打开特定URL
            3：点击后打开应用
         */
        clickAction.setType(1);
        Assert.notNull(pushDTO.getIntentUrl(), "Intent url cannot be empty！");
        clickAction.setIntent(String.format(pushDTO.getIntentUrl(), extraParamString));
//        clickAction.setAction(RemoteCommonConstant.APP_INTENT_NAME); //APP端指定

        return request;
    }
}
