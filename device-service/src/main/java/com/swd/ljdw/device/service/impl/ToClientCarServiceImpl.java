package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.api.pojo.function.pack.RemoteSystemMessageDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.CarExpiredConstant;
import com.swd.ljdw.device.constant.appToClient.CarServiceTypeConstant;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.*;
import com.swd.ljdw.device.entity.pojo.*;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ServiceStatusUpdateDTO;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ToClientCarServiceDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.userCarBound.UserCarBoundForNickNameDto;
import com.swd.ljdw.device.entity.pojo.vo.*;
import com.swd.ljdw.device.enums.*;
import com.swd.ljdw.device.enums.appToClient.MotionStatusEnum;
import com.swd.ljdw.device.feign.*;
import com.swd.ljdw.device.feign.impl.ClientFunctionLevelService;
import com.swd.ljdw.device.mapper.core.ToClientCarServiceDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description C端APP-车辆
 * @Author ZCone
 * @Since 2022/11/12 11:07
 */
@Slf4j
@Service
public class ToClientCarServiceImpl implements ToClientCarService {

    /**
     * 最大插入条数
     */
    private static final Integer MAX_INSERT_COUNT = 200;

    private static final Integer MAX_BETWEEN = 7;

    @Autowired
    private CarService carService;
    @Autowired
    private ToClientCarServiceDao toClientCarServiceDao;
    // todo 功能包服务
//    @Autowired
//    private ToClientCarFunctionDao toClientCarFunctionDao;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarMaintenanceService carMaintenanceService;
    @Autowired
    @Lazy
    private MQProducer mQProducer;
    @Autowired
    private StructureService structureService;
    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;
    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ClientImeiImportRecordService clientImeiImportRecordService;
    // todo 功能包服务
//    @Autowired
//    private ClientCustomPackageService clientCustomPackageService;
    @Autowired
    private ToClientOrderService toClientOrderService;
//    @Autowired
//    private ClientImeiPackageUpdateRecordService imeiPackageUpdateRecordService;
    @Autowired
    private RedisService redisService;
    // todo 功能包服务
//    @Autowired
//    @Lazy
//    private ToClientPayService payService;
    @Autowired
    private ToClientInstructionService toClientInstructionService;
//    @Autowired
//    private ClientCustomPackageLogService clientCustomPackageLogService;
    @Autowired
    private ThreadPoolTaskExecutor packageGiveThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor orderShipThreadPool;
    @Autowired
    private ClientFunctionOverlayService clientFunctionOverlayService;
    @Autowired
    private ClientFunctionLevelService clientFunctionLevelService;
    @Autowired
    private ClientAmazonRelationService clientAmazonRelationService;
    @Autowired
    private ClientOrderPackFuncRuleLogService clientOrderPackFuncRuleLogService;
    @Autowired
    private ICarBoundLogService iCarBoundLogService;
    @Autowired
    private ClientSystemMessageService clientSystemMessageService;
    @Autowired
    private CalibrateService calibrateService;

