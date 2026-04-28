package com.swd.ljdw.function.pack.strategy.saas.pay.common;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.enums.PlatformTypeEnum;
import com.swd.ljdw.function.pack.enums.TradeTypeEnum;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.service.feign.PayCenterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasPaymentCommonServiceImpl implements SaasPaymentCommonService {

    @Autowired
    private SaasPaymentService saasPaymentService;
    @Autowired
    private PayCenterService payCenterService;

    @Override
    public PayCenterResult callPay(String describe, String totalAmount, Integer payType) {
        log.info("Saas发起native支付请求,支付端：{}", PayTypeConstant.PayTypeEnum.getDescByPayType(payType));
        String payCenterPayType = PayTypeConstant.PayTypeConvertor.getPayCenterPayType(payType);
        PayCenterResult result = payCenterService.getPayCode(describe, totalAmount, payCenterPayType,
                TradeTypeEnum.NATIVE.getTradeType(), null, PlatformTypeEnum.SAAS.getPlatformType());
        log.info("请求结果：{}", result);
        return result;
    }

    @Override
    public PayCenterResult queryPayStatusToPayCenter(String outTradeNo) {
        log.info("Saas发起查询订单请求");
        PayCenterResult result = payCenterService.queryOrder(outTradeNo);
        log.info("请求结果：{}", result);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaasPayment savePayment(BigDecimal amount, Integer payType, String outTradeNo) {
        Date date = DateTimeUtil.getUTCDate();
        SaasPayment saasPayment = SaasPayment.builder()
                .outTradeNo(outTradeNo)
                .type(payType)
                .amount(amount)
                .status(PayStatusConstant.PAY_WAIT)
                .createTime(date)
                .updateTime(date)
                .build();
        saasPaymentService.save(saasPayment);
        return saasPayment;
    }


}
