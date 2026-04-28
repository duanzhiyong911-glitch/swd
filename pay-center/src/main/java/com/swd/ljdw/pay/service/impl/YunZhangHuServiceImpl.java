package com.swd.ljdw.pay.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.pay.constant.PayType;
import com.swd.ljdw.pay.constant.PlatformTypeEnum;
import com.swd.ljdw.pay.constant.WebPayType;
import com.swd.ljdw.pay.constant.YzhStatus;
import com.swd.ljdw.pay.entity.dto.yunzhanghu.*;
import com.swd.ljdw.pay.entity.po.YunZhangHuOrder;
import com.swd.ljdw.pay.mapper.core.YzhOrderMapper;
import com.swd.ljdw.pay.service.YunZhangHuService;
import com.swd.ljdw.pay.util.LogUtil;
import com.swd.ljdw.pay.util.StringUtils;
import com.yunzhanghu.sdk.YzhException;
import com.yunzhanghu.sdk.apiusersign.ApiUserSignServiceClient;
import com.yunzhanghu.sdk.apiusersign.domain.ApiUserSignContractRequest;
import com.yunzhanghu.sdk.apiusersign.domain.ApiUserSignContractResponse;
import com.yunzhanghu.sdk.apiusersign.domain.ApiUserSignRequest;
import com.yunzhanghu.sdk.apiusersign.domain.ApiUserSignResponse;
import com.yunzhanghu.sdk.authentication.AuthenticationClient;
import com.yunzhanghu.sdk.authentication.domain.BankCardThreeVerifyRequest;
import com.yunzhanghu.sdk.authentication.domain.BankCardThreeVerifyResponse;
import com.yunzhanghu.sdk.authentication.domain.IDCardVerifyRequest;
import com.yunzhanghu.sdk.authentication.domain.IDCardVerifyResponse;
import com.yunzhanghu.sdk.base.YzhRequest;
import com.yunzhanghu.sdk.base.YzhResponse;
import com.yunzhanghu.sdk.notify.NotifyClient;
import com.yunzhanghu.sdk.notify.domain.NotifyRequest;
import com.yunzhanghu.sdk.notify.domain.NotifyResponse;
import com.yunzhanghu.sdk.payment.PaymentClient;
import com.yunzhanghu.sdk.payment.domain.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @author ch
 * @since 2023年7月25日
 * 云平台提现接口实现
 */
@Service
@PropertySource("classpath:yzh-${spring.profiles.active}.properties")
public class YunZhangHuServiceImpl implements YunZhangHuService {
    @Value("${yzh.brokerId}")
    private String brokerId;
    private final String CARD_TYPE = "idcard";

    private final String REQ_ID_PREFIX = "requestId";

    @Value("${yzh.statusCallback}")
    private String statusCallback;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private NotifyClient notifyClient;

    @Autowired
    private ApiUserSignServiceClient apiUserSignServiceClient;

    @Autowired
    private AuthenticationClient authenticationClient;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private YzhOrderMapper yzhOrderMapper;

    @Autowired
    private YzhMqServiceImpl yzhMqServiceImpl;