    @Override
    public void asyncHandleAndSave(ToClientCarServiceDto carServiceDto) {
        if (Objects.isNull(carServiceDto) || CollectionUtils.isEmpty(carServiceDto.getCars())) {
            return;
        }
        // 添加设备服务数据
        MqMsg<ToClientCarServiceDto> carImportMqMsg = new MqMsg<>();
        carImportMqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_TO_CLIENT_CAR_IMPORT);
        carImportMqMsg.setData(carServiceDto);
        mQProducer.sendFuncPackDataToQueue(RocketMQConstant.TOPIC_FUNC_PACK_BOUND, JSONObject.toJSONString(carImportMqMsg));
        // 添加C端车辆功能
//        MqMsg carFuncMqMsg = new MqMsg();
//        carFuncMqMsg.setMsgId(MqConstant.MQ_MSG_ID_TO_CLIENT_CAR_FUNCTION);
//        carFuncMqMsg.setData(carServiceDto);
//        mQProducer.sendToClientDataToQueue(MqConstant.ROUTING_KEY_TO_CLIENT_CAR_FUNCTION, JSONObject.toJSONString(carFuncMqMsg));
    }

    @Override
    public ToClientCar getCarInfoNew(Long carId) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ToClientCar toClientCar = BeanUtil.copyToEntity(car, ToClientCar.class);
        // 获取带有C端标识的车辆
        ToClientCarServiceVo dbCar = toClientCarServiceDao.getByCarId(carId);
        if (Objects.nonNull(dbCar)) {
            toClientCar.setServiceStatus(dbCar.getServiceStatus());
            toClientCar.setServiceType(dbCar.getServiceType());
            String expTime = dbCar.getExpTime();
            Integer expired = CarExpiredConstant.CAR_EXPIRED_YES;
            if (StringUtil.isNotBlank(expTime)) {
                expired = DateTimeUtil.getUTCDate().after(DateTimeUtil.StringToDateTime(expTime)) ?
                        CarExpiredConstant.CAR_EXPIRED_YES : CarExpiredConstant.CAR_EXPIRED_NO;
            }
            toClientCar.setExpTime(expTime);
            toClientCar.setExpired(expired);
            MachineType machineType = machineTypeService.getByMachineTypeId(car.getMachineType());
            if (Objects.nonNull(machineType)) {
                toClientCar.setWireless(machineType.getWireless());
            }
            // 获取车辆所绑定的用户
            ToClientUser boundUser = this.getBoundUserByCarId(dbCar.getCarId());
            if (Objects.nonNull(boundUser)) {
                toClientCar.setToClientUserId(boundUser.getUserId());
                toClientCar.setToClientUserName(boundUser.getUserName());
            }
        }
        return toClientCar;
    }

    private ToClientUser getBoundUserByCarId(Long carId) {
        ToClientUserCarBound userCarBound = toClientUserCarBoundService.getBoundCarByCarId(carId);
        return toClientUserService.getByUserId(userCarBound.getUserId());
    }

    @Override
    public List<DeviceAndStatusVO> getCarInfoNew(List<Long> carIds) {
        List<CarDto> byCarIds = carService.getByCarIds(carIds);
        Map<String, Long> imeiToCarId = byCarIds.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));
        List<DeviceAndStatusVO> toClientCars = BeanUtil.copyToList(byCarIds, DeviceAndStatusVO.class);
        for (DeviceAndStatusVO toClientCar : toClientCars) {
            toClientCar.setDeviceId(imeiToCarId.get(toClientCar.getImei()));
            // 获取带有C端标识的车辆
            ToClientCarServiceVo dbCar = toClientCarServiceDao.getByCarId(toClientCar.getDeviceId());
            if (Objects.nonNull(dbCar)) {
                toClientCar.setServiceStatus(dbCar.getServiceStatus());
                String expTime = dbCar.getExpTime();
                Integer expired = CarExpiredConstant.CAR_EXPIRED_YES;
                if (StringUtil.isNotBlank(expTime)) {
                    expired = DateTimeUtil.getUTCDate().after(DateTimeUtil.StringToDateTime(expTime)) ?
                            CarExpiredConstant.CAR_EXPIRED_YES : CarExpiredConstant.CAR_EXPIRED_NO;
                }
                toClientCar.setExpTime(expTime);
                toClientCar.setExpired(expired);
                MachineType machineType = machineTypeService.getByMachineTypeId(toClientCar.getMachineType());
                if (Objects.nonNull(machineType)) {
                    toClientCar.setWireless(machineType.getWireless());
                }
                // 获取车辆所绑定的用户
                ToClientUser boundUser = this.getBoundUserByCarId(dbCar.getCarId());
                if (Objects.nonNull(boundUser)) {
                    toClientCar.setToClientUserId(boundUser.getUserId());
                    toClientCar.setToClientUserName(boundUser.getUserName());
                }
                //是否可以体验
                Integer isAbleExperience = isAbleExperience(toClientCar.getActiveTime(), toClientCar.getServiceStatus(), expTime);
                toClientCar.setTryOut(isAbleExperience);
                //体验天数
                if (YesOrNoConstant.YES.compareTo(isAbleExperience) == 0) {
                    Integer experienceDay = getExperienceDay(toClientCar.getDeviceId());
                    toClientCar.setTryOutDay(experienceDay);
                } else {
                    toClientCar.setTryOutDay(0);
                }
            }
        }
        return toClientCars;
    }

    @Override
    public ToClientCarStatusVo getCarStatus(ToClientCarStatusDto carStatusDto, ToClientUser toClientUser) {
        Long carId = carStatusDto.getCarId();
        Integer mapType = carStatusDto.getMapType() == null ? MapConstant.MAP_BAIDU : carStatusDto.getMapType();

        ToClientCarServiceVo toClientCar = toClientCarServiceDao.getByCarId(carId);
        // 未查到设备服务状态
        if (Objects.isNull(toClientCar)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        /**车辆状态*/
        CarStatus carStatus = this.getCarStatusByCarId(carId, mapType);
        if (Objects.isNull(carStatus)) {
            ToClientCarStatusVo carStatusVo = new ToClientCarStatusVo();
            carStatusVo.setCarId(carId);
            return carStatusVo;
        }
        // 目前只有单辆车，后续批量再修改
        return BeanUtil.copyToEntity(carStatus, ToClientCarStatusVo.class);
    }

    private List<CarStatus> getStatusByCarIds(List<Long> targetCarIds, Integer mapType) {
        if (CollectionUtil.isEmpty(targetCarIds)) {
            return Collections.emptyList();
        }
        List<CarDto> cars = carService.getByCarIds(targetCarIds);
        if (CollectionUtil.isEmpty(cars)) {
            return Collections.emptyList();
        }
        Map<Long, String> carIdImeiMap = cars.stream().collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei, (v1, v2) -> v2));

        List<String> hashIds = cars.stream()
                .map(CarDto::getImei)
                .map(RedisUtil::getTerHashId)
                .collect(Collectors.toList());

        List<CarStatus> carStatuses = new ArrayList<>();
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.STEP_NUMBER);
        fieldList.add(RedisConstant.SCENE_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

//		Map<String, Map<String, String>> result= redisService.getByHashIdsSlave(hashIds, fieldList);

        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result.size() == 0) {
            return carStatuses;
        }

        for (Long carId : targetCarIds) {
            String imei = carIdImeiMap.get(carId);
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                LogUtil.warn("redis无车辆信息数据carId=" + carId);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String stepNumber = dataMap.get(RedisConstant.STEP_NUMBER);
            String sceneType = dataMap.get(RedisConstant.SCENE_TYPE);
            String remoteOffline = dataMap.get(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

            Position position = null;
            boolean positiontStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
            //未激活设备
            if (positiontStringBlank && heartTimeStringBlank) {
                continue;
            }
            //无定位数据，有心跳，构造定位数据
            if (positiontStringBlank && !heartTimeStringBlank) {
                //没有定位数据，但有激活时间，构造默认定位数据
                position = new Position();
                position.setPointType(0);
                position.setLon(0.0D);
                position.setLat(0.0D);
                position.setSpeed(0);
                position.setDir(0);
                position.setPointDt(heartTimeString);
                position.setStatus(":");
                position.setAlarm(":");
                position.setExData("");
                position.setRemark("");
            }
            //有定位，无心跳，异常数据
            if (!positiontStringBlank && heartTimeStringBlank) {
                LogUtil.warn("redis有定位，无心跳，异常数据，carId=" + carId);
                continue;
            }
            //有定位,有心跳
            if (!positiontStringBlank && !heartTimeStringBlank) {
                position = JSONObject.parseObject(positionString, Position.class);
            }

            if (position == null) {
                LogUtil.warn("redis查询定位数据异常，carId=" + carId);
                continue;
            }

            CarStatus carStatus = new CarStatus();

            /**校准*/
            calibrateService.calPosition(position, mapType);

            /**状态数据*/
            carStatus.setCarId(carId);
            carStatus.setOnline(0);
            carStatus.setPointTime(Long.parseLong(position.getPointDt()));
            if (stopTimeString != null) {
                carStatus.setStaticTime(Long.parseLong(stopTimeString));
            } else {
                LogUtil.debug("redis查询车辆状态，stopTime异常，使用定位时间代替，carId=" + carId);
                carStatus.setStaticTime(Long.parseLong(position.getPointDt()));
            }
            carStatus.setHeartTime(Long.parseLong(heartTimeString));
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                String[] field = typeString.split(",");
                if (field.length == 2) {
                    wireless = Integer.parseInt(field[1]) == 1;
                    carStatus.setWireless(wireless);
                    carStatus.setMachineType(Integer.parseInt(field[0]));
                }
            }

            /**无线设备就是30分钟，有线设备就是10分钟*/
            if (wireless) {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 1800000 ? 1 : 0);
            } else {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 600000 ? 1 : 0);
            }


            if (StringUtil.isNotBlank(onlineString)) {
                carStatus.setOnline(Integer.valueOf(onlineString));
            } else if (!heartTimeStringBlank) {
                LogUtil.warn("redis车辆无在线状态，carId=" + carId + "心跳时间=" + DateTimeUtil.DateTimeToString(new Date(Long.valueOf(heartTimeString))));
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = getOffLineSwitchValue(carStatus.getImei());
            if (offLineSwitchValue > 0) {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < offLineSwitchValue * 60000 ? 1 : 0);
            }

            carStatus.setPointType(position.getPointType());

            String exData = position.getExData();

            carStatus.setLon(position.getLon());
            carStatus.setLat(position.getLat());
            carStatus.setLonc(position.getLonc());
            carStatus.setLatc(position.getLatc());
            carStatus.setSpeed(position.getSpeed());
            if (StringUtil.isNotEmpty(isRun)) {
                carStatus.setRun(Integer.valueOf(isRun));
            }

            //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
            long interval = System.currentTimeMillis() - Long.parseLong(position.getPointDt());
            if (interval > 3 * 1000 * 60) {
                isRun = "0";
            }

            // 2021-10-12 改为获取Redis中的运动状态
            if (StringUtil.isEmpty(isRun) || "0".equals(isRun)) {
                carStatus.setOrginalSpeed(position.getSpeed());
                carStatus.setSpeed(0);
            }
//				if ((Math.abs(System.currentTimeMillis() - carStatus.getStaticTime())) > PlatformConstant.min * 60000) { //静止min以上 ，手动至速度为零
//					carStatus.setOrginalSpeed(position.getSpeed());
//					carStatus.setSpeed(0);
//				}

            // 无线设备和filterAccMachineIds没有ACC
            // 避免设备类型切换后历史ACC数据的影响
            if (wireless || MachineTypeID.filterAccMachineIds.contains(carStatus.getMachineType())) {
                accChange = null;
            }

            //新网关的exData字段中不存在st， 给拼接上
            if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
                String[] accArry = accChange.split(",");
                carStatus.setAccStatus(Integer.parseInt(accArry[1]));
                if ("1".equals(onlineString)) {
                    /*User user = (User) SecurityUtils.getSubject().getPrincipal();
                    int seconds = DateTimeUtil.getSeconds(accArry[0], DateTimeUtil.getUTCNowTime());
                    String accDuration=TimeUtil.getDateTimeString(seconds, user.getLang());*/
                    long number = DateTimeUtil.StringToNumber(accArry[0]);
                    carStatus.setAccTime(number);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0]) / 1000;


                // 获取怠速开关
                boolean idleOpen = false;
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                if (StringUtil.isNotEmpty(alarmSwitchStr)) {
                    List<CarAlarmSwitch> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
                    for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                        if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)) {
                            idleOpen = carAlarmSwitch.getIsOpen();
                        }
                    }
                }

                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if (idleOpen
                        && "1".equals(accArry[1])
                        && carStatus.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                    Long idleTime = DateTimeUtil.StringToNumber(accArry[0]) < carStatus.getStaticTime()
                            ? carStatus.getStaticTime()
                            : DateTimeUtil.StringToNumber(accArry[0]);
                    //怠速超过3分钟才算
                    if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                        exData += ";idleTime=" + idleTime;
                    }

                }
