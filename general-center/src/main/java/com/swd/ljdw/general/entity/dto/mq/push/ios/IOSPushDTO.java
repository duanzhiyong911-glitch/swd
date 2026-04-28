package com.swd.ljdw.general.entity.dto.mq.push.ios;

import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import lombok.Data;

import java.util.Map;

@Data
public class IOSPushDTO extends PushDTO {
    /**
     * 设备deviceToken
     */
    String deviceToken;
    /**
     * 弹窗标题
     */
    String alertTitle;

    /**
     * 弹窗内容
     */
    String alertBody;
    /**
     * true：表示的是产品发布推送服务 false：表示的是产品测试推送服务
     */
    Boolean contentAvailable;

    /**
     * 附加参数
     */
    Map<String, Object> customProperty;

    /**
     * 如果badge小于0，则不推送这个右上角的角标，主要用于消息盒子新增或者已读时，更新此状态
     */
    Integer badge;

    /**
     *
     */
    String topic;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 声音文件名
     */
    String sound;

    private Integer fkIdType;
    private Long fkId;

}
