package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.commons.constant.DoorContactConstant;
import com.swd.ljdw.commons.constant.DoorContactConstant;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.constant.PunchConstant;
import com.swd.ljdw.alarm.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.alarm.convertor.DepartmentConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmPushUserDto;
import com.swd.ljdw.alarm.entity.dto.mid.CarAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mid.CarAlarmTypeId;
import com.swd.ljdw.alarm.entity.dto.mid.DepartmentDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.*;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.*;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.VideoAlarmHandleStatusEnum;
import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.BluetoothUtils;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2019年8月23日 下午4:13:44
*/  
@Slf4j
@Service
public class CarAlarmHandleServiceImpl implements CarAlarmHandleService {

	/**
	 * 体验账号使用的视频设备设备号前缀
	 */
	private static final String EXPERIENCE_VIDEO_MACHINE_PREFIX = "969330009810";

	public static final String ADMIN_ACCOUNT = "1";

	@Autowired
    private DeviceService deviceService;
	@Autowired 
	private MachineAlarmService machineAlarmService;
	@Autowired
	private UserService userService;
	@Autowired
	private CarAlarmService carAlarmService;
	@Autowired
	private MQProducer mQProducer;
	@Autowired
	private CarFenceService carFenceService;
	@Autowired
	private RedisUtils redisUtils;
	@Autowired
	private UserCarAlarmSwitchService userCarAlarmSwitchService;
	@Autowired
	private UserMsgPushRuleService userMsgPushRuleService;
	@Autowired
	private CarFenceAlarmService carFenceAlarmService;
	@Autowired
	private OpenResourceService openResourceService;
	@Autowired
	private PushService pushService;
	@Autowired
	private AppPushService appPushService;
	@Value("#{'${demo.attachmentBatchId}'.split(',')}")
	private List<String> attachmentBatchIds;
	@Resource
	private RemoteEmployeeService employeeService;
	@Autowired
	private VideoMachineAlarmService videoMachineAlarmService;
	@Autowired
	private VideoMachineAlarmLogService videoMachineAlarmLogService;
	@Autowired
	private VideoAlarmToastService videoAlarmToastService;
	@Autowired
	private UserPushInfoService userPushInfoService;
	@Autowired
	private RemoteCarBluetoothService remoteCarBluetoothService;
	@Autowired
	private ThreadPoolTaskExecutor openSourceAsyncExecutor;
	@Resource
	private CarFenceBoundService carFenceBoundService;
	@Override
	public void handleAlarm(PositionDto position) {
        try {
            /**告警分解*/
            List<CarAlarmTypeId> carAlarmTypeIds=StringUtil.parseAlarmString(position.getAlarm());
            RemoteCarResDto car= deviceService.getByImei(position.getImei());
            //车辆不存在则结束所有的报警处理
            if(Objects.isNull(car)){
                log.warn("handleAlarm imei={}无对应车辆，数据={}", position.getImei(), JacksonUtils.getBeanToJson(position));
                return;
            }
            Map<String, String> validAlarm = PositionUtil.alarmExString2Map(position.getFilterValidAlarm());
            //处理围栏超速报警
			handleFenceOverSpeedAlarm(carAlarmTypeIds, validAlarm);

			for(CarAlarmTypeId carAlarmType:carAlarmTypeIds){
                Integer alarmType=carAlarmType.getAlarmType();

				// 不接收车道偏移
                if (AlarmTypeConstant.ALARM_TYPE_FDA.equals(alarmType)) {
					log.info("暂不接收车道偏移告警，imei：[{}]", position.getImei());
                    continue;
                }

                //业务id,如围栏id,超速报警值
                String alarmTypeValue=carAlarmType.getId();
                // 根据设备告警开关判定是否生成告警
                boolean machineAlarmFlag = genMachineAlarm(alarmType, alarmTypeValue, car);
                if(!machineAlarmFlag) {
                    continue;
                }
                log.info("CarAlarmHandleServiceImpl handleAlarm,alarmType={},数据={}", alarmType, JacksonUtils.getBeanToJson(position));
                Date utcDate = DateTimeUtil.getUTCDateTime(Long.parseLong(position.getPointDt()));
                String alarmTime = position.getAlarmTime();
                // 车辆告警添加到历史库
                MachineAlarm machineAlarm=new MachineAlarm();
                machineAlarm.setCarId(car.getCarId());
                machineAlarm.setAlarmTime(StringUtil.isNotBlank(alarmTime) ? DateTimeUtil.StringToDateTime(alarmTime) : utcDate);
                machineAlarm.setAlarmType(alarmType);
                machineAlarm.setDir(position.getDir());
                machineAlarm.setLon(position.getLon());
                machineAlarm.setLat(position.getLat());
                machineAlarm.setPointTime(utcDate);
                machineAlarm.setPointType(position.getPointType());
                machineAlarm.setSpeed(position.getSpeed());
                machineAlarm.setRemark(Objects.toString(alarmTypeValue, org.apache.commons.lang3.StringUtils.EMPTY));
                String alarmIdentity = null;
                String exData = position.getExData();
                Map<String, String> exDataMap = PositionUtil.exDataString2Map(exData);
                String channelId = null;
                //DSM/ADAS/视频报警类型特殊处理
                //DSM/ADAS/视频报警类型特殊处理
                boolean DSMAlarm = AlarmTypeConstant.DSM_ALARM_LIST.contains(alarmType);
                boolean ADASAlarm = AlarmTypeConstant.ADAS_ALARM_LIST.contains(alarmType);
                boolean videoAlarm = AlarmTypeConstant.VIDEO_ALARM_LIST.contains(alarmType);
                boolean BSDAlarm = AlarmTypeConstant.BSD_ALARM_LIST.contains(alarmType);

				String exDataKey = getExDataKey(alarmType,DSMAlarm,ADASAlarm,BSDAlarm);
				for (Map.Entry<String, String> entry : exDataMap.entrySet()) {
					String key = entry.getKey();
					if (StringUtils.startsWithIgnoreCase(key, exDataKey)) {
						alarmIdentity = entry.getValue();
						break;
					}
				}
				if (ADASAlarm) {
					String attachId = exDataMap.get(LocationEumDef.EXT_ADAS_ALARM_ATTACH_ID + alarmIdentity);
					machineAlarm.setAttachmentBatchId(attachId);
				}
				if (DSMAlarm) {
					String attachId = exDataMap.get(LocationEumDef.EXT_DSM_ALARM_ATTACH_ID + alarmIdentity);
					machineAlarm.setAttachmentBatchId(attachId);
				}
				if (BSDAlarm) {
					String attachId = exDataMap.get(LocationEumDef.EXT_BSD_ALARM_ATTACH_ID + alarmIdentity);
					machineAlarm.setAttachmentBatchId(attachId);
				}
				if (videoAlarm){
					channelId = alarmIdentity;
				}
				/**产生告警*/
				List<CarAlarm> webAlarms=new ArrayList<>();
				List<CarAlarm> appAlarms=new ArrayList<>();
				List<CarAlarm> emailAlarms = new ArrayList<>();
				boolean validFlag = validAlarm(alarmType, validAlarm);
				if(validFlag && !car.getImei().startsWith(EXPERIENCE_VIDEO_MACHINE_PREFIX)) {
					if (isFenceAlarmType(alarmType)) {
						//处理围栏报警
						genCarFenceAlarmMsgByAlarmType(position, alarmType, alarmTypeValue, car, machineAlarm, webAlarms, appAlarms, emailAlarms, channelId);
					} else {
						Map<String, Object> carAlarmExtDataMap = new HashMap<>();

						// 卫星模组告警，填充卫星模组id
                        if (exDataMap.containsKey(PositionEumDef.SATELLITE_MODULE_ID)) {
                            carAlarmExtDataMap.put(PositionEumDef.SATELLITE_MODULE_ID, exDataMap.get(PositionEumDef.SATELLITE_MODULE_ID));
                        }

						// 门磁告警，填充门磁号、门磁名称
						if (AlarmTypeConstant.DOOR_CONTACT_ALARM_LIST.contains(alarmType)) {
							Integer doorContactNumber = Integer.valueOf(validAlarm.get(alarmType.toString()));
							BluetoothBizType bizType = BluetoothUtils.getDoorContactBluetoothBizType(doorContactNumber);
							carAlarmExtDataMap.put(DoorContactConstant.DOOR_NAME, remoteCarBluetoothService.getNameByCarIdAndBizType(car.getCarId(), bizType));
							carAlarmExtDataMap.put(DoorContactConstant.DOOR_CONTACT_NUMBER, doorContactNumber);
						}

						genUserAlarmMsgByAlarmType(position, alarmType, alarmTypeValue, car, machineAlarm, webAlarms, appAlarms,
								emailAlarms, channelId, carAlarmExtDataMap);
					}
                }

				// 体验账号直接增加附件id
				if (car.getImei().startsWith(EXPERIENCE_VIDEO_MACHINE_PREFIX)) {
						int index = car.hashCode() % attachmentBatchIds.size();
						machineAlarm.setAttachmentBatchId(attachmentBatchIds.get(index));
					}

                log.info("设备：{} machineAlarm 告警：{} 入库，入库数据:{}", car.getImei(),alarmType, JacksonUtils.getBeanToJson(machineAlarm));
				machineAlarmService.add(machineAlarm);

                // 这里不将体验账号的数据入库到新事件中心，新事件中心有专门的造数据定时任务
            	if (!car.getImei().startsWith(EXPERIENCE_VIDEO_MACHINE_PREFIX)) {
                	handleVideoAlarms(car, machineAlarm, alarmType);
            	}
				// TODO 告警消息推送指定用户的平台, 修改为推送给企业的
				try {
					openResourceService.pushMachineAlarmMsgToQueue(machineAlarm);
				} catch (Exception e) {
					log.error("推送到客户平台设备告警信息出现异常！！！", e);
				}
				//网页；APP极光推送；邮件
				if(validFlag) {
					produceAlarmMsgByChannels(car, webAlarms, appAlarms, emailAlarms);
				}
			}
		} catch (Exception e) {
           log.error("处理告警异常,设备imei：{}，异常信息",position.getImei(),e);
        }
    }


