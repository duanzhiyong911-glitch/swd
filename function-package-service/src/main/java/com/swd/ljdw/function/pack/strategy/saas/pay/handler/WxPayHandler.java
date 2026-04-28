package com.swd.ljdw.function.pack.strategy.saas.pay.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategy;
import com.swd.ljdw.function.pack.strategy.saas.pay.common.SaasPaymentCommonService;
import com.swd.ljdw.function.pack.util.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 微信支付
 * @author zcone
 */
@Slf4j
@Component
public class WxPayHandler implements SaasPaymentStrategy {

    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasPaymentService saasPaymentService;
    @Autowired
    private SaasPaymentCommonService saasPaymentCommonService;

    @Override
    public Integer getPayType() {
        return PayTypeConstant.PayTypeEnum.WX.getPayType();
    }

    @Override
    public void verifyOrder(SaasOrder saasOrder, TokenUser tokenUser) {
        if (Objects.isNull(saasOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long payId = saasOrder.getPayId();
        if (Objects.nonNull(payId)) {
            LambdaQueryWrapper<SaasPayment> paymentQuery = new LambdaQueryWrapper<>();
            paymentQuery.eq(SaasPayment::getPayId, payId);
            SaasPayment saasPayment = saasPaymentService.getOne(paymentQuery);
            String outTradeNo = saasPayment.getOutTradeNo();
            if (Objects.equals(saasPayment.getStatus(), PayStatusConstant.PAY_YES)) {
                throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
            }
            // 去支付中心查询该订单最新的支付情况
            PayCenterResult payCenterResult = saasPaymentCommonService.queryPayStatusToPayCenter(outTradeNo);
            if (Objects.equals(payCenterResult.getCode(), -1) || Objects.isNull(payCenterResult.getData())) {
                log.info("订单暂未支付成功,订单号:{}", saasOrder.getBusTradeNo());
                return;
            }
            String status = payCenterResult.getData().getStatus();
            // 支付中心订单/支付状态：1.订单中 2.订单成功 3.订单失败 4.支付中 5.支付成功 6.支付失败
            if ("5".equals(status)) {
                throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BasePaymentVO pay(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser) {
        Integer payType = getPayType();
        log.info("调用充值中心,totalAmount={},rechargeType={},用户{}购买{}版本", saasOrder.getAmount(), payType, tokenUser.getUserName(), saasOrder.getVersionName());
        String describe = "购买" + saasOrder.getVersionName();
        // 元转分
        int multiply = NumberUtils.changeY2F(saasOrder.getAmount().doubleValue());
        String totalAmount = String.valueOf(multiply);
        PayCenterResult result = saasPaymentCommonService.callPay(describe, totalAmount, payType);
        if (Objects.equals(result.getCode(), -1)) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        log.info("调用充值中心完成,返回是 {}", result);
        PayCenterResult.DataBean data = result.getData();
        // 新增支付记录
        SaasPayment saasPayment = saasPaymentCommonService.savePayment(saasOrder.getAmount(), payType, data.getOutTradeNo());
        // 更新订单信息
        LambdaUpdateWrapper<SaasOrder> orderUpdate = Wrappers.lambdaUpdate(SaasOrder.class)
                .set(SaasOrder::getPayId, saasPayment.getPayId())
                .eq(SaasOrder::getOrderId, saasOrder.getOrderId());
        saasOrderService.update(orderUpdate);
        log.info("订单号 {} 和商家订单号 {} 绑定成功", saasOrder.getBusTradeNo(), data.getOutTradeNo());
        //返回必要信息
        BasePaymentVO basePaymentVO = new BasePaymentVO();
        basePaymentVO.setOutTradeNo(data.getOutTradeNo());
        basePaymentVO.setPrepayId(data.getPrepayId());
        basePaymentVO.setQrUrl(data.getQrUrl());
        return basePaymentVO;
    }

}
