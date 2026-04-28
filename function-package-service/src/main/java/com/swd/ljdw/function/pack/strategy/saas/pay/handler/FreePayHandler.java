package com.swd.ljdw.function.pack.strategy.saas.pay.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * 免支付
 * @author zcone
 */
@Slf4j
@Component
public class FreePayHandler implements SaasPaymentStrategy {

    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasPaymentService saasPaymentService;

    @Override
    public Integer getPayType() {
        return PayTypeConstant.PayTypeEnum.FREE.getPayType();
    }

    @Override
    public void verifyOrder(SaasOrder saasOrder, TokenUser tokenUser) {
        if (Objects.isNull(saasOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
    public BasePaymentVO pay(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser) {
        // 校验是否存在支付，如没有则新增
        SaasPayment saasPayment = verifyPaymentOrSave(saasOrder, tokenUser);
        // 更新支付状态和订单状态
        updatePaymentAndOrderStatus(saasOrder, saasPayment);
        // 发货，分账（差价）
        saasPaymentService.asyncShip(saasOrder.getBusTradeNo());
        BasePaymentVO paymentVO = new BasePaymentVO();
        paymentVO.setOutTradeNo(saasPayment.getOutTradeNo());
        return paymentVO;
    }

    private SaasPayment verifyPaymentOrSave(SaasOrder saasOrder, TokenUser tokenUser) {
        // 免支付只有swd 超管才能使用
        if (!tokenUser.getRoleId().equals(RoleConstant.Role.TOB_SWD_SUPER_ADMIN.getRoleId())){
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Date utcDate = DateTimeUtil.getUTCDate();
        SaasPayment saasPayment;
        Long payId = saasOrder.getPayId();
        if (Objects.nonNull(payId)) {
            LambdaQueryWrapper<SaasPayment> paymentQuery = new LambdaQueryWrapper<>();
            paymentQuery.eq(SaasPayment::getPayId, payId);
            saasPayment = saasPaymentService.getOne(paymentQuery);
            if (Objects.equals(saasPayment.getStatus(), PayStatusConstant.PAY_YES)) {
                throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
            }
        } else {
            saasPayment = SaasPayment.builder()
                    // 免支付方式，商户号和流水号为""
                    .outTradeNo("")
                    .tradeNo("")
                    .type(getPayType())
                    .amount(saasOrder.getAmount())
                    .status(PayStatusConstant.PAY_WAIT)
                    .payTime(utcDate)
                    .build();
            saasPaymentService.save(saasPayment);
            // 更新订单支付id
            LambdaUpdateWrapper<SaasOrder> orderUpdate = Wrappers.lambdaUpdate(SaasOrder.class)
                    .set(SaasOrder::getPayId, saasPayment.getPayId())
                    .eq(SaasOrder::getOrderId, saasOrder.getOrderId());
            saasOrderService.update(orderUpdate);
        }
        return saasPayment;
    }

    private void updatePaymentAndOrderStatus(SaasOrder saasOrder, SaasPayment saasPayment) {
        // 更新支付记录状态
        LambdaUpdateWrapper<SaasPayment> paymentUpdate = Wrappers.lambdaUpdate(SaasPayment.class)
                .set(SaasPayment::getStatus, PayStatusConstant.PAY_YES)
                .set(SaasPayment::getPayTime, DateTimeUtil.getUTCDate())
                .eq(SaasPayment::getPayId, saasPayment.getPayId());
        saasPaymentService.update(paymentUpdate);
        // 更新服务商订单状态
        LambdaUpdateWrapper<SaasOrder> orderUpdate = Wrappers.lambdaUpdate(SaasOrder.class)
                .set(SaasOrder::getStatus, SaasOrderConstant.OrderStatus.PAID_NOT_SHIPPED.getOrderStatus())
                .eq(SaasOrder::getOrderId, saasOrder.getOrderId());
        saasOrderService.update(orderUpdate);
    }

}
