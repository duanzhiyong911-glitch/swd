package com.swd.ljdw.general.service.mq.remote.huawei.request;

import com.alibaba.fastjson.TypeReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.swd.ljdw.general.service.mq.remote.huawei.constant.HuaweiRequestConstant;
import com.swd.ljdw.general.service.mq.remote.huawei.response.PushMessageResponse;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 下行消息请求
 */
@Getter
@Setter
public class PushMessageRequest extends BaseHuaweiRequest<PushMessageResponse> {

    public PushMessageRequest(String projectId) {
        super(String.format(HuaweiRequestConstant.HUAWEI_PUSH_MESSAGE_SEND_V2, projectId), new TypeReference<PushMessageResponse>() {
        });
    }

    /**
     * 是否为测试消息
     */
    private Boolean validate_only;
    /**
     * 消息体
     */
    private Message message;
    /**
     * 第三方审核结构对推送消息体内容的审核结果信息
     */
    private Review[] review;

    @Getter
    @Setter
    public static class Message {

        private String data;
        private Notification notification;
        private AndroidConfig android;
        private ApnsConfig apns;
        private WebPushConfig webpush;
        private String[] token;
        private String topic;
        private String condition;
    }

    @Getter
    @Setter
    public static class Review {
        private String reviewer;
        private Integer type;
        private Object result;
    }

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
        private String bi_tag; // 批量任务消息标识
        private String category; // 消息类型
        private Integer collapse_key; // 离线消息缓存机制控制方式
        private String data; // 自定义消息负载
        private Integer fast_app_target; // 快应用发送透传消息时的模式类型
        private AndroidNotification notification; // Android通知栏消息结构体
        private String receipt_id; // 回执ID
        private Integer target_user_type; // 目标用户类型
        private String ttl; // 消息缓存时间
        private String urgency; // 透传消息投递优先级
    }

    @Getter
    @Setter
    public static class AndroidNotification {
        private String title;
        private String body;
        private String icon;
        private String color;
        private String sound;
        private Boolean default_sound;
        private String tag;
        private ClickAction click_action;
        private String body_loc_key;
        private List<String> body_loc_args;
        private String title_loc_key;
        private List<String> title_loc_args;
        private Object multi_lang_key;
        private String channel_id;
        private String notify_summary;
        private String image;
        private Integer style;
        private String big_title;
        private String big_body;
        private Integer notify_id;
        private String group;
        private BadgeNotification badge;
        private String ticker;
        private String when;
        private String importance;
        private Boolean use_default_vibrate;
        private Boolean use_default_light;
        private List<String> vibrate_config;
        private String visibility;
        private LightSettings light_settings;
        private Boolean foreground_show;
        private String profile_id;
        private List<String> inbox_content;
        private List<Button> buttons;
    }

    @Setter
    @Getter
    public static class Button {
        private String name;
        private Integer action_type;
        private Integer intent_type;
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
        private Integer add_num;
        @JsonProperty("class")
        private String class_;
        private Integer set_num;
    }

    @Setter
    @Getter
    public static class LightSettings {
        private Color color;
        private String light_on_duration;
        private String light_off_duration;
    }

    @Setter
    @Getter
    public static class Color {
        private Float alpha;
        private Float red;
        private Float green;
        private Float blue;
    }

    @Getter
    @Setter
    public static class ApnsConfig {
        private Object headers;
        private Object payload;
        private HmsOptions hms_options;

        @Getter
        @Setter
        private static class HmsOptions {
            private Integer target_user_type;
        }
    }

    @Getter
    @Setter
    public static class WebPushConfig {
        private Headers headers;
        private WebNotification notification;
        private HmsOptions hms_options;

        @Setter
        @Getter
        public static class HmsOptions {
            private String link;
        }
    }

    @Getter
    @Setter
    public static class Headers {
        private String ttl;
        private String topic;
        private String urgency;
    }

    @Getter
    @Setter
    public static class WebNotification {
        private String title;
        private String body;
        private String icon;
        private String image;
        private String lang;
        private String tag;
        private String badge;
        private String dir;
        private List<Integer> vibrate;
        private Boolean renotify;
        private Boolean require_interaction;
        private Boolean silent;
        private Long timestamp;
        private List<WebActions> actions;
    }

    @Getter
    @Setter
    public static class WebActions {
        private String action;
        private String icon;
        private String title;
    }

}
