package com.swd.ljdw.function.pack.strategy.saas.ship.handler;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
public class SimCardRenewOrderShipHandler implements SaasOrderShipStrategy {

    @Autowired
    private CarService carService;
    @Autowired
    private SimCardsService simCardsService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType();
    }

    @Override
    public void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList) {
        List<CarDto> carDtoList = carService.getByImeis(orderImeiList);
        List<String> renewSimCardIccIdList = carDtoList.stream()
                .map(CarDto::getIccid)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(renewSimCardIccIdList)) {
            log.info("SIM卡续费发货，不存在需要续费卡接口的iccId");
            return;
        }
        if (CollUtil.isNotEmpty(renewSimCardIccIdList)) {
            log.info("SIM卡续费发货，调用CMP批量卡续费接口，发起调用的设备iccId={}", renewSimCardIccIdList);
            simCardsService.batchRenewSimCards(renewSimCardIccIdList, saasOrder.getBusTradeNo());
        }
    }


}
