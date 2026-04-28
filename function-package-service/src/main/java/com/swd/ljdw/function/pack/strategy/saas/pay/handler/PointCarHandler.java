package com.swd.ljdw.function.pack.strategy.saas.pay.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.user.RemotePointCarService;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarVersion;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetail;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCarDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCardRespDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemoteReduceNumAndRecordLogDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.constant.ProfitSharingConstant;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderCarBatch;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.service.SaasOrderCarBatchService;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.SaasOrderVersionLogService;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategy;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 用户点卡支付
 * @author zcone
 */
@Slf4j
@Component
public class PointCarHandler implements SaasPaymentStrategy {

    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasPaymentService saasPaymentService;
    @Autowired
    private RemotePointCarService remotePointCarService;
    @Autowired
    private SaasOrderVersionLogService saasOrderVersionLogService;
    @Autowired
    private SaasOrderCarBatchService saasOrderCarBatchService;

    @Override
    public Integer getPayType() {
        return PayTypeConstant.PayTypeEnum.USER_POINT.getPayType();
    }

    @Override
    public void verifyOrder(SaasOrder saasOrder, TokenUser tokenUser) {
        if (Objects.isNull(saasOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!SaasOrderConstant.OrderStatus.WAITING.getOrderStatus().equals(saasOrder.getStatus())){
            if (SaasOrderConstant.OrderStatus.CANCELED.getOrderStatus().equals(saasOrder.getStatus())) {
                throw new BaseException(ErrorTranslateCode.ORDER_EXPIRED);
            }
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // TODO 还有一个用户类型的校验，判断这个订单是否是自己的，防止越权
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public BasePaymentVO pay(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser) {
        // 校验是否存在支付，如没有则新增
        SaasPayment saasPayment = verifyPaymentOrSave(saasOrder, tokenUser);
        // 点卡余额扣款，生成收支明细
        optAccountBalanceAndInoutDetail(basePaymentDTO, saasOrder, tokenUser);
        // 更新支付状态和订单状态
        updatePaymentAndOrderStatus(saasOrder, saasPayment);
        // 发货，分账（差价）
        saasPaymentService.asyncShip(saasOrder.getBusTradeNo());
        BasePaymentVO paymentVO = new BasePaymentVO();
        paymentVO.setOutTradeNo(saasPayment.getOutTradeNo());
        return paymentVO;
    }


    public void optAccountBalanceAndInoutDetail(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser) {
        LambdaQueryWrapper<SaasOrderVersionLog> saasOrderVersionLogQuery = new LambdaQueryWrapper<>();
        saasOrderVersionLogQuery.eq(SaasOrderVersionLog::getId, saasOrder.getOrderVersionLogId());
        SaasOrderVersionLog one = saasOrderVersionLogService.getOne(saasOrderVersionLogQuery);
        LambdaQueryWrapper<SaasOrderCarBatch> saasOrderCarBatchQuery = new LambdaQueryWrapper<>();
        saasOrderCarBatchQuery.eq(SaasOrderCarBatch::getCarBatchId, saasOrder.getCarBatchId());
        List<SaasOrderCarBatch> list = saasOrderCarBatchService.list(saasOrderCarBatchQuery);
        RemotePointCarDto remotePointCarDto = new RemotePointCarDto();
        remotePointCarDto.setEntId(tokenUser.getEntId());
        remotePointCarDto.setBusTradeNo(basePaymentDTO.getBusTradeNo());
        remotePointCarDto.setLifetime(one.getLifetime());
        remotePointCarDto.setPay(!VersionConstant.BASE_VERSION_ID.equals(saasOrder.getVersionId()));
        remotePointCarDto.setReduceNum(remotePointCarDto.isPay()?list.size():0);
        remotePointCarDto.setOperateType(saasOrder.getOperateType());
        remotePointCarDto.setOperaEmployeeId(tokenUser.getUserId());

//        remotePointCarService.pay(remotePointCarDto);
        this.doPay(remotePointCarDto);
    }

    private void doPay(RemotePointCarDto remotePointCarDto) {
        if (Objects.isNull(remotePointCarDto.getReduceNum()) ||
                Objects.isNull(remotePointCarDto.getLifetime()) ||
                Objects.isNull(remotePointCarDto.getOperateType()) ||
                Objects.isNull(remotePointCarDto.getEntId())){

            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        JsonResult<RemotePointCardRespDto> pointCardResult = remotePointCarService.getPointCardByEntId(remotePointCarDto.getEntId());
        RemotePointCardRespDto pointCard = Optional.ofNullable(pointCardResult).map(JsonResult::getData).orElse(null);
        if (remotePointCarDto.isPay()){
            if (Objects.isNull(remotePointCarDto.getReduceNum() <= 0)){
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            if (Objects.isNull(pointCard)){
                throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
            }
            if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(remotePointCarDto.getOperateType()) ||
                    SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(remotePointCarDto.getOperateType())){
                if (YesOrNoConstant.YES.equals(remotePointCarDto.getLifetime())){
                    if (Objects.isNull(pointCard.getLifeImportCount()) || pointCard.getLifeImportCount() < remotePointCarDto.getReduceNum()){
                        throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
                    }

                } else if (YesOrNoConstant.NO.equals(remotePointCarDto.getLifetime())){
                    if (Objects.isNull(pointCard.getAnnualImportCount()) || pointCard.getAnnualImportCount() < remotePointCarDto.getReduceNum()){
                        throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
                    }
                } else {
                    throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
                }
            } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(remotePointCarDto.getOperateType())){
                if (YesOrNoConstant.YES.equals(remotePointCarDto.getLifetime())){
                    if (Objects.isNull(pointCard.getLifeRenewCardCount()) || pointCard.getLifeRenewCardCount() < remotePointCarDto.getReduceNum()){
                        throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
                    }
                } else if (YesOrNoConstant.NO.equals(remotePointCarDto.getLifetime())){
                    if (Objects.isNull(pointCard.getAnnualRenewCardCount()) || pointCard.getAnnualRenewCardCount() < remotePointCarDto.getReduceNum()){
                        throw new BaseException(ErrorTranslateCode.POINT_CAR_BALANCE_ERROR);
                    }
                } else {
                    throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
                }
            } else {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
        }
        reduceNumAndRecordLog(remotePointCarDto, pointCard);
    }

    private void reduceNumAndRecordLog(RemotePointCarDto remotePointCarDto, RemotePointCardRespDto pointCard) {
        RemoteReduceNumAndRecordLogDto remoteReduceNumAndRecordLogDto = new RemoteReduceNumAndRecordLogDto();
        remoteReduceNumAndRecordLogDto.setRemotePointCarDto(remotePointCarDto);
        remoteReduceNumAndRecordLogDto.setPointCard(pointCard);
        remotePointCarService.reduceNumAndRecordLog(remoteReduceNumAndRecordLogDto);
    }

    private SaasPayment verifyPaymentOrSave(SaasOrder saasOrder, TokenUser tokenUser) {
        // 免支付只有swd 超管才能使用
//        if (!tokenUser.getRoleId().equals(RoleConstant.Role.TOB_SWD_SUPER_ADMIN.getRoleId())){
//            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
        Date utcDate = DateTimeUtil.getUTCDate();
        SaasPayment saasPayment;
        Long payId = saasOrder.getPayId();
        if (Objects.nonNull(payId)) {
            LambdaQueryWrapper<SaasPayment> paymentQuery = new LambdaQueryWrapper<>();
            paymentQuery.eq(SaasPayment::getPayId, payId);
            saasPayment = saasPaymentService.getOne(paymentQuery);
            if (PayStatusConstant.PAY_YES.equals(saasPayment.getStatus())) {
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
