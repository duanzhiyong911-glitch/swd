package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.config.OrderTypeTransCodeConfig;
import com.swd.ljdw.device.config.SnowFlakeComponent;
import com.swd.ljdw.device.constant.*;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.dto.mid.*;
import com.swd.ljdw.device.entity.dto.req.BatchControlReqDto;
import com.swd.ljdw.device.entity.dto.res.BatchControlResDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.TerminalOrder;
import com.swd.ljdw.device.entity.po.TerminalOrderParameter;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.business.VoiceControlDto;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.entity.pojo.vo.OrderTypeVo;
import com.swd.ljdw.device.entity.pojo.vo.UserCarVo;
import com.swd.ljdw.device.entity.pojo.vo.VoiceCheckOnlineVo;
import com.swd.ljdw.device.entity.pojo.vo.VoiceStatusVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.bussiness.VoiceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.collection.CompositeCollection;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.expression.Expression;
import org.springframework.expression.ParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service("remoteControlService")  
public class RemoteControlServiceImpl implements RemoteControlService {
	@Autowired
    private RedisService redisService;
	@Autowired
	private AuthService authService;
	@Autowired
	private OrderLogService orderLogService;
	@Autowired
	private MQProducer mQProducer;
	@Autowired
	private CarService carService;
	@Autowired
	private VoiceMessageRelevancyService voiceMessageRelevancyService;
	@Autowired
	private VoiceMessageService voiceMessageService;
	@Autowired
	private TerminalOrderService terminalOrderService;
	@Autowired
	private TerminalOrderParameterService terminalOrderParameterService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private UserService userService;
	@Autowired
	private EhcacheService ehcacheService;
	@Autowired
	private MachineTypeService machineTypeService;
	@Autowired
	private OrderTypeTransCodeConfig orderTypeTransCodeConfig;

	@Value("${order.trans-code.order-id-parameter-name}")
	private String orderIdParameterNameTransCode;

	private static final SpelExpressionParser PARSER = new SpelExpressionParser();

    @Autowired
    private ThreadPoolTaskExecutor remoteControlThreadPool;

	/**
	 * 录音指令 记录执行及回复过程
	 * @author: saiuna
	 * @Date: 2020/11/18  17:39
	 * @return
	 */
	@Override
	public JsonResult<String> voiceControl(TokenUser tokenUser, RemoteControl remoteControl) {
		Integer fkIdType = remoteControl.getFkIdType();
		Long fkId = remoteControl.getFkId();
		String lang = remoteControl.getLang();
		Long carId = remoteControl.getCarId();
		Integer voiceType = remoteControl.getVoiceType();

		/**判断用户是否有操作的权限*/
		authService.checkDeviceAuth(tokenUser, remoteControl.getCarId());

		CarDto car=carService.getByCarId(carId);
		String imei = car.getImei();
		if(car==null || StringUtil.isBlank(imei)){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		//车辆未激活时 不发送指令
		if (car.getActiveTime() == null) {
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}

		/**生成流水号*/
		String serNO=StringUtil.getUUID();

		UserCarVo userCarVo = new UserCarVo();
		userCarVo.setCarId(carId);
		userCarVo.setFkId(fkId);
		userCarVo.setFkIdType(fkIdType);
		userCarVo.setMachineName(car.getMachineName());
		userCarVo.setImei(imei);
		userCarVo.setSerNO(serNO);
		userCarVo.setVoiceType(remoteControl.getVoiceType());

		//是否在线 录音暂不支持离线指令
		VoiceCheckOnlineVo checkOnlineVo = checkOnLine(remoteControl, car, userCarVo);
		if (Objects.nonNull(checkOnlineVo) && Objects.equals(checkOnlineVo.getOnline(), Boolean.FALSE)) {
			return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}

		if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
			//unlock device 30s
			voiceMessageService.updateDeviceLockTime(imei, 30);
			//先直接10秒后解锁
//			voiceMessageService.updateDeviceLockTime(imei, 10);
			//update the last time auto-record order updateTime ,which the updateTime is null
			VoiceMessageDto message = voiceMessageService.getLastTimeAutoRecordByCarId(carId);
			if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
				message.setUpdateTime(DateTimeUtil.getUTCNowTime());
//				voiceMessageService.updateById(message);
				voiceMessageService.syncUpdateById(message);
			}
		} else {
			//设备是否录音中
			Boolean isRecording = voiceMessageService.checkDeviceIsRecording(imei);
			if (isRecording) {
				return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
			}

			voiceMessageService.lockDeviceByVoiceType(voiceType, imei,null);
			//手动未完成切成自动，也要更新上一次的手动的结束时间
			VoiceMessageDto message = voiceMessageService.getLastTimeManualRecordByCarId(carId);
			if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
				message.setUpdateTime(DateTimeUtil.getUTCNowTime());
				voiceMessageService.updateById(message);
			}
		}

