package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.*;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service("terminalService")
public class TerminalServiceImpl implements TerminalService {

	@Autowired
	private RedisService redisService;
	@Autowired
	private EhcacheService ehcacheService;
	@Autowired
	private MQProducer mQProducerService;
	@Autowired
	private SessionManageService sessionManageService;

	@Autowired
	private TerminalService terminalService;

	@Value("topic_order_issue_${protocol.instance-identifier}")
	private String gatewayDownOrderTopic;

	private static final List<Integer> PLATFORM_FLAG_LIST = Arrays.asList(PlatformFlag.SAAS, PlatformFlag.TO_C);

	@Override
	public Boolean isTerminalExist(String imei) {
		Terminal ter = getTypeByImei(imei);
		if(ter!=null) {
			return true;
		}
		return false;
	}

	/** 更新最新通讯时间 */
	@Override
	public void updatePacketTimeAndActiveTime(String imei) {
		//设备首次通讯进行激活处理
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_PKGDT;
		String lastPkgUtcLong = "";
		Object obj = ehcacheService.get(key);
		if(obj!=null) {
			lastPkgUtcLong = (String)obj;
			log.info("ehcache pkg {} {}", key, lastPkgUtcLong);
		}else {
			lastPkgUtcLong = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_PKGDT);
			log.info("redis pkg {} {}", key, lastPkgUtcLong);
		}
		String utcLongStr = System.currentTimeMillis()+"";
		if(StringUtil.isBlank(lastPkgUtcLong)) {
			Terminal terminal = new Terminal();
			terminal.setImei(imei);
			terminal.setActiveTime(DateTimeUtil.getNowTime());
			//log.info("激活队列:消息投递:{}:开始时间{}",imei,DateTimeUtil.getNowTime());
        	mQProducerService.sendActiveMsg(terminal);
			//log.info("激活队列:消息投递:{}:完成时间{}",imei,DateTimeUtil.getNowTime());
    		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_PKGDT, utcLongStr);
    		ehcacheService.put(key, utcLongStr);

		}else {
			if((Long.parseLong(utcLongStr)-Long.parseLong(lastPkgUtcLong))/1000>30) {
				Map<String,String> map = new HashMap<>();
				map.put(RedisConstant.REDIS_TER_LAST_PKGDT, utcLongStr+"");
				map.put(RedisConstant.REDIS_TER_GATE_QUEUE, this.gatewayDownOrderTopic);
//	    		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_PKGDT, utcLongStr+"");
				redisService.setAll(RedisConstant.TERMINAL_IMEI_HEAD+imei, map);
	    		ehcacheService.put(key, utcLongStr);

				log.debug("更新最新定位时间,imei={},时间为={},{}", imei, Long.parseLong(utcLongStr), DateTimeUtil.timeStampDate(Long.parseLong(utcLongStr)));
			}
		}
	}

	@Override
	public void updateCmdSendQueue(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_GATE_QUEUE;
		String configSendTopic = this.gatewayDownOrderTopic;
		Object sendQueue = ehcacheService.get(key);
		//网关实例无本地缓存,设备发生网关实例的转移
		if(sendQueue==null) {
			String sendQueueRedis = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_GATE_QUEUE);
			if(StringUtil.isNotBlank(sendQueueRedis) && !configSendTopic.equals(sendQueueRedis)) {
				Terminal terminal = new Terminal();
				terminal.setImei(imei);
				terminal.setGate(configSendTopic);
				mQProducerService.sendGatewayTransferMsg(terminal, sendQueueRedis);
			}
		}

		if(sendQueue==null || !configSendTopic.equals((String)sendQueue)) {
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_GATE_QUEUE, configSendTopic);
			ehcacheService.put(key, configSendTopic);
		}
	}

	@Override
	public String getCmdQueueByImei(String imei) {
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_GATE_QUEUE);
	}

	@Override
	public void updateProtocalName(String imei, String protoName) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_PROTO_NAME;
		Object protoNameCache = ehcacheService.get(key);
		if(protoNameCache==null||!protoName.equals((String)protoNameCache)) {
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_PROTO_NAME, protoName);
			ehcacheService.put(key, protoName);
		}
	}

	@Override
	public String getProtocalName(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_PROTO_NAME;
		Object obj = ehcacheService.get(key);
		String protoNameCache = "";
		if(obj!=null) {
			protoNameCache = (String)obj;
		}else {
			protoNameCache = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_PROTO_NAME);
			ehcacheService.put(key, protoNameCache);
		}
		return protoNameCache;
	}

	@Override
	public void sendOfflineCmd(String imei) {
		MqMsg mqMsg = getOfflineCmdMqMsg(imei);
		if(mqMsg==null) {
			return;
		}
		TerControl terControl = JSONObject.parseObject(mqMsg.getData().toString(), TerControl.class);
		MsgProcessServiceBase base = CacheData.PROTOCOL_MAP.get(getProtocalName(terControl.getImei()));
		if(base==null) {
			log.error("设备协议未添加，终端信息{}", terControl);
			return;
		}
		try {
			log.info(">>>>>>>>[离线指令]，内容={}", JSONObject.toJSONString(terControl));
			base.processCmdDown(terControl,mqMsg);
			log.info("<<<<<<<<[离线指令], imei={}", terControl.getImei());
		} catch (Exception e) {
			log.error("<<<<<<<[离线指令]处理错误，imei={},data={}", terControl.getImei(), terControl);
			log.error("异常信息{}", e);
			throw new RuntimeException(e);
		}
	}

	@SuppressWarnings("unchecked")
	private MqMsg getOfflineCmdMqMsg(String imei){
		String key = RedisConstant.REDIS_TER_MACHINEID_OFFLINE+EhcacheConstant.EHCACHE_SHARP+imei;
		List<String> msgs = (List<String>)ehcacheService.get(key);
		if(null==msgs) {
			msgs = redisService.getList(RedisConstant.REDIS_TER_MACHINEID_OFFLINE + "." + imei);
		}
		if(null==msgs||msgs.size()==0) {
			ehcacheService.put(key, new ArrayList<String>(0));
			return null;
		}
		delOfflineCmdMqMsg(imei);
		List<MqMsg> mqMsgs = new ArrayList<>(msgs.size());
		for(String msg:msgs) {
			mqMsgs.add(JSON.parseObject(msg, MqMsg.class));
		}
		return mqMsgs.get(0);
	}

	private void delOfflineCmdMqMsg(String imei){
		String redisKey = RedisConstant.REDIS_TER_MACHINEID_OFFLINE + "." + imei;
		redisService.del(redisKey);
	}

	@Override
	//为什么不从redis获取在线数据，旧网关在线，转新网关同样在线
	public void updateOnline(String imei) {
		//log.info("上线队列:消息投递:{}:开始时间{}",imei,DateTimeUtil.getNowTime());
		// 检查是否需要跳过
		boolean skipFlag = checkSkipping(imei);
		// 如果是远程关机状态，则直接return
		if(skipFlag){
			return;
		}
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ONLINE;
		Object online = ehcacheService.get(key);
		if (Objects.isNull(online)) {
			online = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_ONLINE);
			if (RedisConstant.TER_ONLINE_YES.equals(online)) {
				// 避免redis记录在线时(例如网关转移后)不进行本地缓存而频繁查询redis
				ehcacheService.putWithDelta(key, RedisConstant.TER_ONLINE_YES, EhcacheConstant.ONLINE_TIME_TO_IDLE, EhcacheConstant.ONLINE_TIME_TO_LIVE, EhcacheConstant.ONLINE_DELTA_FACTOR);
			}
		}
		if(Objects.isNull(online) || !RedisConstant.TER_ONLINE_YES.equals(online)) {
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_ONLINE, RedisConstant.TER_ONLINE_YES);
			ehcacheService.putWithDelta(key, RedisConstant.TER_ONLINE_YES, EhcacheConstant.ONLINE_TIME_TO_IDLE, EhcacheConstant.ONLINE_TIME_TO_LIVE, EhcacheConstant.ONLINE_DELTA_FACTOR);

