package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetail;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.CarServiceStatusConstant;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.constant.ProfitSharingConstant;
import com.swd.ljdw.function.pack.constant.SystemMessageConstant;
import com.swd.ljdw.function.pack.constant.*;
import com.swd.ljdw.function.pack.convertor.PackageConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessage;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionOverlay;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientStripeDetail;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GeneratePayOrdersDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GetOrderInfoListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GetOrderInfoListVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.PayVO;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.entity.pojo.profit.RechargeOrderProfitSharingDTO;
import com.swd.ljdw.function.pack.entity.pojo.simcard.ClientOrderSimCard;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.enums.PlatformTypeEnum;
import com.swd.ljdw.function.pack.enums.TradeTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderPackageFunctionRuleLogMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.*;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.pay.common.PaymentCommonServiceImpl;
import com.swd.ljdw.function.pack.strategy.pay.strategyImpl.PlatformBalancePaymentRecordStrategyImpl;
import com.swd.ljdw.function.pack.strategy.ship.Ship;
import com.swd.ljdw.function.pack.strategy.ship.ShipFactory;
import com.swd.ljdw.function.pack.util.*;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName ToClientPayServiceImpl
 * @Author wuyz
 * @Date 2022/11/17 10:23
 **/
@Slf4j
@Service
public class ClientPayServiceImpl extends ServiceImpl<ClientPaymentMapper, ClientPayment> implements ClientPayService {

    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private ClientPaymentMapper paymentDao;

    @Autowired
    private ClientOrderMapper orderDao;

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CarService carService;

    @Autowired
    private ThreadPoolTaskExecutor orderShipThreadPool;

//    @Autowired
//    private ToClientUserCarBoundService toClientUserCarBoundService;

    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigService;

    @Autowired
    private ClientPackageService clientPackageService;

    @Autowired
    private FunctionOverlayService functionOverlayService;

    @Autowired
    private ClientOrderPackageLogService clientOrderPackageLogService;

    @Autowired
    private ClientOrderPackageFunctionRuleLogService clientOrderPackageFunctionRuleLogService;

    @Autowired
    private ClientPackageAgentConfigLogService clientPackageAgentConfigLogService;

    @Autowired
    private ClientOrderPackageFunctionRuleLogMapper clientOrderPackageFunctionRuleLogMapper;

//    @Autowired
//    private ServiceProviderService serviceProviderService;

    @Autowired
    private ClientCarServiceService clientCarServiceService;

    @Autowired
    private ClientUserService clientUserService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Autowired
    private ClientStripeDetailService clientStripeDetailService;

    @Autowired
    private IClientServiceProviderOrderService serviceProviderOrderService;

    @Autowired
    @Lazy
    private PaymentCommonServiceImpl wechatPaymentCommonServiceImpl;

    @Autowired
    private AccountInfoService accountInfoService;

    @Autowired
    private AccountInoutDetailService accountInoutDetailService;

    @Autowired
    @Lazy
    private PlatformBalancePaymentRecordStrategyImpl platformBalancePaymentRecordStrategy;

    @Autowired
    @Qualifier("coreTransactionManager")
    DataSourceTransactionManager dataSourceTransactionManager;

    @Autowired
    private ClientOrderServiceImpl orderServiceImpl;

    @Autowired
    ClientSystemMessageService clientSystemMessageService;

    @Autowired
    private ClientOrderSimCardService clientOrderSimCardService;

    @Autowired
    private PayCenterService payCenterService;

    @Autowired
    private EnterpriseService enterpriseService;


    private static final String orderLockKey = "shipOrder.lock.";

    private static final Long MAX_QUERY_TIME = 60L;

    @Override
    public ClientPackageAgentConfig checkOrder(GeneratePayOrdersDTO payOrdersDTO, ToClientUser user) {
        verifyEnableBuy(payOrdersDTO, user);
        ClientPackageAgentConfig agentConfig = verifyPrice(payOrdersDTO, user);
        return agentConfig;
    }

