package com.swd.ljdw.general.entity.dto.mq.push.xiaomi;

import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class XiaomiPushDTO extends PushDTO {
    /**
     * 消息标题
     */
    private String title;
    /**
     * 消息内容
     */
    private String body;
    private String packageName;
    /**
     * 消息内容，需要URL编码
     */
    private String payload;

    /**
     * 设备ID
     */
    private String clientId;

    /**
     * client1,client2...
     */
    private String configName;
}
