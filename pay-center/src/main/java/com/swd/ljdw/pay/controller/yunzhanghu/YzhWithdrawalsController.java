package com.swd.ljdw.pay.controller.yunzhanghu;


import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.pay.entity.dto.yunzhanghu.*;
import com.swd.ljdw.pay.service.YunZhangHuService;
import com.yunzhanghu.sdk.notify.domain.NotifyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ch
 * @since 2023年7月25日
 * 云平台提现
 */
@RestController
@RequestMapping("/payCenter/withdrawals")
public class YzhWithdrawalsController {

    @Autowired
    private YunZhangHuService yunZhangHuServiceImpl;

    /**
     * 获取协议预览URL
     *
     * @return
     */
    @PostMapping(value = "/getUserSignContract")
    public AjaxResult getUserSignContract() {
        return yunZhangHuServiceImpl.getUserSignContract();
    }

    /**
     * 用户签约
     *
     * @param userSignature
     * @return
     */
    @PostMapping(value = "/sign")
    public AjaxResult signAContract(@RequestBody YunZhangHuUserSignDTO userSignature) {
        return yunZhangHuServiceImpl.signAContract(userSignature);
    }

    /**
     * 银行卡实时支付
     *
     * @param orderPaymentDTO
     * @return
     */
    @PostMapping(value = "/orderBankPay")
    public AjaxResult orderBankPay(@RequestBody YunZhangHuOrderPayDTO orderPaymentDTO) {
        return yunZhangHuServiceImpl.orderBankPay(orderPaymentDTO);
    }

    /**
     * 支付宝实时支付
     *
     * @param orderAlipayPayDTO
     * @return
     */
    @PostMapping(value = "/orderAlipayPay")
    public AjaxResult orderAlipayPay(@RequestBody YunZhangHuOrderPayDTO orderAlipayPayDTO) {
        return yunZhangHuServiceImpl.orderAlipayPay(orderAlipayPayDTO);
    }

    /**
     * 查询单笔订单信息
     *
     * @param getOrderDTO
     * @return
     */
    @PostMapping(value = "/getOrder")
    public AjaxResult getOrder(@RequestBody YunZhangHuGetOrderDTO getOrderDTO) {
        return yunZhangHuServiceImpl.getOrder(getOrderDTO);
    }


    /**
     * 身份证实名验证
     *
     * @param idCardVerifyDTO
     * @return
     */
    @PostMapping(value = "/verifyIdCard")
    public AjaxResult verifyIdCard(@RequestBody YunZhangHuIdCardVerifyDTO idCardVerifyDTO) {
        return yunZhangHuServiceImpl.verifyIdCard(idCardVerifyDTO);
    }

    /**
     * 银行卡三要素验证
     *
     * @param bankcardVerifyDTO
     * @return
     */
    @PostMapping(value = "/verifyBankcardThreeFactor")
    public AjaxResult verifyBankcardThreeFactor(@RequestBody YunZhangHuBankcardVerifyDTO bankcardVerifyDTO) {
        return yunZhangHuServiceImpl.verifyBankcardThreeFactor(bankcardVerifyDTO);
    }

    /**
     * 查询电子回单
     *
     * @param eleReceiptFileDTO
     * @return
     */
    @PostMapping(value = "/getEleReceiptFile")
    public AjaxResult getEleReceiptFile(@RequestBody YunZhangHuEleReceiptFileDTO eleReceiptFileDTO) {
        return yunZhangHuServiceImpl.getEleReceiptFile(eleReceiptFileDTO);
    }


    /**
     * 订单状态回调异步通知地址
     *
     * @param notifyRequest
     * @return
     */
    @PostMapping(value = "/doNotify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String doNotify(NotifyRequest notifyRequest) {
        return yunZhangHuServiceImpl.doNotify(notifyRequest);
    }

}
