package com.swd.ljdw.pay.controller.alipayController;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.domain.*;
import com.alipay.api.internal.util.AlipaySignature;
import com.jfinal.kit.StrKit;
import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApi;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfig;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfigKit;
import com.swd.ljdw.pay.constant.PayStatusEnum;
import com.swd.ljdw.pay.constant.WebPayType;
import com.swd.ljdw.pay.controller.PayCenterController;
import com.swd.ljdw.pay.entity.po.AliPaySaasBean;
import com.swd.ljdw.pay.entity.po.Order;
import com.swd.ljdw.pay.service.PayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Map;

/**
 * <p>支付宝支付</p>
 */
@Controller
@RequestMapping("/aliPay")
public class AliPayController extends AbstractAliPayApiController {
    private static final Logger log = LoggerFactory.getLogger(AliPayController.class);

    @Autowired
    private AliPaySaasBean aliPaySaasBean;

    @Autowired
    private PayService payService;

    @Autowired
    private PayCenterController payCenterController;

    private AjaxResult result = new AjaxResult();
    private final static String NOTIFY_URL = "/aliPay/payNotify";

    @Override
    public AliPayApiConfig getApiConfig() throws AlipayApiException {
        return null;
    }

    @RequestMapping("/test")
    @ResponseBody
    public AliPayApiConfig test() {
        AliPayApiConfig aliPayApiConfig = AliPayApiConfigKit.getAliPayApiConfig();
        String charset = aliPayApiConfig.getCharset();
        log.info("charset>" + charset);
        return aliPayApiConfig;
    }

    /**
     * 扫码支付
     */
    @RequestMapping(value = "/tradePreCreatePay")
    @ResponseBody
    public AjaxResult tradePreCreatePay(@RequestParam(required = false, name = "subject") String subject,
                                        @RequestParam(required = false, name = "totalAmount") String totalAmount,
                                        @RequestParam(required = false, name = "platformId") String platformId) {

        String outTradeNo = payCenterController.getOutTradeNo(WebPayType.ALIPAY_0);
        String payMode = payCenterController.getPayMode(WebPayType.ALIPAY_0, null);
        Order order = new Order(platformId, WebPayType.ALIPAY_0, AliPayApiConfigKit.getAliPayApiConfig().getAppId(), totalAmount, subject,outTradeNo,payMode);
        payService.placeOrder(order);
        String notifyUrl = aliPaySaasBean.getDomain() + NOTIFY_URL;
        AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
        model.setSubject(subject);
        model.setTotalAmount(totalAmount);
        model.setTimeoutExpress("5m");
        model.setOutTradeNo(order.getOutTradeNo());
        try {
            String resultStr = AliPayApi.tradePrecreatePayToResponse(model, notifyUrl).getBody();
            System.out.println(resultStr);
            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            String qrUrl = jsonObject.getJSONObject("alipay_trade_precreate_response").getString("qr_code");
            if (StrKit.notBlank(qrUrl)) {
                payService.updateOrder(order.getOutTradeNo(), qrUrl, PayService.OrderStatus.OrderSuccess);
                return new AjaxResult().success(qrUrl);
            } else {
                payService.updateStatus(order.getOutTradeNo(), PayService.OrderStatus.OrderFail);
                return new AjaxResult().addError(qrUrl);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        payService.updateStatus(order.getOutTradeNo(), PayService.OrderStatus.OrderFail);
        return new AjaxResult().addError("服务繁忙，请稍后再试。");
    }

    /**
     * 接收支付推送信息
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/payNotify")
    @ResponseBody
    public String notifyUrl(HttpServletRequest request) {
        try {
            // 获取支付宝POST过来反馈信息
            Map<String, String> params = AliPayApi.toMap(request);

            for (Map.Entry<String, String> entry : params.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }

            boolean verifyResult = AlipaySignature.rsaCheckV1(params, aliPaySaasBean.getPublicKey(), "UTF-8", "RSA2");

            if (verifyResult) {
                // TODO 请在这里加上商户的业务逻辑程序代码 异步通知可能出现订单重复通知 需要做去重处理
                System.out.println("payNotify 验证成功succcess");
                String outTradeNo = (String) params.get("out_trade_no");
                String income = (String) params.get("total_amount");
                String tradeNo = (String) params.get("trade_no");
                String tradeStatus = (String) params.get("trade_status");
                if (tradeStatus.equals("TRADE_SUCCESS")) {
                    String returnCode = PayStatusEnum.SUCCESS.getPayStatus();
                    payService.finishPay(outTradeNo, income, tradeNo, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"),returnCode);
                } else if (tradeStatus.equals("WAIT_BUYER_PAY")) {
                    payService.updateStatus(outTradeNo, PayService.OrderStatus.Paying);
                }
                return "success";
            } else {
                System.out.println("payNotify 验证失败");
                // TODO
                return "failure";
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return "failure";
        }
    }


}