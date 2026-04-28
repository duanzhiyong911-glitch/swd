package com.swd.ljdw.function.pack.strategy.saas.order.handler;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.order.BasePayOrderVO;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderStrategy;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * @author zcone
 */
@Slf4j
@Component
public class DeviceImportPayOrderHandler implements SaasOrderStrategy {

    @Autowired
    private ThreadPoolTaskExecutor commonAsyncExecutor;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private SaasOrderCommonService saasOrderCommonService;
    @Autowired
    private VersionService versionService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType();
    }

    @Override
    public BasePayOrderVO createOrder(BasePayOrderDTO payOrderDTO, VersionRelationDTO versionRelationDTO, TokenUser tokenUser, List<SaasCarBatchProcess> importProcessList) {
        Version version = versionService.getById(payOrderDTO.getVersionId());
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 初始化订单
        SaasOrder saasOrder = saasOrderCommonService.initOrder(payOrderDTO, tokenUser, version);
        String busTradeNo = saasOrder.getBusTradeNo();
        // 添加订单车辆批次
        saasOrderCommonService.createOrderCarBatch(versionRelationDTO.getVersionAgentConfigDetail().getAgentPrice(),
                importProcessList, Collections.emptyMap());
        // 记录版本日志
        saasOrderCommonService.saveOrderVersionLog(versionRelationDTO, saasOrder.getOrderId());
        // 记录版本代理日志
        CompletableFuture.runAsync(() ->
                saasOrderCommonService.saveVersionAgentConfigLog(versionRelationDTO, saasOrder), commonAsyncExecutor
        );

        log.info("用户 {} 生成 {} 类型订单 {} 成功", tokenUser.getUserId(), SaasOrderConstant.OperateType.getDescByType(payOrderDTO.getOperateType()), busTradeNo);
        mqProducer.sendDelayAny(RocketMQConstant.TOPIC_SAAS_ORDER_EXPIRE, busTradeNo, SaasOrderConstant.DEFAULT_ORDER_DELAY);
        log.info("订单 {} 成功往mq发送数据", busTradeNo);

        BigDecimal agentPrice = versionRelationDTO.getVersionAgentConfigDetail().getAgentPrice();
        int deviceCount = importProcessList.size();
        return BasePayOrderVO.builder()
                .orderId(saasOrder.getOrderId())
                .busTradeNo(busTradeNo)
                .totalAmount(agentPrice.multiply(new BigDecimal(deviceCount)))
                .versionName(versionRelationDTO.getVersion().getVersionName())
                .agentPrice(agentPrice)
                .deviceCount(deviceCount)
                .build();
    }

}