	/**
	 * 判断是否是围栏报警类型
	 * @param alarmType 告警类型
	 * @return 是否是围栏报警类型
	 */
	private boolean isFenceAlarmType (Integer alarmType) {
		return AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN.equals(alarmType) || AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT.equals(alarmType) || AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM.equals(alarmType);
	}

	/**
	 * 处理判断 114围栏超速报警
	 * 1.若carAlarmTypeIds包含 144围栏超速报警，validAlarm不包含，这种情况表示不需要生成报警记录以及报警消息推送，则去除carAlarmTypeIds 114类型
	 * 2.若carAlarmTypeIds以及validAlarm都包含114类型，则不移除，正常生成报警记录、以及报警消息推送。
	 *
	 * @param carAlarmTypeIds 触发的报警
	 * @param validAlarm      有效且需要推送的报警消息
	 */
	private void handleFenceOverSpeedAlarm (List<CarAlarmTypeId> carAlarmTypeIds, Map<String, String> validAlarm) {

		boolean present     = carAlarmTypeIds.stream().anyMatch(alarm -> AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM.equals(alarm.getAlarmType()));
		boolean containsKey = validAlarm.containsKey(String.valueOf(AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM));
		//carAlarmTypeIds包含，validAlarm不包含
		if (present && ! containsKey) {
			//移除114
			carAlarmTypeIds.removeIf(alarm-> AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM.equals(alarm.getAlarmType()));
		}
	}

	private String getExDataKey(Integer alarmType,boolean DSMAlarm, boolean ADASAlarm, boolean BSDAlarm){
		if(DSMAlarm){
			return LocationEumDef.EXT_DSM_ALARM_IDENTITY;
		}
		if(ADASAlarm){
			return LocationEumDef.EXT_ADAS_ALARM_IDENTITY;
		}
		if(BSDAlarm){
			return LocationEumDef.EXT_BSD_ALARM_IDENTITY;
		}
		if (AlarmTypeConstant.ALARM_TYPE_VIDEO_SIGNAL_LOSS.equals(alarmType)){
			return LocationEumDef.EXT_VIDEO_ALARM_LOSS_SIGNAL;
		}
		if (AlarmTypeConstant.ALARM_TYPE_OCCLUDED_VIDEO_PICTURE.equals(alarmType)){
			return LocationEumDef.EXT_VIDEO_ALARM_OCCLUDED_VIDEO;
		}
		if(AlarmTypeConstant.ALARM_TYPE_STORAGE_UNIT_FAILURE.equals(alarmType)){
			return LocationEumDef.EXT_VIDEO_ALARM_STORAGE_FAILURE;
		}
		return null;
	}

