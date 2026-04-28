package com.swd.ljdw.pay.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.pay.constant.SendNotify;
import com.swd.ljdw.pay.constant.SendStatusEnum;
import com.swd.ljdw.pay.constant.YzhStatus;
import com.swd.ljdw.pay.entity.po.MqSendNotify;
import com.swd.ljdw.pay.entity.po.YunZhangHuOrder;
import com.swd.ljdw.pay.feign.FunctionPackageService;
import com.swd.ljdw.pay.mapper.core.MqMapper;
import com.swd.ljdw.pay.mapper.core.YzhOrderMapper;
import com.swd.ljdw.pay.service.MQProducer;
import com.swd.ljdw.pay.util.DesUtils;
import com.swd.ljdw.pay.util.LogUtil;
import com.swd.ljdw.pay.util.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class YzhMqServiceImpl extends MqServiceImpl {
    @Autowired
    private MqMapper mqMapper;
    @Autowired
    private YzhOrderMapper yzhOrderMapper;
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
    public void sendMessage(String orderId) {
        //消息唯一id
        String correlationData = UUIDUtils.getUUID();
        boolean saveFlag = saveMessage(orderId, correlationData);
        // 如果保存消息成功，才发送消息
        if (saveFlag) {
            //发送mq消息
            log.info("向mq发送消息,消息唯一id为 {}", correlationData);
            mqProducer.sendYZHMsg(orderId);
        }
    }

    @Override
    public String callback(MqSendNotify notify, String orderId) {
        YunZhangHuOrder order = yzhOrderMapper.queryById(orderId);
        //发送的url
//        String url = urlFactory.getUrl(notify.getPlatform());
        //加密前的参数
        Map<String, String> params = new HashMap<>();
        params.put("orderId", notify.getOutTradeNo());
        params.put("sendNotify", notify.getSendNotity().toString());
        params.put("busTradeNo", order.getBusTradeNo());
        params.put("status", order.getStatus());
        params.put("statusDetail", order.getStatusDetail());
        params.put("statusMessage", order.getStatusMessage());
        params.put("statusDetailMessage", order.getStatusDetailMessage());
        params.put("finishedTime", order.getFinishedTime());
        params.put("ref", order.getRef());
        params.put("pay", order.getPay());
        String param = JSON.toJSONString(params);
        //参数加密
        String paramsStr = null;
        try {
            paramsStr = DesUtils.encrypt(param, defaultKey, defaultIv);
        } catch (Exception e) {
            log.info("参数 {} 加密出现异常", param);
            e.printStackTrace();
        }
        //发起请求
//        Map<String, String> after = new HashMap<>();
//        after.put("param", paramsStr);
//        String resultString = HttpUtil.doPostJson(url, JSON.toJSONString(after));
        String resultString = functionPackageService.callback(paramsStr);
        log.info("回调支付中心 {},参数加密前 {},参数加密后 {}, 返回值 {}", param, paramsStr, resultString);
        return resultString;
    }

    private boolean saveMessage(String orderId, String correlationData) {
        YunZhangHuOrder order = yzhOrderMapper.queryById(orderId);
        //获取订单支付状态
        Integer status = Integer.valueOf(order.getStatus());
        String uuid = UUIDUtils.getUUID();
        // 支付成功
        if (YzhStatus.HAVE_PAID_1.equals(order.getStatus())) {
            status = SendNotify.PAY_SUCCESS;
            LogUtil.info("订单：{}====提现成功===",orderId);
        }
        // 失败
        if (YzhStatus.PAY_FAIL_2.equals(order.getStatus())
                || YzhStatus.CANCEL_PAYMENT_15.equals(order.getStatus())) {
            status = SendNotify.PAY_FAIL;
            LogUtil.info("订单：{}====提现失败===",orderId);
        }

        // 退汇
        if (YzhStatus.PAY_FAIL_9.equals(order.getStatus())) {
            status = SendNotify.PAY_REEXCHANGE;
            LogUtil.info("订单：{}====退汇===",orderId);
        }
        // 订单挂起
        if (YzhStatus.HANG_UP_4.equals(order.getStatus())) {
            LogUtil.info("订单：{}====挂起===",orderId);
            return false;
        }


        MqSendNotify sendNotify = MqSendNotify.builder()
                .id(uuid)
                .correlationDataId(correlationData)
                .sendStatus(SendStatusEnum.NOT_SEND.getSendStatus())
                .sendNotity(status)
                .outTradeNo(orderId)
                .createTime(new Date())
                .orderType(Integer.valueOf(order.getPayType()))
                .platform(order.getPlatformId())
                .build();
        mqMapper.saveMessage(sendNotify);
        return true;
    }


}
