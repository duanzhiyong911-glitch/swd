package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.*;
import com.swd.ljdw.function.pack.convertor.AgentConfigConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfigLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;
import com.swd.ljdw.function.pack.entity.pojo.profit.ClientAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.pojo.profit.OrderProfitDTO;
import com.swd.ljdw.function.pack.entity.pojo.simcard.ClientOrderSimCard;
import com.swd.ljdw.function.pack.entity.pojo.simcard.SimCardSubscribeDTO;
import com.swd.ljdw.function.pack.entity.pojo.simcard.SimCardSubscribeVO;
import com.swd.ljdw.function.pack.enums.CurrencyEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderPackageLogMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.util.HttpClientUtil;
import com.swd.ljdw.function.pack.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName ToClientOrderServiceImpl
 * @Author wuyz
 * @Date 2022/11/18 16:39
 **/
@Slf4j
@Service
public class ClientOrderServiceImpl extends ServiceImpl<ClientOrderMapper, ClientOrder> implements ClientOrderService {

    private static String IOT_LOGIN_NAME = "ljdw";

    @Value("${iot.subscribeCardsUrl:http://prerelease.simcards.cn/cardToClient/subscribePackage}")
    private String iotSubscribeCardsUrl;

    @Autowired
    private ClientOrderMapper orderDao;


//    @Autowired
//    private ToClientCarPackageDao carPackageDao;

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private ClientPackageAgentConfigLogService clientPackageAgentConfigLogService;

    @Autowired
    private ClientPaymentMapper paymentDao;

    @Autowired
    private ClientOrderPackageLogMapper clientOrderPackageLogMapper;

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private RedisService redisService;

    @Autowired
    @Lazy
    private ClientPayService clientPayService;

    @Autowired
    private ClientOrderSimCardService clientOrderSimCardService;

    @Autowired
    private ClientPackageMapper clientPackageMapper;

    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    public void insert(ClientOrder clientOrder) {
        orderDao.insert(clientOrder);
    }

    @Override
    public ClientOrder selectByBusTradeNo(String busTradeNo) {
        LambdaQueryWrapper<ClientOrder> query = Wrappers.lambdaQuery(ClientOrder.class)
                .eq(ClientOrder::getBusTradeNo, busTradeNo);
        return orderDao.selectOne(query);
    }

    @Override
    public ClientOrder selectById(Long orderId) {
        if (Objects.isNull(orderId)) {
            return new ClientOrder();
        }
        return orderDao.selectById(orderId);
    }

    @Override
    public void update(ClientOrder update) {
        orderDao.updateData(update);
    }

    @Override
    public void updateOrderStatusAndPackExpTime(ClientOrder order, Long carPackageId) {
//        ClientCarPackage carPackage = carPackageDao.selectById(carPackageId);
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date date = DateTimeUtil.stringToDateTime(utcNowTime);
        ClientOrder clientOrder = new ClientOrder();
        clientOrder.setOrderId(order.getOrderId());
        //clientOrder.setPackExpTime(carPackage.getExpireTime());
        clientOrder.setUpdateTime(date);
        clientOrder.setIsShip(IsShipConstant.YES_SHIP);
        orderDao.updateData(clientOrder);
    }

    @Override
    public void batchInsert(List<ClientOrder> clientOrders) {
        orderDao.batchInsert(clientOrders);
    }

    @Override
    public List<String> queryCompensateOrder(Date now, Date before) {
        //日期转字符串
        String nowTime = DateUtil.format(now, "yyyy-MM-dd HH:mm:ss");
        String beforeTime = DateUtil.format(before, "yyyy-MM-dd HH:mm:ss");
        List<String> busTradeNo = orderDao.queryCompensateOrder(nowTime,beforeTime);
        return busTradeNo;
    }

    @Override
    public void profit(ClientOrder clientOrder) {
        if (clientOrder.getPayUserId() == -1) {
            return;
        }
        OrderProfitDTO dto = buildMqMessage(clientOrder);
        String json = JSONUtil.parse(dto).toString();
        mqProducer.sendOrderProfitToQueue(RocketMQConstant.TOPIC_CLIENT_ORDER_PROFIT, json);
    }

