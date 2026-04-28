package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.user.internalTest.RemoteUserInternalTestService;
import com.swd.ljdw.api.pojo.function.pack.RemoteCallbackDTO;
import com.swd.ljdw.base.core.model.MqMsg;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.*;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.dto.profit.SaasOrderProfitDTO;
import com.swd.ljdw.function.pack.entity.dto.profit.VersionAgentConfigProfitDTO;
import com.swd.ljdw.function.pack.entity.po.*;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.entity.vo.order.SaasOrderDetailCarBatchVO;
import com.swd.ljdw.function.pack.entity.vo.order.SaasOrderDetailVO;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.entity.vo.payment.CarBatchRenewVO;
import com.swd.ljdw.function.pack.enums.CurrencyEnum;
import com.swd.ljdw.function.pack.mapper.core.SaasPaymentMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategy;
import com.swd.ljdw.function.pack.strategy.saas.pay.SaasPaymentStrategyFactory;
import com.swd.ljdw.function.pack.strategy.saas.pay.common.SaasPaymentCommonService;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategyFactory;
import com.swd.ljdw.function.pack.util.DesUtils;
import com.swd.ljdw.function.pack.util.NumberUtils;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SaasPaymentServiceImpl extends ServiceImpl<SaasPaymentMapper, SaasPayment> implements SaasPaymentService {

    @Autowired
    private SaasPaymentMapper saasPaymentMapper;
    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private SaasPaymentCommonService saasPaymentCommonService;
    @Autowired
    private SaasOrderVersionLogService saasOrderVersionLogService;
    @Autowired
    private FunctionService functionService;
    @Autowired
    private SaasOrderCarBatchService saasOrderCarBatchService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private VersionAgentConfigLogService versionAgentConfigLogService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private CarService carService;
    @Autowired
    private SimCardsService simCardsService;
    private static final Long MAX_QUERY_TIME = 60L;
    private static final String success = "SUCCESS";
    private static final String fail = "FAIL";
    @Autowired
    private RedissonUtils redissonUtils;

    @Override
    public JsonResult<BasePaymentVO> pay(BasePaymentDTO basePaymentDTO, TokenUser tokenUser) {
        String busTradeNo = basePaymentDTO.getBusTradeNo();
        String lockKey = String.format(RedisConstant.PAY_LOCK, busTradeNo);
        try {
            Boolean lock = redissonUtils.tryLockWithDog(lockKey);
            if (!lock) {
                return JsonResponseUtil.fail(
                        ErrorTranslateCode.REPEAT_PAY_ERROR.getTransCode(),
                        ErrorTranslateCode.REPEAT_PAY_ERROR.getErrorCode(),
                        ErrorTranslateCode.REPEAT_PAY_ERROR.getErrorDesc(),
                        null, null
                );
            }
            // 查询订单
            LambdaQueryWrapper<SaasOrder> orderQuery = new LambdaQueryWrapper<>();
            orderQuery.eq(SaasOrder::getBusTradeNo, busTradeNo);
            SaasOrder saasOrder = saasOrderService.getOne(orderQuery);
            // 按不同支付类型发起支付
            SaasPaymentStrategy paymentStrategy = SaasPaymentStrategyFactory.getSaasPaymentStrategy(basePaymentDTO.getPayType());
            paymentStrategy.verifyOrder(saasOrder, tokenUser);
            List<CarBatchRenewVO> carBatchRenewVOS = renewPayUpdatePre(basePaymentDTO, saasOrder);
            BasePaymentVO pay = paymentStrategy.pay(basePaymentDTO, saasOrder, tokenUser);
            if (!carBatchRenewVOS.isEmpty()){
                pay.setCarBatchRenewVOList(carBatchRenewVOS);
            }
            return JsonResponseUtil.succ(pay);
        }catch (BaseException e){
            throw e;
        } catch (Exception e){
            log.error("支付失败，basePaymentDTO：{}", JSON.toJSONString(basePaymentDTO), e);
        } finally {
            redissonUtils.unlock(lockKey);
        }
        return JsonResponseUtil.fail(
                ErrorTranslateCode.PAY_ERROR.getTransCode(),
                ErrorTranslateCode.PAY_ERROR.getErrorCode(),
                ErrorTranslateCode.PAY_ERROR.getErrorDesc(),
                null, null
        );
    }

    /**
     * 预处理续费订单
     * <p>
     * 当订单操作类型为续费时，该方法会：
     * 1. 更新订单是否同步客户到期时间的标识；
     * 2. 获取当前可续费的车辆信息；
     * 3. 根据订单版本日志计算每辆车新的服务到期时间；
     * 4. 构造并设置车辆批次续费信息到返回对象中。
     *
     * @param basePaymentDTO 支付基础数据传输对象，包含是否同步客户到期时间等信息
     * @param saasOrder      当前处理的SaaS订单信息
     * @return 更新后的支付结果视图对象，包含车辆续费相关信息
     */
    @SuppressWarnings("all")
    private List<CarBatchRenewVO> renewPayUpdatePre(BasePaymentDTO basePaymentDTO,  SaasOrder saasOrder) {
        //如果是续费
        List<CarBatchRenewVO> carBatchRenewVOLists = new ArrayList<>();
        if(saasOrder.getOperateType().equals(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())){
            saasOrder.setIsSyncCustomerExpire(basePaymentDTO.getIsSyncCustomerExpire());
            saasOrderService.updateById(saasOrder);
            //获取当前可以续费的车辆
            SaasOrderDetailVO orderDetail = saasOrderService.getOrderDetail(saasOrder.getOrderId(), saasOrder.getBusTradeNo());
            List<SaasOrderDetailCarBatchVO> carBatchVOList = orderDetail.getCarBatchVOList();
            //获取imei号列表
            List<String> collect = carBatchVOList.stream().map(SaasOrderDetailCarBatchVO::getImei).collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getByImeisForShip(collect);
            //构造新的用户到期时间
            // 获取订单版本日志
            LambdaQueryWrapper<SaasOrderVersionLog> versionLogQuery = Wrappers.lambdaQuery(SaasOrderVersionLog.class)
                    .eq(SaasOrderVersionLog::getId, saasOrder.getOrderVersionLogId());
            SaasOrderVersionLog versionLog = saasOrderVersionLogService.getOne(versionLogQuery);
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            for (CarDto carDto : carDtoList) {
                // 计算车辆续费后的服务到期时间
                String expTime = CarUtils.calServiceTimeForRenew(
                        versionLog.getLifetime(), utcNowTime, carDto.getServiceTime(),
                        versionLog.getStartTime(), versionLog.getEndTime());
                CarBatchRenewVO vo = new CarBatchRenewVO();
                vo.setImei(carDto.getImei());
                vo.setServiceTime(expTime);
                carBatchRenewVOLists.add(vo);
            }
        }
        return carBatchRenewVOLists;
    }


    @Override
    public JsonResult<String> callback(RemoteCallbackDTO callbackDTO) {
        log.info("请求参数{}", callbackDTO.getParam());
        if (StrUtil.isBlank(callbackDTO.getParam())) {
            return JsonResponseUtil.fail(
                    ErrorTranslateCode.PAY_CALLBACK_ERROR.getErrorCode(),
                    ErrorTranslateCode.PAY_CALLBACK_ERROR.getTransCode(),
                    fail,null, null
            );
        }
        //参数解密
        Callback callback = this.decode(callbackDTO.getParam());
        if (callback == null) {
            return JsonResponseUtil.fail(
                    ErrorTranslateCode.PAY_CALLBACK_ERROR.getErrorCode(),
                    ErrorTranslateCode.PAY_CALLBACK_ERROR.getTransCode(),
                    fail,null, null
            );
        }
        //校验实际支付金额和订单金额是否一致
        String busTradeNo = saasPaymentMapper.queryBusTradeNoByOutTradeNo(callback.getOutTradeNo());
        LambdaQueryWrapper<SaasOrder> orderQuery = Wrappers.lambdaQuery(SaasOrder.class)
                .eq(SaasOrder::getBusTradeNo, busTradeNo);
        SaasOrder saasOrder = saasOrderService.getOne(orderQuery);
        int multiply = NumberUtils.changeY2F(saasOrder.getAmount().doubleValue());
        if (!String.valueOf(multiply).equals(callback.getInCome())) {
            log.error("订单号 {} 支付金额 {} 和订单金额 {} 不一致，不发货", busTradeNo, callback.getInCome(), multiply);
            return JsonResponseUtil.succ(success);
        }
        Integer payStatus = SendNotifyConstant.PAY_SUCCESS.equals(callback.getSendNotify()) ? PayStatusConstant.PAY_YES : PayStatusConstant.PAY_FAIL;
        //修改支付信息和订单信息
        this.updatePaymentAndOrderStatus(callback, payStatus, saasOrder.getOrderId());
        //如果是支付失败，直接返回成功
        if (!PayStatusConstant.PAY_YES.equals(payStatus)) {
            log.error("订单号 {} 没有支付成功，无需发货", busTradeNo);
            return JsonResponseUtil.succ(success);
        }
        //进行异步发货
        this.asyncShip(busTradeNo);
        return JsonResponseUtil.succ(success);
    }

    private Callback decode(String param) {
        String secretKey = "seeworld";
        String iv = "54b2d34e";
        JSONObject jsonObject = null;
        try {
            String paramString = DesUtils.decrypt(param, secretKey, iv);
            jsonObject = JSON.parseObject(paramString);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        log.info("解码后的参数 {}", jsonObject);
        String outTradeNo = jsonObject.getString("outTradeNo");
        String sendNotify = jsonObject.getString("sendNotify");
        String tradeNo = jsonObject.getString("tradeNo");
        String inCome = jsonObject.getString("inCome");
        // todo 后续接入stripe
//        String stripeTradeNo = Optional.ofNullable(jsonObject.getString("stripeTradeNo")).orElse("");
//        String stripeAmount = Optional.ofNullable(jsonObject.getString("stripeAmount")).orElse("");
//        String stripeRealAmount = Optional.ofNullable(jsonObject.getString("stripeRealAmount")).orElse("");
//        String stripeCharge = Optional.ofNullable(jsonObject.getString("stripeCharge")).orElse("");
        return Callback.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(tradeNo)
                .sendNotify(sendNotify)
                .inCome(inCome)
//                .stripeTradeNo(stripeTradeNo)
//                .stripeAmount(stripeAmount)
//                .stripeRealAmount(stripeRealAmount)
//                .stripeCharge(stripeCharge)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean checkPayStatus(String busTradeNo) {
        if (StrUtil.isBlank(busTradeNo)) {
            return false;
        }
        Date date = DateTimeUtil.getUTCDate();
        //订单生成后60s内依赖自己平台的支付表判断支付状态，之后都依赖支付中心判断
        LambdaQueryWrapper<SaasOrder> orderQuery = new LambdaQueryWrapper<>();
        orderQuery.eq(SaasOrder::getBusTradeNo, busTradeNo);
        SaasOrder saasOrder = saasOrderService.getOne(orderQuery);
        if (Objects.isNull(saasOrder)) {
            return false;
        }
        long second = DateUtil.between(saasOrder.getCreateTime(), date, DateUnit.SECOND, true);
        if (second < MAX_QUERY_TIME) {
            Integer payStatus = this.getPayStatus(busTradeNo);
            if (!PayStatusConstant.PAY_YES.equals(payStatus)) {
                return false;
            }
        } else {
            SaasPayment saasPayment = this.getById(saasOrder.getPayId());
            String outTradeNo = saasPayment.getOutTradeNo();
            PayCenterResult payCenterResult = saasPaymentCommonService.queryPayStatusToPayCenter(outTradeNo);
            if (Objects.equals(payCenterResult.getCode(), -1)) {
                return false;
            }
            //修改支付信息
            //确定状态 支付中心返回的状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
            String status = payCenterResult.getData().getStatus();
            Integer actualPayStatus = null;
            if ("5".equals(status)) {
                actualPayStatus = PayStatusConstant.PAY_YES;
            } else if ("6".equals(status)) {
                actualPayStatus = PayStatusConstant.PAY_FAIL;
            } else {
                log.info("主动发起支付状态查询，订单号 {} 暂时无法同步到支付状态", outTradeNo);
                payCenterResult.setCode(-1);
                return false;
            }
            String tradeNo = payCenterResult.getData().getTradeNo();
            Callback callback = Callback.builder()
                    .tradeNo(tradeNo)
                    .outTradeNo(outTradeNo)
                    .build();
            updatePaymentAndOrderStatus(callback, actualPayStatus, saasOrder.getOrderId());
            log.info("主动发起支付状态查询，订单号 {} 同步到支付状态，状态为 {}", outTradeNo, Objects.equals(actualPayStatus, PayStatusConstant.PAY_YES) ? "支付成功" : "支付失败");
            // 发货
            asyncShip(busTradeNo);
        }
        return true;
    }

    public void updatePaymentAndOrderStatus(Callback callback, Integer payStatus, Long orderId) {
        this.updatePayment(callback, payStatus);
        saasOrderService.updateOrderStatus(orderId, SaasOrderConstant.OrderStatus.PAID_NOT_SHIPPED.getOrderStatus(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayment(Callback callback, Integer payStatus) {
        LambdaQueryWrapper<SaasPayment> orderQuery = new LambdaQueryWrapper<>();
        orderQuery.eq(SaasPayment::getOutTradeNo, callback.getOutTradeNo());
        SaasPayment saasPayment = this.getOne(orderQuery);
        if (saasPayment == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //如果支付信息是支付成功或者支付失败，则直接返回
        if (PayStatusConstant.PAY_YES.equals(saasPayment.getStatus())
                || PayStatusConstant.PAY_FAIL.equals(saasPayment.getStatus())) {
            return;
        }
        LambdaUpdateWrapper<SaasPayment> paymentUpdate = new LambdaUpdateWrapper<>();
        paymentUpdate.set(SaasPayment::getTradeNo, callback.getTradeNo());
        paymentUpdate.set(SaasPayment::getStatus, payStatus);
        paymentUpdate.set(SaasPayment::getPayTime, DateTimeUtil.getUTCDate());
        paymentUpdate.eq(SaasPayment::getOutTradeNo, saasPayment.getOutTradeNo());
        paymentUpdate.eq(SaasPayment::getStatus, saasPayment.getStatus());
        boolean alter = this.update(paymentUpdate);
        if (!alter) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
        }
        log.info("支付单号{}支付状态修改成功，状态改为{}", callback.getOutTradeNo(), payStatus == 1 ? "支付成功" : "支付失败");
    }


    @Override
    public void asyncShip(String busTradeNo) {
        // 需要可靠性消费，重试三次
        for (int i = 0; i < 3; i++) {
            MqMsg<String> msg = new MqMsg<>(RocketMQConstant.TOPIC_SHIP_MESSAGE, null, busTradeNo);
            try {
                SendResult send = mqProducer.send(RocketMQConstant.TOPIC_SHIP_MESSAGE, JSON.toJSONString(msg));
                SendStatus sendStatus = send.getSendStatus();
                log.info("订单号{}发货状态为{}", busTradeNo, sendStatus);
                if (SendStatus.SEND_OK.equals(sendStatus)){
                    return;
                }
            } catch (Exception e){
                log.error("订单号{}同步发货失败", busTradeNo, e);
            }
        }
        // 三次都发送失败，则让seata回滚数据
        throw new BaseException(ErrorTranslateCode.PAY_ERROR);
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void ship(String busTradeNo, SaasOrder saasOrder) throws Exception {
        // 发货
        optShip(saasOrder);
        log.info("订单号 {} 功能发货结束，开始修改订单信息", busTradeNo);
        saasOrderService.updateOrderStatus(saasOrder.getOrderId(), SaasOrderConstant.OrderStatus.FINISHED.getOrderStatus(), IsShipConstant.YES_SHIP);
        log.info("订单号 {} 修改订单信息完成", busTradeNo);
        if (!PayTypeConstant.USER_POINT.equals(saasOrder.getPayType())){
            // 分账（差价）
            profit(saasOrder);
        }
        log.info("订单号 {} 结束发货", busTradeNo);
    }

    private void optShip(SaasOrder saasOrder) {
        // 获取订单版本日志
        LambdaQueryWrapper<SaasOrderVersionLog> versionLogQuery = Wrappers.lambdaQuery(SaasOrderVersionLog.class)
                .eq(SaasOrderVersionLog::getId, saasOrder.getOrderVersionLogId());
        SaasOrderVersionLog versionLog = saasOrderVersionLogService.getOne(versionLogQuery);

        // 获取订单设备批次
        LambdaQueryWrapper<SaasOrderCarBatch> orderCarBatchQuery = Wrappers.lambdaQuery(SaasOrderCarBatch.class)
                .eq(SaasOrderCarBatch::getCarBatchId, saasOrder.getCarBatchId());
        List<SaasOrderCarBatch> carBatchList = saasOrderCarBatchService.list(orderCarBatchQuery);
        List<String> orderImeiList = carBatchList.stream().map(SaasOrderCarBatch::getImei).collect(Collectors.toList());

        // 获取订单版本日志包含的功能id列表
        String funcIdList = versionLog.getFuncIdList();
        List<Long> funcIds = Arrays.stream(funcIdList.split(StrPool.COMMA)).map(Long::valueOf).collect(Collectors.toList());
        List<String> funcCodeList = functionService.getFuncCodeListByIds(funcIds);

        // 按不同操作类型发货
        SaasOrderShipStrategy saasOrderShipStrategy = SaasOrderShipStrategyFactory.getSaasOrderShipStrategy(saasOrder.getOperateType());
        saasOrderShipStrategy.ship(orderImeiList, saasOrder, versionLog, funcCodeList);
    }

    @Autowired
    private RemoteUserInternalTestService remoteUserInternalTestService;

    private void profit(SaasOrder saasOrder) {
        // sim卡续费不走分账逻辑
        if (SaasOrderConstant.OperateType.SIM_CARD_RENEW.getOperateType().equals(saasOrder.getOperateType())) {
            return;
        }
        // 免支付不走分账逻辑
        SaasPayment payment = this.getById(saasOrder.getPayId());
        if (PayTypeConstant.PayTypeEnum.FREE.getPayType().equals(payment.getType())) {
            return;
        }
        SaasOrderProfitDTO orderProfitDTO = buildMqMessage(saasOrder);
        //内部测试接口：直接分账
//        remoteUserInternalTestService.testOrderProfit(JSON.toJSONString(orderProfitDTO));

        mqProducer.send(RocketMQConstant.TOPIC_SAAS_ORDER_PROFIT, JSON.toJSONString(orderProfitDTO));
    }

    private SaasOrderProfitDTO buildMqMessage(SaasOrder saasOrder) {
        Long payParentId = saasOrder.getPayParentId();
        List<EnterpriseDTO> enterpriseDTOList = enterpriseService.getParentEntListById(payParentId);
        // 跳过操作客户
        enterpriseDTOList = enterpriseDTOList.stream()
                .filter(ent -> !Objects.equals(payParentId, ent.getEntId()))
                .collect(Collectors.toList());
        SaasOrderProfitDTO orderProfitDTO = new SaasOrderProfitDTO();
        int level = 0;
        if (CollUtil.isNotEmpty(enterpriseDTOList)) {
            List<Long> entIds = enterpriseDTOList.stream()
                    .sorted(Comparator.comparing(EnterpriseDTO::getEntLevel))
                    .map(EnterpriseDTO::getEntId)
                    .collect(Collectors.toList());

            for (Long entId : entIds) {
                level++;
                if (level > 3) {
                    break; // 终止循环
                }
                LambdaQueryWrapper<VersionAgentConfigLog> agentConfigLogQuery = Wrappers.lambdaQuery(VersionAgentConfigLog.class)
                        .eq(VersionAgentConfigLog::getEntId, entId)
                        .eq(VersionAgentConfigLog::getOrderId, saasOrder.getOrderId());
                VersionAgentConfigLog versionAgentConfigLog = versionAgentConfigLogService.getOne(agentConfigLogQuery);
                VersionAgentConfigProfitDTO profitDTO = new VersionAgentConfigProfitDTO();
                profitDTO.setAgentConfigId(versionAgentConfigLog.getVersionAgentConfigId());
                profitDTO.setEntId(versionAgentConfigLog.getEntId());
                profitDTO.setAgentPrice(versionAgentConfigLog.getAgentPrice());
                if (level == 1) {
                    orderProfitDTO.setLevelOne(profitDTO);
                } else if (level == 2) {
                    orderProfitDTO.setLevelTwo(profitDTO);
                } else if (level == 3) {
                    orderProfitDTO.setLevelThree(profitDTO);
                }
            }
        }
        LambdaQueryWrapper<SaasPayment> paymentQuery = Wrappers.lambdaQuery(SaasPayment.class)
                .eq(SaasPayment::getPayId, saasOrder.getPayId());
        SaasPayment saasPayment = this.getOne(paymentQuery);
        LambdaQueryWrapper<SaasOrderVersionLog> orderVersionLogQuery = Wrappers.lambdaQuery(SaasOrderVersionLog.class)
                .eq(SaasOrderVersionLog::getId, saasOrder.getOrderVersionLogId());
        SaasOrderVersionLog orderVersionLog = saasOrderVersionLogService.getOne(orderVersionLogQuery);
        orderProfitDTO.setOrderId(saasOrder.getOrderId());
        orderProfitDTO.setBusTradeNo(saasOrder.getBusTradeNo());
        orderProfitDTO.setCurrency(Objects.equals(saasPayment.getType(), PayTypeConstant.STRIPE) ? CurrencyEnum.USD.getCurrency() : CurrencyEnum.CNY.getCurrency());
        // 版本续订（含sim卡续费）类型的，分账时的订单金额不含SIM卡续费部分
        // todo 待优化，重新查一遍可能会有数据一致性问题
        BigDecimal profitAmount = saasOrder.getAmount();
        if (Objects.equals(saasOrder.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType())) {
            LambdaQueryWrapper<SaasOrderCarBatch> orderCarBatchQuery = Wrappers.lambdaQuery(SaasOrderCarBatch.class)
                    .eq(SaasOrderCarBatch::getCarBatchId, saasOrder.getCarBatchId());
            List<SaasOrderCarBatch> carBatchList = saasOrderCarBatchService.list(orderCarBatchQuery);
            List<Long> orderCarIds = carBatchList.stream().map(SaasOrderCarBatch::getCarId).collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getBaseByCarIds(orderCarIds);
            List<String> renewSimCardIccIdList = carDtoList.stream()
                    .map(CarDto::getIccid)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(renewSimCardIccIdList)) {
                List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(renewSimCardIccIdList);
                BigDecimal renewCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);
                profitAmount = profitAmount.subtract(renewCardAmount);
            }
        }
        orderProfitDTO.setAmount(profitAmount);
        orderProfitDTO.setTime(saasPayment.getPayTime());
        orderProfitDTO.setPrimePrice(orderVersionLog.getPrimePrice());
        orderProfitDTO.setCarBatchId(saasOrder.getCarBatchId());
        return orderProfitDTO;
    }

    @Override
    public Integer getPayStatus(String busTradeNo) {
        return saasPaymentMapper.getPayStatus(busTradeNo);
    }

}
