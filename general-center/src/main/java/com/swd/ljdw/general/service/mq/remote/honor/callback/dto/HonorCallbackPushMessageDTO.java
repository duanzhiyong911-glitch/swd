package com.swd.ljdw.general.service.mq.remote.honor.callback.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/*
 * 荣耀推送回调消息
 */
@Getter
@Setter
public class HonorCallbackPushMessageDTO {
    private List<Statuses> statuses;

    @Getter
    @Setter
    public static class Statuses {
        private String token;
        /**
         * 发送消息时携带的biTag
         */
        private String biTag;
        private Integer status;
        private Long timestamp;
        private String requestId;
        private String appid;
    }
}