    private OrderProfitDTO buildMqMessage(ClientOrder clientOrder) {
        List<EnterpriseDTO> enterpriseLink = enterpriseService.getParentEntListById(clientOrder.getPayParentId());
        OrderProfitDTO orderProfitDTO = new OrderProfitDTO();
        Integer level = 0;
        if (CollUtil.isNotEmpty(enterpriseLink)) {
            List<Long> ids = enterpriseLink.stream()
                    .sorted(Comparator.comparing(EnterpriseDTO::getEntLevel))
                    .map(EnterpriseDTO::getEntId)
                    .collect(Collectors.toList());
            for (Long id : ids) {
                level++;
                LambdaQueryWrapper<ClientPackageAgentConfigLog> query = Wrappers.lambdaQuery(ClientPackageAgentConfigLog.class)
                        .eq(ClientPackageAgentConfigLog::getEntId, id)
                        .eq(ClientPackageAgentConfigLog::getOrderId, clientOrder.getOrderId());
                ClientPackageAgentConfigLog clientPackageAgentConfigLog = clientPackageAgentConfigLogService.getOne(query);
                ClientAgentConfigDTO dto = AgentConfigConvertor.INSTANCE.configLogToConfigDTO(clientPackageAgentConfigLog);
                if (level == 1) {
                    orderProfitDTO.setLevelOne(dto);
                } else if (level == 2) {
                    orderProfitDTO.setLevelTwo(dto);
                } else if (level == 3) {
                    orderProfitDTO.setLevelThree(dto);
                }
            }
        }
        ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
        LambdaQueryWrapper<ClientOrderPackageLog> query = Wrappers.lambdaQuery(ClientOrderPackageLog.class)
                .eq(ClientOrderPackageLog::getId, clientOrder.getOrderPackLogId());
        ClientOrderPackageLog customPackageLog = clientOrderPackageLogMapper.selectOne(query);
        Integer packType = customPackageLog.getPackType();
        Integer category = CustomPackageTypeConstant.getCategory(packType);
        orderProfitDTO.setOrderId(clientOrder.getOrderId());
        orderProfitDTO.setBusTradeNo(clientOrder.getBusTradeNo());
        orderProfitDTO.setImei(clientOrder.getImei());
        orderProfitDTO.setCurrency(Objects.equals(clientPayment.getType(), PayTypeConstant.STRIPE) ? CurrencyEnum.USD.getCurrency() : CurrencyEnum.CNY.getCurrency());
        orderProfitDTO.setAmount(clientOrder.getAmount());
        orderProfitDTO.setTime(clientPayment.getPayTime());
        orderProfitDTO.setPrimePrice(customPackageLog.getPrimePrice());
        orderProfitDTO.setMsgId(category);
        return orderProfitDTO;
    }

    @Override
    public VirtualOrderDTO generateVirtualOrder(List<String> belongImeis, Long packId, Map<String, Long> maps, Long packageLogId, ClientPackage pack) {
        List<ClientOrder> clientOrders = new ArrayList<>(belongImeis.size());
        List<String> busTradeNos = new ArrayList<>(belongImeis.size());
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date date = DateTimeUtil.stringToDateTime(utcNowTime);
        for (String imei : belongImeis) {
            //生成虚拟订单号
            String busTradeNo = generateVirtualBusTradeNo(packId);
            Long carId = maps.get(imei);
            ClientOrder clientOrder = ClientOrder.builder()
                    .carId(carId)
                    .payUserId(-1L)
                    .payParentId(-1L)
                    .payObject(PayObjectConstant.CARID)
                    .amount(BigDecimal.ZERO)
                    .status(OrderStatusConstant.FINISH_PAY)
                    .isShip(IsShipConstant.NOT_SHIP)
                    .createTime(date)
                    .updateTime(date)
                    .imei(imei)
                    .packId(packId)
                    .busTradeNo(busTradeNo)
                    .orderPackLogId(packageLogId)
                    .packName(pack.getPackName())
                    .build();
            clientOrders.add(clientOrder);
            busTradeNos.add(busTradeNo);
        }
        this.batchInsert(clientOrders);
        Map<String, Long> map = clientOrders.stream().collect(Collectors.toMap(ClientOrder::getImei, ClientOrder::getOrderId));
        VirtualOrderDTO dto = VirtualOrderDTO.builder()
                .busTradeNos(busTradeNos)
                .imeiAndOrderId(map)
                .imeis(belongImeis)
                .packId(packId)
                .build();
        return dto;
    }

    @Override
    public String generateVirtualBusTradeNo(Long packId) {
        Snowflake snowflake = IdUtil.getSnowflake();
        String uuid = snowflake.nextIdStr();
        return uuid;
    }

    @Override
    public void manualBilling(ClientOrder clientOrder) {
        if (clientOrder.getPayUserId() == -1) {
            return;
        }
        OrderProfitDTO dto = buildMqMessage1(clientOrder);
        String json = JSONUtil.parse(dto).toString();
        mqProducer.sendOrderProfitToQueue(RocketMQConstant.TOPIC_CLIENT_ORDER_PROFIT, json);
    }

