package com.swd.ljdw.pay.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName MqSendNotify
 * @Author wuyz
 * @Date 2022/11/9 14:13
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MqSendNotify {

    /**
     *主键id
     */
    private String id;
    /**
     *消息唯一id
     */
    private String correlationDataId;
    /**
     *发送状态，0未发送 1发送成功 2发送失败
     */
    private Integer sendStatus;
    /**
     *1支付成功 2支付失败
     */
    private Integer sendNotity;
    /**
     *商户单号
     */
    private String outTradeNo;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *发送成功时间
     */
    private Date endTime;
    /**
     *订单类型  1微信  2支付宝  3stripe
     */
    private Integer orderType;
    /**
     *平台标识（0未知，1车联网，2立即定位）
     */
    private Integer platform;
    /**
     *重试次数
     */
    private Integer retryCount;
}
