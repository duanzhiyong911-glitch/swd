package com.swd.ljdw.function.pack.strategy.saas.order;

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
public class SaasOrderStrategyFactory {

    @Autowired
    private List<SaasOrderStrategy> saasOrderStrategyList;

    /**
     * 订单策略
     * 通过{@link SaasOrderStrategyFactory#init()}初始化
     */
    private static Map<Integer, SaasOrderStrategy> saasOrderStrategyMap;

    @PostConstruct
    private void init() {
        initSaasOrderStrategyMap();
    }

    private void initSaasOrderStrategyMap() {
        if (CollectionUtils.isEmpty(saasOrderStrategyList)) {
            saasOrderStrategyMap = Collections.emptyMap();
            return;
        }

        Map<Integer, SaasOrderStrategy> tempMap = new HashMap<>(saasOrderStrategyList.size());
        for (SaasOrderStrategy saasOrderStrategy : saasOrderStrategyList) {
            Integer operateType = saasOrderStrategy.getOperateType();
            SaasOrderStrategy usedSaasOrderStrategy = tempMap.putIfAbsent(operateType, saasOrderStrategy);
            if (Objects.nonNull(usedSaasOrderStrategy)) {
                log.info("订单操作类型{}处理器存在不同订单策略：已注册{}", operateType, usedSaasOrderStrategy);
            }
        }
        saasOrderStrategyMap = Collections.unmodifiableMap(tempMap);
    }

    public static SaasOrderStrategy getSaasOrderStrategy(Integer operateType) {
        return saasOrderStrategyMap.get(operateType);
    }

}
