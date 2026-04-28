package com.swd.ljdw.device.entity.dto;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 续费记录
 * @author: saiuna
 * @Date: 2020/11/12  14:58
 */
@Data
@ToString
public class CarRenewOriginDto implements Serializable {

    private static final long serialVersionUID = 3003871292551646916L;
    /**
     * 主键
     */
    private Long renewId;

    /**
     * 车辆编号
     */
    private Long carId;

    /**
     * 车辆名称
     */
    private String machineName;

    /**
     * 车辆所属人
     */
    private Long targetUserId;

    /**
     * 操作人编号
     */
    private Long opeartUserId;

    /**
     * 卡类型 3： 年卡， 4：终身卡
     */
    private Integer cardType;

    /**
     * 创建人账号
     */
    private String operatUserName;

    /**
     * 新过期时间
     */
    private String newExpireTime;

    /**
     * 续费前的过期时间
     */
    private String oldExpireTime;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 0: 未读， 1：已读
     */
    private Boolean readFlag;

    /**
     * 消息所属人
     */
    private Long fkId;

    private Integer fkIdType;
    /**批次编号*/
    private String detailId;

    /** 业务字段， 服务时间 */
    private String serviceTime;

    private String imei;

    private String platformTime;

    private Integer targetUserType;
}