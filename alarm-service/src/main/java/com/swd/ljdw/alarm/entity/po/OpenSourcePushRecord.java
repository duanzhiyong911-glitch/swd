package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

import java.util.Date;


@Data
public class OpenSourcePushRecord {

    /** 主键id */
    private Long id;
    /** 归属id */
    private Long fkId;
    /** 归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id */
    private Integer fkIdType;
    /** 推送的消息 */
    private String pushMsg;
    /** 推送的地址 */
    private String url ;
    /** 推送状态：-1推送失败，1推送中，2推送成功 */
    private Integer pushStatus;
    /** 推送次数 */
    private Integer frequency;
    /** 上一次推送返回信息 */
    private String lastResponse;
    /** 上一次推送的时间 */
    private Date lastPushTime ;
    /** 创建时间 */
    private Date createTime ;

    public OpenSourcePushRecord() {
    }

    public OpenSourcePushRecord(Long id, Integer pushStatus, Integer frequency, String lastResponse, Date lastPushTime) {
        this.id = id;
        this.pushStatus = pushStatus;
        this.frequency = frequency;
        this.lastResponse = lastResponse;
        this.lastPushTime = lastPushTime;
    }

    public OpenSourcePushRecord(Long fkId, Integer fkIdType, String pushMsg, String url, Integer pushStatus, Integer frequency, Date createTime) {
        this.fkId = fkId;
        this.fkIdType = fkIdType;
        this.pushMsg = pushMsg;
        this.url = url;
        this.pushStatus = pushStatus;
        this.frequency = frequency;
        this.createTime = createTime;
    }
}
