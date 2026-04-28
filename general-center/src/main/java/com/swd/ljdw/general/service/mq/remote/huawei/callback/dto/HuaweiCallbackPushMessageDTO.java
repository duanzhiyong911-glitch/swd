package com.swd.ljdw.general.service.mq.remote.huawei.callback.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/*
 * 华为推送回调消息
 */
@Getter
@Setter
public class HuaweiCallbackPushMessageDTO {
    private List<Statuses> statuses;

    @Getter
    @Setter
    public static class Statuses {
        /**
         * 发送消息时携带的biTag
         */
        private String biTag;
        private String appPackageName;
        private String token;
        private String requestId;
        private DeliveryStatus deliveryStatus;
    }

    @Getter
    @Setter
    public static class DeliveryStatus {
        private int result;
        private long timestamp;
    }
}
