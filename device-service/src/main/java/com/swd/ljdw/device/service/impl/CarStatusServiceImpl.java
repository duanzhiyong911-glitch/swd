package com.swd.ljdw.device.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.PositionRunStatusConstant;
import com.swd.ljdw.device.entity.dto.CarDiagnosisResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarGroupSimpleDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.S711LApi.PositionExDataView;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.enums.PointTypeEnum;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.CarUtilService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.ACCUtil;
import com.swd.ljdw.device.util.AlarmUtil;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.PositionBusinessUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
//import com.zzc.treecache.pojo.inner.Node;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service("carStatusService")
@Slf4j
public class CarStatusServiceImpl implements CarStatusService {

    @Autowired
    private CarBluetoothService carBluetoothService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private AuthService authService;
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private CarDao carDao;
    @Autowired
    private AlarmUtil alarmUtil;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor carStatusThreadPool;

    @Override
    public List<CarStatusDto> getCarStatus(TokenUser tokenUser, List<Long> carIds, Integer mapType) {
        //权限判断 随机取值，5个以内，减少权限判断
        // 随机获取方式待改进~紧急上线先这样
        Set<Integer> randomIndex = ACCUtil.getAccRandomIndex(carIds.size());
        for (Integer index : randomIndex) {
            authService.checkDeviceAuth(tokenUser, carIds.get(index));
        }
        return getStatusByCarIds(carIds, mapType);
    }


//    @Override
//    public List<CarStatusDto> getByObjectType(Integer userType, Long userId, Long targerUserId, Integer mapType) {
//        List<CarStatusDto> carStatuses = new ArrayList<>();
//        List<Long> targetCarIds = new ArrayList<>();
//        //权限判断(兼容管理用户和单设备用户)
//        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
//            targetCarIds.add(userId);
//        } else {
//            authService.authUserOperaCar(userType, userId, UserConstant.ACCOUNT_AGENT, targerUserId);
//            //获取直属车辆
//            Node[] nodes = treeService.getChildNode(targerUserId);
//            if (nodes.length == 0) {
//                return carStatuses;
//            }
//            for (Node node : nodes) {
//                targetCarIds.add(node.nodeId);
//            }
//        }
//        carStatuses.addAll(getStatusByCarIds(targetCarIds, mapType));
//        return carStatuses;
//    }

    /**
     * 根据车辆id查询车辆状态
     *
     * @param carIds
     * @param mapType
     * @return
     */
    @Override
    public List<CarStatusDto> getStatusByCarIds(List<Long> carIds, Integer mapType) {
        //哈希id
        List<String> hashIds = Lists.newArrayList();
        Map<Long, String> imeisByCarIds = carUtilService.getImeisByCarIds(carIds);
        imeisByCarIds.values().stream().forEach(imei->hashIds.add(RedisUtil.getTerHashId(imei)));
        return getCarStatuses(carIds, mapType, hashIds);
    }

    @Override
    public List<CarStatusDto> getCarStatusByCarIds(List<Long> carIds, Integer mapType) {
        //哈希id
        List<String> hashIds = Lists.newArrayList();
        Map<Long, String> imeisByCarIds = carUtilService.getImeisByCarIds(carIds);
        imeisByCarIds.values().stream().forEach(imei->hashIds.add(RedisUtil.getTerHashId(imei)));
        List<CarStatusDto> carStatuses = getCarStatuses(carIds, mapType, hashIds);
        List<String> imeiList = imeisByCarIds.values().stream().collect(Collectors.toList());
        Map<String, MonitorStatusVo> monitorStatus = this.getMonitorStatus(imeiList, mapType);
        carStatuses.stream().forEach(carStatus->{
            MonitorStatusVo monitorStatusVo = monitorStatus.get(carStatus.getImei());
            if (Objects.nonNull(monitorStatusVo)){
                carStatus.setRunStatus(monitorStatusVo.getRunStatus());
            }
        });
        return carStatuses;
    }

    @Override
    public Map<Long, CarStatusDto> getStatusMapByCarIds(List<Long> targetCarIds, Integer mapType) {
        List<CarStatusDto> carStatusDtoList = this.getStatusByCarIds(targetCarIds, mapType);
        if (CollectionUtils.isEmpty(carStatusDtoList)){
            return Collections.EMPTY_MAP;
        }
        return carStatusDtoList.stream()
                .collect(Collectors.toMap(CarStatusDto::getCarId, Function.identity()));
    }

    @Override
    public List<CarStatusDto> getStatusByDeviceIds(List<Long> targetCarIds, Integer mapType) {
        /**哈希id*/
        List<String> hashIds = new ArrayList<>();
        List<Long> effectiveCarIds = new ArrayList<>();
        for (Long carId : targetCarIds) {
            /**查询所在网关队列名称*/
            try{
                String imei = carUtilService.getImeiByDeviceId(carId);
                if (imei != null) {
                    hashIds.add(RedisUtil.getTerHashId(imei));
                    effectiveCarIds.add(carId);
                }
            }catch (Exception e){
                log.warn("查询不到carId:{}的imei号，请检查该设备是否存在device表", carId);
            }
        }
        return getCarStatuses(effectiveCarIds, mapType, hashIds);
    }

