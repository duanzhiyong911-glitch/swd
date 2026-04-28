package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/11/25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PointCardLog {
    /** id */
    private Long pointCardLogId;
    /** 日志所属客户id */
    private Long belongEntId;
    /** 点卡类型 */
    private Integer pointCardType;
    /** 操作类型 */
    private Integer operaType;
    /** 操作成员id */
    private Long operaEmployeeId;
    /** 操作成员名称 */
    private String operaEmployeeName;
    /** 操作客户id */
    private Long operaEntId;
    /** 操作客户名称 */
    private String operaEntName;
    /** 目标客户id */
    private Long targetEntId;
    /** 目标客户名称 */
    private String targetEntName;
    /** 订单号 */
    private String busTradeNo;
    /** 收支类型 PointCardLogTypeEnum*/
    private Integer type;
    /** 原点卡数量 */
    private Integer oldPointCardCount;
    /** 变更点卡数量 */
    private Integer changePointCardCount;
    /** 新点卡数量 */
    private Integer newPointCardCount;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private String createTime;
}