//					// 若需要改成怠速， 则在acc 为 off 的时候将 停止时间赋予st即可， 网关已经做了停止时间，直接用就行
//					if (accArry[1].equals("1")) {
//						exData = exData + ";st=" + carStatus.getStaticTime()/ 1000;
//					} else {
//						exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0])/1000;
//					}
            } else if (StringUtil.isBlank(accChange)) {
                carStatus.setAccStatus(-1);
                if (exData != null) {
                    String[] split = exData.split(";");
                    for (String s : split) {
                        if ("s=0".equals(s) || "s=1".equals(s)) {
                            exData = exData.replace(s, "");
                        }
                    }
                }
            }
            carStatus.setDir(position.getDir());
            carStatus.setStatus(position.getStatus());
            carStatus.setAlarm(position.getAlarm());
            carStatus.setExData(exData);

            //手机定位
            if (StringUtil.isNotEmpty(sceneType)) {
                carStatus.setSceneType(Integer.valueOf(sceneType));
                if (carStatus.getSceneType() == 1) {
                    //手机定位才有步数
                    carStatus.setStepNumber(StringUtil.isNotEmpty(stepNumber) ? Integer.valueOf(stepNumber) : null);
                }
            }

            // 远程开关机状态
            if (Objects.isNull(remoteOffline) || remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO)) {
                // redis没有field，或者为0时则表示设备远程开机
                carStatus.setRemoteOfflineState(1);
            } else if (remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)) {
                // field为1时则表示设备远程关机
                carStatus.setRemoteOfflineState(0);
            }

            // 设防/撤防状态
            carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_NO);
            String status = position.getStatus();
            if (Objects.nonNull(position.getStatus()) && status.contains(PositionStatusConstant.DEFENCE_SETTING_YES)) {
                carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_YES);
            }

            carStatuses.add(carStatus);
        }
        return carStatuses;
    }

    private int getOffLineSwitchValue(String imei) {
        String carSwitchesString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);

        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if (StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            //用户自定义值
            for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitchList) {
                if (Objects.equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT, carAlarmSwitch.getType())
                        && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())) {
                    return Integer.parseInt(carAlarmSwitch.getValue());
                }
            }
        }
        return 0;
    }

    private CarStatus getCarStatusByCarId(Long carId, Integer mapType) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            return null;
        }
        String imei = car.getImei();
        String hashId = RedisUtil.getTerHashId(imei);

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.STEP_NUMBER);
        fieldList.add(RedisConstant.SCENE_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

        Map<String, String> fieldValueMap = redisService.hgetMultiFields(hashId, fieldList);
        String positionString = fieldValueMap.get(RedisConstant.REDIS_TER_LAST_POS);
        String stopTimeString = fieldValueMap.get(RedisConstant.REDIS_TER_STOP);
        String heartTimeString = fieldValueMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
        String typeString = fieldValueMap.get(RedisConstant.REDIS_TER_TYPE);
        String onlineString = fieldValueMap.get(RedisConstant.REDIS_TER_ONLINE);
        String accChange = fieldValueMap.get(RedisConstant.TIME_ACC_CHANGE);
        String isRun = fieldValueMap.get(RedisConstant.REDIS_TER_RUN);
        String stepNumber = fieldValueMap.get(RedisConstant.STEP_NUMBER);
        String sceneType = fieldValueMap.get(RedisConstant.SCENE_TYPE);
        String remoteOffline = fieldValueMap.get(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

        Position position = null;
        boolean positiontStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
        boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
        //未激活设备
        if (positiontStringBlank && heartTimeStringBlank) {
            return null;
        }
        //无定位数据，有心跳，构造定位数据
        if (positiontStringBlank) {
            //没有定位数据，但有激活时间，构造默认定位数据
            position = new Position();
            position.setPointType(0);
            position.setLon(0.0D);
            position.setLat(0.0D);
            position.setSpeed(0);
            position.setDir(0);
            position.setPointDt(heartTimeString);
            position.setStatus(":");
            position.setAlarm(":");
            position.setExData("");
            position.setRemark("");
        }
        //有定位，无心跳，异常数据
        if (!positiontStringBlank && heartTimeStringBlank) {
            LogUtil.warn("redis有定位，无心跳，异常数据，carId=" + carId);
            return null;
        }
        //有定位,有心跳
        if (!positiontStringBlank) {
            position = JSONObject.parseObject(positionString, Position.class);
        }

        if (position == null) {
            LogUtil.warn("redis查询定位数据异常，imei=" + carId);
            return null;
        }

        /**校准*/
        calibrateService.calPosition(position, mapType);

        CarStatus carStatus = new CarStatus();
        /**状态数据*/
        carStatus.setCarId(car.getCarId());
        carStatus.setOnline(0);
        carStatus.setPointTime(Long.parseLong(position.getPointDt()));
        if (stopTimeString != null) {
            carStatus.setStaticTime(Long.parseLong(stopTimeString));
        } else {
            LogUtil.debug("redis查询车辆状态，stopTime异常，使用定位时间代替，carId=" + carId);
            carStatus.setStaticTime(Long.parseLong(position.getPointDt()));
        }
        carStatus.setHeartTime(Long.parseLong(heartTimeString));
        /**默认是有线*/
        boolean wireless = false;
        if (typeString != null) {
            String[] field = typeString.split(",");
            if (field.length == 2) {
                wireless = Integer.parseInt(field[1]) == 1;
                carStatus.setWireless(wireless);
                carStatus.setMachineType(Integer.parseInt(field[0]));
            }
        }

        /**无线设备就是30分钟，有线设备就是10分钟*/
        if (wireless) {
            carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 1800000 ? 1 : 0);
        } else {
            carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 600000 ? 1 : 0);
        }
        if (StringUtil.isNotBlank(onlineString)) {
            carStatus.setOnline(Integer.valueOf(onlineString));
        } else if (!heartTimeStringBlank) {
            LogUtil.warn("redis车辆无在线状态，carId=" + carId + "心跳时间=" + DateTimeUtil.DateTimeToString(new Date(Long.parseLong(heartTimeString))));
        }
        // 部分设备自定义离线时长处理，通过预警开关控制
        int offLineSwitchValue = getOffLineSwitchValue(carStatus.getImei());
        if (offLineSwitchValue > 0) {
            carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < offLineSwitchValue * 60000 ? 1 : 0);
        }

        carStatus.setPointType(position.getPointType());

        String exData = position.getExData();

        carStatus.setLon(position.getLon());
        carStatus.setLat(position.getLat());
        carStatus.setLonc(position.getLonc());
        carStatus.setLatc(position.getLatc());
        carStatus.setSpeed(position.getSpeed());

        //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
        long interval = System.currentTimeMillis() - Long.parseLong(position.getPointDt());
        if (interval > 3 * 1000 * 60) {
            isRun = "0";
        }

        // 2021-10-12 改为获取Redis中的运动状态
        if (StringUtil.isEmpty(isRun) || "0".equals(isRun)) {
            carStatus.setOrginalSpeed(position.getSpeed());
            carStatus.setSpeed(0);
        }

        // 无线设备和filterAccMachineIds没有ACC
        // 避免设备类型切换后历史ACC数据的影响
        if (wireless || MachineTypeID.filterAccMachineIds.contains(carStatus.getMachineType())) {
            accChange = null;
        }

        //新网关的exData字段中不存在st， 给拼接上
        if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
            String[] accArry = accChange.split(",");
            carStatus.setAccStatus(Integer.parseInt(accArry[1]));
            if ("1".equals(onlineString)) {
                long number = DateTimeUtil.StringToNumber(accArry[0]);
                carStatus.setAccTime(number);
            }
            //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
            exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0]) / 1000;

            // 获取怠速开关
            boolean idleOpen = false;
            String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
            if (StringUtil.isNotEmpty(alarmSwitchStr)) {
                List<CarAlarmSwitch> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
                for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                    if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)) {
                        idleOpen = carAlarmSwitch.getIsOpen();
                    }
                }
            }

            // 怠速状态显示
            // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
            if (idleOpen
                    && "1".equals(accArry[1])
                    && carStatus.getSpeed() == 0
                    && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                Long idleTime = DateTimeUtil.StringToNumber(accArry[0]) < carStatus.getStaticTime()
                        ? carStatus.getStaticTime()
                        : DateTimeUtil.StringToNumber(accArry[0]);
                //怠速超过3分钟才算
                if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                    exData += ";idleTime=" + idleTime;
                }

            }
        } else if (StringUtil.isBlank(accChange)) {
            carStatus.setAccStatus(-1);
            if (exData != null) {
                exData = exData.replace("s=0", "").replace("s=1", "");
            }
        }
        carStatus.setDir(position.getDir());
        carStatus.setStatus(position.getStatus());
        carStatus.setAlarm(position.getAlarm());
        carStatus.setExData(exData);

        //手机定位
        if (StringUtil.isNotEmpty(sceneType)) {
            carStatus.setSceneType(Integer.valueOf(sceneType));
            if (carStatus.getSceneType() == 1) {
                //手机定位才有步数
                carStatus.setStepNumber(StringUtil.isNotEmpty(stepNumber) ? Integer.valueOf(stepNumber) : null);
            }
        }

        // 远程开关机状态
        if (Objects.isNull(remoteOffline) || remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO)) {
            // redis没有field，或者为0时则表示设备远程开机
            carStatus.setRemoteOfflineState(1);
        } else if (remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)) {
            // field为1时则表示设备远程关机
            carStatus.setRemoteOfflineState(0);
        }

        // 设防/撤防状态
        carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_NO);
        String status = position.getStatus();
        if (Objects.nonNull(position.getStatus()) && status.contains(PositionStatusConstant.DEFENCE_SETTING_YES)) {
            carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_YES);
        }

        return carStatus;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCarInfo(ToClientCarDto carDto, ToClientUser toClientUser) {
        CarDto car = carService.getByCarId(carDto.getCarId());
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (carDto.getMachineName() != null) {
            car.setMachineName(carDto.getMachineName());
        }
        if (carDto.getCarType() != null) {
            car.setCarType(carDto.getCarType());
        }
        if (carDto.getCarNO() != null) {
            car.setCarNO(carDto.getCarNO());
        }
        if (carDto.getSimNO() != null) {
            car.setSimNO(carDto.getSimNO());
        }
        car.setUpdateTime(DateTimeUtil.getNowTime());

        // 修改总里程
        if (carDto.getMileage() != null) {
            carMaintenanceService.editTotalMileage(carDto.getCarId(), carDto.getMileage(), BeanUtil.copyToEntity(toClientUser, TokenUser.class));
        }
        carService.update(car);
    }
    // todo 功能包服务 C端设备导入添加C端标识、加设备功能、选择套餐发货逻辑 -> 代码改造
    @Override
    public void saveImportRecord(ToClientCarServiceDto carServiceDto, Long packLogId) {
        List<CarDto> cars = carServiceDto.getCars();
        //获取批次号
        Long maxBatchNum = clientImeiImportRecordService.getMaxBatchNum();
        if (Objects.isNull(maxBatchNum)) {
            maxBatchNum = 0L;
        }
        //记录当前utc时间
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date utcNowDate = DateTimeUtil.StringToDateTime(utcNowTime);
//        if (Objects.isNull(carServiceDto.getClientPackId())) {
//            log.error("导入时没有传入套餐Id，需要检查mq入参信息");
//            return;
//        }
//        ClientCustomPackage aPackage = clientCustomPackageService.getById(carServiceDto.getClientPackId());
        //获取用户
        UserDto user = userService.getByUserId(carServiceDto.getUserId());
        // 根据设备型号id获取设备型号名称
        Integer machineTypeId = cars.get(0).getMachineType();
        MachineType byMachineTypeId = machineTypeService.getByMachineTypeId(machineTypeId);
        String machineTypeName = byMachineTypeId.getMachineTypeName();
        ArrayList<ClientImeiImportRecord> list = new ArrayList<>();
        for (CarDto car : cars) {
            ClientImeiImportRecord record = ClientImeiImportRecord.builder()
                    .batchNum(maxBatchNum + 1)
                    .imei(car.getImei())
                    .packId(packLogId)
//                    .packType(aPackage.getPackType())
//                    .packName(aPackage.getPackName())
                    .targetUserId(car.getUserId())
                    .operateUserId(user.getUserId())
                    .operateUser(user.getName())
                    .operateAccount(user.getUserName())
                    .createTime(utcNowDate)
                    .machineTypeId(machineTypeId)
                    .machineTypeName(machineTypeName)
                    .machineName(car.getMachineName())
                    .build();
            list.add(record);
        }
        clientImeiImportRecordService.batchInsert(list);
    }
    // todo 功能包服务 C端设备导入添加C端标识、加设备功能、选择套餐发货逻辑 -> 代码改造
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAndSave(ToClientCarServiceDto dto) {
        List<CarDto> cars = dto.getCars();

        List<ToClientCarServiceDto> carServiceList = new ArrayList<>();
        for (CarDto car : cars) {
            ToClientCarServiceDto carService = new ToClientCarServiceDto();
            carService.setCarId(car.getCarId());
            // v1.3兼容旧字段，默认基础类型
            carService.setServiceType(CarServiceTypeConstant.BASE_TYPE);
            carService.setServiceStatus(CarServiceStatusConstant.CAR_NOT_OPENED);
            carService.setCreateTime(DateTimeUtil.getUTCNowTime());
            carService.setUpdateTime(DateTimeUtil.getUTCNowTime());
            carServiceList.add(carService);
        }
        // 批量添加C端车辆服务数据
        if (carServiceList.size() > MAX_INSERT_COUNT) {
            List<List<ToClientCarServiceDto>> lists = ListUtils.subList(carServiceList, MAX_INSERT_COUNT);
            for (List<ToClientCarServiceDto> subList : lists) {
                toClientCarServiceDao.batchInsert(subList);
            }
        } else {
            toClientCarServiceDao.batchInsert(carServiceList);
        }
        List<Long> carIds = carServiceList.stream().map(ToClientCarServiceDto::getCarId).collect(Collectors.toList());
        //同步更新car表clientServiceStatus字段
        ServiceStatusUpdateDTO updateDTO = new ServiceStatusUpdateDTO();
        updateDTO.setCarIds(carIds);
        updateDTO.setClientServiceStatus(CarServiceStatusConstant.CAR_NOT_OPENED);
        carService.updateClientServiceStatusBatch(updateDTO);
        LogUtil.info("成功导入到C端平台的车辆ids={}", carIds);
        // 批量添加C端车辆功能
        Long packLogId = handleAndSaveCarFunc(dto);
        LogUtil.info("异步处理C端APP车辆导入时持久化导入记录");
        this.saveImportRecord(dto, packLogId);
    }
    // todo 功能包服务 C端设备导入添加C端标识、加设备功能、选择套餐发货逻辑 -> 代码改造
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long handleAndSaveCarFunc(ToClientCarServiceDto dto) {
        List<CarDto> cars = dto.getCars();

        List<Long> carIds = cars.stream().map(CarDto::getCarId).collect(Collectors.toList());
        List<String> imeis = cars.stream().map(CarDto::getImei).collect(Collectors.toList());
        Map<String, Long> maps = cars.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));
        List<Long> addCarFuncList = FunctionIdConstant.addCarFuncList;
