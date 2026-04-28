package com.swd.ljdw.general.entity.dto.mq.push.fcm;

import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import lombok.Data;

import java.util.Map;

@Data
public class FCMPushDTO extends PushDTO {
    /**
     * 消息标题
     */
    private String alterTitle;
    /**
     * 消息内容
     */
    private String alterBody;
    /**
     * deviceToken
     */
    private String deviceToken;
    /**
     * 主题
     */
    private String topic;

    /**
     * 附加参数
     */
    private Map<String, Object> customProperty;


    /**
     * 应用名称
     */
    private String appName;

    /**
     * 声音
     */
    private String sound;

    private Integer fkIdType;
    private Long fkId;

}
