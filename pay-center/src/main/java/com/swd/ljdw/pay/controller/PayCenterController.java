package com.swd.ljdw.pay.controller;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.jfinal.kit.StrKit;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import com.swd.ljdw.api.feign.paycenter.RemotePayService;
import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApi;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfig;
import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfigKit;
import com.swd.ljdw.pay.config.wxPayConfig.WxPayApi;
import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfig;
import com.swd.ljdw.pay.config.wxPayConfig.WxPayApiConfigKit;
import com.swd.ljdw.pay.constant.*;
import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.entity.dto.StripeVO;
//import com.swd.ljdw.pay.entity.po.AliPayBean;
import com.swd.ljdw.pay.entity.po.AliPaySaasBean;
import com.swd.ljdw.pay.entity.po.Order;
import com.swd.ljdw.pay.entity.po.wxPo.UnifiedOrderModel;
import com.swd.ljdw.pay.factory.AbstractFactory;
import com.swd.ljdw.pay.factory.PayFactoryProducer;
import com.swd.ljdw.pay.service.IStripeService;
import com.swd.ljdw.pay.service.MqService;
import com.swd.ljdw.pay.service.PayService;
import com.swd.ljdw.pay.service.impl.*;
import com.swd.ljdw.pay.util.LogUtil;
import com.swd.ljdw.pay.util.StringUtils;
import com.swd.ljdw.pay.util.kit.HttpKit;
import com.swd.ljdw.pay.util.kit.IpKit;
import com.swd.ljdw.pay.util.kit.WxPayKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@Controller
@RequestMapping(RemotePayService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class PayCenterController extends AbstractPayCenterApiController implements RemotePayService {
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    WxPlatFormSimcards wxPlatFormSimcards;
    @Autowired
    WxPlatFormLJDW wxPlatFormLJDW;
    @Autowired
    WxPlatFormClientDWJL wxPlatFormClientDWJL;
    @Autowired
    WxPlatFormSaas wxPlatFormSaas;
    @Autowired
    WxPlatFormIOTlink wxPlatFormIOTlink;
    @Autowired
    private AliPaySaasBean aliPaySaasBean;
//    @Autowired
//    AliPlatFormSimcards aliPlatFormSimcards;
    @Autowired
    AliPlatFormSaas aliPlatFormSaas;
    @Autowired
    private PayService payService;
    @Autowired
    PayFactoryProducer payFactoryProducer;

    private String wxNotifyUrl;
    private String aliNotifyUrl;
    @Value("${stripe.privateKey}")
    private String privateKey;
    @Value("${stripe.endpointSecret}")
    private String endpointSecret;
    @Autowired
    private IStripeService stripeService;
    @Qualifier("mqServiceImpl")
    @Autowired
    private MqService mqService;

//    @Value("${queueReceive}")
//    private Boolean queueReceive;
//
//    @Value("${listener}")
//    private Boolean listener;
//
//    @Autowired
//    private RabbitTemplate rabbitTemplate;


    @Override
    public AliPayApiConfig getAliApiConfig() throws AlipayApiException {
        return null;
    }

    @Override
    public WxPayApiConfig getWxApiConfig() {
        return null;
    }



    /**
     * 扫码支付
     * @param payType 支付方式  , 0 : 支付宝, 1: 微信 , 2: 余额，3：Stripe国际支付
     * @param openId opoeId
     * @param originType 1标识供公众号jsapi支付
     * @param describe 下单描述
     * @param totalAmount 下单金额 单位 分
     * @param platformType 平台类型：1.车联网 2.立即定位 3.C端 4.C端服务商 5.定位精灵 6.SaaS
     */
    @Override
    @GetMapping("/getPayCode")
    @ResponseBody
    public AjaxResult getPayCode(@RequestParam(required = false, name = "describe") String describe,
                                 @RequestParam(required = false, name = "totalAmount") String totalAmount,
                                 @RequestParam(required = false, name = "payType") String payType,
                                 Integer originType,
                                 String openId,
                                 Integer platformType
                                 ) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ip = IpKit.getRealIp(request);
        log.info("此支付者在来自:{}",ip);
        if (payType.startsWith(WebPayType.WECHAT_1)) {
            //1开头为微信
            return wxGetScanCode(request, platformType.toString(), totalAmount, describe, payType,originType,openId,platformType);
        } else if (payType.startsWith(WebPayType.ALIPAY_0)) {
            //0开头为支付宝  除了车联网 SaaS 其他平台暂时先不开放
            if (platformType == 1 || platformType.equals(PlatformTypeEnum.SAAS.getPlatformType())){
                return pcPay(platformType.toString(), totalAmount, describe, platformType);
            }
        }else if (payType.equals(WebPayType.STRIPE_3)) {
            //3为stripe国际支付 除了车联网 C端 其他平台暂时先不开放
            if (platformType == 1 || platformType == 3){
                return stripPay(describe, totalAmount, payType,platformType);
            }
        }
        return new AjaxResult().addError();
    }

    /**
     * stripe支付
     * @param describe 描述
     * @param totalAmount 金额
     * @param payType 支付方式
     * @return
     */
    private AjaxResult stripPay(String describe, String totalAmount, String payType,Integer platformType) {

        //TODO

        //初始化apiKey
        Stripe.apiKey = privateKey;
        List<Object> paymentMethodTypes = new ArrayList<>();
        paymentMethodTypes.add("card");
        Map<String, Object> params = new HashMap<>();
        Long amount = Long.parseLong(totalAmount);
        params.put("amount", amount);
        params.put("currency", "usd");
        params.put("payment_method_types", paymentMethodTypes);
        PaymentIntent paymentIntent = null;
        Order order = new Order();
        String clientSecret = null;
        try {
            log.info("国际支付完整请求参数 ： {}" , params);
            paymentIntent = PaymentIntent.create(params);
            log.info("国际支付完整返回参数 ： {}" , paymentIntent.toString());
            String outTradeNo = paymentIntent.getId();
            String payMode = getPayMode(WebPayType.STRIPE_3,null);
            order = new Order(platformType.toString(), payType, privateKey, totalAmount, describe,outTradeNo,payMode);
            payService.placeOrder(order);
            clientSecret = paymentIntent.getClientSecret();
        } catch (Exception e) {
            log.error("国际支付下单出错",e);
            return new AjaxResult().fail();
        }
        Map<String, Object> resParams = new HashMap<>();
        resParams.put("outTradeNo", order.getOutTradeNo());
        resParams.put("qrUrl",clientSecret);
        return new AjaxResult().success(resParams);
    }

    /**
     * 查询订单  TODO
     */
    @Override
    @GetMapping("/queryOrder")
    @ResponseBody
    public AjaxResult queryOrder(@RequestParam(required = false, name = "outTradeNo") String outTradeNo) {
        if (!StrKit.notBlank(outTradeNo)) {
            return new AjaxResult().addError("参数错误");
        }
        OrderVO orderVO = payService.queryOrder(outTradeNo);
        //如果是stripe支付，需要返回手续费信息
        StripeVO stripeVO = null;
        if (orderVO == null || !orderVO.getStatus().equals(PayStatus.PAY_SUCCESS_5)){
            boolean weChatOrderStatus = payService.checkWeChatOrderStatus(outTradeNo, orderVO);
            if (weChatOrderStatus){
                return new AjaxResult().success(orderVO);
            }
            return new AjaxResult().fail();
        }
        if (WebPayType.STRIPE_3.equals(orderVO.getPayType()) && orderVO.getStatus().equals(PayStatus.PAY_SUCCESS_5)){
            stripeVO = payService.queryStripeOrderDetail(outTradeNo);
            if (stripeVO == null){
                return new AjaxResult().addError();
            }
            orderVO.setBalanceTradeNo(stripeVO.getStripe_trade_no());
            orderVO.setStripeAmount(stripeVO.getStripe_amount());
            orderVO.setStripeRealAmount(stripeVO.getStripe_real_amount());
            orderVO.setStripeCharge(stripeVO.getStripe_charge());
        }
        return new AjaxResult().success(orderVO);
    }

    /**
     * 查询订单
     */
    @RequestMapping(value = "/getWxSignkey")
    @ResponseBody
    public AjaxResult getWxSignkey() {
        WxPayApiConfig wxPayApiConfig = WxPayApiConfigKit.getWxPayApiConfig();
        String xmlResult = WxPayApi.getSandBoxSignKey(wxPayApiConfig.getMchId(), wxPayApiConfig.getPartnerKey(), SignType.HMACSHA256);
        log.info("统一下单:" + xmlResult);

        return new AjaxResult().success(WxPayKit.xmlToMap(xmlResult));
    }

    /**
     * 微信扫码支付模式二scanCode2
     *
     * @param request
     * @param platformId 平台id
     * @param totalAmount   支付金额 元
     * @param describe   描述
     * @param payType
     * @param originType  1： JSAPI下单
     * @param openId openId
     * @return
     */
    @RequestMapping(value = "/wxGetScanCode", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public AjaxResult wxGetScanCode(HttpServletRequest request,
                                    @RequestParam("platformId") String platformId,
                                    @RequestParam("totalAmount") String totalAmount,
                                    @RequestParam("describe") String describe,
                                    @RequestParam("payType") String payType,
                                    @RequestParam("originType") Integer originType,
                                    String openId,
                                    @RequestParam("platformType")Integer platformType
                                    ) {

        if (PlatformTypeEnum.SIMCARD.getPlatformType().equals(platformType)){
            LogUtil.getQrCodeLog().info("*******************微信统一下单,来自物联网平台*****************");
        }else if(PlatformTypeEnum.LJDW.getPlatformType().equals(platformType)){
            LogUtil.getQrCodeLog().info("*******************微信统一下单,来自立即定位平台*****************");
        }else if (PlatformTypeEnum.CLIENT.getPlatformType().equals(platformType)){
            LogUtil.getQrCodeLog().info("*******************微信统一下单,来自C端平台*****************");
        }else if (PlatformTypeEnum.CLIENTDWJLL.getPlatformType().equals(platformType)){
            LogUtil.getQrCodeLog().info("*******************微信统一下单,来自C端定位精灵平台*****************");
        }else if (PlatformTypeEnum.SAAS.getPlatformType().equals(platformType)){
            LogUtil.getQrCodeLog().info("*******************微信统一下单,来自SaaS平台*****************");
        }

        if (!StrKit.notBlank(platformId, totalAmount, describe)) {
            return new AjaxResult().addError("参数错误");
        }

        String ip = IpKit.getRealIp(request);
        if (StrKit.isBlank(ip)) {
            ip = "127.0.0.1";
        }
        WxPayApiConfig wxPayApiConfig = null;

        //采用抽象工厂模式
        AbstractFactory abstractFactory = payFactoryProducer.getPayFactory(PayType.WXPay.getType());

        if ("102".equals(payType)) {
            wxPayApiConfig = abstractFactory.getWxConfig(102).createConfig();
        }
//        if (platformType == PlatformTypeEnum.SIMCARD.getPlatformType()){
//            //车联网配置
//            wxPayApiConfig = abstractFactory.getWxConfig(PlatformTypeEnum.SIMCARD.getPlatformType()).createConfig();
//        }
//        if (platformType == PlatformTypeEnum.LJDW.getPlatformType()){
//            //立即定位的配置
//            wxPayApiConfig = abstractFactory.getWxConfig(PlatformTypeEnum.LJDW.getPlatformType()).createConfig();
//        }
//        if (platformType == PlatformTypeEnum.CLIENTDWJLL.getPlatformType()){
//            //c端 定位精灵的配置
//            wxPayApiConfig = abstractFactory.getWxConfig(PlatformTypeEnum.CLIENTDWJLL.getPlatformType()).createConfig();
//        }
//
//        if (platformType == PlatformTypeEnum.CLIENT.getPlatformType()){
//            //c端的配置
//            wxPayApiConfig = abstractFactory.getWxConfig(PlatformTypeEnum.CLIENT.getPlatformType()).createConfig();
//        }
        if (Objects.equals(platformType, PlatformTypeEnum.SAAS.getPlatformType())) {
            //saas的配置
            wxPayApiConfig = abstractFactory.getWxConfig(PlatformTypeEnum.SAAS.getPlatformType()).createConfig();
        }
        String outTradeNo = getOutTradeNo(WebPayType.WECHAT_1);
        String payMode = getPayMode(payType,originType);
        Order order = new Order(platformId, WebPayType.WECHAT_1, wxPayApiConfig.getAppId(), totalAmount, describe,outTradeNo,payMode);
        payService.placeOrder(order);
        UnifiedOrderModel orderModel = UnifiedOrderModel
                .builder()
                .appid(order.getAppId())
                .mch_id(wxPayApiConfig.getMchId())
                .nonce_str(WxPayKit.generateStr())
                .body(describe)
                .out_trade_no(order.getOutTradeNo())
                .total_fee(order.getAmount())
                .spbill_create_ip(ip)
                .notify_url(wxPayApiConfig.getDomain())
                .build();
        if(null != originType && originType == 1){
            //公众号支付
            log.info("微信统一下单的方式为 ： JSAPI");
            orderModel.setTrade_type(TradeType.JSAPI.getTradeType());
            orderModel.setOpenid(openId);
        } else if(null != originType && originType == 2){
            //todo APP唤起支付 仍采用旧的支付方式v2
            log.info("微信统一下单的方式为 ： app唤起");
            orderModel.setTrade_type(TradeType.APP.getTradeType());
        } else {
            //扫二维码支付
            log.info("微信统一下单的方式为 ： NATIVE");
            orderModel.setTrade_type(TradeType.NATIVE.getTradeType());
        }

        Map<String, String> params = orderModel.createSign(wxPayApiConfig.getPartnerKey(), SignType.HMACSHA256);
        LogUtil.getQrCodeLog().info("************************回调地址为 : {} ************************",wxPayApiConfig.getDomain());
        String xmlResult = WxPayApi.pushOrder(false, params);
        log.info("统一下单:" + xmlResult);
        LogUtil.getQrCodeLog().info("微信统一下单{}",xmlResult);
        Map<String, String> result = WxPayKit.xmlToMap(xmlResult);
        String returnCode = result.get("return_code");
        LogUtil.getQrCodeLog().info("金额 === {}",totalAmount);
        LogUtil.getQrCodeLog().info("return_code === {}",returnCode);
        String returnMsg = result.get("return_msg");
        LogUtil.getQrCodeLog().info("return_msg === {}",returnMsg);
        if (!WxPayKit.codeIsOk(returnCode)) {
            payService.updateStatus(order.getOutTradeNo(), PayService.OrderStatus.OrderFail);
            LogUtil.getQrCodeLog().info("*******************微信统一下单失败*****************");
            return new AjaxResult().addError("error:" + returnMsg);
        }
        String resultCode = result.get("result_code");
        if (!WxPayKit.codeIsOk(resultCode)) {
            payService.updateStatus(order.getOutTradeNo(), PayService.OrderStatus.OrderFail);
            LogUtil.getQrCodeLog().info("*******************微信统一下单失败*****************");
            return new AjaxResult().addError("error:" + returnMsg);
        }
        //生成预付订单success

        String qrCodeUrl = result.get("code_url");
        LogUtil.getQrCodeLog().info("code_url === {}",qrCodeUrl);

        if (WxPayKit.codeIsOk(resultCode)) {
            //预支付交易会话标识 prepayId 用于公众号掉起支付窗口
            String prepayId = result.get("prepay_id");
            payService.updateOrder(order.getOutTradeNo(), qrCodeUrl, PayService.OrderStatus.OrderSuccess);
            Map<String, Object> resParams = new HashMap<String, Object>();
            resParams.put("outTradeNo", order.getOutTradeNo());
            resParams.put("qrUrl", qrCodeUrl);
            resParams.put("prepayId",prepayId);
            if(null != originType && originType == 1 ){
                //jsAPI 调用的时候需要再次签名,app支付也需要再次签名
                Map<String, String> packageParams = WxPayKit.prepayIdCreateSign(prepayId, wxPayApiConfig.getAppId(),
                        wxPayApiConfig.getPartnerKey(), SignType.HMACSHA256);
                log.info("packageParams == {}" , packageParams);
                resParams.put("timeStamp",packageParams.get("timeStamp"));
                resParams.put("nonceStr",packageParams.get("nonceStr"));
                resParams.put("sign",packageParams.get("paySign"));
            }
            if (null != originType && originType == 2){
                Map<String, String> packageParams = WxPayKit.appPrepayIdCreateSign(wxPayApiConfig.getAppId(),wxPayApiConfig.getMchId(),prepayId,wxPayApiConfig.getPartnerKey(),SignType.HMACSHA256);
                log.info("packageParams == {}" , packageParams);
                resParams.put("timeStamp",packageParams.get("timestamp"));
                resParams.put("nonceStr",packageParams.get("noncestr"));
                resParams.put("sign",packageParams.get("sign"));
                resParams.put("packageStr",packageParams.get("package"));
                resParams.put("appid",packageParams.get("appid"));
                resParams.put("partnerid",packageParams.get("partnerid"));
            }
            LogUtil.getQrCodeLog().info("*******************微信统一下单成功*****************");
            return new AjaxResult().success(resParams);
        }
        payService.updateStatus(order.getOutTradeNo(), PayService.OrderStatus.OrderFail);
        LogUtil.getQrCodeLog().info("*******************微信统一下单失败*****************");
        return new AjaxResult().addError();
    }



    /**
     * 支付宝扫码支付
     */
    @RequestMapping(value = "/aliGetScanCode")
    @ResponseBody
    public AjaxResult aliGetScanCode(@RequestParam(required = false, name = "platformId") String platformId,
                                     @RequestParam(required = false, name = "totalAmount") String totalAmount,
                                     @RequestParam(required = false, name = "describe") String describe) {

        String outTradeNo = getOutTradeNo(WebPayType.ALIPAY_0);
        String payMode = getPayMode(WebPayType.ALIPAY_0,null);
        Order order = new Order(platformId, WebPayType.ALIPAY_0, AliPayApiConfigKit.getAliPayApiConfig().getAppId(), totalAmount, describe,outTradeNo,payMode);
        payService.placeOrder(order);
        Double totalF = (Double.valueOf(totalAmount) / 100.00);
        AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
        model.setSubject(describe);
        model.setTotalAmount(totalF.toString());
        model.setTimeoutExpress("5m");
        model.setOutTradeNo(order.getOutTradeNo());
        try {
            String resultStr = AliPayApi.tradePrecreatePayToResponse(model, aliNotifyUrl).getBody();
            System.out.println(resultStr);
            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            String qrUrl = jsonObject.getJSONObject("alipay_trade_precreate_response").getString("qr_code");
            if (StrKit.notBlank(qrUrl)) {
                payService.updateOrder(order.getOutTradeNo(), qrUrl, PayService.OrderStatus.OrderSuccess);
                Map<String, Object> resParams = new HashMap<String, Object>();
                resParams.put("outTradeNo", order.getOutTradeNo());
                resParams.put("qrUrl", qrUrl);
                return new AjaxResult().success(resParams);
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
     * PC支付
     */
    @RequestMapping(value = "/pcPay")
    @ResponseBody
    public AjaxResult pcPay(@RequestParam(required = false, name = "platformId") String platformId,
                            @RequestParam(required = false, name = "totalAmount") String totalAmount,
                            @RequestParam(required = false, name = "describe") String describe,
                            @RequestParam(required = false, name = "platformType") Integer platformType) {
        if (platformType.equals(PlatformTypeEnum.SIMCARD.getPlatformType())) {
            LogUtil.getQrCodeLog().info("*******************支付宝统一下单,来自物联网平台*****************");
        } else if (platformType.equals(PlatformTypeEnum.SAAS.getPlatformType())) {
            LogUtil.getQrCodeLog().info("*******************支付宝统一下单,来自SaaS平台*****************");
        }
        Order order = null;
        String from = null;
        AliPayApiConfig aliPayApiConfig = null;
        try {
            //采用抽象工厂模式
            AbstractFactory abstractFactory = payFactoryProducer.getPayFactory(PayType.AliPay.getType());
//            if (platformType.equals(PlatformTypeEnum.SIMCARD.getPlatformType())) {
//                //车联网配置
//                aliPayApiConfig = abstractFactory.getAliConfig(PlatformTypeEnum.SIMCARD.getPlatformType()).createConfig();
//            }
            if (platformType.equals(PlatformTypeEnum.SAAS.getPlatformType())) {
                //saas的配置
                aliPayApiConfig = abstractFactory.getAliConfig(PlatformTypeEnum.SAAS.getPlatformType()).createConfig();
            }
            if (Objects.isNull(aliPayApiConfig)) {
                return new AjaxResult().addError("获取alipay配置失败，来自" + platformId + "平台");
            }
            String outTradeNo = getOutTradeNo(WebPayType.ALIPAY_0);
            String payMode = getPayMode(WebPayType.ALIPAY_0,null);
            order = new Order(platformId, WebPayType.ALIPAY_0, aliPayApiConfig.getAppId(), totalAmount, describe,outTradeNo,payMode);
            payService.placeOrder(order);
            LogUtil.getQrCodeLog().info("************************本平台订单号为 : {} ************************",order.getOutTradeNo());
            LogUtil.getQrCodeLog().info("************************金额为 : {} ************************",order.getAmount());
            LogUtil.getQrCodeLog().info("************************回调地址为 : {} ************************",aliPayApiConfig.getDomain());
            LogUtil.getQrCodeLog().info("************************描述为 : {} ************************",describe);

            Double totalF = (Double.parseDouble(totalAmount) / 100.00);
            AlipayTradePagePayModel model = new AlipayTradePagePayModel();

            model.setOutTradeNo(order.getOutTradeNo());
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            model.setTotalAmount(totalF.toString());
            model.setSubject(describe);
            model.setBody(describe);
            model.setQrPayMode("4");
            model.setQrcodeWidth(128L);


            from = AliPayApi.tradePage(model, aliPayApiConfig.getDomain(), "");
            LogUtil.getQrCodeLog().info("返回的from表单代码为 {}" , from);
        } catch (Exception e) {
            e.printStackTrace();
            LogUtil.getQrCodeLog().error("支付宝下单遇到异常",e);
            return new AjaxResult().addError();
        }
        Map<String, Object> resParams = new HashMap<>();
        resParams.put("outTradeNo", order.getOutTradeNo());
        resParams.put("qrUrl",from);
        LogUtil.getQrCodeLog().info("************************支付宝下单成功************************");
        return new AjaxResult().success(resParams);
    }


    /**
     * 接受微信支付通知   TODO 微信回调
     */
    @RequestMapping(value = "/wxPayNotify", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public String wxPayNotify(HttpServletRequest request) {

        String xmlMsg = HttpKit.readData(request);
        log.info("支付通知=" + xmlMsg);
        LogUtil.getWxPayNotifyLog().info("*********************微信支付回调通知开始*********************");
        LogUtil.getWxPayNotifyLog().info("微信支付回调消息{}",xmlMsg);

        Map<String, String> params = WxPayKit.xmlToMap(xmlMsg);

        String returnCode = params.get("return_code");
        String appId = params.get("appid");
        LogUtil.getWxPayNotifyLog().info("return_code  === {}",returnCode);
        LogUtil.getWxPayNotifyLog().info("return_params  === {}",params);
        // 注意重复通知的情况，同一订单号可能收到多次通知，请注意一定先判断订单状态
        // 注意此处签名方式需与统一下单的签名类型一致
        // TODO 在回来的时候根据不同的配置文件  加载不同的签名，然后还需要先判断订单的状态再进行下面的业务逻辑

//        if (appId.equals(wxPlatFormSimcards.createConfig().getAppId())){
//            if (WxPayKit.verifyNotify(params, wxPlatFormSimcards.createConfig().getPartnerKey(), SignType.HMACSHA256)) {
//                LogUtil.getWxPayNotifyLog().info("*********************微信支付回调签名校验成功 SIMCARDS*********************");
//                return updateOrderInfo(params,returnCode);
//
//            }
//        }
//        //todo 立即定位
//        if (appId.equals(wxPlatFormLJDW.createConfig().getAppId())){
//            if (WxPayKit.verifyNotify(params, wxPlatFormLJDW.createConfig().getPartnerKey(), SignType.HMACSHA256)) {
//                LogUtil.getWxPayNotifyLog().info("*********************微信支付回调签名校验成功 LJDW*********************");
//                return updateOrderInfo(params,returnCode);
//            }
//        }
//        //todo DWJL
//        if (appId.equals(wxPlatFormClientDWJL.createConfig().getAppId())){
//            if (WxPayKit.verifyNotify(params, wxPlatFormClientDWJL.createConfig().getPartnerKey(), SignType.HMACSHA256)) {
//                LogUtil.getWxPayNotifyLog().info("*********************微信支付回调签名校验成功 DWJL*********************");
//                return updateOrderInfo(params,returnCode);
//            }
//        }
        //todo SAAS
        if (appId.equals(wxPlatFormSaas.createConfig().getAppId())){
            if (WxPayKit.verifyNotify(params, wxPlatFormSaas.createConfig().getPartnerKey(), SignType.HMACSHA256)) {
                LogUtil.getWxPayNotifyLog().info("*********************微信支付回调签名校验成功 SAAS*********************");
                return updateOrderInfo(params,returnCode);
            }
        }
        LogUtil.getWxPayNotifyLog().info("*********************微信支付回调签名校验失败*********************");
        LogUtil.getWxPayNotifyLog().info("=====================微信支付回调通知结束=====================");
        return null;
    }

    private String updateOrderInfo(Map<String,String> params,String returnCode) {
        // 更新订单信息
        LogUtil.getWxPayNotifyLog().info("*********************开始更新订单信息*********************");
        String outTradeNo = params.get("out_trade_no");
        String income = params.get("total_fee");
        String tradeNo = params.get("transaction_id");
        LogUtil.getWxPayNotifyLog().info("订单号为  {}",outTradeNo);
        LogUtil.getWxPayNotifyLog().info("交易编号为  {}",tradeNo);
        LogUtil.getWxPayNotifyLog().info("金额为  {}",income);
        if (StrKit.notBlank(outTradeNo, income, tradeNo)) {
            payService.finishPay(outTradeNo, income, tradeNo, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"),returnCode);
            LogUtil.getWxPayNotifyLog().info("*********************更新订单信息完成*********************");
        }

        //获取最新的订单信息
        OrderVO orderVO = payService.queryOrder(outTradeNo);
        //车联网目前不走mq
        if (!Platform.NO_KNOW.equals(Integer.parseInt(orderVO.getPlatformId())) &&
                !Platform.IOTLINK.equals(Integer.parseInt(orderVO.getPlatformId()))){
            mqService.sendMessage(outTradeNo);
        }
        // 发送通知等
        Map<String, String> xml = new HashMap<String, String>(2);
        xml.put("return_code", returnCode);
        xml.put("return_msg", "OK");
        LogUtil.getWxPayNotifyLog().info("*********************返回微信完成*********************");
        LogUtil.getWxPayNotifyLog().info("=====================微信支付回调通知结束=====================");
        return WxPayKit.toXml(xml);
    }


    /**
     * 接收支付宝推送信息
     *
     * @param request  TODO 支付宝回调
     * @return
     */
    @RequestMapping(value = "/aliPayNotify")
    @ResponseBody
    public String aliPayNotify(HttpServletRequest request) {

        try {
            LogUtil.getAliNotifyLog().info("*******************************支付宝回调*******************************");
            // 获取支付宝POST过来反馈信息
            Map<String, String> params = AliPayApi.toMap(request);

//            if (queueReceive){
//                log.info("支付宝回调发一份给MQ");
//                rabbitTemplate.convertAndSend("zfb.direct","zfb-queue",params);
//            }

            for (Map.Entry<String, String> entry : params.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }
            // todo !!!!待验证支付宝回调是否包含app_id
            String appId = params.get("app_id");
            // SimCards
//            if (appId.equals(aliPlatFormSimcards.createConfig().getAppId())) {
//                if (AlipaySignature.rsaCheckV1(params, aliPlatFormSimcards.createConfig().getAliPayPublicKey(), "UTF-8", "RSA2")) {
//                    LogUtil.getAliNotifyLog().info("*********************支付宝验证签名成功 SIMCARDS*********************");
//                    return updateAliPayOrderInfo(params);
//                }
//            }
            // SaaS
            if (appId.equals(aliPlatFormSaas.createConfig().getAppId())) {
                if (AlipaySignature.rsaCheckV1(params, aliPlatFormSaas.createConfig().getAliPayPublicKey(), "UTF-8", "RSA2")) {
                    LogUtil.getAliNotifyLog().info("*********************支付宝验证签名成功 SAAS*********************");
                    return updateAliPayOrderInfo(params);
                }
            }
        } catch (AlipayApiException e) {
            LogUtil.getAliNotifyLog().error("*******************************支付宝回调失败*******************************",e);
            e.printStackTrace();
            return "failure";
        }
        return null;
    }

    private String updateAliPayOrderInfo(Map<String,String> params) {
        System.out.println("payNotify 验证成功succcess");
        String outTradeNo = (String) params.get("out_trade_no");
        String income = (String) params.get("total_amount");
        String tradeNo = (String) params.get("trade_no");
        String tradeStatus = (String) params.get("trade_status");
        LogUtil.getAliNotifyLog().info("*******************************正在发货*******************************");
        LogUtil.getAliNotifyLog().info("*******************************本平台订单号为:  {}*******************************" , outTradeNo);
        LogUtil.getAliNotifyLog().info("*******************************支付宝订单号为:  {}*******************************" , tradeNo);
        LogUtil.getAliNotifyLog().info("*******************************实际支付金额为:  {}*******************************" , income);
        OrderVO orderVO = payService.queryOrder(outTradeNo);
        if(orderVO != null && PayService.OrderStatus.PaySuccess.getCode().equals(orderVO.getStatus())){
            //如果订单已经支付,则无需重复消费
            LogUtil.getAliNotifyLog().info("*******************************订单已消费.无需重新发货*******************************");
            return "success";
        }
        if ("TRADE_SUCCESS".equals(tradeStatus)) {
            int incomeInt = (int) (Double.parseDouble(income) * 100);
            String returnCode = PayStatusEnum.SUCCESS.getPayStatus();
            payService.finishPay(outTradeNo, Integer.toString(incomeInt), tradeNo, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"),returnCode);
            //获取最新的订单信息
            OrderVO order = payService.queryOrder(outTradeNo);
            //车联网目前不走mq
            if (!Platform.NO_KNOW.equals(Integer.parseInt(order.getPlatformId())) &&
                    !Platform.IOTLINK.equals(Integer.parseInt(order.getPlatformId()))){
                mqService.sendMessage(outTradeNo);
            }
        } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
            payService.updateStatus(outTradeNo, PayService.OrderStatus.Paying);
        }
        LogUtil.getAliNotifyLog().info("*******************************发货成功*******************************");
        return "success";
    }


    @RequestMapping(value = "/return_url")
    @ResponseBody
    public String returnUrl(HttpServletRequest request) {
        try {
            // 获取支付宝GET过来反馈信息
            Map<String, String> map = AliPayApi.toMap(request);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }

            boolean verifyResult = AlipaySignature.rsaCheckV1(map, aliPaySaasBean.getPublicKey(), "UTF-8",
                    "RSA2");

            if (verifyResult) {
                // TODO 请在这里加上商户的业务逻辑程序代码
                System.out.println("return_url 验证成功");

                return "success";
            } else {
                System.out.println("return_url 验证失败");
                // TODO
                return "failure";
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return "failure";
        }
    }


    /**
     * 接收stripe支付成功后的回调信息   TODO Stripe回调
     *
     * @return
     */
    @PostMapping(value = "/stripeNotify")
    @ResponseBody
    public void stripe(HttpServletRequest request,HttpServletResponse response) {
        log.info("*************** stripe 回调日志***************");

        log.info("***********response****************:"+response);

        StringBuilder body = readAsChars(request);
        Map<String, String[]> parameterMap = request.getParameterMap();
        String sigHeader = request.getHeader("Stripe-Signature");
        String payload = body.toString();
        log.info("stripe 的返回body 是 {} " , payload);
        log.info("stripe 的返回sigHeader 是 {} " , sigHeader);
        log.info("stripe 的返回parameterMap 是 {} " , parameterMap.toString());

//        if (queueReceive){
//            log.info("Stripe回调发一份给MQ");
//            StripeNoticeVo stripeNoticeVo = new StripeNoticeVo();
//            stripeNoticeVo.setPayload(payload);
//            stripeNoticeVo.setSigHeader(sigHeader);
//            stripeNoticeVo.setParameterMap(parameterMap);
//            rabbitTemplate.convertAndSend("stripe.direct","stripe-queue",stripeNoticeVo);
//        }

        response.setStatus(500);
        Event event = null;
        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            log.info("stripe 的返回 event 是 {}",event);
        } catch (SignatureVerificationException e) {
            // Invalid signature
            response.setStatus(400);
            log.error("解析webhook事件异常，" + e);
            return;
        }
        // Deserialize the nested object inside the event
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        log.info("stripe 的返回 dataObjectDeserializer 是 {}",dataObjectDeserializer);
        StripeObject stripeObject = null;
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        } else {
            // 日期API匹配不通过有可能stripeObject为空， 后续拿不到值
            // Deserialization failed, probably due to an API version mismatch.
            // Refer to the Javadoc documentation on `EventDataObjectDeserializer` for
            // instructions on how to handle this case, or return an error here.
        }
        log.info("stripe 的返回 stripeObject 是 {}",stripeObject);
        String type = event.getType();
        switch (type) {
            case "payment_intent.succeeded":
                String balanceTransaction = stripeService.analysisBody(payload);
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
                String id = paymentIntent.getId();
                log.info("Payment for {} succeeded.",paymentIntent.getAmount());
                log.info("PaymentId for {} succeeded.",id);
                // Then define and call a method to handle the successful payment intent.
                stripeService.handlePaymentIntentSucceeded(paymentIntent,balanceTransaction);
                response.setStatus(200);
                break;
            case "payment_method.attached":
                PaymentMethod paymentMethod = (PaymentMethod) stripeObject;
                String methodId = paymentMethod.getId();
                log.info("Payment for {} attached." , paymentMethod);
                log.info("PaymentId for {} succeeded.",methodId);
                // Then define and call a method to handle the successful attachment of a PaymentMethod.
                // handlePaymentMethodAttached(paymentMethod);
                break;
            default:
                log.info("Unhandled event type: " + event.getType());
                break;
        }
        log.info("***************测试stripe请求日志返回***************");
    }

    public String getOutTradeNo(String payType){
        String outTradeNo = "";
        if (WebPayType.WECHAT_1.equals(payType)) {
            outTradeNo = StringUtils.getOutTradeNo(PayType.WXPay) + StringUtils.random6();
        } else if (WebPayType.ALIPAY_0.equals(payType)) {
            outTradeNo = StringUtils.getOutTradeNo(PayType.AliPay) + StringUtils.random6();
        } else if (WebPayType.STRIPE_3.equals(payType)) {
            outTradeNo = StringUtils.getOutTradeNo(PayType.STRIPE) + StringUtils.random6();
        }
        return  outTradeNo;
    }

    public String getPayMode(String payType, Integer originType) {
        String payMode = "";
        if (WebPayType.WECHAT_1.equals(payType)){
            if (originType != null && originType == 1){
                payMode = PayModeEnum.WX_JSAPI.getPayMode();
            }else if(null != originType && originType == 2){
                payMode = PayModeEnum.WX_APP.getPayMode();
            }else {
                payMode = PayModeEnum.WX_NATIVE.getPayMode();
            }
        }
        if (WebPayType.ALIPAY_0.equals(payType)){
            payMode = PayModeEnum.ZFB.getPayMode();
        }
        if (WebPayType.STRIPE_3.equals(payType)){
            payMode = PayModeEnum.STRIPE.getPayMode();
        }
        return  payMode;
    }


    /**
     * 在request里面取body的参数
     *
     * @param request
     * @return
     */
    public static StringBuilder readAsChars(HttpServletRequest request) {
        ServletInputStream inputStream = null;
        StringBuilder content = new StringBuilder();
        try {
            inputStream = request.getInputStream();
            byte[] bytes = new byte[1024];
            int lens = -1;
            while ((lens = inputStream.read(bytes)) > 0) {
                content.append(new String(bytes, 0, lens));
            }
        } catch (IOException e) {
            e.printStackTrace();
            LogUtil.error("流中获取body数据失败", e);
        }
        return content;
    }



}
