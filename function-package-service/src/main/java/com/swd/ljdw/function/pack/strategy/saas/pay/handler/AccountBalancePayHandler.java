package com.swd.ljdw.function.pack.strategy.saas.pay.handler;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetail;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.ProfitSharingConstant;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.service.feign.AccountInfoService;
import com.swd.ljdw.function.pack.service.feign.AccountInoutDetailService;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategy;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * 平台余额扣款
 * @author zcone
 */
@Slf4j
@Component
public class AccountBalancePayHandler implements SaasPaymentStrategy {

    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasPaymentService saasPaymentService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private AccountInfoService accountInfoService;
    @Autowired
    private AccountInoutDetailService accountInoutDetailService;

    @Override
    public Integer getPayType() {
        return PayTypeConstant.PayTypeEnum.ACCOUNT_BALANCE.getPayType();
    }

    @Override
    public void verifyOrder(SaasOrder saasOrder, TokenUser tokenUser) {
        if (Objects.isNull(saasOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BasePaymentVO pay(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser) {
        // 校验是否存在支付，如没有则新增
        SaasPayment saasPayment = verifyPaymentOrSave(saasOrder, tokenUser);
        // 账户余额扣款，生成收支明细
        optAccountBalanceAndInoutDetail(basePaymentDTO, saasOrder, saasPayment, tokenUser);
        // 更新支付状态和订单状态
        updatePaymentAndOrderStatus(saasOrder, saasPayment);
        // 发货，分账（差价）
        saasPaymentService.asyncShip(saasOrder.getBusTradeNo());
        BasePaymentVO paymentVO = new BasePaymentVO();
        paymentVO.setOutTradeNo(saasPayment.getOutTradeNo());
        return paymentVO;
    }

    private SaasPayment verifyPaymentOrSave(SaasOrder saasOrder, TokenUser tokenUser) {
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
        }
        String outTradeNo = generateOutTradeNo();
        saasPayment = SaasPayment.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(outTradeNo)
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
        return saasPayment;
    }

    /**
     * 账户余额支付outTradeNo和tradeNo一致
     * 格式与CMP的outTradeNo生成规则一致
     */
    private String generateOutTradeNo() {
        String nowTime = DateTimeUtil.getNowTimeFormat(DatePattern.PURE_DATETIME_PATTERN);
        nowTime = nowTime + System.currentTimeMillis();
        nowTime = "balance" + nowTime.substring(0, 15);
        int random = (int) ((Math.random() * 9 + 1) * 100000);
        return nowTime + random;
    }


    public void optAccountBalanceAndInoutDetail(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, SaasPayment saasPayment, TokenUser tokenUser) {
//        String lockName = RedisConstant.SAAS_ORDER_SHIP_LOCK + tokenUser.getEntId();
//        try {
//            Boolean lock = redissonUtils.tryLockWithDog(lockName);
//            if (!lock) {
//                return;
//            }
        // 获取可用账户
        RemoteAccountInfoDTO availableAccount = accountInfoService.getAvailableAccount(tokenUser.getEntId(), basePaymentDTO.getCurrency());
        if (Objects.isNull(availableAccount)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 校验账户余额
        if (availableAccount.getBalance().compareTo(saasOrder.getAmount()) < 0) {
            log.error("账户余额不足，账户id：{}，账户名称：{}", availableAccount.getId(), availableAccount.getName());
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 生成收支明细
        BigDecimal balance = availableAccount.getBalance().subtract(saasOrder.getAmount());
        RemoteAccountInoutDetail accountInoutDetail = new RemoteAccountInoutDetail();
        accountInoutDetail.setBalance(balance);
        accountInoutDetail.setAmount(saasOrder.getAmount());
        accountInoutDetail.setAccountId(availableAccount.getId());
        accountInoutDetail.setAccountName(availableAccount.getName());
        accountInoutDetail.setBusTradeNo(saasOrder.getBusTradeNo());
        accountInoutDetail.setCurrency(basePaymentDTO.getCurrency());
        accountInoutDetail.setPayId(saasPayment.getPayId());
        accountInoutDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT);
        accountInoutDetail.setTradeType(operateTypeToTradeType(saasOrder.getOperateType()));
        // 生成收支明细并对账户余额进行操作
        RemoteAccountInoutDetailAndMoney inoutDetailAndMoney = new RemoteAccountInoutDetailAndMoney();
        inoutDetailAndMoney.setRemoteAccountInoutDetail(accountInoutDetail);
        inoutDetailAndMoney.setAmount(saasOrder.getAmount());
        inoutDetailAndMoney.setAccountId(availableAccount.getId());
        accountInoutDetailService.generateIncomeDetailsAndMoneyOpt(inoutDetailAndMoney);
//        } catch (Exception e) {
//            log.error("支付异常，账户,收支明细回滚处理...", e);
//            if (e instanceof BaseException){
//                throw e;
//            } else {
//                throw new BaseException(SourceErrorType.SERVICE);
//            }
//        } finally {
//            redissonUtils.unlock(lockName);
//        }
    }

    /**
     * 订单操作类型operateType对应交易类型tradeType
     */
    private Integer operateTypeToTradeType(Integer operateType) {
        Integer tradeType = null;
        if (Objects.equals(operateType, SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType())) {
            tradeType = AccountConstant.TradeTypeEnum.OUT_DEVICE_IMPORT.getTradeType();
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())) {
            tradeType = AccountConstant.TradeTypeEnum.OUT_VERSION_RENEW.getTradeType();
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType())) {
            tradeType = AccountConstant.TradeTypeEnum.OUT_VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getTradeType();
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType())) {
            tradeType = AccountConstant.TradeTypeEnum.OUT_VERSION_UPGRADE.getTradeType();
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType())) {
            tradeType = AccountConstant.TradeTypeEnum.OUT_SIM_CARD_RENEW.getTradeType();
        }
        return tradeType;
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
