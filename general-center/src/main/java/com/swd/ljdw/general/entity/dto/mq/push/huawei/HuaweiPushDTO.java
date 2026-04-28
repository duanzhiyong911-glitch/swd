package com.swd.ljdw.general.entity.dto.mq.push.huawei;

import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HuaweiPushDTO extends PushDTO {
    /**
     * 消息标题
     */
    private String title;
    /**
     * 消息内容
     */
    private String body;

    /**
     * 设备ID
     */
    private String clientId;

    /**
     * client1,client2...
     */
    private String configName;
}