//		//上锁 modified by saiuna , 自动录音才上锁
//		if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
//			voiceMessageService.lockDeviceByVoiceType(voiceType, imei);
//		}
//
//		//update the previous manual record
//		if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
//			//锁10秒
//			voiceMessageService.updateDeviceLockTime(imei, 10);
//		}
		String time=DateTimeUtil.getUTCNowTime();
		//1.start record voice message
		//1.1 record the order value
		VoiceMessageDto first = new VoiceMessageDto();
		VoiceUtil.setCommomVoiceMessage(first, userCarVo);
		first.setMsg(remoteControl.getParamName());
		first.setSender(VoiceConstant.SENDER_USER);
		first.setCreateTime(time);
		voiceMessageService.saveIndependent(first);

		//2 record the order Success or not
		VoiceMessageDto sencod = new VoiceMessageDto();
		VoiceUtil.setCommomVoiceMessage(sencod, userCarVo);
		//2.1 deal order （开/关 自动录音....）
		sencod.setMsg("Order Execute");
		//让maintain每五秒检查 执行回复2 的状态  (check the order succ or not )
		sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
		sencod.setState(VoiceConstant.StateEnum.SEND_OUT.getCode());
		sencod.setCreateTime(DateTimeUtil.add(time,1, Calendar.SECOND));
		voiceMessageService.saveIndependent(sencod);

		//3. 手动录音补执行结果数据  3分钟后检测是否录音成功，后续修改该状态（定时任务检测）若成功则设置为 EXECUT_RESULT 执行结果成功
		if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
			sencod.setMsg("Manual Recording");
			sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.WAIT_CHECK.getCode());
			sencod.setCreateTime(time);
			voiceMessageService.saveIndependent(sencod);
		} else if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
			sencod.setMsg("Auto Recording");
			sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode());
			sencod.setCreateTime(time);
			voiceMessageService.saveIndependent(sencod);
		}

		/**设置IMEI 及流水号*/
		remoteControl.setSerNO(serNO);
		remoteControl.setImei(car.getImei());
		// todo RocketMQ改造，这里的ter.[imei] gate对应的value值上线时需要修改
		String queueKey=redisService.get(RedisUtil.getTerHashId(car.getImei()),RedisConstant.REDIS_TER_GATE_QUEUE);

		if(queueKey==null){
			throw new BaseException(AbbreviatedErrorType.BUSINESS_DATA_ERROR);
		}

		/**发送消息到对应的队列*/
		TerControl terControl=new TerControl();
		terControl.setControlType(remoteControl.getControlType());
		terControl.setImei(car.getImei());
		terControl.setControlName(remoteControl.getParamName());
		terControl.setControlParam(remoteControl.getParamValue());

		MqMsg mqMsg=new MqMsg(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,serNO,MqConstant.EXCHANGE_UP_ORDER,MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,terControl,0);
		/**发送消息到队列*/
		mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));

		//缓存 好让maintain 定期5s更新
		editCmdCache(serNO, remoteControl);
		mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
		editCmdMqMsgCache(serNO, mqMsg);

		/**持久化发送日志*/
		VoiceControlDto controlDto = new VoiceControlDto();
		BeanUtils.copyProperties(remoteControl, controlDto);
		controlDto.setCarNO(car.getCarNO());
		controlDto.setMachineName(car.getMachineName());
		controlDto.setVoiceType(voiceType);
		orderLogService.insertOnlineByRemote(controlDto);

		//设置录音消息列表
		VoiceMessageRelevancyDto voiceMessageRelevancy = new VoiceMessageRelevancyDto();
		voiceMessageRelevancy.setImei(car.getImei());
		voiceMessageRelevancy.setFkId(fkId);
		voiceMessageRelevancy.setFkIdType(fkIdType);
		VoiceMessageRelevancyDto voiceMessageRelevancy1 = voiceMessageRelevancyService.findByImei(voiceMessageRelevancy);
		if (voiceMessageRelevancy1 == null) {
			String id = UUID.randomUUID().toString().replace("-", "").toLowerCase();
			String nowTime = DateTimeUtil.getNowTime();
			voiceMessageRelevancy.setId(id);
			voiceMessageRelevancy.setCreateTime(nowTime);
			voiceMessageRelevancyService.insertVoiceMessageRelevancy(voiceMessageRelevancy);
		}

		return JsonResponseUtil.succ(serNO);
	}

	@Override
	public VideoListResDto getVideoListRes(String serNO) {
		VideoListResDto videoListResDto = JSONObject.parseObject(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST+serNO), VideoListResDto.class);
		if (videoListResDto == null) {
			return videoListResDto;
		}
		List<VideoResourceListDto> originList = videoListResDto.getVideoResourceLists();
		VideoListResDto videoListCache = JSONObject.parseObject(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNO), VideoListResDto.class);
		if (videoListCache == null) {
			List<VideoResourceListDto> newVideoResource = originList.stream().sorted((o1, o2) -> o2.getBeginTime().compareTo(o1.getBeginTime())).collect(Collectors.toList());
			videoListResDto.setVideoResourceLists(newVideoResource);
			redisService.add(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNO, JSONObject.toJSONString(videoListResDto), 300);
		}
		return videoListResDto;
	}

	@Override
	public VoiceCheckOnlineVo checkOnLine(RemoteControl remoteControl, CarDto car, UserCarVo userCarVo) {
		String onLine = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ONLINE);
		if (StringUtil.isBlank(onLine) || onLine.equals("0")) {
			String time=DateTimeUtil.getUTCNowTime();
			VoiceMessageDto first = new VoiceMessageDto();
			VoiceUtil.setCommomVoiceMessage(first, userCarVo);
			first.setMsg(remoteControl.getParamName());
			first.setSender(VoiceConstant.SENDER_USER);
			first.setCreateTime(time);
			voiceMessageService.saveIndependent(first);

			//设备离线
			VoiceMessageDto offline = new VoiceMessageDto();
			BeanUtils.copyProperties(first, offline);
			offline.setState(VoiceConstant.StateEnum.FAIL.getCode());
			offline.setMsg(VoiceConstant.MSG_CAR_OFFLINE);
//				offline.setSender(VoiceConstant.SENDER_USER);
			offline.setMsgType(VoiceConstant.ExpireMsgTypeEnum.OFFICE.getCode());
			offline.setCreateTime(time);
			voiceMessageService.saveIndependent(offline);
			return new VoiceCheckOnlineVo(Boolean.FALSE);
		}
		return new VoiceCheckOnlineVo(Boolean.TRUE);
	}

	@Override
	public RemoteControlResDto control(RemoteControl remoteControl) {
		String serNO = remoteControl.getSerNO();
		if (StringUtil.isBlank(serNO)) {
			//生成流水号
			serNO= StringUtil.getUUID();
			remoteControl.setSerNO(serNO);
		}
		CarDto carDto =carService.getByCarId(remoteControl.getCarId());
		if(carDto ==null){
			throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
		}
		//车辆未激活时 不发送指令
		if (carDto.getActiveTime() == null) {
			throw new BaseException(ErrorTranslateCode.DEVICE_NOT_ACTIVE);
		}
		//设置IMEI
		remoteControl.setImei(carDto.getImei());
		// todo RocketMQ改造，这里的ter.[imei] gate对应的value值上线时需要修改
		String queueKey=redisService.get(RedisUtil.getTerHashId(carDto.getImei()),RedisConstant.REDIS_TER_GATE_QUEUE);

		if(queueKey==null){
			throw new BaseException(ErrorTranslateCode.DEVICE_NOT_ONLINE);
		}
		//发送消息到对应的队列
		TerControl terControl=new TerControl();
		terControl.setControlType(remoteControl.getControlType());
		terControl.setImei(carDto.getImei());
		terControl.setControlName(remoteControl.getParamName());
		terControl.setControlParam(remoteControl.getParamValue());
		terControl.setStartTime(remoteControl.getStartTime());
		terControl.setEndTime(remoteControl.getEndTime());
		terControl.setMemorizerType(remoteControl.getMemorizerType());
		terControl.setPlayBackWay(remoteControl.getPlayBackWay());
		terControl.setFastForwardOrRewindMultiplier(remoteControl.getFastForwardOrRewindMultiplier());
		terControl.setReissueInstructions(remoteControl.getReissueInstructions());
		terControl.setTextType(remoteControl.getTextType());
		MqMsg mqMsg=new MqMsg(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,serNO, MqConstant.EXCHANGE_UP_ORDER,MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,terControl,0);

		//发送消息到队列
		mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));

		//缓存
		editCmdCache(serNO, remoteControl);
		mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
		editCmdMqMsgCache(serNO, mqMsg);

		//持久化发送日志
		OrderLogDto orderLogDto =new OrderLogDto();
		orderLogDto.setSerNO(serNO);
		orderLogDto.setFkIdType(remoteControl.getFkIdType());
		orderLogDto.setFkId(remoteControl.getFkId());
		orderLogDto.setCarId(remoteControl.getCarId());
		orderLogDto.setImei(carDto.getImei());
		orderLogDto.setMachineName(carDto.getMachineName());
		orderLogDto.setCarNO(carDto.getCarNO());
		orderLogDto.setOrderType(String.valueOf(remoteControl.getControlType()));
		orderLogDto.setOrderValue(remoteControl.getParamName());
		if (remoteControl.getTextType() != null && remoteControl.getTextType() == 1){
			//S312L,D80L 语音播报
			orderLogDto.setOrderValue("All*SET*VoideBroadCast");
		}else {
			orderLogDto.setOrderValue(remoteControl.getParamName());
		}
		orderLogDto.setSendType(0);//在线指令
		orderLogDto.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);//未下发
		String sendTime = DateTimeUtil.getUTCNowTime();
		orderLogDto.setSendTime(sendTime);
		@SuppressWarnings("unchecked")
		Map<Object,Object> map = JSONObject.parseObject(remoteControl.getParamKv(), Map.class);
		orderLogDto.setParamKeyValue(StringUtil.map2String(map));
		orderLogDto.setVoiceType(VoiceConstant.VoiceTypeEnum.DEFAULT.getCode());
		if("VIDEO*LIST#".equals(terControl.getControlName())){
			orderLogService.insertIntoBehavior(orderLogDto);
		}else{
			orderLogService.insert(orderLogDto);
		}
		//检查设备在线/离线状态
		Boolean isOnline = Boolean.FALSE;
		if (StringUtil.isNotBlank(carDto.getImei())) {
			String onLine = redisService.get(RedisUtil.getTerHashId(remoteControl.getImei()), RedisConstant.REDIS_TER_ONLINE);
			isOnline = StringUtil.isNotBlank(onLine) && onLine.equals("1");
		}
		return new RemoteControlResDto(serNO, isOnline, sendTime);
	}


	@Override
	public String controlWithToken(RemoteControl remoteControl) {
		//生成流水号
		String serNO=StringUtil.getUUID();
		remoteControl.setSerNO(serNO);

		CarDto carDto =carService.getByCarId(remoteControl.getCarId());
		if(carDto ==null){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}

		//车辆未激活时 不发送指令
		if (carDto.getActiveTime() == null) {
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}

		//设置IMEI
		remoteControl.setImei(carDto.getImei());
		// todo RocketMQ改造，这里的ter.[imei] gate对应的value值上线时需要修改
		String queueKey=redisService.get(RedisUtil.getTerHashId(carDto.getImei()),RedisConstant.REDIS_TER_GATE_QUEUE);

		if(queueKey==null){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}

		//发送消息到对应的队列
		TerControl terControl=new TerControl();
		terControl.setControlType(remoteControl.getControlType());
		terControl.setImei(carDto.getImei());
		terControl.setControlName(remoteControl.getParamName());
		terControl.setControlParam(remoteControl.getParamValue());
		terControl.setStartTime(remoteControl.getStartTime());
		terControl.setEndTime(remoteControl.getEndTime());
		terControl.setMemorizerType(remoteControl.getMemorizerType());
		terControl.setPlayBackWay(remoteControl.getPlayBackWay());
		terControl.setFastForwardOrRewindMultiplier(remoteControl.getFastForwardOrRewindMultiplier());
		terControl.setMsgIdForRTVS(remoteControl.getMsgIdForRTVS());
		terControl.setMsgContentForRTVS(remoteControl.getMsgContentForRTVS());

		MqMsg mqMsg=new MqMsg(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,serNO,MqConstant.EXCHANGE_UP_ORDER,MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,terControl,0);

		//发送消息到队列
		mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));

		//缓存
		editCmdCache(serNO, remoteControl);
		mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
		editCmdMqMsgCache(serNO, mqMsg);

		return serNO;
	}

	@Override
	public RemoteControl getControlRes(String serNO) {
		//返回消息
		return getCmdCache(serNO);
	}

	@Override
	public RemoteControl getCmdCache(String serNO) {
		RemoteControl remoteControlCache = JSONObject.parseObject(redisService.get(RedisConstant.REMOTE_CONTROL, serNO), RemoteControl.class);
		return remoteControlCache;
	}

	@Override
	public void editCmdCache(String serNo, RemoteControl remoteControlCache) {
		redisService.set(RedisConstant.REMOTE_CONTROL, serNo, JSONObject.toJSONString(remoteControlCache));
	}

	@Override
	public MqMsg<TerControl> getCmdMqMsgCache(String serNo) {
		return JSONObject.parseObject(redisService.get(RedisConstant.REMOTE_CONTROL_MQMSG, serNo), new TypeReference<MqMsg<TerControl>>(){});
	}

	@Override
	public void editCmdMqMsgCache(String serNO, MqMsg mqMsgCache) {
		redisService.set(RedisConstant.REMOTE_CONTROL_MQMSG, serNO, JSONObject.toJSONString(mqMsgCache));
	}

	@Override
	public List<OrderTypeVo> getNormalOrderList(TokenUser user, Long carId, ClientType clientType) {
		CarDto car = carService.getBasebyCarId(carId);
		if (Objects.isNull(car) || Objects.isNull(car.getMachineType())) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}

