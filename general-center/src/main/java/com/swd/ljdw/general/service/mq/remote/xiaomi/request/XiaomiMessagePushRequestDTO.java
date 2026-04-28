package com.swd.ljdw.general.service.mq.remote.xiaomi.request;

import lombok.Getter;
import lombok.Setter;

/**
 * 小米推送请求
 */
@Getter
@Setter
public class XiaomiMessagePushRequestDTO extends BaseXiaomiRequestDTO {
    private String title;
    private String body;
}
