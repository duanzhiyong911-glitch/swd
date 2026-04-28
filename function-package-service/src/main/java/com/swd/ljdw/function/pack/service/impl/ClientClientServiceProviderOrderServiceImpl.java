package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.IsShipConstant;
import com.swd.ljdw.function.pack.constant.OrderStatusConstant;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.OrderRelate;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.CalculatedAmountVO;
import com.swd.ljdw.function.pack.entity.pojo.car.MachineDetail;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GiftInfoVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.ServiceOrdeStatusVO;
import com.swd.ljdw.function.pack.enums.PayTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientServiceProviderOrderMapper;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ServiceProviderOrderServiceImpl :  服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：ServiceProviderOrderDTO serviceProviderOrderDTO
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientClientServiceProviderOrderServiceImpl extends ServiceImpl<ClientServiceProviderOrderMapper, ClientServiceProviderOrder> implements IClientServiceProviderOrderService {
	/**
	 * mapper接口
	 */
	private final ClientServiceProviderOrderMapper clientServiceProviderOrderMapper;

	@Autowired
	private RedisService redisService;

	@Autowired
	private ClientOrderService clientOrderService;

	@Autowired
	private ThreadPoolTaskExecutor orderShipThreadPool;

	@Autowired
	private CarService carService;

	@Autowired
	private ClientPackageService clientPackageService;

	@Autowired
	private ClientImeiPackageUpdateRecordService clientImeiPackageUpdateRecordService;

	@Autowired
	private IOrderRelateService orderRelateService;

	@Autowired
	@Qualifier("coreTransactionManager")
	DataSourceTransactionManager dataSourceTransactionManager;

	@Autowired
	private MQProducer mQProducer;

	@Autowired
	private ClientGiftDeviceRecordService clientGiftDeviceRecordService;

	@Autowired
	private RemotePayCenterServiceImpl remotePayCenterServiceImpl;

	@Autowired
	private ClientPayService clientPayService;

	private static final String orderLockKey = "serviceProviderOrder.lock.";

	private static final Integer proportion = 10;

	private static final Long MAX_QUERY_TIME = 60L;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}



	@Override
	public List<ServiceProviderOrderListDTO> listOrderPage(ServiceProviderOrderQueryDTO queryDTO) {
		List<ServiceProviderOrderListDTO> list = clientServiceProviderOrderMapper.listOrderPage(queryDTO);
		if (CollUtil.isNotEmpty(list)){
			for (ServiceProviderOrderListDTO dto : list) {
				dto.setPayer(dto.getPayUserName()+"("+dto.getPayUserAccount()+")");
				if (null == dto.getType()){
					// 支付类型为null先设置为账户支付
					dto.setType(PayTypeEnum.LJDW_ACCOUNT.getType());
				}
			}
		}
		return list;
	}

	@Override
	public Integer countOrder(ServiceProviderOrderQueryDTO queryDTO){
		return clientServiceProviderOrderMapper.countOrder(queryDTO);
	}

	@Override
	public BigDecimal calcOrderTotalAccount(ServiceProviderOrderQueryDTO queryDTO) {
		return clientServiceProviderOrderMapper.calcOrderTotalAccount(queryDTO);
	}

	@Override
	public ServiceProviderOrderDetailDTO getDetailById(String id) {
		ServiceProviderOrderDetailDTO dto = clientServiceProviderOrderMapper.getDetailById(id);
		dto.setPayer(dto.getPayUserName()+"("+dto.getPayUserAccount()+")");
		return dto;
	}

	@Override
	public List<MachineDetail> getMachineDetail(ServiceProviderOrderMachineDetailReq req) {
		return clientGiftDeviceRecordService.getMachineDetail(req);
	}

	@Override
	public Integer countMachineDetail(ServiceProviderOrderMachineDetailReq req) {
		return clientGiftDeviceRecordService.countMachineDetail(req);
	}

	@Override
	public List<ServiceProviderOrderListDTO> listOrder(ServiceProviderOrderQueryDTO queryDTO) {
		List<ServiceProviderOrderListDTO> list = clientServiceProviderOrderMapper.listOrder(queryDTO);
		if (CollUtil.isNotEmpty(list)){
			for (ServiceProviderOrderListDTO dto : list) {
				dto.setPayer(dto.getPayUserName()+"("+dto.getPayUserAccount()+")");
				if (null == dto.getType()){
					// 支付类型为null先设置为账户支付
					dto.setType(PayTypeEnum.LJDW_ACCOUNT.getType());
				}
			}
		}
		return list;
	}

	
	@Override
	public ClientServiceProviderOrder selectOne(ClientServiceProviderOrder clientServiceProviderOrder) {
		QueryWrapper<ClientServiceProviderOrder> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(clientServiceProviderOrder);
		ClientServiceProviderOrder clientServiceProviderOrderDo = clientServiceProviderOrderMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(clientServiceProviderOrderDo)) {
			return clientServiceProviderOrderDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchIds(List<String> ids) {
		return clientServiceProviderOrderMapper.deleteBatchIds(ids);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(ClientServiceProviderOrder clientServiceProviderOrder) {
		Date nowDate = DateTimeUtil.getUTCDate();
		clientServiceProviderOrder.setId(snowflakeId());
		clientServiceProviderOrder.setUpdateTime(nowDate);
		clientServiceProviderOrder.setCreateTime(nowDate);
		return clientServiceProviderOrderMapper.insert(clientServiceProviderOrder);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(ClientServiceProviderOrder clientServiceProviderOrder) {
		if (ObjectUtil.isEmpty(clientServiceProviderOrder)) {
			return -1;
		}
		LambdaUpdateWrapper<ClientServiceProviderOrder> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(ClientServiceProviderOrder::getId, clientServiceProviderOrder.getId());
	    clientServiceProviderOrder.setUpdateTime(DateTimeUtil.getUTCDate());
		return clientServiceProviderOrderMapper.update(clientServiceProviderOrder, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<ClientServiceProviderOrder> clientServiceProviderOrderList) {
		if (CollUtil.isNotEmpty(clientServiceProviderOrderList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (ClientServiceProviderOrder clientServiceProviderOrder : clientServiceProviderOrderList) {
				clientServiceProviderOrder.setId(snowflakeId());
				clientServiceProviderOrder.setCreateTime(nowDate);
				clientServiceProviderOrder.setUpdateTime(nowDate);
			}
			saveBatch(clientServiceProviderOrderList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<ClientServiceProviderOrder> clientServiceProviderOrderList) {
		if (CollUtil.isNotEmpty(clientServiceProviderOrderList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (ClientServiceProviderOrder clientServiceProviderOrder : clientServiceProviderOrderList) {
				clientServiceProviderOrder.setUpdateTime(nowDate);
			}
			updateBatchById(clientServiceProviderOrderList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateOrderStatus(String busTradeNo) {
		//修改订单状态
		String utcNowTime = DateTimeUtil.getUTCNowTime();
		//支付时间
		Date date = DateTimeUtil.stringToDateTime(utcNowTime);
		LambdaUpdateWrapper<ClientServiceProviderOrder> update = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class)
				.set(ClientServiceProviderOrder::getUpdateTime, date)
				.set(ClientServiceProviderOrder::getStatus, OrderStatusConstant.FINISH_PAY)
				.eq(ClientServiceProviderOrder::getBusTradeNo, busTradeNo);
		clientServiceProviderOrderMapper.update(null,update);
		log.info("订单号 {} 支付状态修改成功，状态改为 已完成", busTradeNo);
	}

	@Override
	public void serviceProviderOrderShip(String busTradeNo) {
		orderShipThreadPool.execute(()->{
			this.ship(busTradeNo);
		});
	}


	@Override
	public void ship(String busTradeNo) {
		String uuid = StringUtil.getUUID();
		TransactionStatus transactionStatus = null;
		//加锁
		ClientServiceProviderOrder order = null;
		Boolean flag = Boolean.FALSE;
		try {
			log.info("企业（服务商）订单号 {} 开始异步发货", busTradeNo);
			log.info("企业（服务商）订单号 {} 开始上锁", busTradeNo);
			flag = tryLock(busTradeNo, uuid);
			if (!flag) {
				return;
			}
			//确认订单是否已发货
			order = selectByBusTradeNo(busTradeNo);
			if (order.getIsShip().equals(IsShipConstant.YES_SHIP)) {
				log.info("企业（服务商）订单号 {} 已经发货成功，无需再发货", busTradeNo);
				//释放锁
				releaseLock(uuid, busTradeNo);
				log.info("企业（服务商）订单号 {} 释放锁成功", busTradeNo);
				return;
			}
		}catch (Exception e) {
			log.info("企业（服务商）订单号 {} 发货出现异常", busTradeNo);
			log.error("企业（服务商）订单号 {} 发货出现异常", busTradeNo);
			log.error(e.getMessage(),e);
			//添加补发货标识
			updateReShip(busTradeNo);
			//释放锁
			releaseLock(uuid,busTradeNo);
			log.info("企业（服务商）订单号 {} 释放锁成功",busTradeNo);
			return;
		}
		try {
			//手动开启事务
			DefaultTransactionDefinition def = new DefaultTransactionDefinition();
			// 设置事务传播行为
			def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
			transactionStatus = dataSourceTransactionManager.getTransaction(def);
			log.info("企业（服务商）订单号 {} 开始发货", busTradeNo);
			//生成虚拟订单
			VirtualOrderDTO dto = generateVirtualOrder(order);
			log.info("企业（服务商）订单号 {} 功能发货结束，开始修改订单信息", busTradeNo);
			updateOrderShipStatus(order.getBusTradeNo(),IsShipConstant.SHIPING);
			log.info("企业（服务商）订单号 {} 修改订单信息完成", busTradeNo);
			//生成赠送记录
			log.info("企业（服务商）订单号 {} 生成赠送记录", busTradeNo);
			clientImeiPackageUpdateRecordService.recordImeiPackageUpdateInfo(null,dto.getImeis(),dto.getPackId(),dto.getImeiAndOrderId(),order);
			//手动提交事务
			dataSourceTransactionManager.commit(transactionStatus);
			//发送mq
			for (String no : dto.getBusTradeNos()) {
				mQProducer.sendEndowPackageToQueue(RocketMQConstant.TOPIC_CLIENT_ENDOW_PACKAGE, no);
			}
		}catch (Exception e){
			log.info("企业（服务商）订单号 {} 发货出现异常", busTradeNo);
			log.error("企业（服务商）订单号 {} 发货出现异常", busTradeNo);
			log.error(e.getMessage(),e);
			//手动回滚事务
			dataSourceTransactionManager.rollback(transactionStatus);
			//添加补发货标识
			updateReShip(busTradeNo);
		}finally {
			//释放锁
			releaseLock(uuid,busTradeNo);
			log.info("企业（服务商）订单号 {} 释放锁成功",busTradeNo);
		}
		log.info("企业（服务商）订单号 {} 结束发货", busTradeNo);
	}

	@Override
	public void updateOrderShipStatus(String busTradeNo, Integer status) {
		LambdaUpdateWrapper<ClientServiceProviderOrder> update = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class)
				.set(ClientServiceProviderOrder::getIsShip, status)
				.eq(ClientServiceProviderOrder::getBusTradeNo, busTradeNo);
		clientServiceProviderOrderMapper.update(null,update);
	}

	public VirtualOrderDTO generateVirtualOrder(ClientServiceProviderOrder order) {
		ClientPackage pack = clientPackageService.getById(order.getPackId());
		String deviceIdList = order.getDeviceIdList();
		List<Long> deviceIds = null;
		List<String> imeis = null;
		Map<String,Long> map = null;
		if (StrUtil.isNotEmpty(deviceIdList)){
			deviceIds = Arrays.stream(deviceIdList.split(",")).map(Long::parseLong).collect(Collectors.toList());
			List<CarDto> cars = carService.getBaseByCarIds(deviceIds);
			if (CollUtil.isNotEmpty(cars)){
				imeis = cars.stream().map(CarDto::getImei).collect(Collectors.toList());
				map = cars.stream().collect(Collectors.toMap(CarDto::getImei,CarDto::getCarId));
			}else {
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			}
		}
		VirtualOrderDTO dto = clientOrderService.generateVirtualOrder(imeis, order.getPackId(), map, order.getPackLogId(), pack);
		//主订单和虚拟订单关联
		List<OrderRelate> orderRelates = new ArrayList<>();
		dto.getImeiAndOrderId().values().forEach(orderId ->{
			OrderRelate orderRelate = OrderRelate.builder().providerOrderId(order.getId()).sonOrderId(orderId).build();
			orderRelates.add(orderRelate);
		});
		orderRelateService.insertBatch(orderRelates);
		return dto;
	}

	private void updateReShip(String busTradeNo) {
		LambdaUpdateWrapper<ClientServiceProviderOrder> update = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class)
				.set(ClientServiceProviderOrder::getIsReship, YseOrNoConstant.YES)
				.eq(ClientServiceProviderOrder::getBusTradeNo, busTradeNo);
		clientServiceProviderOrderMapper.update(null,update);
	}

	private void releaseLock(String uuid, String busTradeNo) {
		log.info(" uuid 释放锁 {} " , uuid);
		String value = redisService.get(orderLockKey + busTradeNo);
		String result = uuid + busTradeNo;
		if(result.equals(value)){
			redisService.del(orderLockKey + busTradeNo);
		}
	}

	private Boolean tryLock(String busTradeNo, String uuid) {
		log.info("uuid 加锁 {}",uuid);
		if(redisService.setNx(orderLockKey + busTradeNo,uuid + busTradeNo,10, TimeUnit.SECONDS)){
			//加锁成功
			log.info("服务商订单号 {} 加锁成功",busTradeNo);
			return true;
		}else {
			log.info("服务商订单号 {} 已经被锁定，不能再次上锁，退出发货",busTradeNo);
			return false;
		}
	}

	public ClientServiceProviderOrder selectByBusTradeNo(String busTradeNo) {
		LambdaQueryWrapper<ClientServiceProviderOrder> query = Wrappers.lambdaQuery(ClientServiceProviderOrder.class)
				.eq(ClientServiceProviderOrder::getBusTradeNo, busTradeNo);
		return this.getOne(query);
	}

	@Override
	public GiftInfoVO getGiftInfo(Long entId) {
		String ter = RedisUtil.getPackageGiftKey(entId);
		String deviceCountStr = redisService.get(ter, RedisConstant.DEVICE_COUNT);
		String totalGiftCountStr = redisService.get(ter, RedisConstant.TOTAL_GIFT_COUNT);
		String remainGiftCountStr = redisService.get(ter, RedisConstant.REMAIN_GIFT_COUNT);
		Integer deviceCount = null;
		Integer totalGiftCount = null;
		Integer remainGiftCount = null;
		if (StrUtil.isNotEmpty(deviceCountStr)){
			deviceCount = Integer.valueOf(deviceCountStr);
		}
		if (StrUtil.isNotEmpty(totalGiftCountStr)){
			totalGiftCount = Integer.valueOf(totalGiftCountStr);
		}
		if (StrUtil.isNotEmpty(remainGiftCountStr)){
			remainGiftCount = Integer.valueOf(remainGiftCountStr);
		}
		return GiftInfoVO.builder().
				totalDevice(deviceCount).
				totalGiftCount(totalGiftCount).
				remainGiftCount(remainGiftCount).
				proportion(proportion).build();
	}

	@Override
	public Long subGiftInfo(Long entId,Long stepNumber) {
		String ter = RedisUtil.getPackageGiftKey(entId);
		Long hincre = redisService.hincre(ter, RedisConstant.REMAIN_GIFT_COUNT, -stepNumber);
		return hincre;
	}


	@Override
	public Long addGiftInfo(Long entId,Long stepNumber) {
		String ter = RedisUtil.getPackageGiftKey(entId);
		Long hincre = redisService.hincre(ter, RedisConstant.REMAIN_GIFT_COUNT, stepNumber);
		return hincre;
	}

	@Override
	public List<String> queryCompensateOrder() {
		return clientServiceProviderOrderMapper.queryCompensateOrder();
	}

	@Override
	public List<Long> queryShippingOrder() {
		return clientServiceProviderOrderMapper.queryShippingOrder();
	}

	@Override
	public void batchUpdateOrderShipStatus(List<Long> finishShipOrderIds, Integer status) {
		LambdaUpdateWrapper<ClientServiceProviderOrder> update = Wrappers.lambdaUpdate(ClientServiceProviderOrder.class)
				.set(ClientServiceProviderOrder::getIsShip, status)
				.in(ClientServiceProviderOrder::getId, finishShipOrderIds);
		clientServiceProviderOrderMapper.update(null,update);
	}

	@Override
	@Transactional
	public ServiceOrdeStatusVO getProviderOrderStatus(String outTradeNo) {
		ServiceOrdeStatusVO serviceOrdeStatusVO = new ServiceOrdeStatusVO();

		LambdaQueryWrapper<ClientPayment> paymentQueryWrapper = Wrappers.lambdaQuery(ClientPayment.class);
		paymentQueryWrapper.eq(ClientPayment::getOutTradeNo, outTradeNo);
		ClientPayment clientPayment = clientPayService.getOne(paymentQueryWrapper);

		Date date = DateTimeUtil.getUTCDate();
		Date createTime = clientPayment.getCreateTime();
		long second = DateUtil.between(createTime, date, DateUnit.SECOND, true);
		if (second < MAX_QUERY_TIME) {
			if (clientPayment.getStatus().equals(1)) {
				serviceOrdeStatusVO.setPayStatus(PayStatusConstant.PAY_YES);
				return serviceOrdeStatusVO;
			}
		}
		LambdaQueryWrapper<ClientServiceProviderOrder> queryWrapper = Wrappers.lambdaQuery(ClientServiceProviderOrder.class);
		queryWrapper.eq(ClientServiceProviderOrder::getPayId, clientPayment.getPayId());
		ClientServiceProviderOrder clientServiceProviderOrder = clientServiceProviderOrderMapper.selectOne(queryWrapper);

		PayCenterResult payCenterResult = remotePayCenterServiceImpl.queryPayStatusToPaycenter(outTradeNo);
		if (null == payCenterResult || payCenterResult.getCode() == -1 || null == payCenterResult.getData()) {
			log.info("订单号 {} 暂未支付成功", outTradeNo);
			serviceOrdeStatusVO.setPayStatus(PayStatusConstant.PAY_NOT);
			return serviceOrdeStatusVO;
		}
		//确定状态 支付中心返回的状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
		String status = payCenterResult.getData().getStatus();
		Integer actualPayStatus = null;
		if ("5".equals(status)) {
			actualPayStatus = PayStatusConstant.PAY_YES;
			serviceOrdeStatusVO.setPayStatus(PayStatusConstant.PAY_YES);
		} else if ("6".equals(status)) {
			actualPayStatus = PayStatusConstant.PAY_FAIL;
			serviceOrdeStatusVO.setPayStatus(PayStatusConstant.PAY_FAIL);
		}
		String busTradeNo = clientServiceProviderOrder.getBusTradeNo();
		String tradeNo = payCenterResult.getData().getTradeNo();
		Callback callback = Callback.builder().tradeNo(tradeNo).outTradeNo(outTradeNo).build();
		// 修改支付信息和订单状态，平台账号加余额，生成收支明细
		clientPayService.updatePaymentAndServiceProviderOrder(callback, actualPayStatus, clientServiceProviderOrder);
		// 异步发货
		this.serviceProviderOrderShip(busTradeNo);
		return serviceOrdeStatusVO;
	}

	@Override
	public JsonResult<CalculatedAmountVO> calculatePayment(CalculatedAmountDTO amountDTO) {
		// 校验套餐
		LambdaQueryWrapper<ClientPackage> queryWrapper = Wrappers.lambdaQuery(ClientPackage.class);
		queryWrapper.eq(ClientPackage::getPackId, amountDTO.getPackId());
		ClientPackage aClientPackage = clientPackageService.getOne(queryWrapper);
		if (Objects.isNull(aClientPackage)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}

		List<String> deviceIdList = null;
		Integer equipmentCount = null;
		String deviceIds = amountDTO.getDeviceIds();
		if (!CharSequenceUtil.isEmpty(deviceIds)) {
			String[] devices = deviceIds.split(",|，");
			deviceIdList = Arrays.stream(devices).collect(Collectors.toList());
			equipmentCount = deviceIdList.size();
			if (deviceIdList.stream().distinct().count() != equipmentCount) {
				log.error("存在重复的IMEI号！");
				throw new BaseException(DetailedErrorType.REPEAT_PARAM);
			}
			if (equipmentCount > 50) {
				log.error("设备数量超过50个！");
				throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
			}
//            if (equipmentCount > createDTO.getResidueDegree()) {
//                log.error("设备数量大于剩余次数！");
//                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
//            }
		}

		// 设备校验
		if (!CollectionUtils.isEmpty(deviceIdList)) {
			deviceIdList.forEach(imei -> {
                CarDto car = carService.getByImei(imei);
                // 当设备号系统中不存在时，则提示设备号不存在；
                if (Objects.isNull(car)) {
                    log.error("设备号:{}不存在", imei);
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                // 当设备号存在不属于本级服务商，则提示存在不属于你的设备；
                if (!car.getUserId().equals(amountDTO.getUserId())) {
                    log.error("存在设备号:{} 不属于用户 {} 的设备", imei, amountDTO.getUserId());
                    throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
                }
			});
		}
		BigDecimal amount = aClientPackage.getPrimePrice().multiply(new BigDecimal(deviceIdList.size()));

		CalculatedAmountVO calculatedAmountVO = new CalculatedAmountVO();
		calculatedAmountVO.setAmount(amount.toString());
		return JsonResponseUtil.succ(calculatedAmountVO);
	}
}
