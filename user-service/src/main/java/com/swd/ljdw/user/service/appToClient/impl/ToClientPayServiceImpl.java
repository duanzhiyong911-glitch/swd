package com.swd.ljdw.user.service.appToClient.impl;

import com.swd.ljdw.user.entity.pojo.profit.OrderProfitDTO;
import com.swd.ljdw.user.service.appToClient.ToClientPayService;
import com.swd.ljdw.user.service.impl.ProfitSharingBizHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName ToClientPayServiceImpl
 * @Description TODO
 * @Author wuyz
 * @Date 2022/11/17 10:23
 **/
@Service
public class ToClientPayServiceImpl implements ToClientPayService {

//    @Autowired
//    private ToClientPackageService packageService;
//
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private ToClientOrderService orderService;
//
//    @Autowired
//    private ToClientPaymentDao paymentDao;
//
//    @Autowired
//    private ToClientOrderDao orderDao;
//
//    @Autowired
//    private ToClientCarPackageDao carPackageDao;
//
//    @Autowired
//    private ToClientFunctionDao functionDao;
//
//    @Autowired
//    private PayCenterProperty payCenterProperty;
//
//    @Autowired
//    private MQProducer mQProducer;
//
//    @Autowired
//    private RedisService redisService;
//
//    @Autowired
//    private CarService carService;
//
//    @Autowired
//    private IServiceProviderService serviceProviderService;
//
//    @Autowired
//    private ShiroService shiroService;
//
//    @Autowired
//    private ThreadPoolExecutor orderShipThreadPool;
//
    @Autowired
    private ProfitSharingBizHandler profitSharingBizHandler;
//
//    @Autowired
//    private ToClientUserCarBoundService toClientUserCarBoundService;
//
//    private static final String orderLockKey = "shipOrder.lock.";
//
//    @Override
//    public ClientPackage checkOrder(GeneratePayOrdersDTO payOrdersDTO) {
//        ToClientUser tokenUser = shiroService.getToClientUser();
//        ClientPackage clientPackage = null;
//        if (BasePackageOrComposePackageConstant.BASE_PACKAGE.compareTo(payOrdersDTO.getPackageType()) == 0) {
//            clientPackage = packageService.queryPackageById(payOrdersDTO.getPackId());
//        } else {
//            clientPackage = packageService.queryComposePackageById(payOrdersDTO.getPackId());
//        }
//        if (clientPackage == null) {
//            throw new BaseException(EErrorType.PACKAGE_NOT_EXIST);
//        }
//        if (clientPackage.getPrice().compareTo(payOrdersDTO.getAmount()) != 0) {
//            throw new BaseException(EErrorType.PACKAGE_PRICE_ERROR);
//        }
//        return clientPackage;
//    }
//
//    @Override
//    @Transactional
//    public String createOrder(ClientPackage pack, GeneratePayOrdersDTO payOrdersDTO) {
//        ToClientUser tokenUser = shiroService.getToClientUser();
//        //获取设备所属的服务商
//        ServiceProviderDTO parentUser = serviceProviderService.getServiceProviderByImei(payOrdersDTO.getImei());
//        Car car = null;
//        //手机用户登录c端
//        if (tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER)) {
//            car = carService.getByImei(payOrdersDTO.getImei());
//            Boolean boundFlag = toClientUserCarBoundService.authUserCarBound(tokenUser.getUserId(), car.getCarId());
//            if (!boundFlag) {
//                throw new BaseException(EErrorType.NO_AUTHOR);
//            }
//        } else if (tokenUser.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
//            //车辆用户登录
//            car = carService.getByCarId(tokenUser.getUserId());
//        }
//        if (Objects.isNull(car)) {
//            throw new BaseException(EErrorType.CAR_NO_EXIST);
//        }
//        //如果是购买录音叠加包，判断是否已经购买无限畅想套餐
//        Long carId = tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER) ? car.getCarId() : tokenUser.getUserId();
//        ToClientFunctionVo voiceBalance = functionDao.getVoiceBalance(carId, FuncCodeConstant.FUNC_VOICE_BALANCE);
//        Integer unlimited = voiceBalance.getUnlimited() == null ? 0 : voiceBalance.getUnlimited();
//        if(BasePackageOrComposePackageConstant.BASE_PACKAGE.compareTo(payOrdersDTO.getPackageType()) == 0 &&
//                PackTypeConstant.VOICE.compareTo(pack.getPackType()) == 0 &&
//                unlimited.compareTo(IsComposePackConstant.YES) == 0){
//            throw new BaseException(EErrorType.EXIST_UNLIMITED_VOICE);
//        }
//        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        Date date = DateTimeUtil.StringToDateTime(utcNowTime);
//        String busTradeNo = generateBusTradeNo(pack.getPackId());
//        //套餐有效期至
//        Date expireTime = date;
//        //套餐有效期
//        Integer packMonth = 0;
//        Integer category = pack.getCategory();
//        //服务型或等级型或捆绑套餐
//        if (PackageCategoryConstant.SERVICE.equals(category)
//                || PackageCategoryConstant.LEVEL.equals(category)
//                || BasePackageOrComposePackageConstant.COMPOSE_PACKAGE.compareTo(payOrdersDTO.getPackageType()) == 0) {
//            ClientCarPackage carPackage = carPackageDao.selectByCarIdAndPackId(tokenUser.getUserId(), pack.getPackId().longValue(), payOrdersDTO.getPackageType());
//            if (carPackage != null) {
//                expireTime = carPackage.getExpireTime();
//            }
//            packMonth = pack.getMonth();
//            if (expireTime.after(date)) {
//                expireTime = packageService.calculateExpireTime(expireTime, packMonth);
//            } else {
//                expireTime = packageService.calculateExpireTime(date, packMonth);
//            }
//        } else {
//            // 999 代表长长久久
//            packMonth = pack.getMonth();
//            Calendar myCalendar = new GregorianCalendar(2099, 0, 1);
//            expireTime = myCalendar.getTime();
//        }
//        ClientOrder order = ClientOrder.builder()
//                .carId(tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER) ? car.getCarId() : tokenUser.getUserId())
//                .payUserId(tokenUser.getUserId())
//                .payUserName(tokenUser.getUserName())
//                .payParentId(parentUser.getId())
//                .payParentName(parentUser.getName())
//                .payObject(PayObjectConstant.CARID)
//                .packId(pack.getPackId())
//                .packName(pack.getPackName())
//                .busTradeNo(busTradeNo)
//                .amount(pack.getPrice())
//                .status(OrderStatusConstant.NOT_PAY)
//                .createTime(date)
//                .updateTime(date)
//                .packExpTime(expireTime)
//                .packMonth(packMonth)
//                .isComposePack(payOrdersDTO.getPackageType().compareTo(BasePackageOrComposePackageConstant.BASE_PACKAGE) == 0 ?
//                        IsComposePackConstant.NO : IsComposePackConstant.YES)
//                .imei(payOrdersDTO.getImei())
//                .build();
//        orderService.insert(order);
//        LogUtil.info("用户 {} 生成订单 {} 成功", order.getPayUserId(), busTradeNo);
//        LogUtil.info("订单 {} 开始往mq发送数据", busTradeNo);
//        mQProducer.sendToClientOrderToQueue(MqConstant.ROUTING_KEY_ORDER_EXPIRE_DELAY, busTradeNo);
//        LogUtil.info("订单 {} 成功往mq发送数据", busTradeNo);
//        return busTradeNo;
//    }
//
//    @Override
//    public String generateBusTradeNo(Long packId) {
//        long current = DateUtil.current();
//        int random = (int) ((Math.random() * 9 + 1) * 1000);
//        return packId.toString() + current + random;
//    }
//
//    @Override
//    public String generateVirtualBusTradeNo(Long packId) {
//        String uuid = UUID.randomUUID().toString();
//        return uuid;
//    }
//
//    /**
//     * 分账
//     * @param order 订单
//     * @deprecated C端1.3以后废弃
//     */
//    @Deprecated
//    @Override
//    public void profit(ClientOrder order) {
//        RechargeOrderProfitSharingDTO orderProfitSharingDTO = new RechargeOrderProfitSharingDTO();
//        orderProfitSharingDTO.setOrderId(order.getOrderId());
//        orderProfitSharingDTO.setAmount(order.getAmount());
//        orderProfitSharingDTO.setCarId(order.getCarId());
//        orderShipThreadPool.execute(
//                () -> profitSharingBizHandler.profit(orderProfitSharingDTO)
//        );
//    }

