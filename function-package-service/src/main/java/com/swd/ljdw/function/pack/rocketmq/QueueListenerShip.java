package com.swd.ljdw.function.pack.rocketmq;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.model.MqMsg;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.function.pack.constant.IsShipConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import com.swd.ljdw.function.pack.util.StringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * 可靠性，发货消费
 * @author LSY
 * @since 2024/9/6
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SHIP_MESSAGE,
        consumerGroup = RocketMQConstant.GROUP_SHIP_MESSAGE
)
public class QueueListenerShip implements RocketMQListener<MqMsg<String>> {
    @Autowired
    private SaasPaymentService saasPaymentService;
    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private RedisService redisService;

    @Override
    public void onMessage(MqMsg<String> message) {
        String busTradeNo = Optional.ofNullable(message)
                .map(MqMsg::getData)
                .orElse(null);
        if (StringUtil.isBlank(busTradeNo)) {
            return;
        }
        log.info("订单号 {} 开始做发货处理", busTradeNo);
        LambdaQueryWrapper<SaasOrder> orderQuery = new LambdaQueryWrapper<>();
        orderQuery.eq(SaasOrder::getBusTradeNo, busTradeNo);
        SaasOrder saasOrder = saasOrderService.getOne(orderQuery);
        if (Objects.isNull(saasOrder)) {
            log.warn("订单号不存在，发货失败");
            return;
        }
        // 校验订单是否已发货
        if (IsShipConstant.YES_SHIP.equals(saasOrder.getIsShip())) {
            log.warn("订单号 {} 已经发货成功，无需再发货", busTradeNo);
            return;
        }
        Long orderId = saasOrder.getOrderId();
        log.info("订单号 {} 开始上锁", busTradeNo);
        //加锁
        String lockName = busTradeNo;
        Boolean success = true;
        try {
            Boolean flag = redissonUtils.tryLockWithDog(lockName);
            if (!flag) {
                log.warn("订单号 {} 已经发货成功，无需再发货", busTradeNo);
                return;
            }
            saasPaymentService.ship(busTradeNo, saasOrder);
        } catch (BaseException e){
            log.error("订单号 {} 发货出现异常", busTradeNo, e);
            if (YseOrNoConstant.YES.equals(saasOrder.getIsReship())) {
                // 缓存异常发货的单号 30分钟
                redisService.add(RedisConstant.SAAS_ORDER_SHIP_ERROR + busTradeNo, busTradeNo, 1800);
            }
            // 添加补发货标识
            saasOrderService.updateReShip(orderId);
        } catch (Exception e) {
            log.error("订单号 {} 发货出现异常", busTradeNo, e);
            if (YseOrNoConstant.YES.equals(saasOrder.getIsReship())) {
                // 缓存异常发货的单号 30分钟
                redisService.add(RedisConstant.SAAS_ORDER_SHIP_ERROR + busTradeNo, busTradeNo, 1800);
            }
            // 添加补发货标识
            saasOrderService.updateReShip(orderId);
            success = false;
        } finally {
            //释放锁
            redissonUtils.unlock(lockName);
            log.info("订单号 {} 释放锁成功", busTradeNo);
        }
        // 出现异常，进行消息可靠性消费重试；
        if (!success){
            throw new BaseException(AbbreviatedErrorType.BUSINESS_DATA_ERROR);
        }
        log.info("订单号 {} 完成发货处理", busTradeNo);
    }
}
