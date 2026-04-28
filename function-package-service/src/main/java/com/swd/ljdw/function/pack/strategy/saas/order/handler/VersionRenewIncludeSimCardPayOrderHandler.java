package com.swd.ljdw.function.pack.strategy.saas.order.handler;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.order.BasePayOrderVO;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderStrategy;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
public class VersionRenewIncludeSimCardPayOrderHandler implements SaasOrderStrategy {

    @Autowired
    private ThreadPoolTaskExecutor commonAsyncExecutor;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private SaasOrderCommonService saasOrderCommonService;
    @Autowired
    private SimCardsService simCardsService;
    @Autowired
    private CarService carService;
    @Autowired
    private VersionService versionService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType();
    }

    @Override
    public BasePayOrderVO createOrder(BasePayOrderDTO payOrderDTO, VersionRelationDTO versionRelationDTO, TokenUser tokenUser, List<SaasCarBatchProcess> importProcessList) {
        Version version = versionService.getById(payOrderDTO.getVersionId());
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 初始化订单
        SaasOrder saasOrder = saasOrderCommonService.initOrder(payOrderDTO, tokenUser,  version);
        String busTradeNo = saasOrder.getBusTradeNo();
        // SIM卡和对应费用
        Map<String, BigDecimal> iccIdAndCardFeeMap = new HashMap<>();
        // 版本续订（含SIM卡续费）订单总金额 = 版本续订金额 + 续费SIM卡金额
        BigDecimal orderTotalAmount = BigDecimal.ZERO;
        BigDecimal agentPrice = versionRelationDTO.getVersionAgentConfigDetail().getAgentPrice();
        int deviceCount = importProcessList.size();
        // 版本续订费用
        BigDecimal renewVersionAmount = agentPrice.multiply(new BigDecimal(deviceCount));
        log.info("版本续订（含SIM卡续费）创建订单，版本续订金额：{}", renewVersionAmount);
        orderTotalAmount = orderTotalAmount.add(renewVersionAmount);
        // 同时续费SIM卡，计算卡费用
        if (Objects.equals(payOrderDTO.getRenewSimCard(), YesOrNoConstant.YES)) {
            List<String> imeiList = importProcessList.stream().map(SaasCarBatchProcess::getImei).collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getByImeis(imeiList);
            List<String> iccIdList = carDtoList.stream().map(CarDto::getIccid).filter(Objects::nonNull).collect(Collectors.toList());
            log.info("版本续订（含SIM卡续费）创建订单，实际操作的imei数量={}，实际操作的iccId数量={}", imeiList.size(), iccIdList.size());
            if (CollUtil.isNotEmpty(iccIdList)) {
                // 调用cmp卡平台计算卡费用接口
                List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
                BigDecimal renewCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                log.info("版本续订（含SIM卡续费）创建订单，续费SIM卡金额：{}", renewCardAmount);
                orderTotalAmount = orderTotalAmount.add(renewCardAmount);
                iccIdAndCardFeeMap = cardFeeVOS.stream().collect(Collectors.toMap(CardFeeVO::getIccId, CardFeeVO::getCardFee));
            }
        }
        // 添加订单车辆批次
        saasOrderCommonService.createOrderCarBatch(versionRelationDTO.getVersionAgentConfigDetail().getAgentPrice(),
                importProcessList, iccIdAndCardFeeMap);
        // 记录版本日志
        saasOrderCommonService.saveOrderVersionLog(versionRelationDTO, saasOrder.getOrderId());
        // 记录版本代理日志
        CompletableFuture.runAsync(() ->
                saasOrderCommonService.saveVersionAgentConfigLog(versionRelationDTO, saasOrder), commonAsyncExecutor
        );
        log.info("用户 {} 生成 {} 类型订单 {} 成功", tokenUser.getUserId(), SaasOrderConstant.OperateType.getDescByType(payOrderDTO.getOperateType()), busTradeNo);
        mqProducer.sendDelayAny(RocketMQConstant.TOPIC_SAAS_ORDER_EXPIRE, busTradeNo, SaasOrderConstant.DEFAULT_ORDER_DELAY);
        log.info("订单 {} 成功往mq发送数据", busTradeNo);

        return BasePayOrderVO.builder()
                .busTradeNo(busTradeNo)
                .orderId(saasOrder.getOrderId())
                .totalAmount(orderTotalAmount)
                .build();
    }

}