    @Override
    public Map<String, MonitorStatusVo> getMonitorStatus(List<String> imeiList, Integer mapType) {
        Map<String, MonitorStatusVo> monitorStatusVoMap = new HashMap<>();
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        List<List<String>> lists = ListUtils.subList(imeiList, BatchLimitConstant.MAX_COUNT_100);
        for (List<String> sub : lists) {
            CompletableFuture<Map<String, MonitorStatusVo>> completableFuture = CompletableFuture.supplyAsync(() ->
                    processPositionStatus(sub, fieldList, mapType), monitorThreadPool
            );
            // 增加重试
            boolean success = false;
            for (int i = 0; i < 2 && !success; i++) {
                try {
                    monitorStatusVoMap.putAll(completableFuture.get());
                    success = true; // 如果成功，跳出循环
                } catch (Exception e) {
                    log.error("多线程处理{}批次状态异常", sub, e);
                }
            }
        }
        return monitorStatusVoMap;
    }

    private Map<String, MonitorStatusVo> processPositionStatus(List<String> imeiList, List<String> fieldList, Integer mapType) {
        Map<String, MonitorStatusVo> monitorStatusVoMap = new HashMap<>();
        List<String> hashIds = imeiList.stream().map(RedisUtil::getTerHashId).collect(Collectors.toList());
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (String imei : imeiList) {
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String carAlarmSwitchesString = dataMap.get(RedisConstant.REDIS_TER_ALARM);
            boolean positionStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
            //有定位，无心跳，异常数据
            if (heartTimeStringBlank) {
				log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
                continue;
            }
            MonitorStatusVo statusVo = new MonitorStatusVo();
            statusVo.setOnline(0);
            // 心跳时间
            long heartTime = Long.parseLong(heartTimeString);
            int machineType = 0;
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
                machineType = CarUtils.getMachineType(typeString);
            }
            /**无线设备就是30分钟，有线设备就是10分钟*/
            Integer online = wireless? CarUtils.getWirelessOnlineStatus(heartTime):CarUtils.getWireOnlineStatus(heartTime);
            if (StringUtil.isNotBlank(onlineString)) {
                online = Integer.valueOf(onlineString);
            } else {
                log.warn("redis车辆无在线状态，imei=" + imei + "心跳时间=" + DateTimeUtil.getNowTime(heartTime));
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = this.getOfflineAlarmSwitchValue(carAlarmSwitchesString);
            if (offLineSwitchValue > 0) {
                online = CarUtils.getCustomOnlineStatus(heartTime, offLineSwitchValue);
            }
            statusVo.setOnline(online);
            statusVo.setHeartTime(heartTime);
            statusVo.setWireless(wireless);
            //无定位数据，有心跳，构造定位数据
            if (positionStringBlank) {
                //没有定位数据，但有激活时间，构造默认定位数据
                statusVo.setPointType(0);
                statusVo.setLon(0.0D);
                statusVo.setLat(0.0D);
                statusVo.setSpeed(0);
                statusVo.setDir(0);
                statusVo.setRunStatus(PositionRunStatusConstant.UN_POINT);
                statusVo.setPointTime(heartTime);
                statusVo.setStatus(":");
                statusVo.setAlarm(":");
                statusVo.setExData("");
                statusVo.setRemark("");
                monitorStatusVoMap.put(imei, statusVo);
                continue;
            }
            //有定位,有心跳
            Position position = JSONObject.parseObject(positionString, Position.class);
            if (position == null) {
                log.warn("redis查询定位数据异常，imei=" + imei);
                continue;
            }
            // 定位时间
            long pointTime = formatPointDt(position.getPointDt());
            // 静止时间
            long staticTime = StringUtil.isNotBlank(stopTimeString) ? Long.parseLong(stopTimeString) : pointTime;
            statusVo.setPointTime(pointTime);
            statusVo.setStaticTime(staticTime);
            Integer pointType = position.getPointType();
            statusVo.setPointType(pointType);
            // 特殊处理，S13-B需要把GPS定位显示为北斗定位
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(machineType, pointType);
            if (StringUtil.isNotBlank(pointTypeDes)) {
                statusVo.setPointTypeDes(pointTypeDes);
            }
            // 校准定位
            calibrateService.calPosition(position, mapType);
            statusVo.setLon(position.getLon());
            statusVo.setLat(position.getLat());
            statusVo.setLonc(position.getLonc());
            statusVo.setLatc(position.getLatc());
            Integer speed = Optional.ofNullable(position.getSpeed()).orElse(0);
            statusVo.setSpeed(speed);
            statusVo.setDir(position.getDir());
            statusVo.setStatus(position.getStatus());
            statusVo.setAlarm(position.getAlarm());
            String exData = position.getExData();
            // 默认运动状态
            Integer runStatus = PositionRunStatusConstant.RUN;
            // 超速状态
            runStatus = CarUtils.checkOverSpeed(speed)?PositionRunStatusConstant.OVER_SPEED:runStatus;
            //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
            long interval = System.currentTimeMillis() - pointTime;
            if (interval > 3 * 1000 * 60) {
                isRun = "0";
            }
            // 通过Redis中的运动状态或定位包时间判断静止状态
            if (StringUtil.isEmpty(isRun) || "0".equals(isRun)) {
                statusVo.setSpeed(0);
                runStatus = PositionRunStatusConstant.STATIC;
            }
            // 无线设备和filterAccMachineIds没有ACC
            // 避免设备类型切换后历史ACC数据的影响
            if (wireless || MachineTypeID.filterAccMachineIds.contains(machineType)) {
                accChange = null;
            }
            // 解析怠速状态
            if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
                String[] accArray = accChange.split(",");
                statusVo.setAccStatus(Integer.parseInt(accArray[1]));
                if ("1".equals(onlineString)) {
                    Long accTime = DateTimeUtil.StringToNumber(accArray[0]);
                    statusVo.setAccTime(accTime);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArray[0]) / 1000;
                // 获取怠速开关
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                boolean idleOpen = CarUtils.getIdleSwitch(alarmSwitchStr);
                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if (idleOpen
                        && "1".equals(accArray[1])
                        && statusVo.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                    long idleTime = DateTimeUtil.StringToNumber(accArray[0]) < staticTime
                            ? staticTime
                            : DateTimeUtil.StringToNumber(accArray[0]);

                    //怠速超过3分钟才算
                    if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                        exData += ";idleTime=" + idleTime;
                        runStatus = PositionRunStatusConstant.IDLE;
                    }
                }
            } else if (StringUtil.isBlank(accChange)) {
                statusVo.setAccStatus(-1);
                if ((exData != null && !Objects.equals(machineType, MachineTypeID.S312L))
                        || (exData != null && !Objects.equals(machineType, MachineTypeID.D80L))) {
                    exData = exData.replace(";s=0", "").replace(";s=1", "");
                }
            }
            statusVo.setRunStatus(runStatus);
            // 处理蓝牙模块数据
            exData = carBluetoothService.handleBluetoothInfo(statusVo, exData, machineType, imei);
            // 处理拓展字段信息
            exData = handleExData(exData, machineType);
            statusVo.setExData(exData);
            /**OBD2型号字段特殊处理*/
            if (MachineTypeID.OBD2MachineIds.contains(machineType)) {
                PositionExDataView dataView = ExDataUtil.autoParseToBean(position, PositionExDataView.class, false);
                if (Objects.nonNull(dataView)) {
                    // 设置S711L总里程和总里程类型
                    if (StringUtil.isNotBlank(dataView.getMeterMileage())) {
                        statusVo.setTotalMileage(Long.parseLong(dataView.getMeterMileage()) / 1000D);
                        statusVo.setTotalMileageType(1);
                    } else if (StringUtil.isNotBlank(dataView.getSpeedMileage())) {
                        statusVo.setTotalMileage(Long.parseLong(dataView.getSpeedMileage()) / 1000D);
                        statusVo.setTotalMileageType(2);
                    } else if (StringUtil.isNotBlank(dataView.getGpsMileage())) {
                        statusVo.setTotalMileage(Long.parseLong(dataView.getGpsMileage()) / 1000D);
                        statusVo.setTotalMileageType(3);
                    }
                }
            }
            monitorStatusVoMap.put(imei, statusVo);
        }
        return monitorStatusVoMap;
    }

    /**
     * 处理拓展字段信息
     */
    private String handleExData(String exData, Integer machineType) {
        if (Objects.equals(machineType, MachineTypeID.R12LD) || Objects.equals(machineType, MachineTypeID.G21L)) {
            if (!exData.contains(RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR)) {
                exData = exData + ";DOOR=0";
            }
            if (!exData.contains(RedisConstant.CONSUME_SWITCH_SIGNAL_AC)) {
                exData = exData + ";AC=0";
            }
        }
        return exData;
    }

    @Override
    public int getOfflineAlarmSwitchValue(String carAlarmSwitches) {
        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if (StringUtil.isNotBlank(carAlarmSwitches)) {
            //初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carAlarmSwitches, CarAlarmSwitch.class);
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

    //TODO 参考代码
    @Nullable
    private List<CarStatusDto> getCarStatuses(List<Long> carIds, Integer mapType, List<String> hashIds) {
        List<CarStatusDto> carStatuses = new ArrayList<>();
        List<String> fieldList = Lists.newArrayList(RedisConstant.REDIS_TER_LAST_POS,RedisConstant.REDIS_TER_STOP,
                RedisConstant.REDIS_TER_LAST_PKGDT,RedisConstant.REDIS_TER_TYPE,RedisConstant.REDIS_TER_ONLINE,
                RedisConstant.REDIS_TER_GATE_QUEUE,RedisConstant.TIME_ACC_CHANGE,RedisConstant.REDIS_TER_RUN,
                RedisConstant.REDIS_TER_VIN,RedisConstant.STEP_NUMBER,RedisConstant.SCENE_TYPE);

        Map<String, Map<String, String>> result = new HashMap<>(carIds.size() + 1);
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
        List<CarDto> carDtoList = carService.getByCarIds(carIds);
        Map<Long, String> carIdToImeiMap = carDtoList.stream()
                .collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei));
        for (Long carId : carIds) {
            String imei = carIdToImeiMap.get(carId);
//            String imei = carUtilService.getImeiByCarId(carId);
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据carId:{}", carId);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String gateString = dataMap.get(RedisConstant.REDIS_TER_GATE_QUEUE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String vinString = dataMap.get(RedisConstant.REDIS_TER_VIN);
            String stepNumber = dataMap.get(RedisConstant.STEP_NUMBER);
            String sceneType = dataMap.get(RedisConstant.SCENE_TYPE);
            Position position = null;
            boolean positiontStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
            //未激活设备
            if (positiontStringBlank && heartTimeStringBlank) {
                continue;
            }
            //无定位数据，有心跳，构造定位数据
            if (positiontStringBlank && !heartTimeStringBlank) {
                //没有定位数据，但有激活时间，构造默认定位数据
                position = newDefaultPosition(heartTimeString);
            }
            //有定位，无心跳，异常数据
            if (!positiontStringBlank && heartTimeStringBlank) {
                log.warn("redis有定位，无心跳，异常数据，carId=" + carId);
                continue;
            }
            //有定位,有心跳
            if (!positiontStringBlank && !heartTimeStringBlank) {
                position = JSON.parseObject(positionString, Position.class);
            }
            if (position == null) {
                log.warn("redis查询定位数据异常，carId=" + carId);
                continue;
            }
            CarStatusDto carStatus = new CarStatusDto();
            //校准
            calibrateService.calPosition(position, mapType);
            //状态数据
            carStatus.setCarId(carId);
            carStatus.setOnline(0);
            carStatus.setPointTime(formatPointDt(position.getPointDt()));
            if (StringUtils.isNotBlank(stopTimeString)) {
                carStatus.setStaticTime(Long.parseLong(stopTimeString));
            } else {
                log.debug("redis查询车辆状态，stopTime异常，使用定位时间代替，carId=" + carId);
                carStatus.setStaticTime(formatPointDt(position.getPointDt()));
            }
            carStatus.setHeartTime(Long.parseLong(heartTimeString));
            //默认是有线
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
            }
            //无线设备就是30分钟，有线设备就是10分钟
            Integer online = wireless?
                    CarUtils.getWirelessOnlineStatus(carStatus.getHeartTime()):
                    CarUtils.getWireOnlineStatus(carStatus.getHeartTime());

            carStatus.setOnline(online);
            if (StringUtil.isNotBlank(onlineString)) {
                carStatus.setOnline(Integer.valueOf(onlineString));
            } else if (!heartTimeStringBlank) {
                log.warn("redis车辆无在线状态，carId=" + carId + "心跳时间=" + DateTimeUtil.DateTimeToString(new Date(Long.valueOf(heartTimeString))));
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
            carStatus.setGateType("old");
            if (StringUtil.isNotBlank(gateString) && !gateString.startsWith(PlatformConstant.oldGateH)) {
                //不以single开头是新网关
                carStatus.setGateType("new");
                //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
                isRun = CarUtils.isNoPositionDataInThreeMin(position.getPointDt())?"0":isRun;
                // 2021-10-12 改为获取Redis中的运动状态
                if (CarUtils.isStillness(isRun)) {
                    carStatus.setOrginalSpeed(position.getSpeed());
                    carStatus.setSpeed(0);
                }
                // 无线设备和filterAccMachineIds没有ACC
                // 避免设备类型切换后历史ACC数据的影响
                if (wireless || MachineTypeID.filterAccMachineIds.contains(carStatus.getMachineType())) {
                    accChange = null;
                }
                //新网关的exData字段中不存在st， 给拼接上
                if (CharSequenceUtil.isNotBlank(accChange) && accChange.contains(",")) {
                    Integer accStatus = CarUtils.getAccStatus(accChange);
                    carStatus.setAccStatus(accStatus);
                    Long accTime = CarUtils.getAccTime(accChange);
                    if ("1".equals(onlineString)) {
                        carStatus.setAccTime(accTime);
                    }
                    //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                    exData = exData + ";st=" + accTime / 1000;
                    // 获取怠速开关
                    String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                    boolean idleOpen = CarUtils.getIdleSwitch(alarmSwitchStr);
                    // 怠速状态显示
                    // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                    if (idleOpen &&
                        accStatus.equals(1) &&
                        carStatus.getSpeed() == 0 &&
                        !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {

                        Long idleTime = accTime < carStatus.getStaticTime() ?
                                carStatus.getStaticTime() :
                                accTime;
                        // 怠速超过3分钟才算
                        if (CarUtils.isIdle(idleTime)) {
                            exData += ";idleTime=" + idleTime;
                        }
                    }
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
            }
            carStatus.setImei(imei);
            carStatus.setDir(position.getDir());
            carStatus.setStatus(position.getStatus());
            carStatus.setAlarm(position.getAlarm());
            carStatus.setExData(exData);
            carStatus.setCarPathPlanAlarmPopUpVos(alarmUtil.convertPathPlan(position.getAlarm()));
            //OBD2型号字段特殊处理
			if (Objects.nonNull(carStatus.getMachineType()) && MachineTypeID.OBD2MachineIds.contains(carStatus.getMachineType())) {
				PositionExDataView dataView = ExDataUtil.autoParseToBean(position, PositionExDataView.class, false);
				if (Objects.nonNull(dataView)) {
					// 设置S711L总里程和总里程类型
					if (StringUtil.isNotBlank(dataView.getMeterMileage())) {
						carStatus.setTotalMileage(Long.parseLong(dataView.getMeterMileage()) / 1000D);
						carStatus.setTotalMileageType(1);
					} else if (StringUtil.isNotBlank(dataView.getSpeedMileage())) {
						carStatus.setTotalMileage(Long.parseLong(dataView.getSpeedMileage()) / 1000D);
						carStatus.setTotalMileageType(2);
					} else if (StringUtil.isNotBlank(dataView.getGpsMileage())) {
						carStatus.setTotalMileage(Long.parseLong(dataView.getGpsMileage()) / 1000D);
						carStatus.setTotalMileageType(3);
					}
				}
				//设置vin码
				carStatus.setVin(vinString);
			}
            //手机定位
            if (StringUtil.isNotEmpty(sceneType)) {
                carStatus.setSceneType(Integer.valueOf(sceneType));
                if (carStatus.getSceneType() == 1) {
                    //手机定位才有步数
                    carStatus.setStepNumber(StringUtil.isNotEmpty(stepNumber) ? Integer.valueOf(stepNumber) : null);
                }
            }
            carStatuses.add(carStatus);
            carStatus.setImei(imei);
            carStatus.setCarId(carId);
            carStatus.setMachineType(CarUtils.getMachineType(typeString));
        }
        return carStatuses;
    }

    private Position newDefaultPosition(String heartTime){
        Position position = new Position();
        position.setPointType(0);
        position.setLon(0.0D);
        position.setLat(0.0D);
        position.setSpeed(0);
        position.setDir(0);
        position.setPointDt(heartTime);
        position.setStatus(":");
        position.setAlarm(":");
        position.setExData("");
        position.setRemark("");
        return position;
    }

    /**
     * 根据车辆id查询车辆状态
     * @param carIdImeiMap  key： carId, value : imei
     * @param mapType
     * @return
     */
    @Override
    public List<CarStatusDto> getStatusByMap(Map<Long, String> carIdImeiMap, Integer mapType){
        if (carIdImeiMap == null || carIdImeiMap.size() == 0) {
            return Collections.emptyList();
        }
        List<Long> carIds = new ArrayList<>(carIdImeiMap.keySet());
        return getStatusByCarIds(carIds, mapType);
    }

    @Override
    public List<CarStatusDto> getStatusByObjectTypeAndGroupId(Long objectId,Integer objectType, Long groupId, Integer mapType) {
        //查询分组车辆数据
        List<CarGroupSimpleDto> carGroupSimpleDtos = carDao.getCarByObjectTypeAndGroupId(objectId, objectType, groupId);
        List<Long> carIds = new ArrayList<>();
        for (CarGroupSimpleDto cgs : carGroupSimpleDtos) {
            carIds.add(cgs.getCarId());
        }
        return getStatusByCarIds(carIds, mapType);
    }

    @Override
    public CarDiagnosisResDto getCarDiagnosisByCarId(Long carId) {
        String imei = carDao.getImeiByCarId(carId);
        List<String> hashIds = new ArrayList<>();
        hashIds.add(RedisUtil.getTerHashId(imei));
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_VIN);
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
        if (dataMap == null) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
        }
        String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
        String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
        String vinString = dataMap.get(RedisConstant.REDIS_TER_VIN);
        boolean positionStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
        boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
        // 未激活设备
        if (positionStringBlank && heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 无定位数据，有心跳，构造定位数据
        if (positionStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位，无心跳，异常数据
        if (heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位,有心跳
        Position position = JSONObject.parseObject(positionString, Position.class);
        if (position == null) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
		CarDiagnosisResDto carDiagnosisVo = ExDataUtil.autoParseToBean(position, CarDiagnosisResDto.class, false);
		CarDiagnosisResDto resultVo = BeanUtil.copyToEntity(carDiagnosisVo, CarDiagnosisResDto.class);
		PositionExDataView positionExDataView = ExDataUtil.autoParseToBean(position, PositionExDataView.class, false);
		if (Objects.nonNull(positionExDataView)) {
			// 设置总里程和总里程类型
			if (StringUtil.isNotBlank(positionExDataView.getMeterMileage())) {
				resultVo.setTotalMileage(Long.parseLong(positionExDataView.getMeterMileage()) / 1000D);
				resultVo.setTotalMileageType(1);
			} else if (StringUtil.isNotBlank(positionExDataView.getSpeedMileage())) {
				resultVo.setTotalMileage(Long.parseLong(positionExDataView.getSpeedMileage()) / 1000D);
				resultVo.setTotalMileageType(2);
			} else if (StringUtil.isNotBlank(positionExDataView.getGpsMileage())) {
				resultVo.setTotalMileage(Long.parseLong(positionExDataView.getGpsMileage()) / 1000D);
				resultVo.setTotalMileageType(3);
			}
		}
        resultVo.setCarId(carId);
        resultVo.setImei(imei);
        resultVo.setVin(StringUtil.isNotBlank(vinString) ? vinString : "");
        resultVo.setPointDt(position.getPointDt());
        // 单位换算
		Double chargingAndDischargingCurrent = carDiagnosisVo.getChargingAndDischargingCurrent();
		Double enduranceMileage = carDiagnosisVo.getEnduranceMileage();
		Double vehicleVoltage = carDiagnosisVo.getVehicleVoltage();
		if (chargingAndDischargingCurrent != null) {
			resultVo.setChargingAndDischargingCurrent(chargingAndDischargingCurrent / 1000D);
		}
		if (enduranceMileage != null) {
			resultVo.setEnduranceMileage(carDiagnosisVo.getEnduranceMileage() / 1000D);
		}
		if (vehicleVoltage != null) {
			resultVo.setVehicleVoltage(carDiagnosisVo.getVehicleVoltage() / 1000D);
		}
        return resultVo;
    }

    @Override
    public CarStatusDto getCarStatusByImei(String imei, Integer mapType) {
        CarDto car = carDao.getByImei(imei);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String hashId = RedisUtil.getTerHashId(imei);
        String positionString = redisService.get(hashId, RedisConstant.REDIS_TER_LAST_POS);
        String stopTimeString = redisService.get(hashId, RedisConstant.REDIS_TER_STOP);
        String heartTimeString = redisService.get(hashId, RedisConstant.REDIS_TER_LAST_PKGDT);
        String typeString = redisService.get(hashId, RedisConstant.REDIS_TER_TYPE);
        String onlineString = redisService.get(hashId, RedisConstant.REDIS_TER_ONLINE);
        String gateString = redisService.get(hashId, RedisConstant.REDIS_TER_GATE_QUEUE);
        String accChange = redisService.get(hashId, RedisConstant.TIME_ACC_CHANGE);
        String isRun = redisService.get(hashId, RedisConstant.REDIS_TER_RUN);
        String vinString = redisService.get(RedisConstant.REDIS_TER_VIN);
        String stepNumber = redisService.get(RedisConstant.STEP_NUMBER);
        String sceneType = redisService.get(RedisConstant.SCENE_TYPE);
        Position position = null;
        boolean positiontStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
        boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
        // 未激活设备
        if (positiontStringBlank && heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //有定位，无心跳，异常数据
        if (!positiontStringBlank && heartTimeStringBlank) {
            log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        position = positiontStringBlank?
                //没有定位数据，但有激活时间，构造默认定位数据
                newDefaultPosition(heartTimeString):
                //有定位,有心跳
                JSONObject.parseObject(positionString, Position.class);

        if (position == null) {
            log.warn("redis查询定位数据异常，imei=" + imei);
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        /**校准*/
        calibrateService.calPosition(position, mapType);
        CarStatusDto carStatus = new CarStatusDto();
        /**状态数据*/
        carStatus.setCarId(car.getCarId());
        carStatus.setImei(car.getImei());
        carStatus.setActiveTime(car.getActiveTime());
        carStatus.setOnline(0);
        carStatus.setPointTime(Long.parseLong(position.getPointDt()));
        if (stopTimeString != null) {
            carStatus.setStaticTime(Long.parseLong(stopTimeString));
        } else {
            log.info("redis查询车辆状态，stopTime异常，使用定位时间代替，imei=" + imei);
            carStatus.setStaticTime(Long.parseLong(position.getPointDt()));
        }
        carStatus.setHeartTime(Long.parseLong(heartTimeString));
        /**默认是有线*/
        boolean wireless = false;
        if (typeString != null) {
            wireless = CarUtils.checkWireless(typeString);
            carStatus.setMachineType(CarUtils.getMachineType(typeString));
        }
        /**无线设备就是30分钟，有线设备就是10分钟*/
        Integer online = wireless?
                CarUtils.getWirelessOnlineStatus(carStatus.getHeartTime()):
                CarUtils.getWireOnlineStatus(carStatus.getHeartTime());

        carStatus.setOnline(online);
        if (StringUtil.isNotBlank(onlineString)) {
            carStatus.setOnline(Integer.valueOf(onlineString));
        } else if (!heartTimeStringBlank) {
            log.warn("redis车辆无在线状态，imei=" + imei + "心跳时间=" + DateTimeUtil.DateTimeToString(new Date(Long.valueOf(heartTimeString))));
        }
        carStatus.setPointType(position.getPointType());
        String exData = position.getExData();
        carStatus.setLon(position.getLon());
        carStatus.setLat(position.getLat());
        carStatus.setLonc(position.getLonc());
        carStatus.setLatc(position.getLatc());
        carStatus.setSpeed(position.getSpeed());
        carStatus.setGateType("old");
        // 不以single开头是新网关
        if (StringUtil.isNotBlank(gateString) && !gateString.startsWith(PlatformConstant.oldGateH)) {
            carStatus.setGateType("new");
            //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
            long interval = System.currentTimeMillis() - Long.parseLong(position.getPointDt());
            if(interval > 3 * 1000 * 60){
                isRun = "0";
            }
            // 2021-10-12 改为获取Redis中的运动状态
            if(StringUtil.isEmpty(isRun) || "0".equals(isRun)){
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
                if("1".equals(onlineString)){
                    long number=DateTimeUtil.StringToNumber(accArry[0]);
                    carStatus.setAccTime(number);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0]) / 1000;

                // 获取怠速开关
                boolean idleOpen = false;
                //怠速时间，旧数据默认是三分钟
                int idleValue= 3 * 60 * 1000;
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                if(StringUtil.isNotEmpty(alarmSwitchStr)){
                    List<CarAlarmSwitchDto> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitchDto.class);
                    for (CarAlarmSwitchDto carAlarmSwitch : carAlarmSwitches) {
                        if(carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)){
                            idleOpen = carAlarmSwitch.getIsOpen();
                            //判断怠速值
                            if (ValidatorUtils.isInteger(carAlarmSwitch.getValue())){
                                idleValue = Integer.parseInt(carAlarmSwitch.getValue()) * 60 * 1000;
                            }
                        }
                    }
                }
                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if(idleOpen
                        &&"1".equals(accArry[1])
                        && carStatus.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())){
                    Long idleTime = DateTimeUtil.StringToNumber(accArry[0]) < carStatus.getStaticTime()
                            ? carStatus.getStaticTime()
                            : DateTimeUtil.StringToNumber(accArry[0]);
                    //怠速超过3分钟才算
                    if(System.currentTimeMillis() - idleTime > idleValue){
                        exData += ";idleTime=" + idleTime;
                    }
                }
            }else if(StringUtil.isBlank(accChange)){
                carStatus.setAccStatus(-1);
                if ((exData != null && !car.getMachineType().equals(MachineTypeID.S312L))
                        || (exData != null && !car.getMachineType().equals(MachineTypeID.D80L))) {
                    exData = exData.replace("s=0","").replace("s=1","");
                }
            }
        }
        carStatus.setDir(position.getDir());
        carStatus.setStatus(position.getStatus());
        carStatus.setAlarm(position.getAlarm());
        exData = handleExData(exData, carStatus.getMachineType());
        carStatus.setExData(exData);
        carStatus.setCarPathPlanAlarmPopUpVos(alarmUtil.convertPathPlan(position.getAlarm()));
        /**OBD2型号字段特殊处理*/
        if (Objects.nonNull(carStatus.getMachineType()) && MachineTypeID.OBD2MachineIds.contains(carStatus.getMachineType())) {
            PositionExDataView dataView = ExDataUtil.autoParseToBean(position, PositionExDataView.class, false);
            if (Objects.nonNull(dataView)) {
                // 设置S711L总里程和总里程类型
                if (StringUtil.isNotBlank(dataView.getMeterMileage())) {
                    carStatus.setTotalMileage(Long.parseLong(dataView.getMeterMileage()) / 1000D);
                    carStatus.setTotalMileageType(1);
                } else if (StringUtil.isNotBlank(dataView.getSpeedMileage())) {
                    carStatus.setTotalMileage(Long.parseLong(dataView.getSpeedMileage()) / 1000D);
                    carStatus.setTotalMileageType(2);
                } else if (StringUtil.isNotBlank(dataView.getGpsMileage())) {
                    carStatus.setTotalMileage(Long.parseLong(dataView.getGpsMileage()) / 1000D);
                    carStatus.setTotalMileageType(3);
                }
            }
            //设置vin码
            carStatus.setVin(vinString);
        }
        //手机定位
        if(StringUtils.isNotBlank(sceneType)){
            carStatus.setSceneType(Integer.valueOf(sceneType));
            if(carStatus.getSceneType() == 1){
                //手机定位才有步数
                carStatus.setStepNumber(StringUtil.isNotEmpty(stepNumber) ? Integer.valueOf(stepNumber) : null);
            }
        }
        return carStatus;
    }

    @Override
    public List<com.swd.ljdw.api.pojo.device.CarStatusDto> getStatusByGroupId(Long targetEntId, Long groupId, Integer mapType) {
        /*查询分组车辆数据*/
        List<CarGroupSimpleDto> carGroupSimples=carDao.getCarByGroupId(targetEntId, groupId);
        List<Long> carIds = carGroupSimples.stream().map(CarGroupSimpleDto::getCarId).collect(Collectors.toList());
        List<CarStatusDto> statusByCarIds = this.getStatusByCarIds(carIds, mapType);
        return cn.hutool.core.bean.BeanUtil.copyToList(statusByCarIds, com.swd.ljdw.api.pojo.device.CarStatusDto.class);
    }
    @Override
    public Map<String, MonitorStatusVo> getCarStatusVoMap(List<String> imeiList, Integer mapType) {
        Map<String, MonitorStatusVo> monitorStatusVoMap = new HashMap<>();
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        List<List<String>> lists = ListUtils.subList(imeiList, BatchLimitConstant.MAX_COUNT_100);
        for (List<String> sub : lists) {
            CompletableFuture<Map<String, MonitorStatusVo>> completableFuture = CompletableFuture.supplyAsync(() ->
                    processPositionStatusV2(sub, fieldList, mapType), carStatusThreadPool
            );
            // 增加重试
            boolean success = false;
            for (int i = 0; i < 2 && !success; i++) {
                try {
                    monitorStatusVoMap.putAll(completableFuture.get());
                    success = true; // 如果成功，跳出循环
                } catch (Exception e) {
                    log.error("多线程处理{}批次状态异常", sub, e);
                }
            }
        }
        return monitorStatusVoMap;
    }

    /**
     * 主要获取状态，其它扩展信息不做处理
     * @param imeiList
     * @param fieldList
     * @param mapType
     * @return
     */
    private Map<String, MonitorStatusVo> processPositionStatusV2(List<String> imeiList, List<String> fieldList, Integer mapType) {
        Map<String, MonitorStatusVo> monitorStatusVoMap = new HashMap<>();
        List<String> hashIds = imeiList.stream().map(RedisUtil::getTerHashId).collect(Collectors.toList());
        Map<String,Long> carIdsMap = carService.getCarIdsMapByImeis(imeiList);
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (String imei : imeiList) {
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String carAlarmSwitchesString = dataMap.get(RedisConstant.REDIS_TER_ALARM);
            boolean positionStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
            //有定位，无心跳，异常数据
            if (heartTimeStringBlank) {
                log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
                continue;
            }
            MonitorStatusVo statusVo = new MonitorStatusVo();
            statusVo.setOnline(0);
            // 心跳时间
            long heartTime = Long.parseLong(heartTimeString);
            int machineType = 0;
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
                machineType = CarUtils.getMachineType(typeString);
            }
            statusVo.setMachineType(machineType);
            /**无线设备就是30分钟，有线设备就是10分钟*/
            Integer online = wireless? CarUtils.getWirelessOnlineStatus(heartTime):CarUtils.getWireOnlineStatus(heartTime);
            if (StringUtil.isNotBlank(onlineString)) {
                online = Integer.valueOf(onlineString);
            } else {
                log.warn("redis车辆无在线状态，imei=" + imei + "心跳时间=" + DateTimeUtil.getNowTime(heartTime));
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = this.getOfflineAlarmSwitchValue(carAlarmSwitchesString);
            if (offLineSwitchValue > 0) {
                online = CarUtils.getCustomOnlineStatus(heartTime, offLineSwitchValue);
            }
            statusVo.setOnline(online);
            statusVo.setHeartTime(heartTime);
            statusVo.setWireless(wireless);
            //无定位数据，有心跳，构造定位数据
            if (positionStringBlank) {
                //没有定位数据，但有激活时间，构造默认定位数据
                statusVo.setPointType(0);
                statusVo.setLon(0.0D);
                statusVo.setLat(0.0D);
                statusVo.setSpeed(0);
                statusVo.setDir(0);
                statusVo.setRunStatus(PositionRunStatusConstant.UN_POINT);
                statusVo.setPointTime(heartTime);
                statusVo.setStatus(":");
                statusVo.setAlarm(":");
                statusVo.setExData("");
                statusVo.setRemark("");
                monitorStatusVoMap.put(imei, statusVo);
                continue;
            }
            //有定位,有心跳
            Position position = JSONObject.parseObject(positionString, Position.class);
            if (position == null) {
                log.warn("redis查询定位数据异常，imei=" + imei);
                continue;
            }
            // 定位时间
            long pointTime = Long.parseLong(position.getPointDt());
            // 静止时间
            long staticTime = StringUtil.isNotBlank(stopTimeString) ? Long.parseLong(stopTimeString) : pointTime;
            statusVo.setPointTime(pointTime);
            statusVo.setStaticTime(staticTime);
            Integer pointType = position.getPointType();
            statusVo.setPointType(pointType);
            // 特殊处理，S13-B需要把GPS定位显示为北斗定位
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(machineType, pointType);
            if (StringUtil.isNotBlank(pointTypeDes)) {
                statusVo.setPointTypeDes(pointTypeDes);
            }
            // 校准定位
            calibrateService.calPosition(position, mapType);
            statusVo.setLon(position.getLon());
            statusVo.setLat(position.getLat());
            statusVo.setLonc(position.getLonc());
            statusVo.setLatc(position.getLatc());
            Integer speed = Optional.ofNullable(position.getSpeed()).orElse(0);
            statusVo.setSpeed(speed);
            statusVo.setDir(position.getDir());
            statusVo.setStatus(position.getStatus());
            statusVo.setAlarm(position.getAlarm());
            String exData = position.getExData();
            // 默认运动状态
            Integer runStatus = PositionRunStatusConstant.RUN;
            // 超速状态
            runStatus = CarUtils.checkOverSpeed(speed)?PositionRunStatusConstant.OVER_SPEED:runStatus;
            //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
            long interval = System.currentTimeMillis() - pointTime;
            if (interval > 3 * 1000 * 60) {
                isRun = "0";
            }
            // 通过Redis中的运动状态或定位包时间判断静止状态
            if (StringUtil.isEmpty(isRun) || "0".equals(isRun)) {
                statusVo.setSpeed(0);
                runStatus = PositionRunStatusConstant.STATIC;
            }
            // 解析怠速状态
            if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
                String[] accArray = accChange.split(",");
                statusVo.setAccStatus(Integer.parseInt(accArray[1]));
                if ("1".equals(onlineString)) {
                    Long accTime = DateTimeUtil.StringToNumber(accArray[0]);
                    statusVo.setAccTime(accTime);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArray[0]) / 1000;
                // 获取怠速开关
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                boolean idleOpen = CarUtils.getIdleSwitch(alarmSwitchStr);
                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if (idleOpen
                        && "1".equals(accArray[1])
                        && statusVo.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                    long idleTime = DateTimeUtil.StringToNumber(accArray[0]) < staticTime
                            ? staticTime
                            : DateTimeUtil.StringToNumber(accArray[0]);

                    //怠速超过3分钟才算
                    if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                        exData += ";idleTime=" + idleTime;
                        runStatus = PositionRunStatusConstant.IDLE;
                    }
                }
            } else if (StringUtil.isBlank(accChange)) {
                statusVo.setAccStatus(-1);
                if ((exData != null && !Objects.equals(machineType, MachineTypeID.S312L))
                        || (exData != null && !Objects.equals(machineType, MachineTypeID.D80L))) {
                    exData = exData.replace(";s=0", "").replace(";s=1", "");
                }
            }
            statusVo.setRunStatus(runStatus);
            statusVo.setExData(exData);
            statusVo.setImei(imei);
            statusVo.setCarId(carIdsMap.get(imei));
            monitorStatusVoMap.put(imei, statusVo);
        }
        return monitorStatusVoMap;
    }

    private long formatPointDt(String pointDt) {
        try {
            // 可能为yyyy-MM-dd HH:mm:ss格式，转成时间戳
            if (DateTimeUtil.isValidDate(pointDt)) {
                return DateTimeUtil.parseString(pointDt).getTime();
            }
            return Long.parseLong(pointDt) ;
        } catch (Exception e) {
            log.error("pointDt转换时间戳异常, pointDt: [{}], caused by", pointDt, e);
        }
        return 0L;
    }

}