    private void verifyEnableBuy(GeneratePayOrdersDTO payOrdersDTO, ToClientUser user) {
        String imei = payOrdersDTO.getImei();
        Integer payType = payOrdersDTO.getPayType();
        String iccid = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ICCID);
        // 国际版v0.5-没有找到关联的iccid不允许购买
        if (CharSequenceUtil.isBlank(iccid) && Objects.equals(payType, PayTypeConstant.STRIPE)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        ClientPackage pack = clientPackageService.getById(payOrdersDTO.getPackId());
        CarDto car = null;
        if (Objects.nonNull(pack) &&
                (CustomPackageTypeConstant.PHONE_POSITION.compareTo(pack.getPackType()) == 0||
                CustomPackageTypeConstant.ADD_FRIENDS_COUNT.compareTo(pack.getPackType()) == 0)) {
            car = new CarDto();
            ClientUserRelate userRelate = clientUserRelateService.selectByUserIdAndTargetUserId(user.getUserId(), user.getUserId());
            car.setCarId(userRelate.getDeviceId());
        }else {
            car = carService.getByImei(payOrdersDTO.getImei());
        }
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(car.getCarId());

        if (Objects.nonNull(carServiceVo) && Objects.nonNull(pack)){
            Integer serviceStatus = carServiceVo.getServiceStatus() == null ? CarServiceStatusConstant.CAR_NOT_OPENED : carServiceVo.getServiceStatus();
            if (CarServiceStatusConstant.CAR_NOT_OPENED.compareTo(serviceStatus) == 0
                && CustomPackageTypeConstant.DEVICE_ACTIVATION.compareTo(pack.getPackType()) != 0){
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
        }
    }

    public ClientPackageAgentConfig verifyPrice(GeneratePayOrdersDTO payOrdersDTO, ToClientUser user) {

        LambdaQueryWrapper<ClientPackageAgentConfig> query = Wrappers.lambdaQuery();
        query = query.eq(ClientPackageAgentConfig::getAgentConfigId, payOrdersDTO.getAgentConfigId())
                .eq(ClientPackageAgentConfig::getPackId, payOrdersDTO.getPackId())
                .eq(ClientPackageAgentConfig::getOnSale, OnSaleConstant.ON);
        ClientPackageAgentConfig clientPackageAgentConfig = clientPackageAgentConfigService.getOne(query);
        if (Objects.isNull(clientPackageAgentConfig)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 是否是折扣活动用户
        boolean isDiscountActiveUser = checkDiscountActiveUser(user);
        ClientPackage customClientPackage = clientPackageService.getById(payOrdersDTO.getPackId());
        if (customClientPackage.getPackType().equals(CustomPackageTypeConstant.PHONE_POSITION)) {
            if (isDiscountActiveUser) {
                clientPackageAgentConfig.setDiscount(75);
            }
        }
        BigDecimal realPrice = VerifyUtil.calcActualPrice(clientPackageAgentConfig.getSalePrice(), clientPackageAgentConfig.getDiscount());
        if (realPrice.compareTo(payOrdersDTO.getAmount()) != 0) {
            throw new BaseException(DetailedErrorType.PRICE_ERROR);
        }
        //Stripe支付 收取手续费
        if (payOrdersDTO != null && payOrdersDTO.getPayType().equals(PayTypeConstant.STRIPE)) {
            //应付金额  最终显示的价格是 套餐销售价*销售折扣（最终价格） + 手续费
            BigDecimal actPayAmount = ChargeUtils.getActPayAmount(realPrice);
            BigDecimal charge = ChargeUtils.getCharge(actPayAmount, realPrice);
            payOrdersDTO.setCharge(charge);
            return clientPackageAgentConfig;
        }
        return clientPackageAgentConfig;
    }

    /**
     * 是否是折扣活动用户
     *
     * @param toClientUser
     * @return
     */
    private boolean checkDiscountActiveUser(ToClientUser toClientUser) {
        String clientActivityKey = RedisUtil.getClientActivityKey(toClientUser.getUserId());

        // 判断缓存是否过期
        Map<String, String> allParams = redisService.getAll(clientActivityKey);
        if (CollectionUtils.isEmpty(allParams)) {
            return false;
        }

        String warmUpUserType = redisService.get(clientActivityKey, RedisConstant.WARM_UP_USER_TYPE);
        if (StrUtil.isBlank(warmUpUserType)
                || ActivityConstant.WARM_UP_NOT_TARGET.equals(warmUpUserType)
                || ActivityConstant.WARM_UP_OLD_USER.equals(Integer.valueOf(warmUpUserType))) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date warmUpExpireTime;
        Date warmUpNoDisplayLabelTime;
        try {
            warmUpNoDisplayLabelTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_NO_DISPLAY_LABEL_TIME));
            warmUpExpireTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_TIME));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        Date currentTime = DateTimeUtil.getUTCDate();
        LambdaUpdateWrapper<ClientOrder> queryWrapper = Wrappers.lambdaUpdate(ClientOrder.class);
        queryWrapper.gt(ClientOrder::getCreateTime, warmUpExpireTime)
                .lt(ClientOrder::getCreateTime, warmUpNoDisplayLabelTime)
                .eq(ClientOrder::getStatus, 1)
                .eq(ClientOrder::getPayUserId, toClientUser.getUserId());
        List<ClientOrder> list = orderServiceImpl.list(queryWrapper);
        if (list.size() > 0) {
            log.info("已购买过折扣套餐！");
            return false;
        }
        boolean in = DateUtil.isIn(currentTime, warmUpExpireTime, warmUpNoDisplayLabelTime);
        return in;
    }

    @Override
    @Transactional
    public String createOrder(ClientPackageAgentConfig agentConfig, GeneratePayOrdersDTO payOrdersDTO, ToClientUser tokenUser) {
        ClientPackage customClientPackage = clientPackageService.getById(agentConfig.getPackId());
        if (Objects.isNull(customClientPackage)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //获取设备所属的企业（服务商）
        EnterpriseDTO enterpriseDTO = null;
        if (CustomPackageTypeEnum.PHONE_POSITION.getCode().equals(customClientPackage.getPackType())||
                CustomPackageTypeEnum.ADD_FRIENDS_COUNT.getCode().equals(customClientPackage.getPackType())){
            ToClientUser user = clientUserService.getByUserId(tokenUser.getUserId());
            enterpriseDTO = enterpriseService.getByEntId(user.getEntId());
        }else {
            CarDto carDto = carService.getByImei(payOrdersDTO.getImei());
            enterpriseDTO = enterpriseService.getByEntId(carDto.getEntId());
        }
        CarDto car = null;
        //手机用户登录c端
        if (tokenUser.getUserType().equals(UserConstant.USER_TYPE_CLIENT)) {
            if (CustomPackageTypeEnum.PHONE_POSITION.getCode().equals(customClientPackage.getPackType())||
                    CustomPackageTypeEnum.ADD_FRIENDS_COUNT.getCode().equals(customClientPackage.getPackType())){
                Device device = deviceService.selectByImei(payOrdersDTO.getImei());
                car = new CarDto();
                car.setCarId(device.getId());
            }else {
                car = carService.getByImei(payOrdersDTO.getImei());
                //国际版先买套餐后绑定  先取消限制
//                Boolean boundFlag = toClientUserCarBoundService.authUserCarBound(tokenUser.getUserId(), car.getCarId());
//                if (!boundFlag) {
//                    throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//                }
            }
        } else if (tokenUser.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            //车辆用户登录
            car = carService.getByCarId(tokenUser.getUserId());
        }
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long carId = tokenUser.getUserType().equals(UserConstant.USER_TYPE_CLIENT) ? car.getCarId() : tokenUser.getUserId();
        //如果是购买录音叠加包，判断是否已经购买无限畅想套餐
        if(CustomPackageTypeConstant.ANTI_THEFT_RECORDING.equals(customClientPackage.getPackType()) || CustomPackageTypeConstant.HIGH_DEFINITION_RECORDING.equals(customClientPackage.getPackType())){
            Boolean flag = isExistUnlimited(customClientPackage.getPackType(),carId);
            if (flag) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date date = DateTimeUtil.stringToDateTime(utcNowTime);
        String busTradeNo = generateBusTradeNo(customClientPackage.getPackId());

        ClientOrder clientOrder = ClientOrder.builder()
                .carId(tokenUser.getUserType().equals(UserConstant.USER_TYPE_CLIENT) ? car.getCarId() : tokenUser.getUserId())
                .payUserId(tokenUser.getUserId())
                .payUserName(tokenUser.getUserName())
                .payParentId(enterpriseDTO.getEntId())
                .payParentName(enterpriseDTO.getEntName())
                .payObject(PayObjectConstant.CARID)
                .packId(customClientPackage.getPackId())
                .packName(customClientPackage.getPackName())
                .busTradeNo(busTradeNo)
                .amount(payOrdersDTO.getAmount())
                .status(OrderStatusConstant.NOT_PAY)
                .isShip(IsShipConstant.NOT_SHIP)
                .isReship(YseOrNoConstant.NO)
                .createTime(date)
                .updateTime(date)
                .imei(payOrdersDTO.getImei())
                .charge(payOrdersDTO.getCharge() == null ? BigDecimal.ZERO : payOrdersDTO.getCharge())
                .build();
        clientOrderService.insert(clientOrder);
        //package information log
        savePackageLog(agentConfig, customClientPackage, clientOrder);
        //记录代理日志
        clientPackageAgentConfigLogService.recordAgentLog(clientOrder);
        log.info("用户 {} 生成订单 {} 成功", clientOrder.getPayUserId(), busTradeNo);
        if (Objects.equals(payOrdersDTO.getPayType(), PayTypeConstant.STRIPE)) {
            // 记录卡信息
            recordClientOrderSimCard(clientOrder);
        }
        log.info("订单 {} 开始往mq发送数据", busTradeNo);
        mqProducer.sendOrderExpireToQueue(RocketMQConstant.TOPIC_CLIENT_DELAY_ORDER_EXPIRE, busTradeNo);
        log.info("订单 {} 成功往mq发送数据", busTradeNo);
        return busTradeNo;
    }

    /**
     * 记录卡信息
     *
     * @param clientOrder
     */
    private void recordClientOrderSimCard(ClientOrder clientOrder) {
        String imei = clientOrder.getImei();
        String iccid = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ICCID);

        List<ClientOrderPackageFunctionRuleLog> rules = getAllRuleByPackage(clientOrder.getOrderPackLogId());
        List<ClientOrderPackageFunctionRuleLog> activeTimeRules = rules.stream()
                .filter(val -> Objects.equals(val.getFuncId(), FunctionIdConstant.func_package_activeLong))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(activeTimeRules)) {
            log.info("订单id：{} 套餐里面没有找到对应服务时长功能项，不作处理", clientOrder.getOrderId());
            log.error("订单id：{} 套餐里面没有找到对应服务时长功能项，不作处理", clientOrder.getOrderId());
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Integer activeTimeDay = activeTimeRules.get(0).getParam();
        Date utcDate = DateTimeUtil.getUTCDate();
        ClientOrderSimCard clientOrderSimCard = ClientOrderSimCard.builder()
                .orderId(clientOrder.getOrderId())
                .payId(clientOrder.getPayId())
                .iccid(iccid)
                .subscribeTime(activeTimeDay)
                .subscribed(0)
                .createTime(utcDate)
                .updateTime(utcDate)
                .build();
        clientOrderSimCardService.save(clientOrderSimCard);
    }

    public void savePackageLog(ClientPackageAgentConfig agentConfig, ClientPackage customClientPackage, ClientOrder clientOrder) {

        ClientOrderPackageLog orderFuncPackLog = PackageConvertor.INSTANCE.generatePackageLog(customClientPackage, agentConfig);
        clientOrderPackageLogService.save(orderFuncPackLog);
        clientOrder.setOrderPackLogId(orderFuncPackLog.getId());
        clientOrderPackageFunctionRuleLogService.saveFunctionRuleLog(customClientPackage.getPackId(), orderFuncPackLog);
        updatePackLogId(clientOrder, orderFuncPackLog);
    }

    private void updatePackLogId(ClientOrder clientOrder, ClientOrderPackageLog orderFuncPackLog) {
        LambdaUpdateWrapper<ClientOrder> update = Wrappers.lambdaUpdate(ClientOrder.class)
                .set(ClientOrder::getOrderPackLogId, orderFuncPackLog.getId())
                .eq(ClientOrder::getOrderId, clientOrder.getOrderId());
        orderDao.update(null, update);
    }


    public Boolean isExistUnlimited(Integer packType, Long carId) {
        Long functionId = null;
        if (CustomPackageTypeConstant.ANTI_THEFT_RECORDING.equals(packType)) {
            functionId = FunctionIdConstant.func_voice_balance;
        }
        if (CustomPackageTypeConstant.HIGH_DEFINITION_RECORDING.equals(packType)) {
            functionId = FunctionIdConstant.func_voice_hd_balance;
        }
        Date date = DateTimeUtil.getUTCDate();
        LambdaQueryWrapper<ClientFunctionOverlay> functionOverlayWrapper = Wrappers.lambdaQuery(ClientFunctionOverlay.class)
                .eq(ClientFunctionOverlay::getCarId, carId)
                .eq(ClientFunctionOverlay::getFuncId, functionId)
                .eq(ClientFunctionOverlay::getUnlimited, IsUnlimitedVoiceConstant.YES)
                .ge(ClientFunctionOverlay::getExpireTime, date)
                .le(ClientFunctionOverlay::getValidTime, date);
        List<ClientFunctionOverlay> list = functionOverlayService.list(functionOverlayWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    @Override
    public String generateBusTradeNo(Long packId) {
        long current = DateUtil.current();
        int random = (int) ((Math.random() * 9 + 1) * 1000);
        return packId.toString() + current + random;
    }

    // TODO
    @Override
    public void profit(ClientOrder clientOrder) {
        RechargeOrderProfitSharingDTO orderProfitSharingDTO = new RechargeOrderProfitSharingDTO();
        orderProfitSharingDTO.setOrderId(clientOrder.getOrderId());
        orderProfitSharingDTO.setAmount(clientOrder.getAmount());
        orderProfitSharingDTO.setCarId(clientOrder.getCarId());
//        orderShipThreadPool.execute(
//                () -> profitSharingBizHandler.profit(orderProfitSharingDTO)
//        );
    }

    @Override
    public void orderShip(String busTradeNo) {
        orderShipThreadPool.execute(() -> {
            this.ship(busTradeNo);
        });
    }

    @Override
    public Integer getPayStatus(String busTradeNo) {
        return paymentDao.getPayStatus(busTradeNo);
    }


    @Override
    public ClientOrder verifyOrder(PayDTO payDTO, ToClientUser user) {
        String busTradeNo = payDTO.getBusTradeNo();
        Integer payType = payDTO.getPayType();
        ClientOrder clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
        if (clientOrder == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = clientOrder.getImei();
        String iccid = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ICCID);
        // 国际版v0.5-没有找到关联的iccid不允许支付
        if (CharSequenceUtil.isBlank(iccid) && Objects.equals(payType, PayTypeConstant.STRIPE)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        if (Objects.nonNull(clientOrder.getPayId())) {
            ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
            String outTradeNo = clientPayment.getOutTradeNo();
            if (PayStatusConstant.PAY_YES.compareTo(clientPayment.getStatus()) == 0) {
                throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
            } else {
                //去paycenter查最新的支付情况
                PayCenterResult payCenterResult = this.queryPayStatusToPaycenter(outTradeNo);
                if (null == payCenterResult || payCenterResult.getCode() == -1 || null == payCenterResult.getData()) {
                    log.info("订单号 {} 暂未支付成功", clientOrder.getBusTradeNo());
                    return clientOrder;
                }
                String status = payCenterResult.getData().getStatus();
                if ("5".equals(status)) {
                    throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
                }
            }

        }
        return clientOrder;
    }

    @Override
    @Transactional
    public PayVO pay(ClientOrder clientOrder, Integer payType, ToClientUser user) {
        log.info("调用充值中心, totalAmount = {}, rechargeType = {},用户{} 购买 {} 套餐", clientOrder.getAmount(), payType, user.getUserName(), clientOrder.getPackName());
        String describe = "购买" + clientOrder.getPackName();
        int multiply;
        if (payType != null && payType.equals(PayTypeConstant.STRIPE)) {
            multiply = NumberUtils.changeY2F(clientOrder.getAmount().add(clientOrder.getCharge()).doubleValue());
        } else {
            multiply = NumberUtils.changeY2F(clientOrder.getAmount().doubleValue());
        }
        String totalAmount = String.valueOf(multiply);
        PayCenterResult result = callPay(describe, totalAmount, payType.toString());
        if (result.getCode().compareTo(-1) == 0) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        log.info("调用充值中心完成 , 返回是 {}", result);
        PayCenterResult.DataBean data = result.getData();
        //保存支付信息
        ClientPayment clientPayment = savePayment(clientOrder, payType, data.getOutTradeNo());
        //支付信息和订单绑定
        ClientOrder update = new ClientOrder();
        update.setOrderId(clientOrder.getOrderId());
        update.setPayId(clientPayment.getPayId());
        clientOrderService.update(update);
        log.info("订单号 {} 和 商家订单号 {} 绑定成功", clientOrder.getBusTradeNo(), data.getOutTradeNo());
        //返回必要信息
        PayVO payVO = new PayVO();
        if (payType.equals(PayTypeConstant.STRIPE)) {
            log.info("Stripe支付 返回信息 订单号 {} 和商家订单号 {} 和 qlUrl {}", clientOrder.getBusTradeNo(), data.getOutTradeNo(), data.getQrUrl());
            payVO.setOutTradeNo(data.getOutTradeNo());
            payVO.setQrUrl(data.getQrUrl());
            return payVO;
        }
        payVO.setOutTradeNo(data.getOutTradeNo());
        payVO.setPrepayId(data.getPrepayId());
        payVO.setSign(data.getSign());
        payVO.setNonceStr(data.getNonceStr());
        payVO.setPackageStr(data.getPackageStr());
        payVO.setPartnerId(data.getPartnerId());
        payVO.setTimeStamp(data.getTimeStamp());
        payVO.setAppId(data.getAppId());
        payVO.setQrUrl(data.getQrUrl());
        return payVO;
    }

    @Transactional
    public ClientPayment savePayment(ClientOrder clientOrder, Integer payType, String outTradeNo) {
        Date date = DateTimeUtil.getUTCDate();
        ClientPayment clientPayment = ClientPayment.builder()
                .outTradeNo(outTradeNo)
                .type(payType)
                .amount(clientOrder.getAmount())
                .status(PayStatusConstant.PAY_WAIT)
                .createTime(date)
                .updateTime(date)
                .build();
        paymentDao.insert(clientPayment);
        return clientPayment;
    }


    public PayCenterResult callPay(String describe, String totalAmount, String payType) {
        log.info("C端发起微信app支付请求");
        PayCenterResult result = payCenterService.getPayCode(describe, totalAmount, payType, TradeTypeEnum.APP.getTradeType(), null, PlatformTypeEnum.CLIENT.getPlatformType());
        log.info("请求结果：{}", result);
        return result;
    }

    @Override
    public Callback decode(String param) {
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
        String stripeTradeNo = Optional.ofNullable(jsonObject.getString("stripeTradeNo")).orElse("");
        String stripeAmount = Optional.ofNullable(jsonObject.getString("stripeAmount")).orElse("");
        String stripeRealAmount = Optional.ofNullable(jsonObject.getString("stripeRealAmount")).orElse("");
        String stripeCharge = Optional.ofNullable(jsonObject.getString("stripeCharge")).orElse("");
        return Callback.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(tradeNo)
                .sendNotify(sendNotify)
                .inCome(inCome)
                .stripeTradeNo(stripeTradeNo)
                .stripeAmount(stripeAmount)
                .stripeRealAmount(stripeRealAmount)
                .stripeCharge(stripeCharge)
                .build();
    }

    @Override
    @Transactional
    public void updatePayment(Callback callback, Integer payStatus) {
        ClientPayment clientPayment = paymentDao.selectByOutTradeNo(callback.getOutTradeNo());
        if (clientPayment == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //如果支付信息是支付成功或者支付失败，则直接返回
        if (PayStatusConstant.PAY_YES.equals(clientPayment.getStatus())
                || PayStatusConstant.PAY_FAIL.equals(clientPayment.getStatus())) {
            return;
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        //支付时间
        Date date = DateTimeUtil.stringToDateTime(utcNowTime);
        int alter = paymentDao.updatePayStatus(clientPayment.getStatus(), payStatus, callback.getTradeNo(), callback.getOutTradeNo(), date);
        if (alter == 0) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
        }
        log.info("支付单号 {} 支付状态修改成功，状态改为 {}", callback.getOutTradeNo(), payStatus == 1 ? "支付成功" : "支付失败");
        // stripe支付，更新明细表
        if (Objects.equals(clientPayment.getType(), PayTypeConstant.STRIPE) && CharSequenceUtil.isNotBlank(callback.getStripeTradeNo())) {
            updateStripeDetail(callback, date);
        }
    }

    @Override
    @Transactional
    public Boolean checkPayStatus(String busTradeNo) {
        Date date = DateTimeUtil.getUTCDate();
        //订单生成后60s内查询web，之后都查询paycenter
        ClientOrder clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
        Date createTime = clientOrder.getCreateTime();
        long second = DateUtil.between(createTime, date, DateUnit.SECOND, true);
        if (second < MAX_QUERY_TIME) {
            Integer payStatus = paymentDao.selectPayStatusByBusTradeNo(busTradeNo);
            if (!PayStatusConstant.PAY_YES.equals(payStatus)) {
                return false;
            }
        } else {
            ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
            String outTradeNo = clientPayment.getOutTradeNo();
            PayCenterResult payCenterResult = queryPayStatusToPaycenter(outTradeNo);
            if (payCenterResult.getCode().compareTo(-1) == 0) {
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
            Callback callback = Callback.builder().tradeNo(tradeNo).outTradeNo(outTradeNo).build();
            updatePaymentAndOrderStatus(callback, actualPayStatus, busTradeNo);
            log.info("主动发起支付状态查询，订单号 {} 同步到支付状态，状态为 {}", outTradeNo, actualPayStatus.compareTo(PayStatusConstant.PAY_YES) == 0 ? "支付成功" : "支付失败");
            //发货
            orderShip(busTradeNo);
        }
        return true;
    }

    @Override
    //@Transactional(rollbackFor=Exception.class,propagation = Propagation.NESTED)
    public void ship(String busTradeNo) {
        TransactionStatus transactionStatus = null;
        ClientOrder beforeClientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
        log.info("订单号 {} 开始异步发货", busTradeNo);
        log.info("订单号 {} 开始上锁", busTradeNo);
        //加锁
        String uuid = StringUtil.getUUID();
        ClientOrder clientOrder = null;
        Boolean flag = Boolean.FALSE;
        try {
            flag = tryLock(busTradeNo, beforeClientOrder.getImei(), uuid);
            if (!flag) {
                return;
            }
            //确认订单是否已发货
            clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
            if (clientOrder.getIsShip().equals(IsShipConstant.YES_SHIP)) {
                log.info("订单号 {} 已经发货成功，无需再发货", busTradeNo);
                //释放锁
                releaseLock(beforeClientOrder.getImei(), uuid, busTradeNo);
                log.info("订单号 {} 释放锁成功", busTradeNo);
                return;
            }
        } catch (Exception e) {
            log.info("订单号 {} 发货出现异常", busTradeNo);
            log.error("订单号 {} 发货出现异常", busTradeNo);
            log.error(e.getMessage(), e);
            //添加补发货标识
            updateReShip(busTradeNo);
            //释放锁
            releaseLock(beforeClientOrder.getImei(), uuid, busTradeNo);
            log.info("订单号 {} 关联的 imei {} 释放锁成功", busTradeNo, beforeClientOrder.getImei());
            return;
        }

        try {
            //手动开启事务
            DefaultTransactionDefinition def = new DefaultTransactionDefinition();
            // 设置事务传播行为
            def.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
            transactionStatus = dataSourceTransactionManager.getTransaction(def);
            log.info("订单号 {} 开始发货", busTradeNo);
            ClientOrderPackageLog pack = clientOrderPackageLogService.getById(clientOrder.getOrderPackLogId());
            List<ClientOrderPackageFunctionRuleLog> rules = getAllRuleByPackage(clientOrder.getOrderPackLogId());
            rules = orderByRules(rules, clientOrder.getCarId(), busTradeNo);
            for (ClientOrderPackageFunctionRuleLog rule : rules) {
                Ship ship = ShipFactory.getShip(rule);
                ship.ship(pack, rule, clientOrder.getCarId());
            }
            log.info("订单号 {} 功能发货结束，开始修改订单信息", busTradeNo);
            updateOrderStatus(clientOrder);
            log.info("订单号 {} 修改订单信息完成", busTradeNo);
            //进行分账操作
            clientOrderService.profit(clientOrder);
            //订阅提醒
            CarDto byCarId = carService.getByCarId(clientOrder.getCarId());
            if (byCarId != null){
                SystemMessage systemMessage = clientSystemMessageService.getSystemMessage(clientOrder.getPayUserId(), byCarId.getCarId(), byCarId.getImei(), byCarId.getMachineName(),SystemMessageConstant.subscribe_pay_success, busTradeNo);
                clientSystemMessageService.insertOne(systemMessage);
            }
            // 国际版，订阅车联网国际卡C的套餐
            clientOrderService.subscribeSimCard(clientOrder);
            //手动提交事务
            dataSourceTransactionManager.commit(transactionStatus);
        } catch (Exception e) {
            log.info("订单号 {} 发货出现异常", busTradeNo);
            log.error("订单号 {} 发货出现异常", busTradeNo);
            log.error(e.getMessage(), e);
            if (YseOrNoConstant.YES.compareTo(beforeClientOrder.getIsReship()) == 0) {
                //缓存异常发货的单号 30分钟
                redisService.add(OrderShipKey.ERROR_ORDER_KEY + busTradeNo, busTradeNo, OrderShipKey.ERROR_ORDER_EXPIRE_TIME);
            }
            //手动回滚事务
            dataSourceTransactionManager.rollback(transactionStatus);
            //添加补发货标识
            updateReShip(busTradeNo);
        } finally {
            //释放锁
            releaseLock(beforeClientOrder.getImei(), uuid, busTradeNo);
            log.info("订单号 {} 关联的 imei {} 释放锁成功", busTradeNo, beforeClientOrder.getImei());
        }
        log.info("订单号 {} 结束发货", busTradeNo);
    }

    private List<ClientOrderPackageFunctionRuleLog> orderByRules(List<ClientOrderPackageFunctionRuleLog> rules, Long carId, String busTradeNo) {
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(carId);
        if (Objects.isNull(carServiceVo)) {
            return rules;
        }
        String expTime = carServiceVo.getExpTime();
        Integer serviceStatus = carServiceVo.getServiceStatus();
        //处于试用期
        if (StrUtil.isNotEmpty(expTime) && CarServiceStatusConstant.CAR_NOT_OPENED.equals(serviceStatus)) {
            log.info("订单号 {} 发货时平台服务处于试用期或者试用过期", busTradeNo);
            //平台服务激活最后发货
            for (int i = 0; i < rules.size(); i++) {
                ClientOrderPackageFunctionRuleLog ruleLog = rules.get(i);
                if (FunctionIdConstant.func_package_active.equals(ruleLog.getFuncId())) {
                    rules.remove(i);
                    rules.add(rules.size(), ruleLog);
                }
            }
        }
        return rules;
    }

    private void updateOrderStatus(ClientOrder clientOrder) {
        LambdaUpdateWrapper<ClientOrder> update = Wrappers.lambdaUpdate(ClientOrder.class)
                .set(ClientOrder::getStatus, OrderStatusConstant.FINISH_PAY)
                .set(ClientOrder::getIsShip, IsShipConstant.YES_SHIP)
                .eq(ClientOrder::getOrderId, clientOrder.getOrderId());
        clientOrderService.update(update);
    }

    @Override
    public List<ClientOrderPackageFunctionRuleLog> getAllRuleByPackage(Long packLogId) {
        LambdaQueryWrapper<ClientOrderPackageFunctionRuleLog> query = Wrappers.lambdaQuery(ClientOrderPackageFunctionRuleLog.class)
                .eq(ClientOrderPackageFunctionRuleLog::getOrderPackLogId, packLogId);
        return clientOrderPackageFunctionRuleLogMapper.selectList(query);
    }

    @Override
    public void updateReShip(String busTradeNo) {
        LambdaUpdateWrapper<ClientOrder> update = Wrappers.lambdaUpdate(ClientOrder.class)
                .set(ClientOrder::getIsReship, YseOrNoConstant.YES)
                .eq(ClientOrder::getBusTradeNo, busTradeNo);
        orderDao.update(null, update);
    }

    public void releaseLock(String imei, String uuid, String busTradeNo) {
        log.info(" uuid 释放锁 {} ", uuid);
        String value = redisService.get(orderLockKey + imei);
        String result = uuid + busTradeNo;
        if (result.equals(value)) {
            redisService.del(orderLockKey + imei);
        }
    }

    public boolean tryLock(String busTradeNo, String imei, String uuid) {
        log.info("uuid 加锁 {}", uuid);
        if (redisService.setNx(orderLockKey + imei, uuid + busTradeNo, 10, TimeUnit.SECONDS)) {
            //加锁成功
            log.info("订单号 {} 关联的 imei {} 加锁成功", busTradeNo, imei);
            return true;
        } else {
            log.info("订单号 {} 关联的 imei {} 已经被锁定，不能再次上锁，退出发货", busTradeNo, imei);
            String value = redisService.get(orderLockKey + imei);
            if (Objects.nonNull(value) && !value.contains(busTradeNo)) {
                //添加补发货标识
                updateReShip(busTradeNo);
                log.info("订单号 {} 添加补发货标识成功", busTradeNo);
            }
            return false;
        }
    }

    @Override
    public PayCenterResult queryPayStatusToPaycenter(String outTradeNo) {
        log.info("C端发起查询订单请求");
        PayCenterResult result = payCenterService.queryOrder(outTradeNo);
        log.info("请求结果：{}", result);
        return result;
    }

    @Override
    public List<GetOrderInfoListVO> getOrderInfoList(GetOrderInfoListDTO getOrderInfoListDTO, ToClientUser user) {
        List<GetOrderInfoListVO> list = orderDao.getOrderInfoList(getOrderInfoListDTO, user.getUserId());
        list.forEach(vo -> {
            if (Objects.isNull(vo.getPackageType())) {
                vo.setPackageType(PackTypeConstant.OTHERS);
            }
            String transCode = CustomPackageTypeEnum.getTransCode(vo.getPackageType());
            // todo translation
//            String packTypeTrans = LanguageTransUtil.transByCodeOnCache(transCode, user.getLang());
//            vo.setPackageTypeStr(packTypeTrans);
            if (Objects.isNull(vo.getSalePrice())) {
                vo.setSalePrice(vo.getAmount());
            }
            if (Objects.isNull(vo.getCharge())) {
                vo.setCharge(new BigDecimal(0).toString());
            }
            BigDecimal charge = new BigDecimal(vo.getCharge());
            String actualPayPrice = vo.getAmount().add(charge).toString();
            vo.setActualPayPrice(actualPayPrice);
        });
        return list;
    }

    @Override
    public String queryBusTradeNoByOutTradeNo(String outTradeNo) {
        return paymentDao.queryBusTradeNoByOutTradeNo(outTradeNo);
    }

    @Override
    public GetOrderInfoListVO getOrderInfo(String busTradeNo, ToClientUser toClientUser) {
        GetOrderInfoListVO orderInfo = orderDao.getOrderInfo(busTradeNo);
        if (Objects.isNull(orderInfo.getPackageType())) {
            orderInfo.setPackageType(PackTypeConstant.OTHERS);
        }
        String transCode = CustomPackageTypeEnum.getTransCode(orderInfo.getPackageType());
        // todo translation
//        String packTypeTrans = LanguageTransUtil.transByCodeOnCache(transCode, toClientUser.getLang());
//        orderInfo.setPackageTypeStr(packTypeTrans);
        if (Objects.isNull(orderInfo.getSalePrice())) {
            orderInfo.setSalePrice(orderInfo.getAmount());
        }
        if (Objects.isNull(orderInfo.getCharge())) {
            orderInfo.setCharge("0");
        }

        BigDecimal charge = new BigDecimal(orderInfo.getCharge());
        BigDecimal actualPayPrice = orderInfo.getAmount().add(charge);

        orderInfo.setActualPayPrice(actualPayPrice.toString());

        return orderInfo;
    }

    @Override
    public Long saveVirtualOrderPackageLog(ClientPackage customClientPackage) {
        ClientOrderPackageLog customPackageLog = PackageConvertor.INSTANCE.packToPackLog(customClientPackage);
        clientOrderPackageLogService.save(customPackageLog);
        clientOrderPackageFunctionRuleLogService.saveFunctionRuleLog(customClientPackage.getPackId(), customPackageLog);
        return customPackageLog.getId();
    }

    /**
     * 更新stripe支付明细
     *
     * @param callback 回调
     */
    private void updateStripeDetail(Callback callback, Date date) {
        ClientStripeDetail clientStripeDetail = ClientStripeDetail.builder()
                .outTradeNo(callback.getOutTradeNo())
                .stripeTradeNo(callback.getStripeTradeNo())
                .stripeAmount(BigDecimal.valueOf(Double.parseDouble(callback.getStripeAmount())))
                .stripeRealAmount(BigDecimal.valueOf(Double.parseDouble(callback.getStripeRealAmount())))
                .stripeCharge(BigDecimal.valueOf(Double.parseDouble(callback.getStripeCharge())))
                .createTime(date)
                .updateTime(date)
                .build();
        clientStripeDetailService.save(clientStripeDetail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePaymentAndOrderStatus(Callback callback, Integer payStatus, String busTradeNo) {
        this.updatePayment(callback, payStatus);
        clientOrderService.updateOrderStatus(busTradeNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePaymentAndServiceProviderOrder(Callback callback, Integer payStatus, ClientServiceProviderOrder order) {
        String busTradeNo = order.getBusTradeNo();
        this.updatePayment(callback, payStatus);
        serviceProviderOrderService.updateOrderStatus(busTradeNo);
        updateSWDAccount(order);
        deductGiftCount(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateSWDAccount(ClientServiceProviderOrder order) {
        try {
            //加锁
            platformBalancePaymentRecordStrategy.getLock(UserConstant.SUPER_ADMIN_NUM);
            // 查询平台可用账户信息
            RemoteAccountInfoDTO platformAccount = accountInfoService.getAvailableAccount(1L,
                    CurrencyEnum.CNY.getCurrency());
            BigDecimal platformBalance = platformAccount.getBalance().add(order.getAmount());
            RemoteAccountInoutDetail accountInoutDetail = new RemoteAccountInoutDetail();
            accountInoutDetail.setId(snowflakeId());
            accountInoutDetail.setBalance(platformBalance);
            accountInoutDetail.setAmount(order.getAmount());
            accountInoutDetail.setAccountId(platformAccount.getId());
            accountInoutDetail.setAccountName(platformAccount.getName());
            accountInoutDetail.setCurrency(CurrencyEnum.CNY.getCurrency());
            accountInoutDetail.setPayId(order.getPayId());
            accountInoutDetail.setInOutType(ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN);
            accountInoutDetail.setTradeType(AccountConstant.TradeTypeEnum.IN_GIVE_PACKAGE.getTradeType());
            RemoteAccountInoutDetailAndMoney remoteAccountInoutDetailAndMoney = new RemoteAccountInoutDetailAndMoney();
            remoteAccountInoutDetailAndMoney.setRemoteAccountInoutDetail(accountInoutDetail);
            remoteAccountInoutDetailAndMoney.setAccountId(platformAccount.getId());
            remoteAccountInoutDetailAndMoney.setAmount(order.getAmount());
            accountInoutDetailService.generateIncomeDetailsAndMoneyOpt(remoteAccountInoutDetailAndMoney);
            log.info("swd账号余额 {} 增加 {} 成功",platformBalance,order.getAmount());
        } catch (Exception e) {
            log.error("swd账号余额增加，收支明细生成异常");
            e.printStackTrace();
            throw new BaseException(SourceErrorType.SERVICE);
        } finally {
            platformBalancePaymentRecordStrategy.unLock(UserConstant.SUPER_ADMIN_NUM);
        }

    }

    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    private void deductGiftCount(ClientServiceProviderOrder order) {
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(order.getPayUserId());
        Long entId = enterpriseDTO.getEntId();
        // 扣除剩余赠送次数
        Long giftDegree = wechatPaymentCommonServiceImpl.subGiftInfo(entId, Long.valueOf(order.getEquipmentCount()));
        if (Objects.nonNull(giftDegree)) {
            log.info("扣除企业（服务商）：{} 赠送次数：{}成功！", entId, order.getEquipmentCount());
        } else {
            log.error("扣除企业（服务商）：{} 赠送次数失败", entId);
        }
    }

    @Override
    public String queryServiceBusTradeNoByOutTradeNo(String outTradeNo) {
        return paymentDao.queryServiceBusTradeNoByOutTradeNo(outTradeNo);
    }
}
