package com.swd.ljdw.pay.entity.po;

import lombok.Data;
import lombok.experimental.Accessors;


@Data
@Accessors(chain = true)
public class YunZhangHuOrder {
    /**
     * 主键(对应平台企业订单号)
     */
    private String orderId;
    /**
     * 业务订单号
     */
    private String busTradeNo;
    /**
     * 平台类型（0未知，1车联网，2立即定位）
     */
    private Integer platformId;
    /**
     * 支付类型（0未知，1微信，2支付宝，3stripe，4银行卡）
     */
    private String payType;
    /**
     * 订单金额
     */
    private String pay;
    /**
     * 综合服务平台流水号
     */
    private String ref;
    /**
     * 支付交易流水号
     */
    private String brokerBankBill;
    /**
     * 请求id
     */
    private String requestId;
    /**
     * 订单状态码（1已支付，2失败，4订单挂起，9失败，15取消支付）
     */
    private String status;
    /**
     * 订单详细状态码
     */
    private String statusDetail;
    /**
     * 描述
     */
    private String payRemark;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 更新时间
     */
    private String updateTime;
    /**
     * 订单状态码描述
     */
    private String statusMessage;

    /**
     * 订单详细状态码描述
     */
    private String statusDetailMessage;

    /**
     * 订单完成时间
     */
    private String finishedTime;

    private String realName;
    private String cardNo;
    private String bankName;
}
