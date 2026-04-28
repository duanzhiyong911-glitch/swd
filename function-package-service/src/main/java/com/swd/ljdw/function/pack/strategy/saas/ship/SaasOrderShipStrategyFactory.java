package com.swd.ljdw.function.pack.strategy.saas.ship;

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
public class SaasOrderShipStrategyFactory {

    @Autowired
    private List<SaasOrderShipStrategy> saasOrderShipStrategyList;

    /**
     * 支付策略
     * 通过{@link SaasOrderShipStrategyFactory#init()}初始化
     */
    private static Map<Integer, SaasOrderShipStrategy> saasOrderShipStrategyMap;

    @PostConstruct
    private void init() {
        initSaasOrderShipStrategyMap();
    }

    private void initSaasOrderShipStrategyMap() {
        if (CollectionUtils.isEmpty(saasOrderShipStrategyList)) {
            saasOrderShipStrategyMap = Collections.emptyMap();
            return;
        }

        Map<Integer, SaasOrderShipStrategy> tempMap = new HashMap<>(saasOrderShipStrategyList.size());
        for (SaasOrderShipStrategy saasOrderShipStrategy : saasOrderShipStrategyList) {
            Integer operateType = saasOrderShipStrategy.getOperateType();
            SaasOrderShipStrategy usedSaasOrderShipStrategy = tempMap.putIfAbsent(operateType, saasOrderShipStrategy);
            if (Objects.nonNull(usedSaasOrderShipStrategy)) {
                log.info("订单操作类型{}处理器存在不同发货策略：已注册{}", operateType, usedSaasOrderShipStrategy);
            }
        }
        saasOrderShipStrategyMap = Collections.unmodifiableMap(tempMap);
    }

    public static SaasOrderShipStrategy getSaasOrderShipStrategy(Integer operateType) {
        return saasOrderShipStrategyMap.get(operateType);
    }

}
