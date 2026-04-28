package com.swd.ljdw.function.pack.strategy.saas.pay;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * @author zcone
 */
@Slf4j
@Component
public class SaasPaymentStrategyFactory {

    @Autowired
    private List<SaasPaymentStrategy> saasPaymentStrategyList;

    /**
     * 支付策略
     * 通过{@link SaasPaymentStrategyFactory#init()}初始化
     */
    private static Map<Integer, SaasPaymentStrategy> saasPaymentStrategyMap;

    @PostConstruct
    private void init() {
        initSaasPaymentStrategyMap();
    }

    private void initSaasPaymentStrategyMap() {
        if (CollectionUtils.isEmpty(saasPaymentStrategyList)) {
            saasPaymentStrategyMap = Collections.emptyMap();
            return;
        }

        Map<Integer, SaasPaymentStrategy> tempMap = new HashMap<>(saasPaymentStrategyList.size());
        for (SaasPaymentStrategy saasPaymentStrategy : saasPaymentStrategyList) {
            Integer payType = saasPaymentStrategy.getPayType();
            SaasPaymentStrategy usedSaasPaymentStrategy = tempMap.putIfAbsent(payType, saasPaymentStrategy);
            if (Objects.nonNull(usedSaasPaymentStrategy)) {
                log.info("支付类型{}处理器存在不同支付策略：已注册{}", payType, usedSaasPaymentStrategy);
            }
        }
        saasPaymentStrategyMap = Collections.unmodifiableMap(tempMap);
    }

    public static SaasPaymentStrategy getSaasPaymentStrategy(Integer payType) {
        return saasPaymentStrategyMap.get(payType);
    }

}