    private OrderProfitDTO buildMqMessage1(ClientOrder clientOrder) {
        List<EnterpriseDTO> enterpriseLink = enterpriseService.getParentEntListById(clientOrder.getPayParentId());
        OrderProfitDTO orderProfitDTO = new OrderProfitDTO();
        Integer level = 0;
        if (CollUtil.isNotEmpty(enterpriseLink)) {
            List<Long> ids = enterpriseLink.stream()
                    .sorted(Comparator.comparing(EnterpriseDTO::getEntLevel))
                    .map(EnterpriseDTO::getEntId)
                    .collect(Collectors.toList());
            for (Long id : ids) {
                level++;
                ClientAgentConfigDTO dto = new ClientAgentConfigDTO();
                dto.setEntId(id);
                dto.setAgentPrice(BigDecimal.ZERO);
                if (level == 1) {
                    orderProfitDTO.setLevelOne(dto);
                } else if (level == 2) {
                    orderProfitDTO.setLevelTwo(dto);
                } else if (level == 3) {
                    orderProfitDTO.setLevelThree(dto);
                }
            }
        }
        ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
        orderProfitDTO.setOrderId(clientOrder.getOrderId());
        orderProfitDTO.setBusTradeNo(clientOrder.getBusTradeNo());
        orderProfitDTO.setImei(clientOrder.getImei());
        orderProfitDTO.setCurrency(Objects.equals(clientPayment.getType(), PayTypeConstant.STRIPE) ? CurrencyEnum.USD.getCurrency() : CurrencyEnum.CNY.getCurrency());
        orderProfitDTO.setAmount(clientOrder.getAmount());
        orderProfitDTO.setTime(DateTimeUtil.getUTCDate());
        return orderProfitDTO;
    }

    @Override
    public void subscribeSimCard(ClientOrder clientOrder) {
        // 虚拟订单不处理
        if (clientOrder.getPayUserId() == -1 || Objects.isNull(clientOrder.getPayId())) {
            return;
        }
        ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
        // 不是stripe支付不处理
        if (!Objects.equals(clientPayment.getType(), PayTypeConstant.STRIPE)) {
            return;
        }
        mqProducer.sendSubscribeSimCardQueue(RocketMQConstant.TOPIC_CLIENT_SUBSCRIBE_SIM_CARD, JSON.toJSONString(clientOrder));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleSubscribeSimCard(ClientOrder clientOrder) {
        LambdaQueryWrapper<ClientOrderSimCard> queryWrapper = Wrappers.lambdaQuery(ClientOrderSimCard.class);
        queryWrapper.eq(ClientOrderSimCard::getOrderId, clientOrder.getOrderId());
        ClientOrderSimCard clientOrderSimCard = clientOrderSimCardService.getOne(queryWrapper);
        // 判断是否关联了卡信息
        if (Objects.isNull(clientOrderSimCard)){
            String imei = clientOrder.getImei();
            String iccid = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ICCID);
            if (CharSequenceUtil.isBlank(iccid)) {
                log.info("订单走stripe支付，订阅车联网国际卡C套餐，但imei没有对应的iccid，不作处理");
                return;
            }
            List<ClientOrderPackageFunctionRuleLog> rules = clientPayService.getAllRuleByPackage(clientOrder.getOrderPackLogId());
            List<ClientOrderPackageFunctionRuleLog> activeTimeRules = rules.stream()
                    .filter(val -> Objects.equals(val.getFuncId(), FunctionIdConstant.func_package_activeLong))
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(activeTimeRules)) {
                log.info("订单走stripe支付，订阅车联网国际卡C套餐，但套餐里面没有找到对应服务时长功能项，不作处理");
                return;
            }
            Integer activeTimeDay = activeTimeRules.get(0).getParam();
            // 记录需要订阅的订单和卡信息
            clientOrderSimCard = recordClientOrderSimCard(clientOrder, iccid, activeTimeDay);
        } else {
            LambdaUpdateWrapper<ClientOrderSimCard> updateWrapper = Wrappers.lambdaUpdate(ClientOrderSimCard.class);
            updateWrapper.set(ClientOrderSimCard::getPayId, clientOrder.getPayId())
                            .eq(ClientOrderSimCard::getOrderId, clientOrder.getOrderId());
            boolean update = clientOrderSimCardService.update(updateWrapper);
            if (update){
                log.info("订单：{} 更新支付id成功", clientOrder.getOrderId());
            }
        }

