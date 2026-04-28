package com.swd.ljdw.alarm.entity.dto.mq;

import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.http.Header;

import java.util.List;

/**
 * 告警消息推送第三方平台的补偿机制MQ消息实体
 * @author LiuYadai 2023年1月16日11:23:34
 */
@Data
@AllArgsConstructor
public class MqMsgOpenSourceAlarmDto {

    /**
     * 流水号
     */
    private String serNo;

    /**
     * 归属id
     */
    private Long fkId;
    /** 归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id */
    private Integer fkIdType;

    /**
     * 第三方平台的url
     */
    private String url;

    /**
     * MQ补偿消息
     */
    private String mqMsg;

    /**
     * 路由键
     */
    private OpenSourceAlarmCompensation routingKey;

    /** 请求头列表 */
    private List<Header> headerList;
}