//        List<ToClientCarFunction> carFunctionList = new LinkedList<>();

        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date date = DateTimeUtil.StringToDateTime(utcNowTime);
        for (Long carId : carIds) {
//            for (Long funcId : addCarFuncList) {
//                ToClientCarFunction carFunction = new ToClientCarFunction();
//                carFunction.setCarId(carId);
//                carFunction.setFuncId(funcId);
//                carFunction.setStatus(1);
//                carFunction.setCreateTime(date);
//                carFunction.setUpdateTime(date);
//                carFunctionList.add(carFunction);
//            }
        }
//        // 批量添加C端车辆功能
//        if (carFunctionList.size() > MAX_INSERT_COUNT) {
//            List<List<ToClientCarFunction>> lists = ListUtils.subList(carFunctionList, MAX_INSERT_COUNT);
//            for (List<ToClientCarFunction> subList : lists) {
//                toClientCarFunctionDao.batchInsert(subList);
//            }
//        } else {
//            toClientCarFunctionDao.batchInsert(carFunctionList);
//        }
        // 初始化数据
        List<String> initBusTradeNo = initDetail(dto, imeis, maps);
        //套餐发货
        Long packLogId = importShip(dto, imeis, maps, initBusTradeNo);
        LogUtil.info("成功添加C端车辆的功能，车辆ids={}", carIds);
        return packLogId;
    }
    // todo 功能包服务 C端设备导入添加C端标识、加设备功能、选择套餐发货逻辑 -> 代码改造
    @Transactional(rollbackFor = Exception.class)
    public Long importShip(ToClientCarServiceDto dto, List<String> imeis, Map<String, Long> maps, List<String> initBusTradeNo) {
//        //套餐日志
//        ClientCustomPackage pack = clientCustomPackageService.getById(dto.getClientPackId());
//        Long packageLogId = payService.saveVirtualOrderPackageLog(pack);
//        //生成虚拟订单
//        VirtualOrderDTO virtualOrderDTO = toClientOrderService.generateVirtualOrder(imeis, dto.getClientPackId(), maps, packageLogId, pack);
//        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
//            @Override
//            public void afterCommit() {
//                // 事务提交后操作
//                for (String busTradeNo : initBusTradeNo) {
//                    payService.ship(busTradeNo);
//                }
//                //体验期的套餐不发货，由用户主动触发发货
//                if (!CustomPackageTypeConstant.FREE_TRIAL.equals(pack.getPackType())) {
//                    for (String busTradeNo : virtualOrderDTO.getBusTradeNos()) {
//                        mQProducer.sendEndowPackageToQueue(MqConstant.ROUTING_KEY_TO_CLIENT_ENDOW_PACKAGE, busTradeNo);
//                    }
//                }
//            }
//        });
//
//        return packageLogId;
        return null;
    }
    // todo 功能包服务 C端设备导入添加C端标识、加设备功能、选择套餐发货逻辑 -> 代码改造
    @Transactional(rollbackFor = Exception.class)
    public List<String> initDetail(ToClientCarServiceDto dto, List<String> imeis, Map<String, Long> maps) {
//        //套餐日志
//        ClientCustomPackage pack = clientCustomPackageService.getById(-1);
//        Long packageLogId = payService.saveVirtualOrderPackageLog(pack);
//        //生成虚拟订单
//        VirtualOrderDTO virtualOrderDTO = toClientOrderService.generateVirtualOrder(imeis, -1L, maps, packageLogId, pack);
//        return virtualOrderDTO.getBusTradeNos();
        return null;
    }

    @Override
    public ToClientCarServiceVo getByCarId(Long carId) {
        return toClientCarServiceDao.getByCarId(carId);
    }

    @Override
    public void deleteCarServiceInfo(Long carId) {
        toClientCarServiceDao.deleteCarServiceInfo(carId);
    }

    @Override
    public ToClientCarServiceVo getToClientCarIdByImei(String imei) {
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            return null;
        }
        return toClientCarServiceDao.getToClientCarIdByCarId(car.getCarId());
    }

    @Override
    public ToClientCarGroup getToClientCarGroup(ToClientCarStatusListDto carStatusListDto) {
        Long userId = carStatusListDto.getUserId();
        Integer userType = carStatusListDto.getUserType();
        Integer mapType = carStatusListDto.getMapType() == null ? MapConstant.MAP_BAIDU : carStatusListDto.getMapType();
        Integer orderType = carStatusListDto.getOrderType();

        // 单车用户
        if (userType.equals(UserConstant.ACCOUNT_CAR)) {
            List<CarGroupDto> carGroups = structureService.getCarGroupsByAccountCar(userId, mapType);
            return BeanUtil.copyToEntity(carGroups.get(0), ToClientCarGroup.class);
        }

        ToClientCarGroup carGroup = new ToClientCarGroup();
        carGroup.setUserId(userId);

        /**查询车辆信息和最后状态*/
        //从redis获取最后位置信息，数据库数据更新比redis慢
        List<ToClientTreeCar> treeCars = getToClientCarAndStatus(userId, userType, mapType);
        //统计数量
        extracted(carGroup, treeCars);

        if (Objects.isNull(orderType) || orderType == 0) {
            // 默认速度排序
            Collections.sort(treeCars);
            Collections.reverse(treeCars);
        } else if (orderType == 1) {
            treeCars.sort(Comparator.comparing(ToClientTreeCar::getMachineName));
        }
        carGroup.setCars(treeCars);

        return carGroup;
    }

    @Override
    public List<ToClientTreeCar> getToClientCarAndStatus(Long userId, Integer userType, Integer mapType) {
        // 获取用户绑定的设备
        List<ToClientTreeCar> treeCars = new ArrayList<>();
        List<Long> boundCarIds = toClientUserCarBoundService.getCarIdsByUserId(userId);
        for (Long boundCarId : boundCarIds) {
            CarDto car = carService.getByCarId(boundCarId);
            if (Objects.isNull(car)) {
                continue;
            }
            ToClientTreeCar toClientTreeCar = BeanUtil.copyToEntity(car, ToClientTreeCar.class);
            toClientTreeCar.setServiceState(String.valueOf(car.getServiceState()));
            treeCars.add(toClientTreeCar);
        }

        // 解析是否是无线
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        Map<Integer, MachineType> machineTypeMap = new HashMap<>();
        for (MachineType m : machineTypes) {
            machineTypeMap.put(m.getMachineTypeId(), m);
        }

        // 查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (ToClientTreeCar treeCar : treeCars) {
            if (treeCar.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(treeCar.getCarId());
        }
        List<CarStatus> carStatuses = this.getStatusByCarIds(activeCarIds, mapType);
        List<ToClientCarStatusVo> carStatusVos = BeanUtil.copyToList(carStatuses, ToClientCarStatusVo.class);
        Map<Long, ToClientCarStatusVo> carStatusMap = new HashMap<>();
        for (ToClientCarStatusVo cs : carStatusVos) {
            carStatusMap.put(cs.getCarId(), cs);
        }
        // 拼装数据
        for (ToClientTreeCar treeCar : treeCars) {
            MachineType m = machineTypeMap.get(treeCar.getMachineType());
            if (m != null) {
                treeCar.setWireless(m.getWireless());
            }
            /**设置最后状态*/
            ToClientCarStatusVo cs = carStatusMap.get(treeCar.getCarId());
            if (cs != null) {
                treeCar.setCarStatusVo(cs);
            }
            //补充C端服务状态和过期时长 todo 确认一下手机定位的服务是否和C端设备服务一样
            ToClientCarServiceVo carServiceVo = toClientCarServiceDao.getByCarId(treeCar.getCarId());
            treeCar.setServiceStatus(carServiceVo.getServiceStatus());
            String expTime = carServiceVo.getExpTime();
            Integer expired = CarExpiredConstant.CAR_EXPIRED_YES;
            if (StringUtil.isNotBlank(expTime)) {
                expired = DateTimeUtil.getUTCDate().after(DateTimeUtil.StringToDateTime(expTime)) ?
                        CarExpiredConstant.CAR_EXPIRED_YES : CarExpiredConstant.CAR_EXPIRED_NO;
            }
            treeCar.setExpTime(expTime);
            treeCar.setExpired(expired);
        }

        /**排序*/
        Collections.sort(treeCars);
        /**逆序*/
        Collections.reverse(treeCars);

        return treeCars;
    }

    @Override
    public DeviceAndStatusVO getDeviceAndStatusVO(Integer mapType, ToClientUser user) {
        Long carId = Objects.equals(user.getUserType(), UserConstant.ACCOUNT_CAR) ? user.getUserId() : user.getCarId();
        ToClientCar carInfoNew = getCarInfoNew(carId);
        DeviceAndStatusVO deviceAndStatusVO = BeanUtil.copyToEntity(carInfoNew, DeviceAndStatusVO.class);
        ToClientCarStatusDto toClientCarStatusDto = new ToClientCarStatusDto(carId, mapType);
        ToClientCarStatusVo carStatus = getCarStatus(toClientCarStatusDto, user);
        handleMotionStatus(carStatus);
        deviceAndStatusVO.setCarStatusVo(carStatus);
        Integer sceneTypeSelect = getSceneType(deviceAndStatusVO.getMachineType());
        deviceAndStatusVO.setSceneType(sceneTypeSelect);
        //昵称
        String nickName = toClientUserCarBoundService.getNickName(user.getUserId(), carId);
        deviceAndStatusVO.setNickName(nickName);
        deviceAndStatusVO.setIconType(deviceAndStatusVO.getCarType());
        //b端用户id
        CarDto byCarId = carService.getByCarId(carId);
        deviceAndStatusVO.setUserId(byCarId.getUserId());
        deviceAndStatusVO.setDeviceId(carId);
        //是否可以体验
        Integer serviceStatus = carInfoNew.getServiceStatus();
        String expTime = carInfoNew.getExpTime();
        String activeTime = carInfoNew.getActiveTime();
        Integer isAbleExperience = isAbleExperience(activeTime, serviceStatus, expTime);
        deviceAndStatusVO.setTryOut(isAbleExperience);
        //体验天数
        if (YesOrNoConstant.YES.compareTo(isAbleExperience) == 0) {
            Integer experienceDay = getExperienceDay(carId);
            deviceAndStatusVO.setTryOutDay(experienceDay);
        } else {
            deviceAndStatusVO.setTryOutDay(0);
        }
        //定位间隔
        ToClientPointDurationVo pointDurationVo = toClientInstructionService.getPointDuration(carId);
        deviceAndStatusVO.setMinPointTime(pointDurationVo.getMinPointTime());
        return deviceAndStatusVO;
    }

    private Integer getExperienceDay(Long carId) {
        ClientOrder order = toClientOrderService.getTryOutOrder(carId);
        if (Objects.nonNull(order)) {
            Long packLogId = order.getPackLogId();
            ClientOrderPackFuncRuleLog ruleLog = clientOrderPackFuncRuleLogService.selectByPackIdAndFuncId(packLogId, FunctionIdConstant.func_package_activeLong);
            return ruleLog == null ? 0 : ruleLog.getParam();
        }
        return 0;
    }

    private Integer isAbleExperience(String activeTime, Integer serviceStatus, String expTime) {
        if (StrUtil.isEmpty(activeTime)) {
            return YesOrNoConstant.NO;
        }
        if (YesOrNoConstant.YES.compareTo(serviceStatus) == 0 || StrUtil.isNotEmpty(expTime)) {
            return YesOrNoConstant.NO;
        }
        Date now = DateTimeUtil.getUTCDate();
        DateTime time = DateUtil.parse(activeTime, "yyyy-MM-dd");
        long between = DateUtil.betweenDay(time, now, true);
        if (between > MAX_BETWEEN) {
            return YesOrNoConstant.NO;
        }
        return YesOrNoConstant.YES;
    }

    @Override
    public ToClientCarStatusVo getDeviceStatusVO(Integer mapType, ToClientUser user) {
        Long carId = Objects.equals(user.getUserType(), UserConstant.ACCOUNT_CAR) ? user.getUserId() : user.getCarId();
        ToClientCarStatusDto toClientCarStatusDto = new ToClientCarStatusDto(carId, mapType);
        ToClientCarStatusVo carStatus = getCarStatus(toClientCarStatusDto, user);
        handleMotionStatus(carStatus);
        return carStatus;
    }

    @Override
    public List<DeviceAndStatusVO> getDeviceAndStatusVOList(Long userId, Integer userType, Integer mapType) {
        // 获取用户绑定的设备
        List<UserCarBoundForNickNameDto> byUserId = toClientUserCarBoundService.getByUserId(userId);
        List<Long> carIdCollect = byUserId.stream().map(UserCarBoundForNickNameDto::getCarId).collect(Collectors.toList());
        if (carIdCollect.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, String> carIdToNickName = byUserId.stream()
                .filter(dto -> dto.getNickName() != null)
                .collect(Collectors.toMap(UserCarBoundForNickNameDto::getCarId, UserCarBoundForNickNameDto::getNickName,
                        (oldValue, newValue) -> newValue));
        List<DeviceAndStatusVO> deviceAndStatuses = getCarInfoNew(carIdCollect);

        // 查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (DeviceAndStatusVO deviceAndStatusVO : deviceAndStatuses) {
            if (deviceAndStatusVO.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(deviceAndStatusVO.getDeviceId());
        }
        List<CarStatus> carStatuses = this.getStatusByCarIds(activeCarIds, mapType);
        List<ToClientCarStatusVo> carStatusVos = BeanUtil.copyToList(carStatuses, ToClientCarStatusVo.class);
        Map<Long, ToClientCarStatusVo> carStatusMap = new HashMap<>(carStatusVos.size() + 1);
        for (ToClientCarStatusVo carStatusVo : carStatusVos) {
            handleMotionStatus(carStatusVo);
            carStatusMap.put(carStatusVo.getCarId(), carStatusVo);
        }
        // 拼装数据
        for (DeviceAndStatusVO deviceAndStatusVO : deviceAndStatuses) {
            deviceAndStatusVO.setNickName(carIdToNickName.get(deviceAndStatusVO.getDeviceId()));
            deviceAndStatusVO.setIconType(deviceAndStatusVO.getCarType());
            deviceAndStatusVO.setListType(FriendListEnum.DEVICE.getType());
            /**设置最后状态*/
            ToClientCarStatusVo cs = carStatusMap.get(deviceAndStatusVO.getDeviceId());
            if (cs != null) {
                deviceAndStatusVO.setCarStatusVo(cs);
            }
            //根据型号查询场景
            deviceAndStatusVO.setSceneType(getSceneType(deviceAndStatusVO.getMachineType()));
            //定位间隔
            ToClientPointDurationVo pointDurationVo = toClientInstructionService.getPointDuration(deviceAndStatusVO.getDeviceId());
            deviceAndStatusVO.setMinPointTime(pointDurationVo.getMinPointTime());
        }

        /**排序*/
        Collections.sort(deviceAndStatuses);
        /**逆序*/
        Collections.reverse(deviceAndStatuses);

        return deviceAndStatuses;
    }

    @Override
    public List<ToClientCarStatusVo> getDeviceStatusVOList(Long userId, Integer mapType) {
        // 获取用户绑定的设备
        List<UserCarBoundForNickNameDto> byUserId = toClientUserCarBoundService.getByUserId(userId);
        List<Long> carIdCollect = byUserId.stream().map(UserCarBoundForNickNameDto::getCarId).collect(Collectors.toList());
        if (carIdCollect.isEmpty()) {
            return new ArrayList<>();
        }
        List<DeviceAndStatusVO> deviceAndStatuses = getCarInfoNew(carIdCollect);
        // 查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (DeviceAndStatusVO deviceAndStatusVO : deviceAndStatuses) {
            if (deviceAndStatusVO.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(deviceAndStatusVO.getDeviceId());
        }
        if (CollectionUtil.isEmpty(activeCarIds)) {
            return Collections.emptyList();
        }
        List<CarStatus> carStatuses = this.getStatusByCarIds(activeCarIds, mapType);
        List<ToClientCarStatusVo> carStatusVos = BeanUtil.copyToList(carStatuses, ToClientCarStatusVo.class);
        for (ToClientCarStatusVo carStatusVo : carStatusVos) {
            handleMotionStatus(carStatusVo);
        }
        return carStatusVos;
    }

    @Override
    public Integer getSceneType(Integer machineType) {

        if (MachineTypeID.PERSONNEL_EQUIPMENT.contains(machineType)) {
            return SceneTypeEnum.HUMAN.getSceneType();
        } else if (MachineTypeID.LIVESTOCK_EQUIPMENT.contains(machineType)) {
            return SceneTypeEnum.FLOCKS_AND_HERDS.getSceneType();
        } else if (MachineTypeID.IN_CAR_WIRELESS.contains(machineType)) {
            return SceneTypeEnum.IN_VEHICLE_WIRELESS.getSceneType();
        } else if (MachineTypeID.IN_CAR_WIRE_WITH_VIDEO.contains(machineType)) {
            return SceneTypeEnum.IN_VEHICLE_WIRED_WITH_VIDEO.getSceneType();
        } else if (MachineTypeID.IN_CAR_WIRE.contains(machineType)) {
            return SceneTypeEnum.IN_VEHICLE_WIRED.getSceneType();
        } else if (MachineTypeID.PET_EQUIPMENT.contains(machineType)) {
            return SceneTypeEnum.PET.getSceneType();
        } else {
            return 0;
        }
    }

    /**
     * 设置相关统计数量
     *
     * @param cg
     * @param treeCars
     */
    private void extracted(ToClientCarGroup cg, List<ToClientTreeCar> treeCars) {
        int onlineCount = 0;//在线数量
        int offlineCount = 0;//离线数量
        int notActiveCount = 0;//未激活数量

        //设置未激活、在线、离线数量
        for (ToClientTreeCar treeCar : treeCars) {
            ToClientCarStatusVo carStatus = treeCar.getCarStatusVo();
            //设备没有状态信息则加入未激活数量
            if (Objects.isNull(carStatus)) {
                notActiveCount++;
                continue;
            }
            // 未激活
            if (TreeCarStatusEnum.UN_STATUS.getCode().equals(treeCar.getStatus())) {
                notActiveCount++;
            } else if (TreeCarStatusEnum.ONLINE.getCode().equals(carStatus.getOnline())) {
                onlineCount++;
            } else {
                offlineCount++;
            }
        }

        cg.setOnlineCount(onlineCount);//设备在线数量
        cg.setOfflineCount(offlineCount);//设备离线数量
        cg.setNotActiveCount(notActiveCount);//设备未激活数量
        cg.setAllCount(treeCars.size());//设置总数量,应等于用户下所持有的设备总数
    }

    private void isBelongHDVoice(Car car, List<String> notBelongHDImeis, List<String> belongImeis, List<Long> belongCarIds) {
        if (!MachineTypeID.filterHDVoiceMachineIds.contains(car.getMachineType())) {
            notBelongHDImeis.add(car.getImei());
            belongImeis.remove(car.getImei());
            belongCarIds.remove(car.getCarId());
        }
    }

    @Override
    public ClientCarServiceDetailVo getCarServiceDetail(Long carId) {
        CarDto car = carService.getByCarId(carId);
        ClientCarServiceDetailVo detailVo = BeanUtil.copyToEntity(car, ClientCarServiceDetailVo.class);

        ToClientCarServiceVo carServiceVo = toClientCarServiceDao.getByCarId(carId);
        if (Objects.isNull(carServiceVo)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        BeanUtil.copyPropertiesIgnoreNull(carServiceVo, detailVo);

        ToClientUser clientUser = this.getBoundUserByCarId(carId);
        detailVo.setClientUserName(Objects.nonNull(clientUser) ? clientUser.getUserName() : "");

        ToClientPointDurationVo pointDurationVo = toClientInstructionService.getPointDuration(carId);
        BeanUtil.copyPropertiesIgnoreNull(pointDurationVo, detailVo);

        ClientTrackRangeVo trackRangeVo = clientFunctionLevelService.getTrackUsedDay(carId);
        BeanUtil.copyPropertiesIgnoreNull(trackRangeVo, detailVo);

        ToClientFunctionVo functionVo = clientFunctionOverlayService.getVoiceBalance(carId, null, car.getUserId());
        if (Objects.nonNull(functionVo)) {
            detailVo.setVoiceTotalTime(Objects.nonNull(functionVo.getVoiceTotalTime()) ? functionVo.getVoiceTotalTime() : 0L);
            detailVo.setVoiceBalance(Objects.nonNull(functionVo.getVoiceBalance()) ? functionVo.getVoiceBalance() : 0L);
            detailVo.setHdVoiceTotalTime(Objects.nonNull(functionVo.getHdVoiceTotalTime()) ? functionVo.getHdVoiceTotalTime() : 0L);
            detailVo.setHdVoiceBalance(Objects.nonNull(functionVo.getHdVoiceBalance()) ? functionVo.getHdVoiceBalance() : 0L);
            detailVo.setUnlimited(functionVo.getUnlimited());
            detailVo.setUnlimitedExpireTime(Optional.ofNullable(functionVo.getUnlimitedExpireTime()).orElse(null));
            detailVo.setHdUnlimited(functionVo.getHdUnlimited());
            detailVo.setHdUnlimitedExpireTime(Optional.ofNullable(functionVo.getHdUnlimitedExpireTime()).orElse(null));
        }
        return detailVo;
    }

    @Override
    public void handleServiceExtension(Car car) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Long carId = car.getCarId();
        ToClientCarServiceVo carServiceVo = toClientCarServiceDao.getByCarId(carId);
        if (Objects.isNull(carServiceVo)) {
            log.info("C端服务延长找不到对应设备,carId={}", carId);
            return;
        }
        //平台服务时长顺延
        serviceExpTimeExtension(carServiceVo, utcNowTime);
        //叠加型功能时长顺延
        overlayFunctionTimeExtension(carId, utcNowTime);
        //等级型功能时长顺延
        levelFunctionTimeExtension(carId, utcNowTime);
    }

    /**
     * 平台服务时长顺延
     *
     * @param carServiceVo 车辆服务
     * @param utcNowTime   当前时间
     */
    private void serviceExpTimeExtension(ToClientCarServiceVo carServiceVo, String utcNowTime) {
        Long carId = carServiceVo.getCarId();
        String expTime = Optional.ofNullable(carServiceVo.getExpTime()).orElse("");
        if (StringUtil.isNotBlank(expTime)) {
            //存在平台服务时长则添加创建时间至当前时间的天数差
            long diffDays = DateTimeUtil.diffLocalDate(carServiceVo.getCreateTime(), utcNowTime);
            String updateExpTime = DateTimeUtil.addDays(expTime, (int) diffDays);
            LambdaUpdateWrapper<ToClientCarServiceEntity> update = Wrappers.lambdaUpdate(ToClientCarServiceEntity.class)
                    .set(ToClientCarServiceEntity::getExpTime, DateTimeUtil.StringToDateTime(updateExpTime))
                    .eq(ToClientCarServiceEntity::getCarId, carId);
            toClientCarServiceDao.update(null, update);
            log.info("设备激活队列-更新平台服务时长至{},carId={}", updateExpTime, carId);
        }
    }

    /**
     * 叠加型功能时长顺延
     *
     * @param carId      车辆id
     * @param utcNowTime 当前时间
     */
    private void overlayFunctionTimeExtension(Long carId, String utcNowTime) {
        List<ClientVoiceBalanceVo> availableVoices = clientFunctionOverlayService.getAvailableVoices(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
        if (CollUtil.isEmpty(availableVoices)) {
            return;
        }
        Map<Long, String> recordMap = new HashMap<>();
        availableVoices.stream()
                //过滤永久的/套餐包（月度清零）的/生效时间在当前时间后的
                .filter(filterVal -> !DateTimeUtil.DateTimeToString(filterVal.getExpireTime()).contains("2099")
                        || Objects.equals(filterVal.getVoicePackType(), VoicePackTypeConstant.SUPERPOSITION_PACKAGE)
                        || !filterVal.getValidTime().after(DateTimeUtil.getUTCDate()))
                //过期时间添加生效时间至当前时间的天数差
                .forEach(val -> {
                    Long id = val.getId();
                    long diffDays = DateTimeUtil.diffLocalDate(DateTimeUtil.DateTimeToString(val.getValidTime()), utcNowTime);
                    String updateExpireTime = DateTimeUtil.addDays(DateTimeUtil.DateTimeToString(val.getExpireTime()), (int) diffDays);
                    recordMap.put(id, updateExpireTime);
                    clientFunctionOverlayService.updateExpTime(id, DateTimeUtil.StringToDateTime(updateExpireTime));
                });
        log.info("设备激活队列-更新录音功能时长，carId={},功能id对应更新时长={}", carId, recordMap);
    }

    /**
     * 等级型功能时长顺延
     *
     * @param carId      车辆id
     * @param utcNowTime 当前时间
     */
    private void levelFunctionTimeExtension(Long carId, String utcNowTime) {
        List<ClientFunctionLevel> trackUsedDays = clientFunctionLevelService.getFuncParamByFuncCode(carId, FunctionIdConstant.func_track_range, utcNowTime);
        handleTimeExtension(trackUsedDays, carId, utcNowTime);
        List<ClientFunctionLevel> pointIntervals = clientFunctionLevelService.getFuncParamByFuncCode(carId, FunctionIdConstant.func_location_duration, utcNowTime);
        handleTimeExtension(pointIntervals, carId, utcNowTime);
    }

    private void handleTimeExtension(List<ClientFunctionLevel> clientFunctionLevels, Long carId, String utcNowTime) {
        if (CollUtil.isEmpty(clientFunctionLevels)) {
            return;
        }
        Map<Long, String> recordMap = new HashMap<>();
        clientFunctionLevels.stream()
                //过滤永久的/生效时间在当前时间后的
                .filter(filterVal -> !DateTimeUtil.DateTimeToString(filterVal.getExpireTime()).contains("2099")
                        || !filterVal.getValidTime().after(DateTimeUtil.getUTCDate()))
                //过期时间添加生效时间至当前时间的天数差
                .forEach(val -> {
                    Long id = val.getId();
                    long diffDays = DateTimeUtil.diffLocalDate(DateTimeUtil.DateTimeToString(val.getValidTime()), utcNowTime);
                    String updateExpireTime = DateTimeUtil.addDays(DateTimeUtil.DateTimeToString(val.getExpireTime()), (int) diffDays);
                    recordMap.put(id, updateExpireTime);
                    clientFunctionLevelService.updateExpTime(id, DateTimeUtil.StringToDateTime(updateExpireTime));
                });
        log.info("设备激活队列-更新录音功能时长，carId={},功能id对应更新时长={}", carId, recordMap);
    }

    @Override
    public void handleMqCarDelete(Car car) {
        Long carId = car.getCarId();
        String imei = car.getImei();
        ToClientCarServiceVo carServiceVo = toClientCarServiceDao.getByCarId(carId);
        if (Objects.nonNull(carServiceVo)) {
            this.deleteCarServiceInfo(carId);
            //删除所绑定C端用户的绑定关系
            ToClientUserCarBound userCarBound = toClientUserCarBoundService.getBoundCarByCarId(carId);
            if (Objects.nonNull(userCarBound)) {
                // 软删除
                userCarBound.setIsBound(0);
                userCarBound.setUpdateTime(DateTimeUtil.getUTCNowTime());
                toClientUserCarBoundService.updateById(userCarBound);

                // 解绑设备关联用户关系
                redisService.del(RedisUtil.getUserBoundCarKey(carId));
            }
            // 批量删除设备绑定\解绑记录
            LogUtil.info("清空设备：{} 绑定、解绑记录", imei);
            iCarBoundLogService.deleteBatchByImei(imei);
            // 亚马逊单号解绑 传入carId
            clientAmazonRelationService.unboundCarRelation(carId);
            //设置过套餐的则去掉
            redisService.srem(RedisConstant.TO_CLIENT_NOT_ACTIVE_IMEI_SET, imei);
        }
    }

    /**
     * 规则：
     * 在线，并且 lat和lon 都为0 或者都为空，未定位
     * 在线，speed 速度为0 ，静止
     * 在线，idleTimeStr 存在，怠速
     * 在线，其他情况，运动
     *
     * @param toClientCarStatusVo 设备状态实体
     */
    @Override
    public void handleMotionStatus(ToClientCarStatusVo toClientCarStatusVo) {
        Integer online = toClientCarStatusVo.getOnline();
        Integer speed = toClientCarStatusVo.getSpeed();
        String keyValue = ExDataUtil.getKeyValue(toClientCarStatusVo.getExData(), "idleTime");
        if (online == null || online == 0) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.OFFLINE.getMotionStatus());
        } else if ((toClientCarStatusVo.getLat() == null && toClientCarStatusVo.getLon() == null)
                || (toClientCarStatusVo.getLat() == 0 && toClientCarStatusVo.getLon() == 0)
        ) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.NOT_LOCATED.getMotionStatus());
        } else if (speed == null || speed == 0) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.STATIC.getMotionStatus());
        } else if (StringUtil.isNotEmpty(keyValue)) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.IDLING.getMotionStatus());
        } else {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.MOVEMENT.getMotionStatus());
        }
    }

    @Override
    public void handlePhoneMotionStatus(ToClientCarStatusVo toClientCarStatusVo) {
        Integer online = toClientCarStatusVo.getOnline();
        Integer run = toClientCarStatusVo.getRun();
        if (online == null || online == 0) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.OFFLINE.getMotionStatus());
        } else if (toClientCarStatusVo.getLat() == null && toClientCarStatusVo.getLon() == null) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.NOT_LOCATED.getMotionStatus());
        } else if (run == null || run == 0) {
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.STATIC.getMotionStatus());
        } else if(run == 1){
            toClientCarStatusVo.setCarMotionStatus(MotionStatusEnum.MOVEMENT.getMotionStatus());
        }
    }

    @Override
    @Transactional
    public void selectCarService(String utcDate) {
        Integer total = toClientCarServiceDao.selectCarServiceTotal(utcDate);
        if (total.equals(0)){
            return;
        }
        int index = 0;
        while (index < total){
            try{
                //拿到这批服务到期的设备id  每次拿1000条
                List<Long> carIds = toClientCarServiceDao.selectCarService(utcDate,index);
                if (carIds == null || carIds.size() == 0){
                    index = index + 1000;
                    continue;
                }
                List<CarDto> byCarIds = carService.getByCarIds(carIds);

                for (CarDto c : byCarIds){
                    c.setUserId(null);
                }
                if (byCarIds == null || byCarIds.size() == 0){
                    index = index + 1000;
                    continue;
                }

                List<ToClientUserCarBound> list = toClientUserCarBoundService.getBoundUserByCarIdList(carIds);

                if (list == null || list.size() == 0){
                    index = index + 1000;
                    continue;
                }

                Map<Long,Long> toClientUserCarBounds = new HashMap<>();

                for (ToClientUserCarBound t : list){
                    toClientUserCarBounds.put(t.getCarId(),t.getUserId());
                }

                if (toClientUserCarBounds == null || toClientUserCarBounds.size() == 0){
                    index = index + 1000;
                    continue;
                }

                for (CarDto c : byCarIds){
                    Long userId = toClientUserCarBounds.get(c.getCarId());
                    c.setUserId(userId);
                }

                List<RemoteSystemMessageDto> systemMessagesList = new ArrayList<>();
                for (CarDto c : byCarIds){

                    if (c.getUserId() == null){
                        continue;
                    }
                    RemoteSystemMessageDto systemMessage = this.getSystemMessage(c.getUserId(), c.getCarId(), c.getImei(), c.getMachineName(),SystemMessageConstant.subscribe_exp_reminder, null);
                    systemMessagesList.add(systemMessage);
                }
                clientSystemMessageService.batchInsert(systemMessagesList);
                index = index + 1000;
            }catch (Exception e){
                log.info("本批次过期提醒插入异常，但是不要影响其他批次的过期提醒插入，处理异常:{}",e);
                log.info("当前index:{}",index);
                index = index + 1000;
            }
        }

    }

    private RemoteSystemMessageDto getSystemMessage(Long userId,Long carId,String imei,String machineName,Integer msgType, String busTradeNo){
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String msgContent = null;
        if (msgType == 1){
            msgContent = SystemMessageConstant.SUBSCRIPTION_SUCCESSFUL;
        }
        if (msgType == 2){
            msgContent = SystemMessageConstant.SUBSCRIPTION_EXPIRE;
        }
        RemoteSystemMessageDto build = RemoteSystemMessageDto.builder()
                .id(IdUtil.getSnowflakeNextId())
                .userId(userId)
                .carId(carId)
                .imei(imei)
                .machine_name(machineName)
                .msg_type(msgType)
                .msg_time(utcNowTime)
                .msg_content(msgContent)
                .isRead(SystemMessageConstant.UNREAD)
                .deleted(SystemMessageConstant.UNDELETE)
                .busTradeNo(busTradeNo)
                .create_time(utcNowTime)
                .update_time(utcNowTime)
                .build();
        return build;
    }

    @Override
    public void updateExpTime(Long carId, Date expTime) {
        LambdaUpdateWrapper<ToClientCarServiceEntity> update = Wrappers.lambdaUpdate(ToClientCarServiceEntity.class)
                .set(ToClientCarServiceEntity::getExpTime, expTime)
                .set(ToClientCarServiceEntity::getUpdateTime, DateTimeUtil.getUTCDate())
                .eq(ToClientCarServiceEntity::getCarId, carId);
        toClientCarServiceDao.update(null,update);
    }

    @Override
    public void updateCarServiceInfo(Long carId) {
        ToClientCarServiceVo toClientCar = toClientCarServiceDao.getByCarId(carId);
        if (toClientCar != null) {
            if (toClientCar.getServiceStatus().compareTo(CarServiceStatusConstant.CAR_OPENED) == 0) {
                return;
            }
            LambdaUpdateWrapper<ToClientCarServiceEntity> update = Wrappers.lambdaUpdate(ToClientCarServiceEntity.class)
                    .set(ToClientCarServiceEntity::getServiceStatus, CarServiceStatusConstant.CAR_OPENED)
                    .set(ToClientCarServiceEntity::getUpdateTime, DateTimeUtil.getUTCDate())
                    .eq(ToClientCarServiceEntity::getCarId, toClientCar.getCarId());
            toClientCarServiceDao.update(null,update);
        }else {
            ToClientCarServiceEntity entity = ToClientCarServiceEntity.builder()
                    .carId(carId)
                    .serviceStatus(CarServiceStatusConstant.CAR_OPENED)
                    .build();
            toClientCarServiceDao.insert(entity);
        }
        //同步更新car表clientServiceStatus字段
        ServiceStatusUpdateDTO updateDTO = new ServiceStatusUpdateDTO();
        updateDTO.setCarId(carId);
        updateDTO.setClientServiceStatus(CarServiceStatusConstant.CAR_OPENED);
        carService.updateClientServiceStatus(updateDTO);
    }

}
