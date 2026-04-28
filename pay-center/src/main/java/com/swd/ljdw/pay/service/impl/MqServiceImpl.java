package com.swd.ljdw.pay.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.pay.constant.PayStatus;
import com.swd.ljdw.pay.constant.SendNotify;
import com.swd.ljdw.pay.constant.SendStatusEnum;
import com.swd.ljdw.pay.constant.WebPayType;
import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.entity.po.MqSendNotify;
import com.swd.ljdw.pay.feign.FunctionPackageService;
import com.swd.ljdw.pay.mapper.core.MqMapper;
import com.swd.ljdw.pay.service.MQProducer;
import com.swd.ljdw.pay.service.MqService;
import com.swd.ljdw.pay.service.PayService;
import com.swd.ljdw.pay.util.DesUtils;
import com.swd.ljdw.pay.util.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName MqServiceImpl
 * @Author wuyz
 * @Date 2022/11/8 14:37
 **/
@Service
@Slf4j
public class MqServiceImpl implements MqService {

    @Autowired
    private MqMapper mqMapper;
    @Autowired
    private PayService payService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private FunctionPackageService functionPackageService;

    /**
     * 默认加密解密key
     */
    private static final String defaultKey = "seeworld";

    /**
     * 加密解密iv
     */
    private static final String defaultIv = "54b2d34e";

    @Override
    public void sendMessage(String outTradeNo) {
        //消息唯一id
        String correlationData = UUIDUtils.getUUID();
        saveMessage(outTradeNo,correlationData);
        //发送mq消息
        log.info("向mq发送消息,消息唯一id为 {}",correlationData);
        mqProducer.sendNormalMsg(outTradeNo);
    }

    private void saveMessage(String outTradeNo,String correlationData) {
        OrderVO order = payService.queryOrder(outTradeNo);
        //获取订单支付状态
        Integer orderStatus = Integer.valueOf(order.getStatus());
        String uuid = UUIDUtils.getUUID();
        MqSendNotify sendNotify = MqSendNotify.builder()
                .id(uuid)
                .correlationDataId(correlationData)
                .sendStatus(SendStatusEnum.NOT_SEND.getSendStatus())
                .sendNotity(orderStatus.compareTo(Integer.valueOf(PayStatus.PAY_SUCCESS_5)) == 0 ? SendNotify.PAY_SUCCESS : SendNotify.PAY_FAIL)
                .outTradeNo(outTradeNo)
                .createTime(new Date())
                .orderType(Integer.valueOf(order.getPayType()))
                .platform(Integer.valueOf(order.getPlatformId()))
                .build();
        mqMapper.saveMessage(sendNotify);
    }

    @Override
    public MqSendNotify query(String outTradeNo) {
        return mqMapper.query(outTradeNo);
    }

    @Override
    public String callback(MqSendNotify notify,String outTradeNo) {
        OrderVO order = payService.queryOrder(outTradeNo);
        //发送的url
//        String url = urlFactory.getUrl(notify.getPlatform());
        //加密前的参数
        Map<String,String> params = new HashMap<>();
        params.put("outTradeNo",notify.getOutTradeNo());
        params.put("sendNotify",notify.getSendNotity().toString());
        params.put("tradeNo",order.getTradeNo());
        params.put("inCome",order.getIncome());
        if (Objects.equals(order.getPayType(), WebPayType.STRIPE_3)) {
            params.put("stripeTradeNo",String.valueOf(order.getBalanceTradeNo()));
            params.put("stripeAmount",String.valueOf(order.getStripeAmount()));
            params.put("stripeRealAmount",String.valueOf(order.getStripeRealAmount()));
            params.put("stripeCharge",String.valueOf(order.getStripeCharge()));
        }
        String param = JSON.toJSONString(params);
        //参数加密
        String paramsStr = null;
        try {
            paramsStr = DesUtils.encrypt(param,defaultKey,defaultIv);
        } catch (Exception e) {
            log.info("参数 {} 加密出现异常",param);
            e.printStackTrace();
        }
        //发起请求
//        Map<String,String> after = new HashMap<>();
//        after.put("param",paramsStr);
//        String resultString = HttpUtil.doPostJson(url, JSON.toJSONString(after));
        String resultString = functionPackageService.callback(paramsStr);
        log.info("回调支付中心,参数加密前 {},参数加密后 {}, 返回值 {}", param, paramsStr, resultString);
        return resultString;
    }

    @Override
    public void update(MqSendNotify update) {
        mqMapper.update(update);
    }
}
