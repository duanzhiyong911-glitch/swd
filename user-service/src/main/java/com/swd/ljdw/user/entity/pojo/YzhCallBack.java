package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.user.entity.pojo.withdraw.PlatformCallBackDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YzhCallBack extends PlatformCallBackDTO implements Serializable {
    /**
     * 业务订单号
     */
    private String busTradeNo;
    /**
     * 支付中心订单号
     */
    private String orderId;
    /**
     * 1支付成功 2支付失败 3退汇
     */
    private Integer sendNotify;
    /**
     * 订单状态码（1已支付，2失败，4订单挂起，9失败，15取消支付）
     */
    private String status;
    /**
     * 订单详细状态码
     */
    private String statusDetail;

    /**
     * 订单状态码描述
     */
    private String statusMessage;
    /**
     * 订单详细状态码描述
     */
    private String statusDetailMessage;
    /**
     * 综合服务平台流水号
     */
    private String ref;
    /**
     * 订单金额
     */
    private String pay;

    /**
     * 完成时间
     */
    private String finishedTime;

    //=================下面参数需要代码逻辑填充==================

    /**
     * 服务商id
     */
    private Long serviceProviderId;

    /**
     * 可用账户id
     */
    private Long availableAccountId;

    /**
     * 冻结账户id
     */
    private Long frozenAccountId;

    /**
     * 币种
     */
    private String currency;
}