    @Override
    public AjaxResult getUserSignContract() {
        ApiUserSignContractRequest request = new ApiUserSignContractRequest();
        request.setDealerId(apiUserSignServiceClient.getYzhConfig().getDealerId());
        request.setBrokerId(brokerId);
        YzhResponse<ApiUserSignContractResponse> response = null;
        try {
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            response = apiUserSignServiceClient.apiUserSignContract(YzhRequest.build(requestId, request));
            // 请求成功
            if (response.isSuccess()) {
                ApiUserSignContractResponse data = response.getData();
                LogUtil.info("获取协议预览URL成功：{}", data);
                return new AjaxResult().success(data);
            } else {
                LogUtil.error("HTTP Status Code：" + response.getHttpCode());
                LogUtil.error("获取协议预览URL发生异常：" + response.getCode() + response.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new AjaxResult().addError(response.getMessage());
    }

    @Override
    public AjaxResult signAContract(YunZhangHuUserSignDTO userSignature) {
        ApiUserSignRequest request = new ApiUserSignRequest();
        BeanUtils.copyProperties(userSignature, request);
        request.setDealerId(apiUserSignServiceClient.getYzhConfig().getDealerId());
        request.setBrokerId(brokerId);
        request.setCardType(CARD_TYPE);
        YunZhangHuUserSignVO yunZhangHuUserSignVO = null;
        try {
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            YzhResponse<ApiUserSignResponse> response = apiUserSignServiceClient.apiUserSign(YzhRequest.build(requestId, request));

            yunZhangHuUserSignVO = new YunZhangHuUserSignVO();
            yunZhangHuUserSignVO.setRequestId(requestId);
            yunZhangHuUserSignVO.setCode(response.getCode());
            yunZhangHuUserSignVO.setMsg(response.getMessage());
            // 请求成功
            if (response.isSuccess()) {
                ApiUserSignResponse data = response.getData();
                LogUtil.info("requestId:{}, 云账户签约成功：", requestId, data);
                return new AjaxResult().success(yunZhangHuUserSignVO);
            }
            LogUtil.error("HTTP Status Code：" + response.getHttpCode());
            LogUtil.error("发生异常：" + response.getCode() + response.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new AjaxResult().addError(yunZhangHuUserSignVO);
    }

    @Override
    public AjaxResult orderBankPay(YunZhangHuOrderPayDTO orderPayDTO) {
        LogUtil.info("云账户--银行卡--实时支付入参：{}", JSON.toJSONString(orderPayDTO));
        String orderId = snowflakeId().toString();
        YzhResponse<CreateBankpayOrderResponse> response = null;
        try {
            long requestTime = DateUtil.date().getTime();
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            YunZhangHuOrder yzhOrder = new YunZhangHuOrder();
            yzhOrder.setOrderId(orderId);
            yzhOrder.setBusTradeNo(orderPayDTO.getBusTradeNo());
            yzhOrder.setRequestId(requestId);
            yzhOrder.setStatus(YzhStatus.YZH_UNDER_0);
            yzhOrder.setPayType(WebPayType.BANK_CARD_4);
            yzhOrder.setPlatformId(PlatformTypeEnum.LJDW.getPlatformType());
            yzhOrder.setCreateTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
            yzhOrder.setPayRemark(orderPayDTO.getPayRemark());
            yzhOrder.setRealName(orderPayDTO.getRealName());
            yzhOrder.setCardNo(orderPayDTO.getCardNo());
            yzhOrder.setPay(orderPayDTO.getPay());
            int insert = yzhOrderMapper.insert(yzhOrder);
            if (insert > 0) {
                LogUtil.info("云账户--银行卡--实时支付订单生成成功：{}", JSON.toJSONString(yzhOrder));
            }

            CreateBankpayOrderRequest request = new CreateBankpayOrderRequest();
            BeanUtils.copyProperties(orderPayDTO, request);
            request.setOrderId(orderId);
            request.setDealerId(apiUserSignServiceClient.getYzhConfig().getDealerId());
            request.setBrokerId(brokerId);
            request.setNotifyUrl(statusCallback);
            response = paymentClient.createBankpayOrder(YzhRequest.build(requestId, request));
            YunZhangHuOrder updateOrder = new YunZhangHuOrder();
            updateOrder.setOrderId(orderId);
            // 请求成功
            if (response.isSuccess()) {
                CreateBankpayOrderResponse data = response.getData();
                updateOrder.setOrderId(data.getOrderId());
                updateOrder.setRef(data.getRef());
                updateOrder.setPay(data.getPay());
                yzhOrderMapper.updateOrder(updateOrder);
                LogUtil.info("云账户--银行卡--实时支付请求成功：{}", data);
                LogUtil.info("回调地址：{}", statusCallback);
            } else {
                updateOrder.setStatusMessage(response.getMessage());
                yzhOrderMapper.updateOrder(updateOrder);
                LogUtil.error("银行卡实时支付失败：{} - {}", response.getCode(), response.getMessage());
            }
            long responseTime = DateUtil.date().getTime();
            LogUtil.info("云账户--银行卡--实时支付请求参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(orderPayDTO),
                    requestTime, responseTime, responseTime - requestTime);
            return new AjaxResult().success(response);
        } catch (Exception e) {
            LogUtil.error("银行卡实时支付超时：{} - {}", response.getCode(), response.getMessage());
            e.printStackTrace();
        }
        return new AjaxResult().addError(response);
    }

    @Override
    public AjaxResult orderAlipayPay(YunZhangHuOrderPayDTO orderPayDTO) {
        LogUtil.info("云账户--支付宝--实时支付入参：{}", JSON.toJSONString(orderPayDTO));
        YzhResponse<CreateAlipayOrderResponse> response = null;
        try {
            long requestTime = DateUtil.date().getTime();
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            String orderId = snowflakeId().toString();

            YunZhangHuOrder yzhOrder = new YunZhangHuOrder();
            yzhOrder.setOrderId(orderId);
            yzhOrder.setBusTradeNo(orderPayDTO.getBusTradeNo());
            yzhOrder.setRequestId(requestId);
            yzhOrder.setStatus(YzhStatus.YZH_UNDER_0);
            yzhOrder.setPayType(WebPayType.ALIPAY_0);
            yzhOrder.setPlatformId(PlatformTypeEnum.LJDW.getPlatformType());
            yzhOrder.setCreateTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
            yzhOrder.setPayRemark(orderPayDTO.getPayRemark());
            yzhOrder.setRealName(orderPayDTO.getRealName());
            yzhOrder.setCardNo(orderPayDTO.getCardNo());
            yzhOrder.setPay(orderPayDTO.getPay());
            int insert = yzhOrderMapper.insert(yzhOrder);
            if (insert > 0) {
                LogUtil.info("云账户--支付宝--实时支付订单生成成功：{}", yzhOrder);
            }

            CreateAlipayOrderRequest request = new CreateAlipayOrderRequest();
            BeanUtils.copyProperties(orderPayDTO, request);
            request.setOrderId(orderId);
            request.setDealerId(apiUserSignServiceClient.getYzhConfig().getDealerId());
            request.setBrokerId(brokerId);
            request.setNotifyUrl(statusCallback);
            request.setCheckName("Check");
            response = paymentClient.createAlipayOrder(YzhRequest.build(requestId, request));
            YunZhangHuOrder updateOrder = new YunZhangHuOrder();
            updateOrder.setOrderId(orderId);
            // 请求成功
            if (response.isSuccess()) {
                CreateAlipayOrderResponse data = response.getData();
                updateOrder.setOrderId(data.getOrderId());
                updateOrder.setRef(data.getRef());
                updateOrder.setPay(data.getPay());
                yzhOrderMapper.updateOrder(updateOrder);
                LogUtil.info("云账户--支付宝--实时支付请求成功：" + data);
                LogUtil.info("回调地址：{}", statusCallback);
            } else {
                updateOrder.setStatusMessage(response.getMessage());
                yzhOrderMapper.updateOrder(updateOrder);
                LogUtil.error("支付宝实时支付失败：{} - {}", response.getCode(), response.getMessage());
            }
            long responseTime = DateUtil.date().getTime();
            LogUtil.info("云账户--支付宝--实时支付请求参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(orderPayDTO),
                    requestTime, responseTime, responseTime-requestTime);
            return new AjaxResult().success(response);
        } catch (Exception e) {
            LogUtil.error("支付宝实时支付超时：{} - {}", response.getCode(), response.getMessage());
            e.printStackTrace();
        }
        return new AjaxResult().addError(response);
    }

    @Override
    public AjaxResult getOrder(YunZhangHuGetOrderDTO getOrderDTO) {
        YunZhangHuOrder yunZhangHuOrder = yzhOrderMapper.queryByBusTradeNo(getOrderDTO.getBusTradeNo());
        if (Objects.isNull(yunZhangHuOrder)) {
            return new AjaxResult().addError("该笔订单不存在");
        }
        GetOrderRequest request = new GetOrderRequest();
        BeanUtils.copyProperties(getOrderDTO, request);
        request.setOrderId(yunZhangHuOrder.getOrderId());
        YzhResponse<GetOrderResponse> response = null;
        try {
            long requestTime = DateUtil.date().getTime();
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            response = paymentClient.getOrder(YzhRequest.build(requestId, request));
            // 请求成功
            if (response.isSuccess()) {
                GetOrderResponse data = response.getData();
                if (!yunZhangHuOrder.getStatus().equals(data.getStatus())) {
                    YunZhangHuOrder order = new YunZhangHuOrder();
                    order.setOrderId(data.getOrderId());
                    order.setStatus(data.getStatus());
                    order.setStatusDetail(data.getStatusDetail());
                    order.setStatusMessage(data.getStatusMessage());
                    order.setStatusDetailMessage(data.getStatusDetailMessage());
                    order.setFinishedTime(data.getFinishedTime());
                    order.setBrokerBankBill(data.getBrokerBankBill());
                    order.setCardNo(data.getCardNo());
                    order.setRealName(data.getRealName());
                    order.setBankName(data.getBankName());
                    order.setPayRemark(data.getPayRemark());
                    order.setRef(data.getRef());
                    yzhOrderMapper.updateOrder(order);
                    LogUtil.info("订单状态与云账户订单状态不一致，更新订单：{}", order);
                }
                LogUtil.info("订单查询成功：{}", data);
                return new AjaxResult().success(data);
            } else {
                if (response.getCode().equals("2018")) {
                    YunZhangHuOrder order = new YunZhangHuOrder();
                    order.setOrderId(yunZhangHuOrder.getOrderId());
                    order.setStatus(YzhStatus.PAY_FAIL_2);
                    order.setStatusMessage("订单不存在");
                    yzhOrderMapper.updateOrder(order);
                    LogUtil.info("订单不存在更新订单状态为失败：{}", JSON.toJSONString(order));
                }
                LogUtil.error("查询订单失败：{} - {}", response.getCode(), response.getMessage());
            }
            long responseTime = DateUtil.date().getTime();
            LogUtil.info("云账户--订单查询请求参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(getOrderDTO),
                    requestTime, responseTime, responseTime - requestTime);
        } catch (Exception e) {
            LogUtil.error("查询订单发生异常：{} - {}", response.getCode(), response.getMessage());
            e.printStackTrace();
        }
        return new AjaxResult().addError(response.getMessage());
    }

    @Override
    public AjaxResult verifyIdCard(YunZhangHuIdCardVerifyDTO idCardVerifyDTO) {
        IDCardVerifyRequest request = new IDCardVerifyRequest();
        BeanUtils.copyProperties(idCardVerifyDTO, request);
        YzhResponse<IDCardVerifyResponse> response = null;
        try {
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            response = authenticationClient.iDCardVerify(YzhRequest.build(requestId, request));
            // 请求成功
            if (response.isSuccess()) {
                IDCardVerifyResponse data = response.getData();
                LogUtil.info("身份证实名验证请求成功：" + data);
                return new AjaxResult().success(data);
            } else {
                LogUtil.error("HTTP Status Code：{}", response.getHttpCode());
                LogUtil.error("身份证实名验证发生异常：{} - {}", response.getCode(), response.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new AjaxResult().addError(response.getMessage());
    }

    @Override
    public AjaxResult verifyBankcardThreeFactor(YunZhangHuBankcardVerifyDTO bankcardVerifyDTO) {
        BankCardThreeVerifyRequest request = new BankCardThreeVerifyRequest();
        BeanUtils.copyProperties(bankcardVerifyDTO, request);
        YzhResponse<BankCardThreeVerifyResponse> response = null;
        try {
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            response = authenticationClient.bankCardThreeVerify(YzhRequest.build(requestId, request));
            // 请求成功
            if (response.isSuccess()) {
                BankCardThreeVerifyResponse data = response.getData();
                LogUtil.info("银行卡三要素验证请求成功response：{},data:{}", response, data);
                return new AjaxResult().success(response.getMessage());
            } else {
                LogUtil.error("HTTP Status Code：{}", response.getHttpCode());
                LogUtil.error("银行卡三要素验证发生异常：{} - {}", response.getCode(), response.getMessage());
            }
        } catch (Exception e) {
            LogUtil.error("银行卡三要素验证发生异常：{}", e.getMessage());
            e.printStackTrace();
        }
        return new AjaxResult().addError(response.getMessage());
    }

    @Override
    public AjaxResult getEleReceiptFile(YunZhangHuEleReceiptFileDTO eleReceiptFileDTO) {
        GetEleReceiptFileRequest request = new GetEleReceiptFileRequest();
        BeanUtils.copyProperties(eleReceiptFileDTO, request);
        YzhResponse<GetEleReceiptFileResponse> response = null;
        try {
            long requestTime = DateUtil.date().getTime();
            // request-id：每次请求的唯一标识
            String requestId = getRequestId();
            response = paymentClient.getEleReceiptFile(YzhRequest.build(requestId, request));
            // 请求成功
            if (response.isSuccess()) {
                GetEleReceiptFileResponse data = response.getData();
                LogUtil.info("查询电子回单请求成功：{}", data);
                return new AjaxResult().success(data);
            } else {
                LogUtil.error("查询电子回单请求发生异常：{} - {}", response.getCode(), response.getMessage());
            }
            long responseTime = DateUtil.date().getTime();
            LogUtil.info("查询电子回单参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(eleReceiptFileDTO),
                    requestTime, responseTime, responseTime-requestTime);
        } catch (YzhException e) {
            LogUtil.error("查询电子回单请求发生异常：{}", e.getMessage());
        }
        return new AjaxResult().addError("未找到回单");
    }

    @Override
    public String doNotify(NotifyRequest notifyRequest) {
        if (!checkWhiteList()) {
            return "fail";
        }
        // 订单支付状态回调通知
        NotifyResponse<NotifyOrderRequest> response = notifyClient.notifyDecoder(notifyRequest, NotifyOrderRequest.class);
        NotifyOrderRequest notifyOrderRequest = response.getData();
        NotifyOrderData data = notifyOrderRequest.getData();
        LogUtil.info("*************** 云平台 回调日志***************");
        LogUtil.info("***********云平台response****************:{}", JSON.toJSONString(data));
        YunZhangHuOrder order = new YunZhangHuOrder();
        order.setOrderId(data.getOrderId());
        order.setStatus(data.getStatus());
        order.setStatusDetail(data.getStatusDetail());
        order.setStatusMessage(data.getStatusMessage());
        order.setStatusDetailMessage(data.getStatusDetailMessage());
        order.setFinishedTime(data.getFinishedTime());
        order.setBrokerBankBill(data.getBrokerBankBill());
        order.setCardNo(data.getCardNo());
        order.setRealName(data.getRealName());
        order.setBankName(data.getBankName());
        order.setPayRemark(data.getPayRemark());
        order.setRef(data.getRef());
        yzhOrderMapper.updateOrder(order);
        LogUtil.info("云账户订单状态更新：{}", JSON.toJSONString(order));
        yzhMqServiceImpl.sendMessage(order.getOrderId());
        return "success";
    }

    /**
     * 白名单
     *
     * @return
     */
    private boolean checkWhiteList() {
        List<String> callbackSourceIP = new ArrayList<>(Arrays.asList("116.62.0.220", "118.31.31.71", "120.55.214.49",
                "49.4.23.21", "117.78.48.61", "39.98.185.242", "39.98.236.201", "39.107.103.34",
                "123.249.112.225", "123.249.7.15", "123.249.116.65"));
        List<String> localIP = Arrays.asList("127.0.0.1", "120.238.238.138", "116.22.59.75");
        callbackSourceIP.addAll(localIP);
        String serverIPAddress = getRemoteIP(httpServletRequest);
        if (callbackSourceIP.contains(serverIPAddress)) {
            return true;
        }
        LogUtil.warn("云账户回调非法访问IP：{}", serverIPAddress);
        return false;
    }

    private String getRemoteIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotEmpty(ip) && !"unKnown".equalsIgnoreCase(ip)) {
            //多次反向代理后会有多个ip值，第一个ip才是真实ip
            int index = ip.indexOf(",");
            if (index != -1) {
                return ip.substring(0, index);
            } else {
                return ip;
            }
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.isNotEmpty(ip) && !"unKnown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }


    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    /**
     * 唯一请求id
     *
     * @return
     */
    private String getRequestId() {
        return REQ_ID_PREFIX + snowflakeId();
    }


    public String getOutTradeNo() {
        String outTradeNo = StringUtils.getOutTradeNo(PayType.CLOUD_ACCOUNT) + StringUtils.random6();
        return outTradeNo;
    }
}