	@Override
	public void punchHandleAlarm(RemotePunchRecordDto punchRecord) {
		if (punchRecord == null) {
			return;
		}
		RemoteCarResDto car = deviceService.getByImei(punchRecord.getImei());
		//车辆不存在则结束所有的报警处理
		if (car == null) {
			log.warn("imei={}无对应车辆，数据={}", punchRecord.getImei(), JacksonUtils.getBeanToJson(punchRecord));
			return;
		}
		//捞出所有打卡时间区间
		List<PunchTimeRule> ruleList = userService.getPunchTimeRuleByImei(punchRecord.getImei());

		boolean abnormal = false;
		int alarmType = PunchConstant.PUNCH_STATE_NORMAL;
		//db记录的打卡时间是UTC+0，需转成东八区的时间与上下班打卡时间规则进行比较
		Integer punchSec = DateTimeUtil.getSecondFromHHMMSS(DateTimeUtil.getHHmmss(DateTimeUtil.UTCStringToDateTime(punchRecord.getPunchTime())));

		if (punchSec == null) {
			return;
		}

		for (PunchTimeRule rule : ruleList) {
			//在时间区间内，则异常
			Integer startSec = DateTimeUtil.getSecondFromHHMMSS(rule.getStartTime());
			Integer endSec = DateTimeUtil.getSecondFromHHMMSS(rule.getEndTime());

			if (startSec != null && endSec != null && punchSec > startSec && punchSec < endSec) {
				abnormal = true;
				alarmType = PunchConstant.PUNCH_IN_TYPE == punchRecord.getType() ? AlarmTypeConstant.ALARM_TYPE_PUNCH_IN_ARRIVE_LATE : AlarmTypeConstant.ALARM_TYPE_PUNCH_OUT_LEAVE_EARLY;
				break;
			}

		}

		//打卡无异常，不处理
		if (!abnormal) {
			return;
		}

		List<CarAlarm> webAlarms = new ArrayList<>();

		//获取所有用户，包含单车用户
		List<TokenUser> users = getAllUsersBySubAlarmSwitch(car);

		//用户不存在，不处理报警推送
		if (CollectionUtils.isEmpty(users)) {
			return;
		}

		//每个用户生成报警详情
		for (TokenUser user : users) {
			//填充webAlarms
			genPunchAlarmMsgByChannel(user.getUserType(), user.getUserId(), punchRecord, alarmType, car, webAlarms);
		}

		//生成推送消息内容，并入库
		produceAlarmMsgByChannels(car, webAlarms, null, null);

		//更新打卡记录里的状态
		punchRecord.setState(PunchConstant.PUNCH_IN_TYPE == punchRecord.getType() ? PunchConstant.PUNCH_STATE_ARRIVE_LATE : PunchConstant.PUNCH_STATE_LEAVE_EARLY);
		punchRecord.setUpdateTime(DateTimeUtil.getNowTime());
		userService.updatePunchRecordState(punchRecord);
	}

	private void handleVideoAlarms(RemoteCarResDto car, MachineAlarm machineAlarm, Integer alarmType) {
        try {
            if (car.getDeviceType().equals(MachineTypeConstant.MACHINE_TYPE_VIDEO) || car.getMachineType().equals(MachineTypeID.S208)) {
                // 视频设备增加视频报警表
                VideoMachineAlarm videoMachineAlarm = new VideoMachineAlarm();
                Date alarmTime = machineAlarm.getAlarmTime();
                String utcTime = DateTimeUtil.DateTimeToString(alarmTime);
                String alarmId = machineAlarm.getCarId() + "#" + utcTime + "#" + alarmType;
                videoMachineAlarm.setAlarmId(alarmId);
                videoMachineAlarm.setAlarmTime(alarmTime);
                videoMachineAlarm.setPointTime(alarmTime);
                videoMachineAlarm.setHandleStatus(VideoAlarmHandleStatusEnum.PENDING.getType());
                BeanUtils.copyProperties(machineAlarm, videoMachineAlarm);
                videoMachineAlarmService.add(videoMachineAlarm);

                //视频设备告警日志表插入生成事件
                VideoMachineAlarmLog videoMachineAlarmLog = new VideoMachineAlarmLog();
                videoMachineAlarmLog.setCarId(machineAlarm.getCarId());
                videoMachineAlarmLog.setAlarmId(alarmId);
                videoMachineAlarmLog.setOperator(ADMIN_ACCOUNT);
                videoMachineAlarmLog.setLogType(VideoAlarmLogTypeEnum.GENERATE_EVENT.getCode());
                videoMachineAlarmLog.setContent(
                        new JSONObject()
                                .fluentPut("alarmType", alarmType)
                                .fluentPut("speed", machineAlarm.getSpeed())
                                .toJSONString()
                );
                videoMachineAlarmLog.setCreateTime(alarmTime);
                videoMachineAlarmLogService.add(videoMachineAlarmLog);

                //视频设备告警插入弹窗表
                VideoAlarmToast videoAlarmToast = new VideoAlarmToast();
                videoAlarmToast.setAlarmId(alarmId);
                videoAlarmToast.setEntId(car.getEntId());
                videoAlarmToast.setCarId(machineAlarm.getCarId());
                videoAlarmToast.setMachineName(car.getMachineName());
                videoAlarmToast.setMachineType(car.getMachineType());
                videoAlarmToast.setAlarmType(alarmType);
                videoAlarmToast.setAlarmTime(alarmTime);
                videoAlarmToast.setIsToast(Boolean.FALSE);
                videoAlarmToastService.save(videoAlarmToast);
            }
        } catch (Exception e) {
            log.error("设备:{},处理视频告警错误,错误信息:", car.getImei(), e);
        }
	}

	private boolean validAlarm(Integer alarmType, Map<String, String> validAlarm) {
		if(CollectionUtils.isEmpty(validAlarm)) {
			return false;
		}
		return validAlarm.containsKey(alarmType.toString());
	}
	
