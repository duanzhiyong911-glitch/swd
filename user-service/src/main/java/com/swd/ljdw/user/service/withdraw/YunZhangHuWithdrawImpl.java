package com.swd.ljdw.user.service.withdraw;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetail;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AccountInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author ch
 * @since 2023年7月31日
 * 云账户平台提现实现
 */
@Slf4j
@Service
public class YunZhangHuWithdrawImpl implements PlatformWithdrawal<YunZhangHuOrderPayDTO, YzhResponse<YunZhangHuWithdrawResponseVO>> {
    /**
     * 银行卡
     */
    @Value("${yzh.bankCardUrl}")
    private String bankCardUrl;
    /**
     * 支付宝
     */
    @Value("${yzh.alipayUrl}")
    private String alipayUrl;
    /**
     * 三要素校验
     */
    @Value("${yzh.threeFactorCheckUrl}")
    private String threeFactorCheckUrl;
    /**
     * 查询电子回单
     */
    @Value("${yzh.receiptUrl}")
    private String receiptUrl;
    /**
     * 协议预览URL
     */
    @Value("${yzh.protocolPreviewUrl}")
    private String protocolPreviewUrl;
    /**
     * 签约
     */
    @Value("${yzh.signAContractUrl}")
    private String signAContractUrl;

    /**
     * 查询订单信息
     */
    @Value("${yzh.orderInfoUrl}")
    private String orderInfoUrl;

    @Autowired
    private WithdrawalCommonServiceImpl withdrawalCommonServiceImpl;


    @Autowired
    private AccountInfoMapper accountInfoMapper;


    @Override
    public YzhResponse<YunZhangHuWithdrawResponseVO> bankCardWithdrawal(YunZhangHuOrderPayDTO yunZhangHuOrderPayDTO) {
        String params = JSONObject.toJSONString(yunZhangHuOrderPayDTO);
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        try {
            HttpResponse response = HttpUtil.createPost(bankCardUrl)
                    .body(params)
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            JSONObject responseObject = JSONObject.parseObject(response.body());
            YzhResponse retObj = JSONObject.parseObject(responseObject.getString("data"), YzhResponse.class);
            if (retObj.isSuccess()) {
                log.info("云账户--银行卡--支付接口调用成功：{}", response.body());
            } else {
                log.error("参数：{}，云账户--银行卡--支付接口调用失败：{}", JSON.toJSONString(yunZhangHuOrderPayDTO), response);
            }
            responseTime = DateUtil.date().getTime();
            log.info("云账户--银行卡--支付接口调用参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(yunZhangHuOrderPayDTO),
                    requestTime, responseTime, responseTime - requestTime);
            return retObj;
        } catch (Exception e) {
            log.error("云账户--银行卡--支付接口调用超时,请求参数：{}", params);
        }
        responseTime = DateUtil.date().getTime();
        log.info("云账户--银行卡--支付接口调用参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(yunZhangHuOrderPayDTO),
                requestTime, responseTime, responseTime - requestTime);
        return null;
    }

    @Override
    public YzhResponse<YunZhangHuWithdrawResponseVO> alipayCashWithdrawal(YunZhangHuOrderPayDTO yunZhangHuOrderPayDTO) {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        String params = JSONObject.toJSONString(yunZhangHuOrderPayDTO);
        try {
            HttpResponse response = HttpUtil.createPost(alipayUrl)
                    .body(params)
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            JSONObject responseObject = JSONObject.parseObject(response.body());
            YzhResponse retObj = JSONObject.parseObject(responseObject.getString("data"), YzhResponse.class);
            if (retObj.isSuccess()) {
                log.info("云账户--支付宝--支付接口调用成功：{}", response.body());
            } else {
                log.error("参数：{}，云账户--支付宝--支付接口调用异常：{}", params, response);
            }
            responseTime = DateUtil.date().getTime();
            log.info("云账户--支付宝--支付接口调用参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(yunZhangHuOrderPayDTO),
                    requestTime, responseTime, responseTime - requestTime);
            return retObj;
        } catch (Exception e) {
            log.error("云账户--支付宝--支付接口调用超时,请求参数：{}", params);
        }
        responseTime = DateUtil.date().getTime();
        log.info("云账户--支付宝--支付接口调用参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(yunZhangHuOrderPayDTO),
                requestTime, responseTime, responseTime - requestTime);
        return null;
    }

