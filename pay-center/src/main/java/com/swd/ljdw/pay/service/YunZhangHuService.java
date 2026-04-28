package com.swd.ljdw.pay.service;

import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.pay.entity.dto.yunzhanghu.*;
import com.yunzhanghu.sdk.notify.domain.NotifyRequest;

/**
 * @author ch
 * @since 2023年7月25日
 * 云平台提现接口
 */
public interface YunZhangHuService {

    /**
     * 获取协议预览URL
     *
     * @return
     */
    AjaxResult getUserSignContract();

    /**
     * 用户签约
     *
     * @param userSignature
     * @return
     */
    AjaxResult signAContract(YunZhangHuUserSignDTO userSignature);

    /**
     * 银行卡实时支付
     *
     * @param orderPaymentDTO
     * @return
     */
    AjaxResult orderBankPay(YunZhangHuOrderPayDTO orderPaymentDTO);

    /**
     * 支付宝实时支付
     *
     * @param orderPaymentDTO
     * @return
     */
    AjaxResult orderAlipayPay(YunZhangHuOrderPayDTO orderPaymentDTO);

    /**
     * 查询单笔订单信息
     *
     * @param getOrderDTO
     * @return
     */
    AjaxResult getOrder(YunZhangHuGetOrderDTO getOrderDTO);

    /**
     * 身份证实名验证
     *
     * @param idCardVerifyDTO
     * @return
     */
    AjaxResult verifyIdCard(YunZhangHuIdCardVerifyDTO idCardVerifyDTO);

    /**
     * 银行卡三要素验证
     *
     * @param bankcardVerifyDTO
     * @return
     */
    AjaxResult verifyBankcardThreeFactor(YunZhangHuBankcardVerifyDTO bankcardVerifyDTO);

    /**
     * 订单支付状态回调通知
     *
     * @param notifyRequest
     * @return
     */
    String doNotify(NotifyRequest notifyRequest);

    /**
     * 查询电子回单
     *
     * @param eleReceiptFileDTO
     * @return
     */
    AjaxResult getEleReceiptFile(YunZhangHuEleReceiptFileDTO eleReceiptFileDTO);
}
