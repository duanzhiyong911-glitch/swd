package com.swd.ljdw.pay.entity.po;

import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.pay.constant.PayStatus;


import java.util.Date;

public class Order {

    /**
     * 订单创建时间
     */
    private String createTime;
    /**
     * 平台id（0未知，1车联网，2立即定位）
     */
    private String platformId;
    /**
     * 支付类型（0未知，1微信，2支付宝，3paypal）
     */
    private String payType;
    /**
     * 应用id
     */
    private String appId;
    /**
     * 支付金额
     */
    private String amount;
    /**
     * 入账金额
     */
    private String income;
    /**
     * 订单描述
     */
    private String describes;
    /**
     * 状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
     */
    private String status;
    /**
     * 商户单号(不是业务单号)
     */
    private String outTradeNo;
    /**
     * 支付单号（流水号）
     */
    private String tradeNo;
    /**
     * 支付二维码
     */
    private String qrUrl;
    /**
     * 支付时间
     */
    private String payTime;

    /**
     * 订单所有金额相关No
     */
    private String balanceTradeNo;

    private String payMode;

    public Order() {
    }

    /**
     * 仅用于下订单用
     *
     * @param platformId
     * @param payType
     * @param appId
     * @param amount
     * @param describe
     */
    public Order(String platformId, String payType, String appId, String amount, String describe,String outTradeNo,String payMode) {
        this.createTime = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss");
        this.platformId = platformId;
        this.payType = payType;
        this.appId = appId;
        this.amount = amount;
        this.describes = describe;
        this.status = PayStatus.UNDER_1;
        this.outTradeNo = outTradeNo;
        this.payMode = payMode;
    }

    /**
     * 仅用于下订单用
     *
     * @param platformId
     * @param payType
     * @param appId
     * @param amount
     * @param describe
     */
    public Order(String platformId, String payType, String appId, String amount, String describe,String outTradeNo) {
        this.createTime = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss");
        this.platformId = platformId;
        this.payType = payType;
        this.appId = appId;
        this.amount = amount;
        this.describes = describe;
        this.status = PayStatus.UNDER_1;
        this.outTradeNo = outTradeNo;
    }

    public String getBalanceTradeNo() {
        return balanceTradeNo;
    }

    public void setBalanceTradeNo(String balanceTradeNo) {
        this.balanceTradeNo = balanceTradeNo;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPlatformId() {
        return platformId;
    }

    public void setPlatformId(String platformId) {
        this.platformId = platformId;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getIncome() {
        return income;
    }

    public void setIncome(String income) {
        this.income = income;
    }

    public String getDescribe() {
        return describes;
    }

    public void setDescribe(String describe) {
        this.describes = describe;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public String getQrUrl() {
        return qrUrl;
    }

    public void setQrUrl(String qrUrl) {
        this.qrUrl = qrUrl;
    }

    public String getPayTime() {
        return payTime;
    }

    public void setPayTime(String payTime) {
        this.payTime = payTime;
    }

    public String getPayMode() {
        return payMode;
    }

    public void setPayMode(String payMode) {
        this.payMode = payMode;
    }

    @Override
    public String toString() {
        return "Order{" +
                "createTime='" + createTime + '\'' +
                ", platformId='" + platformId + '\'' +
                ", payType='" + payType + '\'' +
                ", appId='" + appId + '\'' +
                ", amount='" + amount + '\'' +
                ", income='" + income + '\'' +
                ", describe='" + describes + '\'' +
                ", status='" + status + '\'' +
                ", outTradeNo='" + outTradeNo + '\'' +
                ", tradeNo='" + tradeNo + '\'' +
                ", qrUrl='" + qrUrl + '\'' +
                ", payTime='" + payTime + '\'' +
                '}';
    }
}