//		if (!MachineTypeID.CONSUMER_ORDER_MACHINE_IDS.contains(car.getMachineType())) {
//			throw new BaseException("30002", "30002", "不支持此设备型号", null);
//		}
//		if (!redisService.containToSet(RedisConstant.TERMINAL_ORDER_SUPPORT, Objects.toString(car.getMachineType()))) {
//			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//		}
		List<TerminalOrder> terminalOrderList = terminalOrderService.getNormalOrderList(car.getMachineType());
		if (CollectionUtils.isEmpty(terminalOrderList)) {
			return Collections.emptyList();
		}

		// TODO 8-12月需求 权限校验
		Set<String> perm = Collections.emptySet();// TODO Set<String> perm = sysMenuService.getPerm(user);
		return fliterAndTransferToOrderTypeVoList(LangConstant.getTransLanCode(user.getLang()), carId, clientType, terminalOrderList, perm);
	}

	@Override
	public OrderResDto getVoiceOrder(String langCode, Long carId, ClientType clientType) {
		CarDto carDto = carService.getBasebyCarId(carId);
		TerminalOrder terminalOrder = terminalOrderService.getVoiceOrder(carDto.getMachineType());
		if (Objects.isNull(terminalOrder)) {
			return null;
		}

		return fliterAndTransferToOrderVo(langCode, carId, clientType, terminalOrder);
	}

	private OrderResDto fliterAndTransferToOrderVo(String langCode, Long carId, ClientType clientType, TerminalOrder terminalOrder) {
		if (!clientType.isDisplay(terminalOrder.getDisplay())) {
			return null;
		}
		Map<Integer, String> transMap = getOrderTransMap(langCode, Collections.singletonList(terminalOrder));
		return transferToOrderVo(carId, transMap, terminalOrder);
	}

	private List<OrderTypeVo> fliterAndTransferToOrderTypeVoList(String langCode, Long carId, ClientType clientType, List<TerminalOrder> terminalOrderList, Set<String> perm) {
		Map<Integer, String> transMap = getOrderTransMap(langCode, terminalOrderList);

		// 使用java.util.LinkedHashMap保持指令类型的顺序
		Map<Integer, OrderTypeVo> orderTypeVoMap = new LinkedHashMap<>();
		Map<String, OrderResDto> orderVoGroupMap = new HashMap<>();
		for (TerminalOrder terminalOrder : terminalOrderList) {
			if (!clientType.isDisplay(terminalOrder.getDisplay())) {
				continue;
			}
//			if (!checkPermission(perm, terminalOrder.getPermission())) {
//				continue;
//			}
			OrderTypeVo orderTypeVo = orderTypeVoMap.computeIfAbsent(terminalOrder.getOrderType(), orderType -> {
				OrderTypeVo orderTypeVoInner = new OrderTypeVo();
				orderTypeVoInner.setOrderTypeName(transMap.get(Integer.valueOf(terminalOrder.getOrderTypeTransCode())));
				orderTypeVoInner.setOrderType(orderType);
				// 使用java.util.LinkedHashSet保持指令的顺序
				orderTypeVoInner.setOrderList(new LinkedHashSet<>());
				return orderTypeVoInner;
			});

			OrderResDto orderResDto = transferToOrderVo(carId, transMap, terminalOrder);

			String orderGroupTranscode = terminalOrder.getOrderGroupTranscode();
			if (Objects.nonNull(orderGroupTranscode)) {
				Integer sort = orderResDto.getSort();
				OrderResDto parent = orderVoGroupMap.computeIfAbsent(orderGroupTranscode, group -> {
					OrderResDto orderVoInner = new OrderResDto();
					orderVoInner.setOrderName(transMap.get(Integer.valueOf(group)));
					orderVoInner.setSort(sort);
					return orderVoInner;
				});
				parent.addChildParameter(orderResDto);
				parent.addChildOrderPrefixList(terminalOrder.getOrderLogKey());
				orderResDto=parent;
			}
			// orderList实际是Set类型，避免重复添加
//			orderTypeVo.getOrderList().add(orderResDto);
			addOrderSet(orderTypeVo, orderResDto);
		}

		setDefaultChildOrder(carId, orderVoGroupMap.values());

		return new ArrayList<>(orderTypeVoMap.values());
	}

	private void addOrderSet(OrderTypeVo orderTypeVo, OrderResDto orderResDto) {
		boolean isDuplicate = false;
		for (OrderResDto existingOrder : orderTypeVo.getOrderList()) {
			if (StringUtil.isNotEmpty(existingOrder.getOrderId()) && existingOrder.getOrderId().equals(orderResDto.getOrderId())) {
				isDuplicate = true;
				break;
			}
			if (StringUtils.isNotBlank(existingOrder.getOrderName()) && existingOrder.getOrderName().equals(orderResDto.getOrderName())) {
				isDuplicate = true;
				break;
			}
		}
		if (!isDuplicate) {
			orderTypeVo.getOrderList().add(orderResDto);
		} else {
			log.warn("Duplicate orderResDto detected: {}", orderResDto);
		}
	}

	private void setDefaultChildOrder(Long carId, Collection<OrderResDto> hasChildCollection) {
		for (OrderResDto orderVo : hasChildCollection) {
			OrderLogDto lastLog = orderLogService.getLastLog(carId, orderVo.getChildOrderPrefixList());
			Map<String, String> paramKv = Optional.ofNullable(lastLog)
					.map(OrderLogDto::getParamKv)
					.orElse(Collections.emptyMap());
			orderVo.setDefaultChildOrderId(paramKv.get(RemoteControlConstant.REMOTE_CONTROL_CHILD_ORDER));
		}
	}

	private boolean checkPermission(Set<String> perm, String permission) {
		return StringUtils.isBlank(permission) || perm.contains(permission);
	}

	private OrderResDto transferToOrderVo(Long carId, Map<Integer, String> transMap, TerminalOrder terminalOrder) {
		OrderResDto orderResDto = new OrderResDto();
		orderResDto.setOrderId(Objects.toString(terminalOrder.getOrderId()));
		orderResDto.setControlType(terminalOrder.getControlType());
		orderResDto.setOrderName(transMap.get(Integer.parseInt(terminalOrder.getOrderTransCode())));
		if (Objects.nonNull(terminalOrder.getRemarkTransCode())) {
			orderResDto.setRemark(transMap.get(Integer.parseInt(terminalOrder.getRemarkTransCode())));
		}
		orderResDto.setSort(terminalOrder.getSort());

		// 无参数指令，获取二次确认提示语
		if (terminalOrder.getSupplyConfirmMsg()) {
			orderResDto.setConfirmMsg(String.format(transMap.get(Integer.parseInt(OrderConstant.CONFIRM_MSG_TRANS_CODE)), orderResDto.getOrderName()));
		}

		// 仅有开关的指令,获取开关回显值
		String switchParameterKey = terminalOrder.getSwitchParameterKey();
		String orderPrefixes = terminalOrder.getOrderLogKey();
		if (StringUtils.isNotBlank(switchParameterKey)
				&& StringUtils.isNotBlank(orderPrefixes)) {
			List<String> orderPrefixeList = JSONObject.parseArray(orderPrefixes, String.class);
			OrderLogDto lastLog = orderLogService.getLastLog(carId, orderPrefixeList);
			Map<String, String> paramKv = Optional.ofNullable(lastLog)
					.map(OrderLogDto::getParamKv)
					.orElse(Collections.emptyMap());
			orderResDto.setSwitchEchoValue(paramKv.get(switchParameterKey));
			orderResDto.setOnlySwitch(Boolean.TRUE);
		}
		return orderResDto;
	}

	private Map<Integer, String> getOrderTransMap(String langCode, List<TerminalOrder> terminalOrderList) {
		List<String> transCodeList = new ArrayList<>(terminalOrderList.size() * 3);
		for (TerminalOrder terminalOrder : terminalOrderList) {
			if (Objects.nonNull(terminalOrder.getRemarkTransCode())) {
				transCodeList.add(terminalOrder.getRemarkTransCode());
			}
			transCodeList.add(terminalOrder.getOrderTypeTransCode());
			if (Objects.nonNull(terminalOrder.getOrderGroupTranscode())) {
				transCodeList.add(terminalOrder.getOrderGroupTranscode());
			}
			transCodeList.add(terminalOrder.getOrderTransCode());
		}

		transCodeList.add(OrderConstant.CONFIRM_MSG_TRANS_CODE);
		List<Integer> codeList = transCodeList.stream()
				.filter(Objects::nonNull) // 排除 null
				.filter(s -> !s.isEmpty()) // 排除空字符串
		        .map(Integer::parseInt).collect(Collectors.toList());
		return languageTransService.translate(TranslationTypeEnum.COMMAND, codeList, langCode);
	}

	@Override
	public List<OrderParameterResDto> getOrderParameterList(String langCode, Long carId, Long orderId) {
		if (!terminalOrderService.isSupport(carId, orderId)) {
			throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
		List<TerminalOrderParameter> terminalOrderParameterList = terminalOrderParameterService.getByOrderId(orderId);
		if (CollectionUtils.isEmpty(terminalOrderParameterList)) {
			return Collections.emptyList();
		}

		Map<String, String> paramKv = getParamKv(carId, orderId);
		return transferToOrderParameterTypeVoList(langCode, terminalOrderParameterList, paramKv);
	}

	private Map<String, String> getParamKv(Long carId, Long orderId) {
		String orderPrefixes = terminalOrderService.getOrderLogKey(orderId);
		Map<String, String> paramKv = Collections.emptyMap();
		if (StringUtils.isNotBlank(orderPrefixes)) {
			List<String> orderPrefixList = JSONObject.parseArray(orderPrefixes, String.class);
			OrderLogDto lastLog = orderLogService.getLastLog(carId, orderPrefixList);
			paramKv = Optional.ofNullable(lastLog)
					.map(OrderLogDto::getParamKv)
					.orElse(Collections.emptyMap());
		}
		return paramKv;
	}

	private List<OrderParameterResDto> transferToOrderParameterTypeVoList(String langCode, List<TerminalOrderParameter> terminalOrderParameterList, Map<String, String> paramKv) {
		List<OrderParameterResDto> orderParameterResDtoList = terminalOrderParameterList.stream()
				.map(parameter -> OrderParameterResDto.getInstance(parameter, paramKv))
				.collect(Collectors.toList());
		Map<Integer, String> transMap = getOrderParameterTransMap(langCode, orderParameterResDtoList);
		OrderParameterResDto.transferAll(orderParameterResDtoList, transMap);
		return orderParameterResDtoList;
	}

	private Map<Integer, String> getOrderParameterTransMap(String langCode, List<OrderParameterResDto> orderParameterResDtoList) {
		List<String> transCodeList = new ArrayList<>(orderParameterResDtoList.size() * 2);
		for (OrderParameterResDto orderParameterResDto : orderParameterResDtoList) {
			if (StringUtils.isNotBlank(orderParameterResDto.getPreDesc())) {
				transCodeList.add(orderParameterResDto.getPreDesc());
			}
			if (StringUtils.isNotBlank(orderParameterResDto.getPostDesc())) {
				transCodeList.add(orderParameterResDto.getPostDesc());
			}
			if (StringUtils.isNotBlank(orderParameterResDto.getRemark())) {
				transCodeList.add(orderParameterResDto.getRemark());
			}
			transCodeList.add(orderParameterResDto.getParameterName());

			List<LimitValue> limitValueList = Optional.of(orderParameterResDto)
					.map(OrderParameterResDto::getLimitValueList)
					.orElse(Collections.emptyList());
			transCodeList.addAll(limitValueList.stream().map(LimitValue::getDisplayName).collect(Collectors.toList()));

			List<UnitConstraint> unitConstraintList = Optional.of(orderParameterResDto)
					.map(OrderParameterResDto::getUnitConstraintList)
					.orElse(Collections.emptyList());
			transCodeList.addAll(unitConstraintList.stream().map(UnitConstraint::getDisplayName).collect(Collectors.toList()));
		}

		List<Integer> codeList = transCodeList.stream()
				.filter(tc -> !StringUtils.isBlank(tc))
				.map(Integer::valueOf)
				.collect(Collectors.toList());
		return CollectionUtils.isEmpty(transCodeList) ? Collections.emptyMap() : languageTransService.translate(TranslationTypeEnum.COMMAND, codeList, langCode);
	}

	@Override
	public RemoteControl getOrder(OrderParameterReqDto orderParameterReqDto, TokenUser user) {
		Long orderId = orderParameterReqDto.getOrderId();
		SendOrderDto order = terminalOrderService.getOrderById(orderParameterReqDto.getCarId(), orderId);
		if (Objects.isNull(order) || StringUtil.isBlank(order.getTerminalOrder())) {
			throw new BaseException(ErrorTranslateCode.REMOTE_CONTROL_UNKNOWN_ORDER);
		}

		Map<String, Object> parameterMap = orderParameterReqDto.getParameterMap();
		parameterMap = CollectionUtils.isEmpty(parameterMap) ? Collections.emptyMap() : parameterMap;
		String passwd = CollectionUtils.isEmpty(parameterMap) ? null
				: Objects.toString(parameterMap.get(RemoteControlConstant.REMOTE_CONTROL_PASSWD), null);

		// TODO 权限校验
		// Set<String> perm = Collections.emptySet(); // TODO Set<String> perm = sysMenuService.getPerm(user);
		// if (!checkPermission(perm, order.getPermission())) {
		// 	throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		// }

		// 密码校验
		if (Objects.nonNull(order.getCheckPassword()) && order.getCheckPassword()) {
			Assert.notNull(passwd, ErrorTranslateCode.USER_PASSWORD_ISNULL);
			UserDto userDto = BeanUtil.copyToEntity(user, UserDto.class);
			userService.checkPassword(userDto, passwd);
		}

		List<TerminalOrderParameter> terminalOrderParameterList = terminalOrderParameterService.getByOrderId(orderId);
		Map<String , Object> param = new HashMap<>(terminalOrderParameterList.size());
		if (!CollectionUtils.isEmpty(terminalOrderParameterList)) {
			for (TerminalOrderParameter terminalOrderParameter : terminalOrderParameterList) {
				Object obj = parameterMap.get(terminalOrderParameter.getParameterKey());
				if (terminalOrderParameter.getRequired() && Objects.isNull(obj)) {
					throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
				}
				// 参数校验
				if(StringUtil.isNotBlank(terminalOrderParameter.getRule())) {
					try {
						RuleType.checkAllRule(terminalOrderParameter.getRule(), obj);
					} catch (IllegalArgumentException exception) {
						log.error("getOrder error terminalOrderParameter:{}, obj:{}", JSON.toJSONString(terminalOrderParameter), JSON.toJSONString(obj), exception);
						throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
					}
				}
				// 参数转化
				if(StringUtil.isNotBlank(terminalOrderParameter.getFormat())) {
					param.put(terminalOrderParameter.getParameterKey(), Format.format(terminalOrderParameter.getFormat(), obj));
				} else {
					param.put(terminalOrderParameter.getParameterKey(), Objects.toString(obj));
				}
			}
		}

		StandardEvaluationContext evalContext = new StandardEvaluationContext();
		evalContext.setVariables(param);
		String paramName = getExpression(order.getTerminalOrder())
				.getValue(evalContext, String.class);

		RemoteControl remoteControl = new RemoteControl();
		remoteControl.setCarId(orderParameterReqDto.getCarId());
		remoteControl.setControlType(order.getControlType());
		remoteControl.setParamName(paramName);
		// 移除密码，避免记录在指令日志中
		parameterMap.remove(RemoteControlConstant.REMOTE_CONTROL_PASSWD);
		if (!CollectionUtils.isEmpty(parameterMap)) {
			remoteControl.setParamKv(JSON.toJSONString(parameterMap));
		}
		return remoteControl;
	}

	private Expression getExpression(String spEL) {
		return ehcacheService.getOrDefault(EhcacheConstant.SPEL_CACHE, spEL,
				RemoteControlServiceImpl::doGetExpression);
	}

	private static Expression doGetExpression(String spEL) {
		return PARSER.parseExpression(spEL, ParserContext.TEMPLATE_EXPRESSION);
	}

	@Override
	public VoiceStatusVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount) {
		voiceQuality = Objects.isNull(voiceQuality) ? VoiceConstant.GENERAL_QUALITY_VOICE : voiceQuality;
		CarDto car = carService.getByCarId(carId);
		if (Objects.isNull(car)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		String imei = car.getImei();
		String voiceLockKey = RedisUtil.getVoiceLockKey(imei);
		Integer machineType = car.getMachineType();
		VoiceStatusVo voiceStatusVo = new VoiceStatusVo();
		voiceStatusVo.setVoiceStatus(VoiceStatusConstant.VOICE_CLOSE);

		OrderLogDto voiceLastLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
		if (Objects.isNull(voiceLastLog)) {
			return voiceStatusVo;
		}
		int voiceType = Objects.isNull(voiceLastLog.getVoiceType()) ? VoiceConstant.VoiceTypeEnum.DEFAULT.getCode() : voiceLastLog.getVoiceType();
		Boolean voiceIsLock = voiceMessageService.checkDeviceIsRecording(imei);
		if (!voiceIsLock) {
			return voiceStatusVo;
		}
		if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
			//属于永久锁则删除，不属于则更新录音状态
			long expire = redisService.getExpire(voiceLockKey);
			if (expire == 0) {
				redisService.del(voiceLockKey);
			} else {
				voiceStatusVo.setVoiceStatus(VoiceStatusConstant.MANUAL_VOICE_RECORDING);
			}
		} else if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
			//有录音锁且开启指令->更新录音状态：1.智能录音开启 2.自动录音开启
			Map<Integer, String> orderMap = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality);
			for (Map.Entry<Integer, String> entry : orderMap.entrySet()) {
				if (voiceLastLog.getOrderValue().contains(entry.getValue())) {
					voiceStatusVo.setVoiceStatus(entry.getKey());
				}
			}
		} else if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
			Map<Integer, String> voiceCloseOrderMap = OrderMatchConstant.getVoiceCloseOrder(machineType, voiceQuality);
			//有录音锁且关闭指令->删掉录音锁&允许录音
			String smartVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.SMART_VOICE_CLOSE);
			if (StringUtil.isNotBlank(smartVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(smartVoiceCloseOrder)) {
				OrderLogDto sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
				if (Objects.isNull(sendingOrderLog)) {
					redisService.del(voiceLockKey);
					return voiceStatusVo;
				}
				//如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
				String smartVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.SMART_VOICE_OPEN);
				if (sendingOrderLog.getOrderValue().contains(smartVoiceOpenOrder) && retryCount > 0) {
					retryCount--;
					try {
						TimeUnit.SECONDS.sleep(3);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					return getVoiceStatus(carId, voiceQuality, retryCount);
				}
			}
			String autoVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.AUTO_VOICE_CLOSE);
			if (StringUtil.isNotBlank(autoVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(autoVoiceCloseOrder)) {
				OrderLogDto sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
				if (Objects.isNull(sendingOrderLog)) {
					redisService.del(voiceLockKey);
					return voiceStatusVo;
				}
				//如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
				String autoVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.AUTO_VOICE_OPEN);
				if (sendingOrderLog.getOrderValue().contains(autoVoiceOpenOrder) && retryCount > 0) {
					retryCount--;
					try {
						TimeUnit.SECONDS.sleep(3);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					return getVoiceStatus(carId, voiceQuality, retryCount);
				}
			}
		}
		return voiceStatusVo;
	}


	@Override
	public RemoteControlResDto lockDoorControl(ControlLockDoorReqDto controlLockDoorReqDto) {
		String imei = controlLockDoorReqDto.getImei();
		Integer isLockDoor = controlLockDoorReqDto.getIsLockDoor();
		CarDto carDto = carService.getByImei(imei);
		if (Objects.isNull(carDto)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		Integer machineType = carDto.getMachineType();
		if (!Objects.equals(machineType, MachineTypeID.R12LE) || !Objects.equals(machineType, MachineTypeID.DWS4GM)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		//封装指令
		RemoteControl remoteControl = new RemoteControl();
		remoteControl.setCarId(carDto.getCarId());
		remoteControl.setControlType(ControlTypeConstant.CONTROL_TYPE_CONTROL);
		remoteControl.setParamName(OrderMatchConstant.getLockDoorOrder(machineType, isLockDoor));
		return control(remoteControl);
	}



	@Override
	public Set<String> getAllCmdMqMsgCacheSerNo() {
		return redisService.getAllFiled(RedisConstant.REMOTE_CONTROL_MQMSG);
	}

	@Override
	public void delCmdAndMsgCache(String serNO) {
		redisService.del(RedisConstant.REMOTE_CONTROL, serNO);
		redisService.del(RedisConstant.REMOTE_CONTROL_MQMSG, serNO);
	}

	@Override
	public void addOfflineCmdMqMsg(String imei,MqMsg<TerControl> mqMsg){
		String redisKey = RedisConstant.REDIS_TER_MACHINEID_OFFLINE + "." + imei;

		List<String> msgs=redisService.getList(redisKey);
		if(msgs.size()>0){
			for(String msg:msgs){
				MqMsg<TerControl> mqMsgRedis=JSON.parseObject(msg, new TypeReference<MqMsg<TerControl>>(){});
				//已有离线指令变为离线为无效指令
				orderLogService.updateState(mqMsgRedis.getSerNo(), RemoteControlConstant.STATE_CONTROL_INVALID);
			}
			redisService.del(redisKey);
		}

		String redisValue = JSONObject.toJSONString(mqMsg);
		redisService.andToList(redisKey, redisValue);
	}

	@Override
	public void delOfflineCmdMqMsg(String imei){
		String redisKey = RedisConstant.REDIS_TER_MACHINEID_OFFLINE + "." + imei;
		redisService.del(redisKey);
	}

	@Override
	public List<MqMsg<TerControl>> getAllOfflineCmdMqMsg(){
		Set<String> keys = redisService.scanTargetKeys(RedisConstant.REDIS_TER_MACHINEID_OFFLINE + ".*");
		if(keys==null||keys.size()==0) {
			return new ArrayList<>(0);
		}
		List<MqMsg<TerControl>> mqMsgs = new ArrayList<>(keys.size());
		for(String key:keys) {
			mqMsgs.add(getOfflineMqMsg(key));
		}
		return mqMsgs;
	}

	private MqMsg<TerControl> getOfflineMqMsg(String key){
		List<String> msgs=redisService.getList(key);
		if(msgs==null||msgs.size()==0) {
			return null;
		}

		List<MqMsg<TerControl>> mqMsgs = new ArrayList<>(msgs.size());
		for(String msg:msgs) {
			mqMsgs.add(JSON.parseObject(msg, new TypeReference<MqMsg<TerControl>>(){}));
		}
		return mqMsgs.get(0);
	}

	@Override
	public PageVO<OrderConfigResDto> getOrderConfigPage(String langCode, GetOrderConfigReqDto dto) {
		int offset = 0, pageSize = 20;
		if (Objects.nonNull(dto.getPageSize())) {
			pageSize = dto.getPageSize();
		}
		if (Objects.nonNull(dto.getPageIndex())) {
			offset = (dto.getPageIndex() - 1) * pageSize;
		}
		Long total = terminalOrderService.getOrderConfigCount(dto);
		List<OrderConfigResDto> orderConfigList = Collections.emptyList();
		if (total > offset) {
			List<TerminalOrder> terminalOrderList = terminalOrderService.getOrderConfigPage(dto, offset, pageSize);
			orderConfigList = transferToOrderConfigVoList(langCode, terminalOrderList);
		}
		return new PageVO<>(orderConfigList, total);
	}

	private List<OrderConfigResDto> transferToOrderConfigVoList(String langCode, List<TerminalOrder> terminalOrderList) {
		Map<Integer, String> transMap = getOrderTransMap(langCode, terminalOrderList);
		Map<Integer, String> machineTypeMap = getMachineTypeMap(terminalOrderList);
		return terminalOrderList.stream().map(order -> transferToOrderConfigVo(order, transMap, machineTypeMap))
				.collect(Collectors.toList());
	}

	private Map<Integer, String> getMachineTypeMap(List<TerminalOrder> terminalOrderList) {
		List<Integer> machineTypeNameList = terminalOrderList.stream().map(TerminalOrder::getMachineTypeId)
				.collect(Collectors.toList());
		List<MachineType> machineTypeList = machineTypeService.getByMachineTypeIds(machineTypeNameList);
		return machineTypeList.stream()
				.collect(Collectors.toMap(MachineType::getMachineTypeId, MachineType::getMachineTypeName, (oldVal, newVal) -> oldVal));
	}

	private OrderConfigResDto transferToOrderConfigVo(TerminalOrder terminalOrder, Map<Integer, String> transMap, Map<Integer, String> machineTypeMap) {
		OrderConfigResDto orderConfigVo = new OrderConfigResDto();
		orderConfigVo.setOrderId(terminalOrder.getOrderId());
		orderConfigVo.setMachineType(machineTypeMap.get(terminalOrder.getMachineTypeId()));
		orderConfigVo.setOrderType(transMap.get(Integer.valueOf(terminalOrder.getOrderTypeTransCode())));
		orderConfigVo.setControlType(terminalOrder.getControlType());
		orderConfigVo.setOrderName(transMap.get(Integer.valueOf(terminalOrder.getOrderTransCode())));
		orderConfigVo.setOrderTemplate(terminalOrder.getOrderTemplate());
		orderConfigVo.setClientTypes(ClientType.getClientTypes(terminalOrder.getDisplay()));
		orderConfigVo.setSort(terminalOrder.getSort());
		return orderConfigVo;
	}

	@Override
//	@Transactional(rollbackFor = Exception.class)
	public void copyOrderConfig(CopyOrderConfigReqDto dto) {
		if (Objects.isNull(dto)
				|| Objects.isNull(dto.getMachineTypeId())
				|| CollectionUtils.isEmpty(dto.getOrderIdList())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		MachineType machineType = machineTypeService.getByMachineTypeId(dto.getMachineTypeId());
		if(Objects.isNull(machineType)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		// 判断重复指令 保存时校验 设备型号+指令类型+指令名称 是否在指令配置列表已存在，
		//如果已存在，则toast提示“指令已存在，请确认”
		verifyDuplicateOrder(dto);

		List<TerminalOrder> terminalOrderList = terminalOrderService.getNotMatchOrderList(dto);
		if (CollectionUtils.isEmpty(terminalOrderList)) {
			return;
		}

		Map<Long, Long> orderIdMap = new HashMap<>(terminalOrderList.size());
		List<TerminalOrder> newOrderList = new ArrayList<>(terminalOrderList.size());
		for (TerminalOrder terminalOrder : terminalOrderList) {
			TerminalOrder newOrder = BeanUtil.copyToEntity(terminalOrder, TerminalOrder.class);
			Long newOrderId = SnowFlakeComponent.getInstance().nextId();
			orderIdMap.put(terminalOrder.getOrderId(), newOrderId);
			newOrder.setOrderId(newOrderId);
			newOrder.setMachineTypeId(dto.getMachineTypeId());
			newOrderList.add(newOrder);
		}

		List<Long> orderIdList = terminalOrderList.stream()
				.map(TerminalOrder::getOrderId)
				.collect(Collectors.toList());
		List<TerminalOrderParameter> parameterList = terminalOrderParameterService.getParameterList(orderIdList);
		List<TerminalOrderParameter> newParameterList = new ArrayList<>(parameterList.size());
		for (TerminalOrderParameter terminalOrderParameter : parameterList) {
			TerminalOrderParameter newParameter = BeanUtil.copyToEntity(terminalOrderParameter, TerminalOrderParameter.class);
			newParameter.setParameterId(SnowFlakeComponent.getInstance().nextId());
			newParameter.setOrderId(orderIdMap.get(terminalOrderParameter.getOrderId()));
			if (Objects.equals(terminalOrderParameter.getParameterKey(), RemoteControlConstant.REMOTE_CONTROL_CHILD_ORDER)) {
				newParameter.setDefaultValue(Objects.toString(newParameter.getOrderId()));
			}
			newParameterList.add(newParameter);
		}

		terminalOrderService.batchSave(newOrderList);
		if (!CollectionUtils.isEmpty(newParameterList)) {
			terminalOrderParameterService.batchSave(newParameterList);
		}
	}

	private void verifyDuplicateOrder(CopyOrderConfigReqDto dto) {
		List<TerminalOrder> normalOrderList =  terminalOrderService.getByMachineTypeId(dto.getMachineTypeId());
		if (CollectionUtils.isEmpty(normalOrderList)){
			return;
		}
		List<TerminalOrder> copyOrderList = terminalOrderService.getByOrderIds(dto.getOrderIdList());
		if (CollectionUtils.isEmpty(copyOrderList)){
			return;
		}
		for (TerminalOrder terminalOrder : copyOrderList) {
			TerminalOrder exitOrder = normalOrderList.stream().filter(order ->
					order.getMachineTypeId().equals(dto.getMachineTypeId()) &&
							order.getOrderType().equals(terminalOrder.getOrderType()) &&
							order.getOrderTransCode().equals(terminalOrder.getOrderTransCode())
			).findFirst().orElse(null);
			if (Objects.nonNull(exitOrder)){
				throw new BaseException("10080", "30001", "指令已存在，请确认",null);
			}
		}
	}

	@Override
	public GetOrderConfigResDto get(String langCode, Long orderId) {
		TerminalOrder order = terminalOrderService.getByOrderId(orderId);
		if (Objects.isNull(order)) {
			throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
		Map<Integer, String> orderTransMap = getOrderTransMap(langCode, Collections.singletonList(order));
		GetOrderConfigResDto getOrderConfigVo = BeanUtil.copyToEntity(order, GetOrderConfigResDto.class);
		getOrderConfigVo.setOrderGroup(orderTransMap.get(NumberUtils.toInt(order.getOrderGroupTranscode(),0)));
		getOrderConfigVo.setOrderName(orderTransMap.get(NumberUtils.toInt(order.getOrderTransCode(), 0)));
		getOrderConfigVo.setRemark(orderTransMap.get(NumberUtils.toInt(order.getRemarkTransCode(),0)));
		getOrderConfigVo.setDisplayList(ClientType.getClientTypeList(order.getDisplay()));

		List<TerminalOrderParameter> parameterList = terminalOrderParameterService.getByOrderId(orderId);
		List<GetParameterConfigResDto> getParameterConfigVoList = new LinkedList<>();
		for (TerminalOrderParameter terminalOrderParameter : parameterList) {
			if (Objects.equals(terminalOrderParameter.getParameterKey(), RemoteControlConstant.REMOTE_CONTROL_CHILD_ORDER)) {
				// 后台生成的默认参数不返回给前端
				continue;
			}
			GetParameterConfigResDto getParameterConfigVo = BeanUtil.copyToEntity(terminalOrderParameter, GetParameterConfigResDto.class);
			getParameterConfigVo.setParameterName(terminalOrderParameter.getParameterNameTransCode());
			getParameterConfigVo.setPreDesc(terminalOrderParameter.getPreDescTransCode());
			getParameterConfigVo.setPostDesc(terminalOrderParameter.getPostDescTransCode());
			getParameterConfigVo.setRemark(terminalOrderParameter.getRemarkTransCode());
			Rule rule = JSON.parseObject(terminalOrderParameter.getRule(), Rule.class);
			if (Objects.nonNull(rule)) {
				BeanUtil.copyPropertiesIgnoreNull(rule, getParameterConfigVo);
				if (!CollectionUtils.isEmpty(rule.getLimitValue())) {
					List<LimitValueResDto> limitValueVos = BeanUtil.copyToListIgnoreNull(rule.getLimitValue(), LimitValueResDto.class);
					getParameterConfigVo.setLimitValue(limitValueVos);
				}
				if (!CollectionUtils.isEmpty(rule.getUnitConstraint())) {
					List<UnitConstraintResDto> unitConstraints = BeanUtil.copyToListIgnoreNull(rule.getUnitConstraint(), UnitConstraintResDto.class);
					getParameterConfigVo.setUnitConstraint(unitConstraints);
				}
				transferUnitConstraint(rule.getUnitConstraint(), getParameterConfigVo.getUnitConstraint());
			}
			Format format = JSON.parseObject(terminalOrderParameter.getFormat(), Format.class);
			if (Objects.nonNull(format)) {
				BeanUtil.copyPropertiesIgnoreNull(format, getParameterConfigVo);
			}
			getParameterConfigVoList.add(getParameterConfigVo);
		}
		Map<Integer, String> orderParameterTransMap = getParameterTransMap(langCode, getParameterConfigVoList);
		for (GetParameterConfigResDto getParameterConfigVo : getParameterConfigVoList) {
			getParameterConfigVo.setParameterName(orderParameterTransMap.get(NumberUtils.toInt(getParameterConfigVo.getParameterName(), 0)));
			getParameterConfigVo.setPreDesc(orderParameterTransMap.get(NumberUtils.toInt(getParameterConfigVo.getPreDesc(), 0)));
			getParameterConfigVo.setPostDesc(orderParameterTransMap.get(NumberUtils.toInt(getParameterConfigVo.getPostDesc(), 0)));
			getParameterConfigVo.setRemark(orderParameterTransMap.get(NumberUtils.toInt(getParameterConfigVo.getRemark(), 0)));
			UnitConstraintResDto.transferAll(getParameterConfigVo.getUnitConstraint(), orderParameterTransMap);
			LimitValueResDto.transferAll(getParameterConfigVo.getLimitValue(), orderParameterTransMap);
		}
		getOrderConfigVo.setParameterConfigList(getParameterConfigVoList);
		return getOrderConfigVo;
	}

	private static void transferUnitConstraint(List<UnitConstraint> unitConstraintList, List<UnitConstraintResDto> unitConstraintVoList) {
		if (CollectionUtils.isEmpty(unitConstraintList)) {
			return;
		}
		for (int index = 0; index < unitConstraintList.size(); index++) {
			UnitConstraint unitConstraint = unitConstraintList.get(index);
			UnitConstraintResDto unitConstraintVo = unitConstraintVoList.get(index);
			unitConstraintVo.setStart(unitConstraint.getValueRange().getStart());
			unitConstraintVo.setEnd(unitConstraint.getValueRange().getEnd());
		}
	}

	private Map<Integer, String> getParameterTransMap(String langCode, List<GetParameterConfigResDto> getParameterConfigVoList) {
		List<String> transCodeList = new ArrayList<>(getParameterConfigVoList.size() * 2);
		for (GetParameterConfigResDto getParameterConfigVo : getParameterConfigVoList) {
			if (Objects.nonNull(getParameterConfigVo.getPreDesc())) {
				transCodeList.add(getParameterConfigVo.getPreDesc());
			}
			if (Objects.nonNull(getParameterConfigVo.getPostDesc())) {
				transCodeList.add(getParameterConfigVo.getPostDesc());
			}
			if (Objects.nonNull(getParameterConfigVo.getRemark())) {
				transCodeList.add(getParameterConfigVo.getRemark());
			}
			transCodeList.add(getParameterConfigVo.getParameterName());

			List<LimitValueResDto> limitValueList = Optional.of(getParameterConfigVo)
					.map(GetParameterConfigResDto::getLimitValue)
					.orElse(Collections.emptyList());
			transCodeList.addAll(limitValueList.stream().map(LimitValueResDto::getDisplayName).collect(Collectors.toList()));

			List<UnitConstraintResDto> unitConstraintList = Optional.of(getParameterConfigVo)
					.map(GetParameterConfigResDto::getUnitConstraint)
					.orElse(Collections.emptyList());
			transCodeList.addAll(unitConstraintList.stream().map(UnitConstraintResDto::getDisplayName).collect(Collectors.toList()));
		}

		List<Integer> codeList = transCodeList.stream()
				.filter(StringUtils::isNotBlank)
				.map(Integer::valueOf)
				.collect(Collectors.toList());
		return CollectionUtils.isEmpty(transCodeList) ? Collections.emptyMap() : languageTransService.translate(TranslationTypeEnum.COMMAND, codeList, langCode);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateOrderConfig(UpdateOrderConfigReqDto dto) {

		if (Objects.isNull(dto)
				|| Objects.isNull(dto.getOrderId())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		TerminalOrder oriOrder = terminalOrderService.getByOrderId(dto.getOrderId());
		if (Objects.isNull(oriOrder)) {
			throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
		boolean oldOrderGroup = StringUtil.isNotBlank(oriOrder.getOrderGroupTranscode()),
				newOrderGroup = (Objects.isNull(dto.getOrderGroupTranscode()) || StringUtil.isNotBlank(dto.getOrderGroupTranscode()));

		TerminalOrder terminalOrder = BeanUtil.copyToEntity(dto, TerminalOrder.class);
		terminalOrder.setMachineTypeId(oriOrder.getMachineTypeId());
		terminalOrder.setDisplay(ClientType.getDisplay(dto.getDisplayList()));
		terminalOrder.setOrderTypeTransCode(orderTypeTransCodeConfig.getTransCode(dto.getOrderType()));
		terminalOrder.setPermission(Objects.equals(dto.getOrderType(), OrderType.MORE.getValue())
				? PermissionConstant.MORE_ORDER_PERMISSION : PermissionConstant.GENERAL_ORDER_PERMISSION);

		List<UpdateParameterConfigReqDto> parameterConfigList = dto.getParameterConfigList();
		List<Long> newParameterIdList = Collections.emptyList();
		Map<Long, UpdateParameterConfigReqDto> parameterConfigMap = new HashMap<>();
		if (!CollectionUtils.isEmpty(parameterConfigList)) {
			newParameterIdList = new ArrayList<>(parameterConfigList.size());
			for (UpdateParameterConfigReqDto updateParameterConfig : parameterConfigList) {
				Long parameterId = updateParameterConfig.getParameterId();
				if (Objects.nonNull(parameterId)) {
					newParameterIdList.add(parameterId);
					parameterConfigMap.put(parameterId, updateParameterConfig);
				} else {
					long nextId = SnowFlakeComponent.getInstance().nextId();
					updateParameterConfig.setParameterId(nextId);
					parameterConfigMap.put(nextId, updateParameterConfig);
				}
			}
		}

		List<TerminalOrderParameter> oriParameterList = terminalOrderParameterService.getParameterList(Collections.singletonList(dto.getOrderId()));
		List<TerminalOrderParameter> updateParameterList = new ArrayList<>(oriParameterList.size());
		List<Long> deleteParameterIdList = new LinkedList<>();
		Iterator<TerminalOrderParameter> iterator = oriParameterList.iterator();
		while (iterator.hasNext()) {
			TerminalOrderParameter oriParameter = iterator.next();
			Long oriParameterId = oriParameter.getParameterId();
			// 删除的参数
			if (!newParameterIdList.contains(oriParameterId)) {
				if (newOrderGroup && Objects.equals(oriParameter.getParameterKey(), RemoteControlConstant.REMOTE_CONTROL_CHILD_ORDER)) {
					continue;
				}
				deleteParameterIdList.add(oriParameterId);
				iterator.remove();
				continue;
			}

			// 更新的参数
			UpdateParameterConfigReqDto updateParameterConfig = parameterConfigMap.remove(oriParameterId);
			TerminalOrderParameter terminalOrderParameter = transferToTerminalOrderParameter(dto.getOrderId(), updateParameterConfig);
			terminalOrderParameter.setParameterId(oriParameterId);
			updateParameterList.add(terminalOrderParameter);
		}

		// 插入的参数
		parameterConfigList = new ArrayList<>(parameterConfigMap.values());
		List<TerminalOrderParameter> insertParameterList = CollectionUtils.isEmpty(parameterConfigList)
				? new ArrayList<>()
				: transferToTerminalOrderParameterListForUpdate(dto.getOrderId(), parameterConfigList);
		if (!oldOrderGroup && newOrderGroup) {
			insertParameterList.add(getOrderIdParameter(dto.getOrderId()));
		}

		// 最终生成的参数列表
		List<TerminalOrderParameter> orderParameters = new ArrayList<>(new CompositeCollection<>(updateParameterList, insertParameterList));
		String switchParameterKey = getSwitchParameterKey(orderParameters);
		if (!Objects.equals(switchParameterKey, terminalOrder.getSwitchParameterKey())) {
			terminalOrder.setSwitchParameterKey(switchParameterKey);
		}
		Boolean checkPassword = getCheckPassword(orderParameters);
		if (!Objects.equals(checkPassword, terminalOrder.getCheckPassword())) {
			terminalOrder.setCheckPassword(checkPassword);
		}

		terminalOrderService.update(terminalOrder);
		if (!CollectionUtils.isEmpty(deleteParameterIdList)) {
			terminalOrderParameterService.delete(deleteParameterIdList);
		}
		if (!CollectionUtils.isEmpty(insertParameterList)) {
			terminalOrderParameterService.batchSave(insertParameterList);
		}
		if (!CollectionUtils.isEmpty(updateParameterList)) {
			terminalOrderParameterService.update(updateParameterList);
		}
	}

	private TerminalOrderParameter transferToTerminalOrderParameter(long orderId, UpdateParameterConfigReqDto updateParameterConfig) {
		TerminalOrderParameter terminalOrderParameter = BeanUtil.copyToEntity(updateParameterConfig, TerminalOrderParameter.class);
		terminalOrderParameter.setParameterId(SnowFlakeComponent.getInstance().nextId());
		terminalOrderParameter.setOrderId(orderId);
		Rule rule = BeanUtil.copyToEntity(updateParameterConfig, Rule.class);
		if (!CollectionUtils.isEmpty(updateParameterConfig.getUnitConstraint())) {
			List<UnitConstraint> unitConstraints = BeanUtil.copyToListIgnoreNull(updateParameterConfig.getUnitConstraint(), UnitConstraint.class);
			rule.setUnitConstraint(unitConstraints);
		}
		transferUnitConstraintDto(updateParameterConfig.getUnitConstraint(), rule.getUnitConstraint());
		terminalOrderParameter.setRule(JSON.toJSONString(rule));
		Format format = BeanUtil.copyToEntity(updateParameterConfig, Format.class);
		terminalOrderParameter.setFormat(JSON.toJSONString(format));
		return terminalOrderParameter;
	}

	private void transferUnitConstraintDto(List<UnitConstraintReqDto> unitConstraintDtoList, List<UnitConstraint> unitConstraintList) {
		if (CollectionUtils.isEmpty(unitConstraintDtoList)) {
			return;
		}
		for (int index = 0; index < unitConstraintDtoList.size(); index++) {
			UnitConstraintReqDto unitConstraintDto = unitConstraintDtoList.get(index);
			UnitConstraint unitConstraint = unitConstraintList.get(index);
			Range range = new Range();
			range.setStart(unitConstraintDto.getStart());
			range.setEnd(unitConstraintDto.getEnd());
			unitConstraint.setValueRange(range);
		}
	}

	private List<TerminalOrderParameter> transferToTerminalOrderParameterListForUpdate(long orderId, List<UpdateParameterConfigReqDto> updateParameterConfigList) {
		List<TerminalOrderParameter> parameterList = new ArrayList<>(updateParameterConfigList.size());
		for (UpdateParameterConfigReqDto updateParameterConfig : updateParameterConfigList) {
			TerminalOrderParameter parameter = transferToTerminalOrderParameter(orderId, updateParameterConfig);
			parameterList.add(parameter);
		}
		return parameterList;
	}

	private TerminalOrderParameter getOrderIdParameter(Long orderId) {
		TerminalOrderParameter terminalOrderParameter = new TerminalOrderParameter();
		terminalOrderParameter.setParameterId(SnowFlakeComponent.getInstance().nextId());
		terminalOrderParameter.setParameterNameTransCode(orderIdParameterNameTransCode);
		terminalOrderParameter.setOrderId(orderId);
		terminalOrderParameter.setParameterType(ParameterType.HIDDEN.getCode());
		terminalOrderParameter.setParameterKey(RemoteControlConstant.REMOTE_CONTROL_CHILD_ORDER);
		terminalOrderParameter.setDefaultValue(Objects.toString(orderId));
		return terminalOrderParameter;
	}

	private static String getSwitchParameterKey(List<TerminalOrderParameter> parameterList) {
		if (parameterList.size() == 1
				&& parameterList.get(0).getParameterType() == ParameterType.SWITCH.getCode()) {
			return parameterList.get(0).getParameterKey();
		}
		return null;
	}

	private Boolean getCheckPassword(List<TerminalOrderParameter> parameterList) {
		return parameterList.stream()
				.anyMatch(param -> param.getParameterType() == ParameterType.PASSWORD.getCode());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteOrderConfig(DeleteOrderConfigReqDto dto) {
		if (Objects.isNull(dto)
				|| Objects.isNull(dto.getOrderId())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		Long orderId = dto.getOrderId();
		terminalOrderService.deleteById(orderId);
		terminalOrderParameterService.deleteByOrderId(orderId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertOrderConfig(InsertOrderConfigReqDto dto) {

		if (Objects.isNull(dto)
				|| CollectionUtils.isEmpty(dto.getOrderConfigList())) {
			return;
		}
		List<MachineOrderDto> machineOrderList = transferToMachineOrderList(dto);
		List<TerminalOrder> newOrderList = new ArrayList<>(machineOrderList.size());
		List<TerminalOrderParameter> newParameterList = new LinkedList<>();
		for (MachineOrderDto machineOrder : machineOrderList) {
			TerminalOrder order = machineOrder.getOrder();
			if (StringUtil.isBlank(order.getOrderGroupTranscode())) {
				// 避免存空字符串
				order.setOrderGroupTranscode(null);
			}
			newOrderList.add(order);
			newParameterList.addAll(machineOrder.getParameterList());
		}

		terminalOrderService.batchSave(newOrderList);
		if (!CollectionUtils.isEmpty(newParameterList)) {
			terminalOrderParameterService.batchSave(newParameterList);
		}
	}

	private List<MachineOrderDto> transferToMachineOrderList(InsertOrderConfigReqDto dto) {
		Integer machineTypeId = dto.getMachineTypeId();
		List<OrderConfigReqDto> orderConfigList = dto.getOrderConfigList();
		List<MachineOrderDto> machineOrderList = new ArrayList<>(orderConfigList.size());
		for (OrderConfigReqDto orderConfig : orderConfigList) {
			MachineOrderDto machineOrder = transferToMachineOrder(machineTypeId, orderConfig);
			machineOrderList.add(machineOrder);
		}
		return machineOrderList;
	}

	private MachineOrderDto transferToMachineOrder(Integer machineTypeId, OrderConfigReqDto orderConfig) {
		long orderId = SnowFlakeComponent.getInstance().nextId();
		List<InsertParameterConfigReqDto> insertParameterConfigList = orderConfig.getParameterConfigList();
		List<TerminalOrderParameter> parameterList = CollectionUtils.isEmpty(insertParameterConfigList)
				? Lists.newArrayList()
				: transferToTerminalOrderParameterListForInsert(orderId, insertParameterConfigList);

		TerminalOrder terminalOrder = BeanUtil.copyToEntity(orderConfig, TerminalOrder.class);
		terminalOrder.setOrderId(orderId);
		terminalOrder.setMachineTypeId(machineTypeId);
		terminalOrder.setOrderTypeTransCode(orderTypeTransCodeConfig.getTransCode(orderConfig.getOrderType()));
		terminalOrder.setDisplay(ClientType.getDisplay(orderConfig.getDisplayList()));
		terminalOrder.setCheckPassword(getCheckPassword(parameterList));
		terminalOrder.setPermission(Objects.equals(orderConfig.getOrderType(), OrderType.MORE.getValue())
				? PermissionConstant.MORE_ORDER_PERMISSION : PermissionConstant.GENERAL_ORDER_PERMISSION);
		terminalOrder.setSwitchParameterKey(getSwitchParameterKey(parameterList));

		// 参数列表生成orderId
		if (StringUtil.isNotBlank(orderConfig.getOrderGroupTranscode())) {
			parameterList.add(getOrderIdParameter(orderId));
		}

		MachineOrderDto machineOrder = new MachineOrderDto();
		machineOrder.setOrder(terminalOrder);
		machineOrder.setParameterList(parameterList);

		return machineOrder;
	}

	private List<TerminalOrderParameter> transferToTerminalOrderParameterListForInsert(long orderId, List<InsertParameterConfigReqDto> insertParameterConfigList) {
		List<TerminalOrderParameter> parameterList = new ArrayList<>(insertParameterConfigList.size());
		for (InsertParameterConfigReqDto insertParameterConfig : insertParameterConfigList) {
			TerminalOrderParameter parameter = transferToTerminalOrderParameter(orderId, insertParameterConfig);
			parameterList.add(parameter);
		}
		return parameterList;
	}

	private TerminalOrderParameter transferToTerminalOrderParameter(long orderId, InsertParameterConfigReqDto insertParameterConfig) {
		TerminalOrderParameter terminalOrderParameter = BeanUtil.copyToEntity(insertParameterConfig, TerminalOrderParameter.class);
		terminalOrderParameter.setParameterId(SnowFlakeComponent.getInstance().nextId());
		terminalOrderParameter.setOrderId(orderId);
		Rule rule = BeanUtil.copyToEntity(insertParameterConfig, Rule.class);
		if (!CollectionUtils.isEmpty(insertParameterConfig.getUnitConstraint())) {
			List<UnitConstraint> unitConstraints = BeanUtil.copyToListIgnoreNull(insertParameterConfig.getUnitConstraint(), UnitConstraint.class);
			rule.setUnitConstraint(unitConstraints);
		}
		transferUnitConstraintDto(insertParameterConfig.getUnitConstraint(), rule.getUnitConstraint());
		terminalOrderParameter.setRule(JSON.toJSONString(rule));
		Format format = BeanUtil.copyToEntity(insertParameterConfig, Format.class);
		terminalOrderParameter.setFormat(JSON.toJSONString(format));
		return terminalOrderParameter;
	}

	@Override
	public BatchControlResDto controlCustomList(TokenUser tokenUser, BatchControlReqDto reqDto) {
		ArrayList<String> imeiList = new ArrayList<>(reqDto.getImeiList());
		List<CarDto> carDtoList = carService.getByImeis(imeiList, tokenUser);

		Integer fkIdType = FkIdType.fromUserType(tokenUser.getUserType());
        List<CompletableFuture<Void>> futureList = new ArrayList<>(carDtoList.size());
		for (CarDto car : carDtoList) {
			RemoteControl remoteControl = new RemoteControl();
			remoteControl.setCarId(car.getCarId());
			remoteControl.setParamName(reqDto.getParamName());
			remoteControl.setControlType(RemoteControlConstant.REMOTE_TYPE_CUSTOM);
			//设置发送指令用户信息
			remoteControl.setFkIdType(fkIdType);
			remoteControl.setFkId(tokenUser.getUserId());
			remoteControl.setLang(tokenUser.getLang());
            futureList.add(CompletableFuture.runAsync(() -> control(remoteControl, car), remoteControlThreadPool));
			imeiList.remove(car.getImei());
		}
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
		return getBatchControlResDto(imeiList, carDtoList);
	}

	private void control(RemoteControl remoteControl, CarDto car) {
		/**生成流水号*/
		String serNO=StringUtil.getUUID();
		remoteControl.setSerNO(serNO);

		//车辆未激活时 不发送指令
		if (car.getActiveTime() == null) {
			return;
		}

		/**设置IMEI*/
		remoteControl.setImei(car.getImei());

		String queueKey=redisService.get(RedisUtil.getTerHashId(car.getImei()),RedisConstant.REDIS_TER_GATE_QUEUE);

		if(queueKey==null){
			return;
		}

		/**发送消息到对应的队列*/
		TerControl terControl=new TerControl();
		terControl.setControlType(remoteControl.getControlType());
		terControl.setImei(car.getImei());
		terControl.setControlName(remoteControl.getParamName());
		terControl.setControlParam(remoteControl.getParamValue());
		terControl.setStartTime(remoteControl.getStartTime());
		terControl.setEndTime(remoteControl.getEndTime());
		terControl.setMemorizerType(remoteControl.getMemorizerType());
		terControl.setPlayBackWay(remoteControl.getPlayBackWay());
		terControl.setFastForwardOrRewindMultiplier(remoteControl.getFastForwardOrRewindMultiplier());
		terControl.setReissueInstructions(remoteControl.getReissueInstructions());
		terControl.setTextType(remoteControl.getTextType());
		MqMsg mqMsg=new MqMsg(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,serNO,MqConstant.EXCHANGE_UP_ORDER,MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,terControl,0);

		/**发送消息到队列*/
		mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));

		//缓存
		editCmdCache(serNO, remoteControl);
		mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
		editCmdMqMsgCache(serNO, mqMsg);

		/**持久化发送日志*/
		OrderLogDto orderLog=new OrderLogDto();
		orderLog.setSerNO(serNO);
		orderLog.setFkId(remoteControl.getFkId());
		orderLog.setFkIdType(remoteControl.getFkIdType());
		orderLog.setCarId(remoteControl.getCarId());
		orderLog.setImei(car.getImei());
		orderLog.setMachineName(car.getMachineName());
		orderLog.setCarNO(car.getCarNO());
		orderLog.setOrderType(String.valueOf(remoteControl.getControlType()));
		if (remoteControl.getTextType() != null && remoteControl.getTextType() == 1){
			//S312L,D80L 语音播报
			orderLog.setOrderValue("All*SET*VoideBroadCast");
		}else {
			orderLog.setOrderValue(remoteControl.getParamName());
		}

		orderLog.setSendType(0);//在线指令
		orderLog.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);//未下发
		orderLog.setSendTime(DateTimeUtil.getUTCNowTime());
		@SuppressWarnings("unchecked")
		Map<Object,Object> map = JSONObject.parseObject(remoteControl.getParamKv(), Map.class);
		orderLog.setParamKeyValue(StringUtil.map2String(map));
		orderLog.setVoiceType(VoiceConstant.VoiceTypeEnum.DEFAULT.getCode());
		if(terControl.getControlName().equals("VIDEO*LIST#")){
			orderLogService.insertIntoBehavior(orderLog);
		}else{
			orderLogService.insert(orderLog);
		}
	}

	@NotNull
	private static BatchControlResDto getBatchControlResDto(ArrayList<String> imeiList, List<CarDto> carDtoList) {
		List<BatchControlResDto.FailInfo> failInfoList = new ArrayList<>(imeiList.size());
		for (String imei : imeiList) {
			BatchControlResDto.FailInfo failInfo = new BatchControlResDto.FailInfo();
			failInfo.setImei(imei);
			failInfo.setMsg("IMEI不存在");
			failInfoList.add(failInfo);
		}

		BatchControlResDto batchRemoteRespDto = new BatchControlResDto();
		batchRemoteRespDto.setSuccessCount(carDtoList.size());
		batchRemoteRespDto.setFailCount(failInfoList.size());
		batchRemoteRespDto.setFailInfoList(failInfoList);
		return batchRemoteRespDto;
	}
}