    @Override
    public YzhResponse<YunZhangHuWithdrawResponseVO> wechatWithdrawal(YunZhangHuOrderPayDTO yunZhangHuOrderPayDTO) {
        return null;
    }

    /**
     * 银行卡三要素校验
     *
     * @param bankcardVerifyDTO
     * @return
     */
    public boolean threeFactorCheck(YunZhangHuBankcardVerifyDTO bankcardVerifyDTO) {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        HttpResponse response = HttpUtil.createPost(threeFactorCheckUrl)
                .body(JSONObject.toJSONString(bankcardVerifyDTO))
                // 设置请求超时时间，单位为毫秒
                .timeout(10000)
                // 设置连接超时时间，单位为毫秒
                .setConnectionTimeout(10000)
                .contentType("application/json").execute();

        JSONObject resObj = JSONObject.parseObject(response.body());
        if (resObj.getString("code").equals("0")) {
            log.error("银行卡三要素成功：{}", response);
            responseTime = DateUtil.date().getTime();
            log.info("银行卡三要素成功：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(bankcardVerifyDTO),
                    requestTime, responseTime, responseTime - requestTime);
            return true;
        } else {
            log.error("参数：{}，银行卡三要素校验异常：{}", JSON.toJSONString(bankcardVerifyDTO), response);
            responseTime = DateUtil.date().getTime();
            log.info("银行卡三要素参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(bankcardVerifyDTO),
                    requestTime, responseTime, responseTime - requestTime);
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    /**
     * 查询电子回单
     *
     * @param receiptFile
     * @return
     */
    public YunZhangHuReceiptFileResponse getEleReceiptFile(YunZhangHuEleReceiptFileDTO receiptFile) {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        try {
            HttpResponse response = HttpUtil.createPost(receiptUrl)
                    .body(JSONObject.toJSONString(receiptFile))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(60000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(60000)
                    .contentType("application/json").execute();

            JSONObject resObj = JSONObject.parseObject(response.body());
            if (resObj.getString("code").equals("0")) {
                YunZhangHuReceiptFileResponse data = JSONObject.parseObject(resObj.getString("data"), YunZhangHuReceiptFileResponse.class);
                log.info("电子回单查询成功：{}", response);
                responseTime = DateUtil.date().getTime();
                log.info("查询电子回单参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(receiptFile),
                        requestTime, responseTime, responseTime - requestTime);
                return data;
            } else {
                log.error("参数：{}，电子回单查询异常：{}", JSON.toJSONString(receiptFile), response);
            }
        } catch (Exception e) {
            log.error("参数：{}，电子回单查询异常：{}", JSON.toJSONString(receiptFile), e.getMessage());
            throw new RuntimeException(e);
        }
        responseTime = DateUtil.date().getTime();
        log.info("查询电子回单参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(receiptFile),
                requestTime, responseTime, responseTime - requestTime);
        return null;
    }


    /**
     * 获取协议预览URL
     *
     * @return
     */
    public ApiUserSignContractResponse getUserSignContract() {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        HttpResponse response = HttpUtil.createPost(protocolPreviewUrl)
                // 设置请求超时时间，单位为毫秒
                .timeout(10000)
                // 设置连接超时时间，单位为毫秒
                .setConnectionTimeout(10000)
                .contentType("application/json").execute();
        JSONObject resObj = JSONObject.parseObject(response.body());
        if (resObj.getString("code").equals("0")) {
            ApiUserSignContractResponse data = JSONObject.parseObject(resObj.getString("data"), ApiUserSignContractResponse.class);
            log.info("获取协议预览成功：{}", response);
            responseTime = DateUtil.date().getTime();
            log.info("获取协议预览成功,请求时间：{}，响应时间：{}，耗时：{}",
                    requestTime, responseTime, responseTime - requestTime);
            return data;
        } else {
            log.error("获取协议预览异常：{}", response);
        }
        responseTime = DateUtil.date().getTime();
        log.info("获取协议预览成功,请求时间：{}，响应时间：{}，耗时：{}",
                requestTime, responseTime, responseTime - requestTime);
        return null;
    }

    /**
     * 用户签约
     *
     * @return
     */
    public YunZhangHuUserSignVO signAContract(YunZhangHuUserSignDTO userSignDTO) {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        HttpResponse response = HttpUtil.createPost(signAContractUrl)
                // 设置请求超时时间，单位为毫秒
                .timeout(10000)
                // 设置连接超时时间，单位为毫秒
                .setConnectionTimeout(10000)
                .body(JSONObject.toJSONString(userSignDTO))
                .contentType("application/json").execute();

        JSONObject resObj = JSONObject.parseObject(response.body());
        YunZhangHuUserSignVO data = JSONObject.parseObject(resObj.getString("data"), YunZhangHuUserSignVO.class);
        if (resObj.getString("code").equals("0")) {
            log.info("用户签约成功：{}", response);
            responseTime = DateUtil.date().getTime();
            log.info("用户签约成功参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(userSignDTO),
                    requestTime, responseTime, responseTime - requestTime);
        } else {
            log.error("参数：{}，用户签约异常：{}", JSON.toJSONString(userSignDTO), response);
        }
        responseTime = DateUtil.date().getTime();
        log.info("用户签约成功参数：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(userSignDTO),
                requestTime, responseTime, responseTime - requestTime);
        return data;
    }

    /**
     * 订单查询
     *
     * @return
     */
    public GetOrderResponse getOrderInfo(YunZhangHuGetOrderDTO getOrderInfo, WithdrawalsDetail withdrawalsDetail) {
        long requestTime = DateUtil.date().getTime();
        long responseTime;
        HttpResponse response = HttpUtil.createPost(orderInfoUrl)
                // 设置请求超时时间，单位为毫秒
                .timeout(10000)
                // 设置连接超时时间，单位为毫秒
                .setConnectionTimeout(10000)
                .body(JSONObject.toJSONString(getOrderInfo))
                .contentType("application/json").execute();

        JSONObject resObj = JSONObject.parseObject(response.body());
        GetOrderResponse data = null;
        if (resObj.getString("code").equals("0")) {
            data = JSONObject.parseObject(resObj.getString("data"), GetOrderResponse.class);
            log.info("查询订单信息成功：{}", resObj.getString("data"));
        } else {
            log.error("参数：{} 查询订单信息失败：{}", getOrderInfo, response);
            AccountInfo accountInfo = accountInfoMapper.selectById(withdrawalsDetail.getAccountId());
            WithdrawalsDetailDTO withDetDTO = new WithdrawalsDetailDTO();
            withDetDTO.setReceivedAmount(withdrawalsDetail.getReceivedAmount());
            withDetDTO.setCurrency(accountInfo.getCurrency());
            withDetDTO.setServiceProviderId(accountInfo.getEntId());
            String busTradeNo = getOrderInfo.getBusTradeNo();
            String statusMessage = "订单不存在";
            withdrawalCommonServiceImpl.yzhResponseFailHandle(withDetDTO, busTradeNo, statusMessage);
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        responseTime = DateUtil.date().getTime();
        log.info("查询订单信息成功：{},请求时间：{}，响应时间：{}，耗时：{}", JSON.toJSONString(data),
                requestTime, responseTime, responseTime - requestTime);
        return data;
    }
}
