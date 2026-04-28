package com.swd.ljdw.function.pack.strategy.pay.context;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.OrderDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentRecordDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PlatformPaymentDTO;
import com.swd.ljdw.function.pack.strategy.pay.OrderStrategy;
import com.swd.ljdw.function.pack.strategy.pay.PaymentRecordStrategy;
import com.swd.ljdw.function.pack.strategy.pay.PaymentStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class PaymentContext {
    /**
     * 生成订单策略
     */
    public static final Map<Integer, OrderStrategy> orderStrategyMap = new HashMap<>();
    /**
     * 生成支付记录策略
     */
    public static final Map<Integer, PaymentRecordStrategy> paymentRecordStrategyMap = new HashMap<>();
    /**
     * 支付策略
     */
    public static final Map<Integer, PaymentStrategy> paymentStrategyMap = new HashMap<>();

    @Autowired
    private List<PaymentRecordStrategy> paymentRecordStrategyList;
    @Autowired
    private List<OrderStrategy> orderStrategyList;
    @Autowired
    private List<PaymentStrategy> paymentStrategyList;

    /**
     * 创建订单
     *
     * @param orderDTO
     * @return
     */
    public JsonResult<Map<String, String>> createOrder(OrderDTO orderDTO) {
        OrderStrategy orderStrategy = orderStrategyMap.get(orderDTO.getPayType());
        if (Objects.isNull(orderStrategy)) {
            log.error("未找到对应创建订单策略！");
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return orderStrategy.createOrder(orderDTO);
    }

    /**
     * 生成支付记录
     *
     * @param paymentDTO
     * @return
     */
    public JsonResult createPaymentRecord(PaymentRecordDTO paymentDTO) {
        PaymentRecordStrategy paymentRecordStrategy = paymentRecordStrategyMap.get(paymentDTO.getPayType());
        if (Objects.isNull(paymentRecordStrategy)) {
            log.error("未找到对应创建支付记录策略！");
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return paymentRecordStrategy.createPaymentRecord(paymentDTO);
    }

    /**
     * 生成支付记录
     *
     * @param paymentDTO
     * @return
     */
    public JsonResult payment(PlatformPaymentDTO paymentDTO) {
        PaymentStrategy paymentStrategy = paymentStrategyMap.get(paymentDTO.getPayType());
        if (Objects.isNull(paymentStrategy)) {
            log.error("未找到对应支付策略！");
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return paymentStrategy.payment(paymentDTO);
    }


    /**
     * 初始化实现策略
     */
    @PostConstruct
    private void initStrategy() {
        // 初始化订单策略
        orderStrategyList.forEach(strategy -> {
            orderStrategyMap.put(strategy.getPayType(), strategy);
        });
        // 初始化生成支付记录策略
        paymentRecordStrategyList.forEach(strategy -> {
            paymentRecordStrategyMap.put(strategy.getPayType(), strategy);
        });
        // 初始化支付策略
        paymentStrategyList.forEach(strategy -> {
            paymentStrategyMap.put(strategy.getPayType(), strategy);
        });
    }
}
