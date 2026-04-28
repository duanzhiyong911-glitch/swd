package com.swd.ljdw.general.service.mq.remote.honor.request;

import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.general.service.mq.remote.honor.constant.HonorRequestConstant;
import com.swd.ljdw.general.service.mq.remote.honor.response.HonorPushMessageResponse;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 下行消息请求
 */
@Getter
@Setter
public class HonorPushMessageRequest extends BaseHonorRequest<HonorPushMessageResponse> {

    public HonorPushMessageRequest(String appId) {
        super(String.format(HonorRequestConstant.HONOR_PUSH_MESSAGE_SEND_V1, appId), new TypeReference<HonorPushMessageResponse>() {
        });
    }

    private String data;
    private Notification notification;
    private AndroidConfig android;
    private List<String> token;

    @Getter
    @Setter
    public static class Notification {
        private String title;
        private String body;
        private String image;
    }

    @Getter
    @Setter
    public static class AndroidConfig {
        private String ttl; // 消息缓存时间
        private String biTag; // 批量任务消息标识
        private String data; // 自定义消息负载
        private AndroidNotification notification; // Android通知栏消息结构体
        private Integer targetUserType; //0：普通消息（默认值）1：测试消息。每个应用每日可发送该测试消息1000条且不受每日单设备推送数量上限要求。
    }

    @Getter
    @Setter
    public static class AndroidNotification {
        private String title;
        private String body;
        private ClickAction clickAction;
        private String image;
        private Integer style;
        private String bigTitle;
        private String bigBody;
        private String importance;
        private String when;
        private List<Button> buttons;
        private BadgeNotification badge;
        private Integer notifyId;
        private String tag;
        private String group;
    }

    @Setter
    @Getter
    public static class Button {
        private String name;
        private Integer actionType;
        private Integer intentType;
        private String intent;
        private String data;
    }

    @Getter
    @Setter
    public static class ClickAction {
        /**
         * 消息点击行为类型，取值如下：
         * 1：打开应用自定义页面
         * 2：点击后打开特定URL
         * 3：点击后打开应用
         */
        private Integer type;
        private String intent;
        private String url;
        private String action;
    }

    @Getter
    @Setter
    public static class BadgeNotification {
        private Integer addNum;
        private String badgeClass;
        private Integer setNum;
    }
}