//			updateDelayOfflineTime(imei);
			//设备首次上线;离线设备上线
			Terminal terminal = new Terminal();
			terminal.setImei(imei);
        	mQProducerService.sendOnlineMsg(terminal);
		}
		//log.info("上线队列:消息投递:{}:完成时间{}",imei,DateTimeUtil.getNowTime());
	}

	private boolean checkSkipping(String imei) {
		if (!StringUtil.isEmpty(imei)){
			Terminal typeByImei = terminalService.getTypeByImei(imei);
			if (Objects.isNull(typeByImei)){
				log.warn("平台未添加imei=[{}]",imei);
				return true;
			}
			if (MachineTypeEnum.G431.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.G481X.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.G481Z.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.G481D.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.G432.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.S18L.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.S18LX.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.S18LZ.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.S18LQ.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.S18LP.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.HC11.equalByMachineId(typeByImei.getMachineTypeId())
					|| MachineTypeEnum.iH11.equalByMachineId(typeByImei.getMachineTypeId())){

				String key = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX;
				String statusCache = (String) ehcacheService.get(key);
				if (StringUtil.isEmpty(statusCache)){
					 statusCache = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);
				}
				if (StringUtil.isNotEmpty(statusCache) && statusCache.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)){
					log.info("imei: {},当前状态为 [远程关机状态],remote.offline={},跳过上线队列 ",imei,statusCache);
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 离线判断由maintain直接处理，此处去掉加入延迟离线的消息
	 * @param imei
	 */
	@Deprecated
	private void updateDelayOfflineTime(String imei) {
		Terminal ter = getTypeByImei(imei);
		if(ter==null) {
			return;
		}
		long offlineTimeLong = System.currentTimeMillis();
		/**无线设备就是30分钟，有线设备就是10分钟*/
		if(ter.getWireless()){
			offlineTimeLong +=30*60000;
		}else{
			offlineTimeLong +=10*60000;
		}
		redisService.zadd(RedisConstant.OFFLINE_SET, imei, offlineTimeLong);

	}

	@Override
	public void delSessionForDelayOffline(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ONLINE;
		ehcacheService.putWithDelta(key, RedisConstant.TER_ONLINE_NO, EhcacheConstant.ONLINE_TIME_TO_IDLE, EhcacheConstant.ONLINE_TIME_TO_LIVE, EhcacheConstant.ONLINE_DELTA_FACTOR);
		sessionManageService.delChannelByIMEI(imei);
	}

	@Override
	public Terminal getTypeByImei(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE;
		String type = "";
//		if(ehcacheService.isKeyInCache(key)) {
//			Object obj = ehcacheService.get(key);
//			if(obj==null) {
//				return null;
//			}
//			return (Terminal)obj;
//		}else {
//			type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_TYPE);
//		}

		Object obj = ehcacheService.get(key);
		if(obj!=null) {
			return (Terminal)obj;
		}else {
			type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_TYPE);
		}

		if(StringUtil.isBlank(type)) {
//			ehcacheService.put(key, null);
			return null;
		}
		String[] types = type.split(",");
		Terminal terminal = new Terminal();
		terminal.setMachineTypeId(Integer.parseInt(types[0]));
		terminal.setWireless(Integer.parseInt(types[1])==1?true:false);
		ehcacheService.put(key, terminal);
		return terminal;
	}

	@Override
	public void gatewayTransferMsgProcess(String imei, String cmdTopic) {
		if(!this.gatewayDownOrderTopic.equalsIgnoreCase(cmdTopic)) {
			return;
		}
		disconnectByImei(imei);
	}

	@Override
	public void delOfflineCmdCacheByImei(String imei) {
		String key = RedisConstant.REDIS_TER_MACHINEID_OFFLINE+EhcacheConstant.EHCACHE_SHARP+imei;
		ehcacheService.remove(key);
	}

	@Override
	public void disconnectByImei(String imei) {
		List<Object> keys = new ArrayList<>();
		//删除后判断设备不存在
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE);
		//删除设备重新导入，缓存不影响激活
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_PKGDT);

		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ONLINE);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_PROTO_NAME);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_GATE_QUEUE);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);
		keys.add(RedisConstant.REDIS_TER_MACHINEID_OFFLINE+EhcacheConstant.EHCACHE_SHARP+imei);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ACTIVE_TIME);
		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_VIN);
		ehcacheService.removeBatch(keys);

		ehcacheService.remove(EhcacheConstant.PLATFORM_FLAG_CACHE, imei);

		Session sessionByIMEI = sessionManageService.getSessionByIMEI(imei);
		ChannelHandlerContext ctx = Optional.ofNullable(sessionByIMEI)
				.map(Session::getCtx)
				.orElse(null);
		if (Objects.nonNull(ctx)) {
			sessionManageService.delChannelById(ctx.channel().id().asLongText());
			ctx.disconnect();
		}

		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_PKGDT;
		log.info("删除设备后ehcache {} {}", key, ehcacheService.get(key));
		log.info("删除设备后redis {} {}", key, redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_PKGDT));
	}


	@Override
	public void updateWorkMode(String imei, String workMode) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_WORK_MODE;
		Object workModeCache = ehcacheService.get(key);
		if (workMode == null || !workMode.equals((String) workModeCache)) {
			log.debug("更新工作模式,imei={},workMode={},workModeCache", imei, workMode,workModeCache);

			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_WORK_MODE, workMode);
			ehcacheService.put(key, workMode);
		}
	}

	@Override
	public String getWorkMode(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_WORK_MODE;
		Object obj = ehcacheService.get(key);

		if (obj != null) {
			return (String) obj;
		}
		String workModeCache = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_WORK_MODE);
		ehcacheService.put(key, workModeCache);

		return workModeCache;
	}

	@Override
	public String getTerRemoteOfflineStatus(String imei){
		String key = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX;
		Object obj = ehcacheService.get(key);

		if (obj != null) {
			return (String) obj;
		}
		String statusCache = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);
		ehcacheService.put(key, statusCache);

		return statusCache;
	}

	@Override
	public void updateTerRemoteOfflineStatus(String imei, String status) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX;
		Object cacheStatus = ehcacheService.get(key);
		if (cacheStatus == null || !cacheStatus.equals(status)) {
			log.debug("更新工作模式,imei={},status={},cacheStatus", imei, status, cacheStatus);

			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX, status);
			ehcacheService.put(key, status);
		}
	}

	@Override
	public void delOnlineCacheByImei(String imei) {
		ehcacheService.remove(RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_ONLINE);
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ONLINE, RedisConstant.TER_ONLINE_NO);

	}

	@Override
	public String getConsumeSwitchSignal(String imei) {
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONSUME_SWITCH_SIGNAL);
	}

	@Override
	public void updateTerVin(String imei, String vin) {
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_VIN;
		Object obj = ehcacheService.get(ehKey);
		if (obj == null) {
			String redisVin = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_VIN);
			if (StringUtil.isBlank(redisVin) || !Objects.equals(redisVin, vin)) {
				redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_VIN, vin);
				ehcacheService.put(ehKey, vin);
			}
		} else {
			String ehcacheVin = (String) obj;
			if (!Objects.equals(ehcacheVin, vin)) {
				redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_VIN, vin);
				ehcacheService.put(ehKey, vin);
			}
		}
	}

	@Override
	public Integer getPlatformFlag(String imei) {
		Integer platformFlag = (Integer) ehcacheService.get(EhcacheConstant.PLATFORM_FLAG_CACHE, imei);
		if (Objects.nonNull(platformFlag)) {
			return platformFlag;
		}
		String key = RedisConstant.TERMINAL_IMEI_HEAD + imei;
		for (Integer platform : PLATFORM_FLAG_LIST) {
            try {
                if (redisService.hasKeyInPlatform(key, platform)) {
                    log.info("TerminalServiceImpl.getPlatformFlag imei[{}] key[{}] platform[{}]", imei, key, platform);
                    ehcacheService.put(EhcacheConstant.PLATFORM_FLAG_CACHE, imei, platform);
                    return platform;
                }
            } catch (Exception e) {
                log.error("redisService.getInPlatform error ignore", e);
            }
		}

		throw new IllegalArgumentException("指定设备无法确认B/C端，请确认是否已导入 imei:"+imei);
	}

	@Override
	public void setImeiByFileName(String fileName, String imei) {
		String key = RedisConstant.FILE_NAME_AND_IMEI_KEY_PREFIX + fileName;
		ehcacheService.put(key, imei, 60, 3600);
		redisService.add(key, imei, 3600);
	}

	@Override
	public Integer getPlatformFlagByFileName(String fileName) {
		String key = RedisConstant.FILE_NAME_AND_IMEI_KEY_PREFIX + fileName;
		String imei = (String) ehcacheService.get(key);
		if (Objects.nonNull(imei)) {
			return getPlatformFlag(imei);
		}
		for (Integer platformFlag : PLATFORM_FLAG_LIST) {
            try {
			    imei = redisService.getInPlatform(key, platformFlag);
            } catch (Exception e) {
                log.error("redisService.getInPlatform error ignore", e);
            }
			if (Objects.nonNull(imei)) {
				ehcacheService.put(key, imei, 60, 3600);
				ehcacheService.put(EhcacheConstant.PLATFORM_FLAG_CACHE, imei, platformFlag);
				return platformFlag;
			}
		}
		throw new IllegalArgumentException("指定文件名无法确认B/C端");
	}

	@Override
	public void updateTerSatelliteId(String imei, String satelliteId, String satelliteIdView) {
		if(StringUtil.isNotBlank(satelliteId)){
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.TERMINAL_SATELLITE_MODULE_ID, satelliteId);
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.TERMINAL_SATELLITE_MODULE_ID_VIEW, satelliteIdView);
			redisService.set(RedisConstant.SATELLITE_MODULE_DEVICE_HASH_KEY, satelliteId, imei);
		}
	}
}
