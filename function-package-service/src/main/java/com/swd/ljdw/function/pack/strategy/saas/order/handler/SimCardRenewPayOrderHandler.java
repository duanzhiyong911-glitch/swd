package com.swd.ljdw.function.pack.strategy.saas.order.handler;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.vo.order.BasePayOrderVO;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.saas.order.SaasOrderStrategy;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zcone
 */
@Slf4j
@Component
public class SimCardRenewPayOrderHandler implements SaasOrderStrategy {

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private SaasOrderCommonService saasOrderCommonService;
    @Autowired
    private SimCardsService simCardsService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType();
    }

    @Override
    public BasePayOrderVO createOrder(BasePayOrderDTO payOrderDTO, VersionRelationDTO versionRelationDTO, TokenUser tokenUser, List<SaasCarBatchProcess> importProcessList) {
        String iccId = importProcessList.get(0).getIccid();
        List<String> iccIds = new ArrayList<>();
        iccIds.add(iccId);
        List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIds);
        if (CollUtil.isEmpty(cardFeeVOS)) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        BigDecimal renewCardAmount = cardFeeVOS.get(0).getCardFee();
        payOrderDTO.setAmount(String.valueOf(renewCardAmount));
        Map<String, BigDecimal> iccIdAndCardFeeMap = new HashMap<>();
        iccIdAndCardFeeMap.put(iccId, renewCardAmount);
        // 初始化订单
        SaasOrder saasOrder = saasOrderCommonService.initOrder(payOrderDTO, tokenUser, null);
        String busTradeNo = saasOrder.getBusTradeNo();
        // 添加订单车辆批次
        saasOrderCommonService.createOrderCarBatch(BigDecimal.ZERO, importProcessList, iccIdAndCardFeeMap);
        log.info("用户 {} 生成 {} 类型订单 {} 成功", tokenUser.getUserId(), SaasOrderConstant.OperateType.getDescByType(payOrderDTO.getOperateType()), busTradeNo);
        mqProducer.sendDelayAny(RocketMQConstant.TOPIC_SAAS_ORDER_EXPIRE, busTradeNo, SaasOrderConstant.DEFAULT_ORDER_DELAY);
        log.info("订单 {} 成功往mq发送数据", busTradeNo);

        BasePayOrderVO payOrderVO = new BasePayOrderVO();
        payOrderVO.setOrderId(saasOrder.getOrderId());
        payOrderVO.setBusTradeNo(busTradeNo);
        payOrderVO.setTotalAmount(renewCardAmount);
        // 现在默认1年，待需求迭代
        payOrderVO.setSimCardRenewDuration(1);
        return payOrderVO;
    }

}