	/**
	 * 车辆告警处理，过滤后将不产生历史记录，不产生消息记录
	 */
	private boolean genMachineAlarm(Integer alarmType, String alarmTypeValue, RemoteCarResDto car) {
    	if(Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_GEO_IN) || Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_GEO_OUT)){
			return false;
    	}
		Map<Integer,CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitch(car);
		//单车总开关
		boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
		if(!carAlarmAllOpen) {
			 log.info("车辆[{}]告警[{}]开关关闭，不处理告警", car.getImei(), alarmType);
			 return false;
		}
		//超速
		if(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED.equals(alarmType)) {
			log.info("车辆[{}]告警[{}]，超速值[{}]", car.getImei(), alarmType, alarmTypeValue);
			//终端设备产生的超速报警不处理
			if(Objects.isNull(alarmTypeValue)) {
				return false;
			}

			Integer alarmTypeValueInt = Integer.valueOf(alarmTypeValue);
			//超速开关打开，报警阀值大于0，则进行报警处理
			boolean carAlarmOverSpeedOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED).getIsOpen();
			return carAlarmOverSpeedOpen && alarmTypeValueInt > 0;
		}
		//ACC打火
		if(AlarmTypeConstant.ALARM_TYPE_ACC_OPEN.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN).getIsOpen();
		}
		//ACC熄火
		if(AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE).getIsOpen();
		}
		//离线告警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_OFFLINE.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE).getIsOpen();
		}
		//疲劳驾驶告警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING).getIsOpen();
		}
		//路径规划偏离告警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_OUTSIDE_THE_PATH.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OUTSIDE_THE_PATH).getIsOpen();
		}
		//路径规划超速告警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_WITHIN_THE_PATH_AND_OVER_SPEED.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED).getIsOpen();
		}
		//断电报警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_BATTERY_BREAK).getIsOpen();
		}
		//低电（低压）开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_POWER_LACK.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_POWER_LACK).getIsOpen();
		}

		//震动报警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_SHAKING.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SHAKING).getIsOpen();
		}
		//震动报警开关，默认为开启
		if (AlarmTypeConstant.ALARM_TYPE_SOS.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SOS).getIsOpen();
		}
		//受限驾驶报警开关，默认为关闭
		if (AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_DRIVE_LIMITATION).getIsOpen();
		}
		
		//怠速
		if (AlarmTypeConstant.ALARM_TYPE_IDLE_ALARM.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN).getIsOpen();
		}
		
		//防干扰报警开关，默认为关闭 —— 禅道2039-2024.9.23取消防干扰报警开关，默认为开
		/*if (AlarmTypeConstant.ALARM_JAMMER_SIGNAL_ALERT.equals(alarmType)) {
			return carAlarmSwitchMap.get(AlarmPushSwitch.ALARM_SWITCH_JAMMER_SIGNAL_ALERT).getIsOpen();
		}*/
		
		// 低压
		if (AlarmTypeConstant.ALARM_TYPE_UNDERVOLTAGE.equals(alarmType)) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_VOLTAGE).getIsOpen();
		}

		// 低油
		if (AlarmTypeConstant.INSUFFICIENT_FUEL_ALERT == alarmType) {
			return carAlarmSwitchMap.get(CarAlarmSwitchConstant.INSUFFICIENT_FUEL_ALERT).getIsOpen();
		}
		
		return true;
	}

	private Map<Integer,CarAlarmSwitch> getCarAlarmSwitch(RemoteCarResDto car) {
		String terHashId = RedisConstant.getTerHashId(car.getImei());
		String carSwitchesString = redisUtils.hget(terHashId, RedisConstant.REDIS_TER_ALARM);
		List<CarAlarmSwitch> carAlarmSwitchList = StringUtil.isNotBlank(carSwitchesString)
				? JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class)
				: Collections.emptyList();

		Long carId = car.getCarId();
		String type = redisUtils.hget(terHashId, RedisConstant.REDIS_TER_TYPE);
		Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(Integer.parseInt(type.split(",")[0]), carId);
		//用户自定义值
		for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
			carAlarmSwitchMap.put(carAlarmSwitch.getType(), carAlarmSwitch);
			if(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.equals(carAlarmSwitch.getType())
					&& org.apache.commons.lang3.StringUtils.isNotBlank(carAlarmSwitch.getValue())){
				carAlarmSwitch.setValue(Integer.parseInt(carAlarmSwitch.getValue()) / 3600 + "");
			}
		}
		return carAlarmSwitchMap;
	}

	/**
	 * 生成围栏报警消息
	 * 1.查询围栏报警推送的企业成员用户
	 * 2.根据围栏报警判定规则判定用户是否推送
	 *     2.1 设备必须为该报警围栏所属用户的下级用户设备
	 *     2.2 设备必需为该报警围栏所绑定的设备
	 * 3.根据判定推送用户结果，生成pc、app、email推送消息通知
	 *
	 * 注意：围栏报警类型 subAlarm状态开关只控制pc端消息中心、app、消息中心是否有该报警数据。并不影响围栏报警详单入库数据。
	 */
	private void genCarFenceAlarmMsgByAlarmType (PositionDto position, Integer alarmType, String alarmTypeValue, RemoteCarResDto car, MachineAlarm machineAlarm,
												 List<CarAlarm> webAlarms, List<CarAlarm> appAlarms, List<CarAlarm> emailAlarms, String channelId) {

		try {

			CarFence carFence = null;
			if (Objects.nonNull(alarmTypeValue)) {
				carFence = carFenceService.getById(Long.valueOf(alarmTypeValue));
			}
			if(Objects.isNull(carFence)) {
				return;
			}

			List<AlarmPushUserDto> users = getCarFenceAlarmPushUsers(alarmType, carFence, machineAlarm, car);
			if (CollectionUtils.isEmpty(users)) {
				return;
			}

			//生成围栏报警详单数据以及出入围栏数据
			carFenceAlarmService.genFenceAlarmSaveData(users, position, alarmType, Long.valueOf(alarmTypeValue), car,carFence);

			//生成pc、app、email告警消息
			for(AlarmPushUserDto user : users) {
				//非设备直属、单设备用户，需要开启接收下级报警通知才给推送
				if (! Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR) && ! Objects.equals(car.getEntId(), user.getEntId()) && Boolean.FALSE.equals(user.getSubAlarm())) {
					continue;
				}
				genUserAlarmMsgByChannel(FkIdType.fromUserType(user.getUserType()), user.getUserId(), position, alarmType, car, machineAlarm, webAlarms, appAlarms, emailAlarms, channelId, new HashMap<>());
			}

			//处理填充 限速速度
			if (AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM.equals(alarmType)) {
				BigDecimal speedLimit = Optional.of(carFence).map(CarFence::getSpeedLimit).orElse(BigDecimal.ZERO);
				if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(emailAlarms)) {
					emailAlarms.forEach(e -> e.setSpeedLimit(speedLimit));
				}
			}
		}
		catch (Exception e) {
			log.error("用户围栏告警消息处理异常:{},异常信息:{}", JSONObject.toJSONString(position), e.getMessage(), e);
		}
	}


	private List<AlarmPushUserDto> getCarFenceAlarmPushUsers (Integer originType, CarFence carFence, MachineAlarm machineAlarm, RemoteCarResDto car) {

		machineAlarm.setRemark(carFence.getName() + "," + carFence.getCarFenceId());
		//tCarFence进出开关，网关会进行处理
		boolean inSwitch  = Objects.isNull(carFence.getInSwitch()) || carFence.getInSwitch();
		boolean outSwitch = Objects.isNull(carFence.getOutSwitch()) || carFence.getOutSwitch();
		if (! inSwitch && AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN.equals(originType)) {
			return null;
		}
		if (! outSwitch && AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT.equals(originType)) {
			return null;
		}
		List<AlarmPushUserDto> alarmPushUserDtoList=new ArrayList<>();
		if (ObjectTypeEnum.ORGANIZATION.isMatch(carFence.getObjectType())) {
			List<RemoteEntResDto> enterpriseDtoList = new ArrayList<>();
			if (carFence.getPushSubFlag()) {
				enterpriseDtoList = getSubEnt(car, carFence.getObjectId());
			} else {
				enterpriseDtoList = Collections.singletonList(userService.getByEntId(carFence.getObjectId()));
			}

			//判断设备所属企业是否在围栏所属用户下
			boolean isSubEnt = userService.getAllChildId(carFence.getObjectId()).stream().anyMatch(childId -> Objects.equals(childId, car.getEntId()));

			//查询推送企业下的所有成员
			List<RemoteEnterpriseEmployeeResDto> enterpriseResDtoList = getPushEnterpriseEmployee(enterpriseDtoList, car.getEntId(), isSubEnt);

			//根据围栏绑定的企业成员用户，判断是否需要推送用户范围
			alarmPushUserDtoList.addAll(checkFilterFenceAlarmPushUsers(enterpriseResDtoList, car.getCarId(), car.getEntId(), carFence, isSubEnt));
		}

		//单设备用户、单设设备围栏，直接返回设备用户
		AlarmPushUserDto deviceUser = new AlarmPushUserDto();
		deviceUser.setUserId(car.getCarId());
		deviceUser.setUserType(UserConstant.USER_TYPE_CAR);
		alarmPushUserDtoList.add(deviceUser);

		return alarmPushUserDtoList;
	}

	/**
	 * 获取企业下的所有成员
	 * @param enterpriseDtoList 企业列表
	 * @param carEntId 设备所属企业id
	 * @return 企业下的所有成员
	 */
	private List<RemoteEnterpriseEmployeeResDto> getPushEnterpriseEmployee (List<RemoteEntResDto> enterpriseDtoList, Long carEntId, boolean isSubEnt) {

		List<Long> entIdList = enterpriseDtoList.stream()
				.map(RemoteEntResDto::getEntId).distinct()
				.collect(Collectors.toList());


		// 不包含设备直属用户，则entIdList加入设备直属用户
		if (isSubEnt && ! entIdList.contains(carEntId)) {
			entIdList.add(carEntId);
		}
		return userService.getAllEmployee(entIdList);
	}

	private void genUserAlarmMsgByAlarmType(PositionDto position, Integer alarmType, String alarmTypeValue, RemoteCarResDto car,
											MachineAlarm machineAlarm, List<CarAlarm> webAlarms, List<CarAlarm> appAlarms,
											List<CarAlarm> emailAlarms, String channelId, Map<String, Object> carAlarmExDataMap) {
		try {
			//所有用户，包含单车用户
			List<TokenUser> users = getAllUsersBySubAlarmSwitch(car);
			if(CollectionUtils.isEmpty(users)) {
				return;
			}
			for(TokenUser user : users) {
				genUserAlarmMsgByChannel(FkIdType.fromUserType(user.getUserType()), user.getUserId(), position, alarmType, car, machineAlarm, webAlarms, appAlarms, emailAlarms, channelId, carAlarmExDataMap);
			}

		} catch (Exception e) {
			log.error("用户告警消息处理异常:{},异常信息:{}", JSONObject.toJSONString(position), e.getMessage(), e);
		}
	}


	//向某个用户推送消息；推送的渠道：网页、APP、邮件
	private void genUserAlarmMsgByChannel(Integer fkIdType, Long fkId, PositionDto position, Integer alarmType,
										  RemoteCarResDto car, MachineAlarm machineAlarm, List<CarAlarm> webAlarms,
										  List<CarAlarm> appAlarms, List<CarAlarm> emailAlarms, String channelId,
										  Map<String, Object> carAlarmExDataMap) {
		//告警类型对应的开关类型
		Integer switchType = alarmType;
		Boolean combineSwitchFenceIn = AlarmTypeConstant.fenceInMap.getOrDefault(alarmType, Boolean.FALSE);
		Boolean combineSwitchFenceOut = AlarmTypeConstant.fenceOutMap.getOrDefault(alarmType, Boolean.FALSE);
		if(combineSwitchFenceIn) {
			switchType=CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FENCE_IN;
		}
		if(combineSwitchFenceOut) {
			switchType=CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FENCE_OUT;
		}
		if (AlarmTypeConstant.LABEL_TEMPERATURE_HIGH.equals(alarmType)) {
			switchType=CarAlarmSwitchConstant.CAR_ALARM_SWITCH_PUSH_HIGH_TEMPERATURE;
		}
		if (AlarmTypeConstant.LABEL_TEMPERATURE_LOW.equals(alarmType)) {
			switchType=CarAlarmSwitchConstant.CAR_ALARM_SWITCH_PUSH_LOW_TEMPERATURE;
		}

		//加载Redis缓存
		UserCarAlarmSwitch userCarAlarmSwitch = userCarAlarmSwitchService.getByFkIdAndType(fkIdType, fkId, switchType);
		if(Objects.isNull(userCarAlarmSwitch)) {
			userCarAlarmSwitch = new UserCarAlarmSwitch();
		}

		CarAlarm carAlarm = getByPosition(fkIdType, fkId, alarmType, position, car.getCarId(), car.getMachineName(),
				machineAlarm, channelId, car.getImei(), userCarAlarmSwitch, carAlarmExDataMap);
		if (Objects.isNull(carAlarm)) {
            return;
        }

		//告警消息入库（消息列表）
		webAlarms.add(carAlarm);
		//判断APP是否需要推送
		UserPushInfo userPushInfo = userPushInfoService.getPushInfo(fkIdType, fkId);
		if (UserPushInfoUtils.isOpen(userPushInfo.getAlarmNotify()) && UserCarAlarmSwitchUtils.isContainsApp(carAlarm.getClientType())) {
			appAlarms.add(carAlarm);
		}
		//邮件默认关闭；设置且开启且有邮箱地址则推送
		if(Objects.nonNull(userCarAlarmSwitch.getEmailOpen()) && userCarAlarmSwitch.getEmailOpen()) {
			emailAlarms.add(carAlarm);
		}
	}

	/**
	 * 上下班异常消息推送
	 *
	 * @param fkIdType
	 * @param fkId
	 * @param punchRecord
	 * @param alarmType
	 * @param car
	 * @param webAlarms
	 */
	private void genPunchAlarmMsgByChannel(Integer fkIdType, Long fkId, RemotePunchRecordDto punchRecord, Integer alarmType, RemoteCarResDto car,
										  List<CarAlarm> webAlarms) {
		//报警消息总开关
		UserMsgPushRule userMsgPushRule = userMsgPushRuleService.getByFkId(fkId, fkIdType);
		if(!userMsgPushRule.getGeneratePush()) {
			return;
		}
		CarAlarm carAlarm = generateCarAlarmFromPunchRecord(fkIdType,fkId,alarmType,punchRecord,car.getCarId(),car.getMachineName());

		//用户设置的推送开关过滤
		//网页推送默认为开启；设置且关闭则不推送；统计报表中都可以查看到信息
		if(userMsgPushRule.getClientPushFlag()){
			webAlarms.add(carAlarm);
		}
	}
	/**
	 * 所有用户，包含单车用户
	 */
	private List<TokenUser> getAllUsersBySubAlarmSwitch(RemoteCarResDto car) {
        List<RemoteEntResDto> enterpriseDtoList = userService.getAllParentEnt(car.getEntId());
        List<TokenUser> userList = getAllEmployeeBySubAlarm(enterpriseDtoList, car.getEntId());
		/**添加单车用户(IMEI)*/
		TokenUser tempUser = new TokenUser();
		tempUser.setUserType(UserConstant.USER_TYPE_CAR);
		tempUser.setUserId(car.getCarId());
		userList.add(tempUser);
		//modify by hugc 202301 需要加上C端的用户,避免已经添加过，这里做个判定
//		addClientUser(car.getCarId(), userList);
		return userList;
	}

	/**
	 * 添加C端预警用户
	 * @param carId 车辆id
	 * @param users 预警用户列表
	 */
	private void addClientUser(Long carId, List<TokenUser> users) {
		String clientUserId = redisUtils.get(RedisConstant.USER_BOUND_CAR + ":" + carId);
		if (StringUtil.isNotBlank(clientUserId)) {
			boolean isAdd = false;
			for (TokenUser user : users) {
				boolean equals = user.getUserId() == Long.parseLong(clientUserId);
				if (equals) {
					isAdd = true;
					break;
				}
			}
			if (!isAdd) {
				TokenUser tempUser = new TokenUser();
				tempUser.setUserType(UserConstant.USER_TYPE_CLIENT);
				tempUser.setUserId(Long.parseLong(clientUserId));
				users.add(tempUser);
			}
		}
	}

	private List<TokenUser> getCarFenceAlarmUser(Integer originType, Long carFenceId, MachineAlarm machineAlarm, RemoteCarResDto car) {
		CarFence carFence=carFenceService.getById(carFenceId);
		if(Objects.isNull(carFence)) {
			log.warn("carFence不存在，id={}", carFenceId);
			return null;
		}
		machineAlarm.setRemark(carFence.getName()+","+carFenceId);
		//tCarFence进出开关，网关会进行处理
		boolean inSwitch = Objects.isNull(carFence.getInSwitch()) || carFence.getInSwitch();
		boolean outSwitch = Objects.isNull(carFence.getOutSwitch()) || carFence.getOutSwitch();
		if(!inSwitch && AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN.equals(originType)) {
			return null;
		}
		if(!outSwitch && AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT.equals(originType)) {
			return null;
		}
		List<TokenUser> pushUsers = new ArrayList<>();
		if (ObjectTypeEnum.PERSONAL.isMatch(carFence.getObjectType())) {
			// TODO 围栏区分单车用户设置和C端用户设置, C端用户需添加到pushUsers

		} else if (ObjectTypeEnum.ORGANIZATION.isMatch(carFence.getObjectType())) {
			List<RemoteEntResDto> enterpriseDtoList;
			if(carFence.getPushSubFlag()) {
				enterpriseDtoList = getSubEnt(car, carFence.getObjectId());
			}else {
				enterpriseDtoList = Collections.singletonList(userService.getByEntId(carFence.getObjectId()));
			}
			pushUsers.addAll(filterFenceAlarmPushUsers(enterpriseDtoList, car.getCarId(), car.getEntId(), carFence));
		}
		// 单车用户
		TokenUser user = new TokenUser();
		user.setUserId(car.getCarId());
		user.setUserType(UserConstant.USER_TYPE_CAR);
		pushUsers.add(user);
		//modify by hugc 202301 需要加上C端的用户,避免已经添加过，这里做个判定
		addClientUser(car.getCarId(), pushUsers);
		return pushUsers;
	}

	/**
	 * 检查围栏报警推送用户
	 * 1. 设备必须为该报警围栏所属用户的下级用户设备
	 * 2. 设备必需为该报警围栏所绑定的设备
	 * @param enterpriseDtoList 围栏所属用户列表或者围栏所属用户及所有子用户
	 * @param carId 报警设备户id
	 * @param carEntId 报警设备所属用户id
	 * @param carFence 报警围栏
	 * @return
	 */
	private List<AlarmPushUserDto> checkFilterFenceAlarmPushUsers (List<RemoteEnterpriseEmployeeResDto> enterpriseDtoList, Long carId, Long carEntId, CarFence carFence, boolean isSubEnt) {
		//围栏所属用户
		Long objectId = carFence.getObjectId();
		//设备绑定在该围栏上
		boolean isBoundCar = carFenceBoundService.isBoundCar(carId, carFence.getCarFenceId(), objectId);

		return enterpriseDtoList
				.stream()
				.filter(e -> filterRules(e.getEntId(), carEntId, isBoundCar, isSubEnt, objectId))
				.map(e -> {
					AlarmPushUserDto push = new AlarmPushUserDto();
					push.setUserId(e.getEmployeeId());
					push.setEntId(e.getEntId());
					push.setUserType(UserConstant.USER_TYPE_SAAS);
					push.setSubAlarm(e.getSubAlarm());
					return push;
				})
				.collect(Collectors.toList());
	}


	/**
	 * 获取围栏报警推送用户
	 * 围栏报警用户推送范围
	 * 1.推送给该设备绑定的围栏直属用户，并且设备所属用户要是围栏所属用户的下级用户
	 * 2.及围栏直属用户下级用户中开启接收下级报警开关的用户
	 *
	 * @param enterpriseDtoList 围栏所属用户列表或者围栏所属用户及所有子用户
	 * @param carId 报警设备户id
	 * @param carEntId 报警设备所属用户id
	 * @param carFence 报警围栏
	 * @return 围栏报警推送用户
	 */
	private List<TokenUser> filterFenceAlarmPushUsers (List<RemoteEntResDto> enterpriseDtoList, Long carId, Long carEntId, CarFence carFence) {
		//围栏所属用户
		Long objectId = carFence.getObjectId();
		//设备绑定在该围栏上
		boolean isBoundCar = carFenceBoundService.isBoundCar(carId, carFence.getCarFenceId(), objectId);
		//查询围栏所属用户所有下级id，判断该设备是否属于该围栏所属用户的下级用户
		boolean isSubEnt = userService.getAllChildId(objectId).stream().anyMatch(childId -> Objects.equals(childId, carEntId));

		List<Long> entIdList = enterpriseDtoList.stream()
				.map(RemoteEntResDto::getEntId).distinct().collect(Collectors.toList());
		// 不包含设备直属用户，则entIdList加入设备直属用户
		if (! entIdList.contains(carEntId)) {
			entIdList.add(carEntId);
		}

		return userService
				.getAllEmployee(entIdList)
				.stream()
				.filter(e -> filterRules(e.getEntId(), carEntId, isBoundCar, isSubEnt, objectId))
				.map(e -> {
					TokenUser tokenUser = new TokenUser();
					tokenUser.setUserId(e.getEmployeeId());
					tokenUser.setUserType(UserConstant.USER_TYPE_SAAS);
					return tokenUser;
				})
				.collect(Collectors.toList());

	}

	/**
	 * 过滤围栏报警推送用户规则
	 *
	 * @param carEntId   报警设备所属用户id
	 * @param entId      报警设备所属用户或所有子用户id
	 * @param isBoundCar 设备绑定在该围栏上
	 * @param isSubEnt   设备所属用户是否是围栏所属用户的下级用户
	 * @param objectId   围栏所属用户id
	 * @return 是否符合推送规则
	 */
	private static boolean filterRules (Long entId, Long carEntId, boolean isBoundCar, boolean isSubEnt, Long objectId) {

		//推给该设备绑定的围栏直属用户，并且设备所属用户要是围栏所属用户的下级用户
		return (isBoundCar && isSubEnt && Objects.equals(entId, objectId))
				//推给设备所属用户，并且该用户要在围栏下级
				|| (Objects.equals(entId, carEntId) && isSubEnt);
	}

	/**
	 *
	 * @param car 报警设备信息
	 * @param entId 围栏所属用户id
	 * @return 围栏所属用户及所有子用户
	 */
	private List<RemoteEntResDto> getSubEnt(RemoteCarResDto car, Long entId) {
		List<RemoteEntResDto> enterpriseDtoList = userService.getAllParentEnt(car.getEntId());
		RemoteEntResDto carFenceEnterprise = enterpriseDtoList.stream()
				.filter(ent -> Objects.equals(ent.getEntId(), entId))
				.findFirst()
				.orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));

		//筛选出围栏直属用户及其下级用户，剔除掉层级高于围栏直属用户的用户
		enterpriseDtoList.removeIf(enterpriseDto -> carFenceEnterprise.getEntLevel() < enterpriseDto.getEntLevel());
		return enterpriseDtoList;
	}

	/**
	 *
	 * @param entList 设备所有上级用户列表
	 * @param carEntId 设备所属用户id
	 * @return
	 */
	private List<TokenUser> getAllEmployeeBySubAlarm(List<RemoteEntResDto> entList, Long carEntId) {
		List<Long> entIdList = entList.stream()
				.map(RemoteEntResDto::getEntId)
				.collect(Collectors.toList());
		List<RemoteEnterpriseEmployeeResDto> employeeIdList = userService.getAllEmployee(entIdList);
		return employeeIdList.stream()
				.filter(employee -> Objects.equals(carEntId, employee.getEntId()) || Objects.equals(employee.getSubAlarm(), Boolean.TRUE))
				.map(employee -> {
					TokenUser tokenUser = new TokenUser();
					tokenUser.setUserId(employee.getEmployeeId());
					tokenUser.setUserType(UserConstant.USER_TYPE_SAAS);
					return tokenUser;
				})
				.collect(Collectors.toList());
	}

	private List<DepartmentDto> getSubDept(RemoteCarResDto car, Long deptId) {
		List<RemoteDepartmentDto> departmentDtoList = userService.getAllParentDept(car.getDeptId());
		RemoteDepartmentDto carFenceDepartment = departmentDtoList.stream()
				.filter(dept -> Objects.equals(dept.getDeptId(), deptId))
				.findFirst()
				.orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		departmentDtoList.removeIf(departmentDto -> carFenceDepartment.getDeptLevel() < departmentDto.getDeptLevel());
		return DepartmentConvertor.INSTANCE.fromRemoteDtoList(departmentDtoList);
	}

	/**
	 * 按渠道进行信息的推送(生产者)；入库操作也可以拆分成异步操作
	 */
	private void produceAlarmMsgByChannels(RemoteCarResDto car, List<CarAlarm> webAlarms, List<CarAlarm> appAlarms, List<CarAlarm> emailAlarms) {
		if(CollectionUtils.isEmpty(webAlarms)
				&& CollectionUtils.isEmpty(appAlarms)
				&& CollectionUtils.isEmpty(emailAlarms)) {
			return;
		}

    	//客户端告警
		if(!CollectionUtils.isEmpty(webAlarms)){
			carAlarmService.addBatch(webAlarms);
			// 消息摘要
			List<UserMsgDigest> userMsgDigestList = new ArrayList<>(webAlarms.size());
			for(CarAlarm carAlarm : webAlarms) {
				UserMsgDigest msgDigest = new UserMsgDigest();
				String digestId = ShardingIdHandlerUtil.genUserMsgDigestId(carAlarm.getFkId(), carAlarm.getFkIdType(), UserMsgDigestKindConstant.ALARM);
				msgDigest.setDigestId(digestId);
				msgDigest.setTitle(carAlarm.getMachineName()+":"+carAlarm.getAlarmType());
				msgDigest.setCreateUTCTime(carAlarm.getAlarmTime());
				msgDigest.setReadFlag(false);
				msgDigest.setPrimaryKind(UserMsgDigestKindConstant.ALARM);
				msgDigest.setMinorKind(carAlarm.getAlarmType());
				msgDigest.setDetailId(carAlarm.getAlarmId());
				msgDigest.setFkId(carAlarm.getFkId());
				msgDigest.setFkIdType(carAlarm.getFkIdType());
				userMsgDigestList.add(msgDigest);
			}
			userService.insertUserMsgDigestBatch(userMsgDigestList);
			log.info("imei:{},用户告警入库消息数：{}",car.getImei(), webAlarms.size());
		}

		//APP极光推送
		if(!CollectionUtils.isEmpty(appAlarms)){
			// C端用户
			String redisClientUserId = redisUtils.get(RedisConstant.USER_BOUND_CAR + ":" + car.getCarId());
			Long clientUserId = Long.valueOf(Optional.ofNullable(redisClientUserId).orElse("0"));
			// 设备直属部门的成员
			List<RemoteEnterpriseEmployeeResDto> allEmployee = userService.getAllEmployee(Collections.singletonList(car.getEntId()));
			List<Long> allEmployeeId = allEmployee.stream()
					.map(RemoteEnterpriseEmployeeResDto::getEmployeeId)
					.collect(Collectors.toList());
			List<CarAlarm> appPushAlarms=new ArrayList<>();
			for(CarAlarm carAlarm : appAlarms) {
				//APP告警极光推送，只推送给单车用户和直属部门的成员
				if(Objects.equals(carAlarm.getFkId(), car.getCarId())
						|| (Objects.equals(FkIdType.EMPLOYEE, carAlarm.getFkIdType()) && allEmployeeId.contains(carAlarm.getFkId()))
						|| (Objects.equals(FkIdType.CLIENT_USER, carAlarm.getFkIdType()) && Objects.equals(carAlarm.getFkId(), clientUserId))) {
					appPushAlarms.add(carAlarm);
				}
			}


			if(!CollectionUtils.isEmpty(appPushAlarms)) {
//				String msg = JSONArray.toJSONString(appPushAlarms);
				appPushService.handlePush(appPushAlarms);
//				mQProducer.sendAppPushAlarm(msg);
				log.info("用户告警APP渠道总数：{},实际推送数量：{},app告警数据：{}",appAlarms.size(), appPushAlarms.size(), JSONArray.toJSONString(appPushAlarms));
			}
		}
		
		//告警邮件
		if(!CollectionUtils.isEmpty(emailAlarms)) {
//			mQProducer.sendEmailPushAlarm(JSONArray.toJSONString(emailAlarms));
			List<com.swd.ljdw.alarm.entity.dto.mq.CarAlarmDto> carAlarmDtos = BeanUtil.copyToList(emailAlarms, com.swd.ljdw.alarm.entity.dto.mq.CarAlarmDto.class);

			//查询用户id
			Long userId = car.getUserId();
			if (Objects.isNull(userId)) {
				List<Long> data = employeeService.getAllEmployeeIdByEnt(car.getEntId()).getData();
				if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(data)) {
					userId = data.get(0);
				}
			}
			pushService.handlePushEmail(carAlarmDtos, userId, car.getEntId());
			log.info("imei:{},用户告警邮件渠道消息数：{}", car.getImei(),emailAlarms.size());
		}
	}
	
	/**
	 * 获取告警，推送给谁的消息
	 */
	private CarAlarm getByPosition(Integer fkIdType, Long fkId, Integer alarmType, PositionDto position, Long carId,
								   String machineName, MachineAlarm machineAlarm, String channelId, String imei,
								   UserCarAlarmSwitch userCarAlarmSwitch, Map<String, Object> carAlarmExDataMap) {
		Integer clientType = UserCarAlarmSwitchUtils.getClientType(userCarAlarmSwitch);
		// PC和APP均没开启该报警类型则不入库
		if (Objects.isNull(clientType)) {
            return null;
        }

		CarAlarmDto carAlarm=new CarAlarmDto();
		String utcTime = DateTimeUtil.getUTCNowTime(Long.parseLong(position.getPointDt()));
		String alarmTime = position.getAlarmTime();
		carAlarm.setImei(position.getImei());
		carAlarm.setAlarmId(StringUtil.getUUID());
    	carAlarm.setFkId(fkId);
    	carAlarm.setFkIdType(fkIdType);
		carAlarm.setAlarmTime(utcTime);
    	carAlarm.setAlarmType(alarmType);
    	carAlarm.setCarId(carId);
    	carAlarm.setDir(position.getDir());
    	carAlarm.setLat(position.getLat());
    	carAlarm.setLon(position.getLon());
    	carAlarm.setMachineName(machineName);
    	carAlarm.setPointTime(utcTime);
    	carAlarm.setPointType(position.getPointType());
    	carAlarm.setRemark(machineAlarm.getRemark());
    	carAlarm.setSpeed(position.getSpeed());
		carAlarm.setChannelId(channelId);
		carAlarm.setAttachmentBatchId(machineAlarm.getAttachmentBatchId());
		carAlarm.setImei(imei);
		carAlarm.setClientType(clientType);
    	if(StringUtil.isNotBlank(alarmTime)) {
    		carAlarm.setAlarmTime(alarmTime);
    	}
        if (!CollectionUtils.isEmpty(carAlarmExDataMap)) {
			carAlarm.setExtData(JSON.toJSONString(carAlarmExDataMap));
        }
		return carAlarm;
	}

	private CarAlarm generateCarAlarmFromPunchRecord(Integer fkIdType,Long fkId,Integer alarmType,RemotePunchRecordDto punchRecord,Long carId,String machineName){
		String utcTime = punchRecord.getPunchTime();
		CarAlarm carAlarm=new CarAlarm();
		carAlarm.setAlarmId(StringUtil.getUUID());
		carAlarm.setFkId(fkId);
		carAlarm.setFkIdType(fkIdType);
		carAlarm.setAlarmTime(utcTime);
		carAlarm.setAlarmType(alarmType);
		carAlarm.setCarId(carId);
		carAlarm.setDir(0);
		carAlarm.setLat(punchRecord.getLat());
		carAlarm.setLon(punchRecord.getLon());
		carAlarm.setMachineName(machineName);
		carAlarm.setPointTime(utcTime);
		carAlarm.setPointType(1);
		carAlarm.setSpeed(0);

		return carAlarm;
	}

}  