        try {
            String iccid = clientOrderSimCard.getIccid();
            Integer activeTimeDay = clientOrderSimCard.getSubscribeTime();
            doHandleSubscribeSimCard(clientOrder, clientOrderSimCard, iccid, activeTimeDay);
        } catch (Exception e) {
            log.info("订单走stripe支付，订阅车联网国际卡C套餐异常，" + e);
        }
        clientOrderSimCard.setUpdateTime(DateTimeUtil.getUTCDate());
        clientOrderSimCardService.updateById(clientOrderSimCard);
    }

    /**
     * 记录需要订阅的订单和卡信息
     *
     * @param clientOrder         订单
     * @param iccid         iccid
     * @param activeTimeDay 激活时长天数
     */
    private ClientOrderSimCard recordClientOrderSimCard(ClientOrder clientOrder, String iccid, Integer activeTimeDay) {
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
        return clientOrderSimCard;
    }

    /**
     * 订阅国际卡
     *
     * @param clientOrder              订单
     * @param clientOrderSimCard 订单sim卡
     * @param iccid              iccid
     * @param subscribeTime      订阅时长
     */
    private void doHandleSubscribeSimCard(ClientOrder clientOrder, ClientOrderSimCard clientOrderSimCard, String iccid, Integer subscribeTime) {
        ClientPayment clientPayment = paymentDao.selectByPayId(clientOrder.getPayId());
        String tradeNo = clientPayment.getTradeNo();
        SimCardSubscribeDTO simCardSubscribeDTO = new SimCardSubscribeDTO();
        simCardSubscribeDTO.setLoginName(IOT_LOGIN_NAME);
        simCardSubscribeDTO.setBusTradeNo(clientOrder.getBusTradeNo());
        simCardSubscribeDTO.setTransactionId(tradeNo);
        simCardSubscribeDTO.setIccid(iccid);
        simCardSubscribeDTO.setSubscribeDay(subscribeTime);
        SimCardSubscribeVO subscribeVo = subscribe(simCardSubscribeDTO);
        if (Objects.isNull(subscribeVo)) {
            log.error("订阅车联网国际卡C套餐异常，找不到对应回调信息");
        } else {
            log.info("订阅车联网国际卡C套餐成功，回调结果={}", subscribeVo.getTradeNo());
            clientOrderSimCard.setTradeNo(subscribeVo.getTradeNo());
            clientOrderSimCard.setSubscribed(1);
        }
    }

    /**
     * 订阅国际卡C套餐
     *
     * @param simCardSubscribeDTO simCard订阅DTO
     * @return SimCardSubscribeVO
     */
    private SimCardSubscribeVO subscribe(SimCardSubscribeDTO simCardSubscribeDTO) {
        if (Objects.isNull(simCardSubscribeDTO)) {
            return null;
        }
        String responseMsg = HttpClientUtil.doHttpPost(JSONObject.toJSONString(simCardSubscribeDTO), iotSubscribeCardsUrl, iotSubscribeCardsUrl);
        if (CharSequenceUtil.isBlank(responseMsg)) {
            return null;
        }
        log.info("订阅国际卡C套餐返回信息：{}", responseMsg);
        JsonResult result = JSONObject.parseObject(responseMsg, JsonResult.class);
        if (Objects.equals(result.getCode(), "200")) {
            String tradeNo = result.getData().toString();
            return new SimCardSubscribeVO(tradeNo);
        } else {
            log.warn("请求iot订阅国际卡C套餐失败，params={}", simCardSubscribeDTO.toString());
            return null;
        }
    }

    public static void main(String[] args) {
        String testIotUrl = "http://prerelease.simcards.cn/cardToClient/subscribePackage";
        SimCardSubscribeDTO simCardSubscribeDTO = new SimCardSubscribeDTO();
        simCardSubscribeDTO.setLoginName(IOT_LOGIN_NAME);
        simCardSubscribeDTO.setBusTradeNo("167570226952683520216884705294816555");
        simCardSubscribeDTO.setTransactionId("4200001884202307045519986885");
        simCardSubscribeDTO.setIccid("123456");
        simCardSubscribeDTO.setSubscribeDay(30);
        String response = HttpClientUtil.doHttpPost(JSONObject.toJSONString(simCardSubscribeDTO), testIotUrl, testIotUrl);
        System.out.println(response);
    }

    @Override
    public void freeExperience(Long carId) {
        //获取试用套餐
        ClientOrder clientOrder = getTryOutOrder(carId);
        if (Objects.isNull(clientOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //发货
        clientPayService.orderShip(clientOrder.getBusTradeNo());
    }

    @Override
    public ClientOrder getTryOutOrder(Long carId) {
        LambdaQueryWrapper<ClientOrder> orderQuery = Wrappers.lambdaQuery(ClientOrder.class)
                .eq(ClientOrder::getCarId, carId)
                .eq(ClientOrder::getStatus, OrderStatusConstant.FINISH_PAY)
                .eq(ClientOrder::getIsShip, YseOrNoConstant.NO)
                .eq(ClientOrder::getIsReship, YseOrNoConstant.NO);
        ClientOrder clientOrder = orderDao.selectOne(orderQuery);
        if (Objects.isNull(clientOrder)) {
            return null;
        }
        Long packId = clientOrder.getPackId();
        ClientPackage aClientPackage = clientPackageMapper.selectById(packId);
        if (CustomPackageTypeConstant.FREE_TRIAL.equals(aClientPackage.getPackType())) {
            return clientOrder;
        }
        return null;
    }

    @Override
    public List<ClientOrder> selectByCarIdExcludeInit(Long carId) {
        List<ClientOrder> clientOrders = orderDao.selectByCarIdExcludeInit(carId);
        return clientOrders;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(String busTradeNo) {
        //修改订单状态
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        //支付时间
        Date date = DateTimeUtil.stringToDateTime(utcNowTime);
        ClientOrder update = new ClientOrder();
        update.setUpdateTime(date);
        update.setStatus(OrderStatusConstant.FINISH_PAY);
        update.setBusTradeNo(busTradeNo);
        orderDao.updateByBusTradeNo(update);
        log.info("订单号 {} 支付状态修改成功，状态改为 已完成", busTradeNo);
    }

    @Override
    public ClientOrder selectInitOrder(Long carId) {
        LambdaQueryWrapper<ClientOrder> query = Wrappers.lambdaQuery(ClientOrder.class)
                .eq(ClientOrder::getCarId, carId)
                .eq(ClientOrder::getPackId, -1);
        return orderDao.selectOne(query);
    }

    @Override
    public Integer countBoughtPPPackOrder(List<Long> userIds, Date startTime, Date endTime) {
        if (CollectionUtil.isEmpty(userIds)) {
            return 0;
        }
        int count = 0;
        if (userIds.size() > 2000) {
            List<List<Long>> lists = ListUtil.partition(userIds, 2000);
            for (List<Long> sub : lists) {
                List<Integer> subCount = orderDao.countBoughtPPPackOrder(sub, startTime, endTime);
                int sumOfSubCount = subCount.stream().mapToInt(Integer::intValue).sum();
                count += sumOfSubCount;
            }
        } else {
            List<Integer> singleCount = orderDao.countBoughtPPPackOrder(userIds, startTime, endTime);
            count = singleCount.stream().mapToInt(Integer::intValue).sum();
        }
        return count;
    }

    @Override
    public List<ClientOrder> getBoughtPPPackOrder(List<Long> userIds, Date startTime, Date endTime) {
        if (CollectionUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        return orderDao.getBoughtPPPackOrder(userIds, startTime, endTime);
    }

    @Override
    public Long selectOrderByPackageName(Long deviceId, String packageName) {
        return orderDao.selectOrderByPackageName(deviceId, packageName);
    }

    @Override
    public ClientOrder selectOneByCarId(Long carId) {
        return orderDao.selectOneByCarId(carId);
    }

    @Override
    public List<String> selectInitCarId(List<Long> carIds, List<CarDto> cars) {
        List<String> initImeis = new ArrayList<>();
        //历史数据兼容
        for (CarDto car : cars) {
            String joinTimeStr = car.getJoinTime();
            if(StrUtil.isNotEmpty(joinTimeStr)){
                DateTime joinTime = DateUtil.parse(joinTimeStr, "yyyy-MM-dd");
                DateTime targetTime = DateUtil.parse("2023-06-01", "yyyy-MM-dd");
                if (joinTime.before(targetTime)){
                    initImeis.add(car.getImei());
                }
            }
        }
        LambdaQueryWrapper<ClientOrder> query = Wrappers.lambdaQuery(ClientOrder.class)
                .in(ClientOrder::getCarId, carIds)
                .eq(ClientOrder::getPackId, -1);
        List<ClientOrder> clientOrders = orderDao.selectList(query);
        List<String> imeis = clientOrders.stream().map(ClientOrder::getImei).collect(Collectors.toList());
        initImeis.addAll(imeis);
        return initImeis;
    }
}