    @Override
    public void profit(OrderProfitDTO orderProfitDTO) {
        profitSharingBizHandler.profitByConfigVersion(orderProfitDTO);
    }
//
//    @Override
//    public void orderShip(String busTradeNo) {
//        orderShipThreadPool.execute(()->{
//            this.ship(busTradeNo);
//        });
//    }
//
//    @Override
//    public Integer getPayStatus(String busTradeNo) {
//        return paymentDao.getPayStatus(busTradeNo);
//    }
//
//    @Override
//    public ClientOrder verifyOrder(String busTradeNo) {
//        ToClientUser tokenUser = shiroService.getToClientUser();
//        ClientOrder order = orderService.selectByBusTradeNo(busTradeNo);
//        if (order == null) {
//            throw new BaseException(EErrorType.ORDER_NOT_EXIST);
//        }
//        return order;
//    }
//
//    @Override
//    @Transactional
//    public PayVO pay(ClientOrder order, Integer payType) {
//        ToClientUser tokenUser = shiroService.getToClientUser();
//        LogUtil.info("调用充值中心, totalAmount = {}, rechargeType = {}", order.getAmount(), payType);
//        String describe = "购买" + order.getPackName();
//        int multiply = NumberUtils.changeY2F(order.getAmount().doubleValue());
//        String totalAmount = String.valueOf(multiply);
//        PayCenterResult result = callPay(describe, totalAmount, payType.toString());
//        if (result.getCode().compareTo(-1) == 0) {
//            throw new BaseException(EErrorType.PAYMENT_ERROR);
//        }
//        LogUtil.info("调用充值中心完成 , 返回是 {}", result);
//        PayCenterResult.DataBean data = result.getData();
//        //保存支付信息
//        ClientPayment payment = savePayment(order, payType, data.getOutTradeNo());
//        //支付信息和订单绑定
//        ClientOrder update = new ClientOrder();
//        update.setOrderId(order.getOrderId());
//        update.setPayId(payment.getPayId());
//        orderService.update(update);
//        LogUtil.info("订单号 {} 和 商家订单号 {} 绑定成功", order.getBusTradeNo(), data.getOutTradeNo());
//        //返回必要信息
//        PayVO payVO = new PayVO();
//        payVO.setOutTradeNo(data.getOutTradeNo());
//        payVO.setPrepayId(data.getPrepayId());
//        payVO.setSign(data.getSign());
//        payVO.setNonceStr(data.getNonceStr());
//        payVO.setPackageStr(data.getPackageStr());
//        payVO.setPartnerId(data.getPartnerId());
//        payVO.setTimeStamp(data.getTimeStamp());
//        payVO.setAppId(data.getAppId());
//        return payVO;
//    }
//
//    @Transactional
//    public ClientPayment savePayment(ClientOrder order, Integer payType, String outTradeNo) {
//        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        Date date = DateTimeUtil.StringToDateTime(utcNowTime);
//        ClientPayment payment = ClientPayment.builder()
//                .outTradeNo(outTradeNo)
//                .type(payType)
//                .amount(order.getAmount())
//                .status(PayStatusConstant.PAY_WAIT)
//                .createTime(date)
//                .updateTime(date)
//                .build();
//        paymentDao.insert(payment);
//        return payment;
//    }
//
//
//    public PayCenterResult callPay(String describe, String totalAmount, String payType) {
//        Map<String, String> params = new HashMap<>();
//        params.put("describe", describe);
//        params.put("totalAmount", totalAmount);
//        params.put("payType", payType);
//        //2 表示 app支付
//        params.put("originType", "2");
//        //立即定位在paycenter是 2
//        params.put("platformType", "2");
//        String url = HttpClientUtils.getGetUrlFromParams(payCenterProperty.getBaseUrl() + payCenterProperty.getPayUrl(), params);
//        LogUtil.info("发起url请求 {}", url);
//        String resultString = HttpClientUtil.sendGet(url);
//        LogUtil.info("请求结果 {}", resultString);
//        PayCenterResult payCenterResult = new PayCenterResult();
//        if (!"".equals(resultString)) {
//            payCenterResult = JSONObject.parseObject(resultString, PayCenterResult.class);
//            if (payCenterResult.getCode() == 0) {
//                //成功
//                return payCenterResult;
//            }
//        }
//        payCenterResult.setCode(-1);
//        return payCenterResult;
//    }
//
//    @Override
//    public Callback decode(String param) {
//        String secretKey = "seeworld";
//        String iv = "54b2d34e";
//        JSONObject jsonObject = null;
//        try {
//            String paramString = DesUtils.decrypt(param, secretKey, iv);
//            jsonObject = JSON.parseObject(paramString);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//        LogUtil.info("解码后的参数 {}", jsonObject);
//        String outTradeNo = jsonObject.getString("outTradeNo");
//        String sendNotify = jsonObject.getString("sendNotify");
//        String tradeNo = jsonObject.getString("tradeNo");
//        String inCome = jsonObject.getString("inCome");
//        Callback callback = Callback.builder()
//                .outTradeNo(outTradeNo)
//                .tradeNo(tradeNo)
//                .sendNotify(sendNotify)
//                .inCome(inCome)
//                .build();
//        return callback;
//    }
//
//    @Override
//    @Transactional
//    public void updatePayment(Callback callback, Integer payStatus) {
//        ClientPayment payment = paymentDao.selectByOutTradeNo(callback.getOutTradeNo());
//        if (payment == null) {
//            throw new BaseException(EErrorType.PAYMENT_NOT_EXIST);
//        }
//        //如果支付信息是支付成功或者支付失败，则直接返回
//        if (PayStatusConstant.PAY_YES.equals(payment.getStatus())
//                || PayStatusConstant.PAY_FAIL.equals(payment.getStatus())) {
//            return;
//        }
//        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        //支付时间
//        Date date = DateTimeUtil.StringToDateTime(utcNowTime);
//        int alter = paymentDao.updatePayStatus(payment.getStatus(), payStatus, callback.getTradeNo(), callback.getOutTradeNo(), date);
//        if (alter == 0) {
//            throw new BaseException(EErrorType.PAYMENT_UPDATE_ERROR);
//        }
//        LogUtil.info("支付单号 {} 支付状态修改成功，状态改为 {}", callback.getOutTradeNo(), payStatus == 1 ? "支付成功" : "支付失败");
//        //修改订单状态
//        String busTradeNo = paymentDao.queryBusTradeNoByOutTradeNo(callback.getOutTradeNo());
//        ClientOrder update = new ClientOrder();
//        update.setUpdateTime(date);
//        update.setStatus(OrderStatusConstant.FINISH_PAY);
//        update.setBusTradeNo(busTradeNo);
//        orderDao.updateByBusTradeNo(update);
//        LogUtil.info("订单号 {} 支付状态修改成功，状态改为 已完成", busTradeNo);
//    }
//
//    @Override
//    @Transactional
//    public Boolean checkPayStatus(String busTradeNo) {
//        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        Date date = DateTimeUtil.StringToDateTime(utcNowTime);
//        //订单生成后30s内查询web，之后都查询paycenter
//        ClientOrder order = orderService.selectByBusTradeNo(busTradeNo);
//        Date createTime = order.getCreateTime();
//        long second = DateUtil.between(createTime, date, DateUnit.SECOND, true);
//        if (second < payCenterProperty.getSecond()) {
//            Integer payStatus = paymentDao.selectPayStatusByBusTradeNo(busTradeNo);
//            if (!PayStatusConstant.PAY_YES.equals(payStatus)) {
//                return false;
//            }
//        } else {
//            ClientPayment payment = paymentDao.selectByPayId(order.getPayId());
//            String outTradeNo = payment.getOutTradeNo();
//            PayCenterResult payCenterResult = queryPayStatusToPaycenter(outTradeNo);
//            if (payCenterResult.getCode().compareTo(-1) == 0) {
//                return false;
//            }
//            //修改支付信息
//            //确定状态 支付中心返回的状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
//            String status = payCenterResult.getData().getStatus();
//            Integer actualPayStatus = null;
//            if ("5".equals(status)) {
//                actualPayStatus = PayStatusConstant.PAY_YES;
//            } else if ("6".equals(status)) {
//                actualPayStatus = PayStatusConstant.PAY_FAIL;
//            } else {
//                LogUtil.info("主动发起支付状态查询，订单号 {} 暂时无法同步到支付状态", outTradeNo);
//                payCenterResult.setCode(-1);
//                return false;
//            }
//            String tradeNo = payCenterResult.getData().getTradeNo();
//            Callback callback = Callback.builder().tradeNo(tradeNo).outTradeNo(outTradeNo).build();
//            updatePayment(callback, actualPayStatus);
//            LogUtil.info("主动发起支付状态查询，订单号 {} 同步到支付状态，状态为 {}", outTradeNo, actualPayStatus.compareTo(PayStatusConstant.PAY_YES) == 0 ? "支付成功" : "支付失败");
//        }
//        return true;
//    }
//
//    @Override
//    @Transactional(rollbackFor=Exception.class)
//    public void ship(String busTradeNo) {
//        LogUtil.info("订单号 {} 开始异步发货", busTradeNo);
//        LogUtil.info("订单号 {} 开始上锁", busTradeNo);
//        //加锁
//        synchronized (this) {
//            String value = redisService.get(orderLockKey + busTradeNo);
//            if (value == null) {
//                redisService.add(orderLockKey + busTradeNo, busTradeNo, 180);
//                LogUtil.info("订单号 {} 上锁成功", busTradeNo);
//            } else {
//                LogUtil.info("订单号 {} 已经被锁定，不能再次上锁，退出发货", busTradeNo);
//                return;
//            }
//        }
//        //确认订单是否已发货
//        try {
//            ClientOrder order = orderService.selectByBusTradeNo(busTradeNo);
//            if (order.getIsShip().equals(IsShipConstant.YES_SHIP)) {
//                LogUtil.info("订单号 {} 已经发货成功，无需再发货", busTradeNo);
//                //释放锁
//                redisService.del(orderLockKey + busTradeNo);
//                LogUtil.info("订单号 {} 释放锁成功", busTradeNo);
//                return;
//            }
//            LogUtil.info("订单号 {} 开始发货", busTradeNo);
//
//            ClientPackage aPackage = null;
//            if (IsComposePackConstant.NO.equals(order.getIsComposePack())) {
//                aPackage = packageService.queryPackageById(order.getPackId());
//                Ship ship = ShipFactory.getShip(aPackage);
//                ship.ship(order, null);
//            } else {
//                aPackage = new ClientPackage();
//                aPackage.setCategory(PackageCategoryConstant.BIND);
//                Ship ship = ShipFactory.getShip(aPackage);
//                ship.ship(order, aPackage);
//            }
//        } catch (Exception e) {
//            LogUtil.info("订单号 {} 发货出现异常", busTradeNo);
//            LogUtil.error("订单号 {} 发货出现异常", busTradeNo);
//            LogUtil.error(e.getMessage(),e);
//            //手动回滚事务
//            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
//        } finally {
//            //释放锁
//            redisService.del(orderLockKey + busTradeNo);
//            LogUtil.info("订单号 {} 释放锁成功", busTradeNo);
//        }
//        LogUtil.info("订单号 {} 结束发货", busTradeNo);
//    }
//
//    @Override
//    public PayCenterResult queryPayStatusToPaycenter(String outTradeNo) {
//        Map<String, String> params = new HashMap<>();
//        params.put("outTradeNo", outTradeNo);
//        String url = HttpClientUtils.getGetUrlFromParams(payCenterProperty.getBaseUrl() + payCenterProperty.getGetPayStatus(), params);
//        LogUtil.info("发起url请求 {}", url);
//        String resultString = HttpClientUtil.sendGet(url);
//        LogUtil.info("请求结果 {}", resultString);
//        PayCenterResult payCenterResult = new PayCenterResult();
//        if (!"".equals(resultString)) {
//            payCenterResult = JSONObject.parseObject(resultString, PayCenterResult.class);
//            if (payCenterResult.getCode() == 0) {
//                //成功
//                return payCenterResult;
//            }
//        }
//        payCenterResult.setCode(-1);
//        return payCenterResult;
//    }
//
//    @Override
//    public List<GetOrderInfoListVO> getOrderInfoList(GetOrderInfoListDTO getOrderInfoListDTO) {
//        ToClientUser tokenUser = shiroService.getToClientUser();
//        List<GetOrderInfoListVO> list = orderDao.getOrderInfoList(getOrderInfoListDTO, tokenUser.getUserId());
//        return list;
//    }
//
//    @Override
//    public String queryBusTradeNoByOutTradeNo(String outTradeNo) {
//        return paymentDao.queryBusTradeNoByOutTradeNo(outTradeNo);
//    }
//
//    @Override
//    public GetOrderInfoListVO getOrderInfo(String busTradeNo) {
//        return orderDao.getOrderInfo(busTradeNo);
//    }
}
