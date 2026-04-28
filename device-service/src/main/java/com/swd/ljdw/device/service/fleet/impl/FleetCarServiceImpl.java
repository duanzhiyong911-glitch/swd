package com.swd.ljdw.device.service.fleet.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.CarServiceStateConstant;
import com.swd.ljdw.commons.constant.CarServiceStatusConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.FleetStatusTypeEnum;
import com.swd.ljdw.commons.constant.PositionConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.constant.ControlTypeConstant;
import com.swd.ljdw.device.constant.VoiceConstant;
import com.swd.ljdw.device.constant.fleet.FleetBusinessTypeEnum;
import com.swd.ljdw.device.constant.fleet.FleetExportTypeConstant;
import com.swd.ljdw.device.constant.fleet.FleetFunctionTypeEnum;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarInfoListReqDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutRequestDto;
import com.swd.ljdw.device.entity.dto.res.FleetCarCountAndCarInfoListVO;
import com.swd.ljdw.device.entity.dto.res.FleetCarDto;
import com.swd.ljdw.device.entity.dto.res.FleetCarOilStatusDto;
import com.swd.ljdw.device.entity.dto.res.FleetCarStatusDto;
import com.swd.ljdw.device.entity.dto.res.FleetMachineTypeFunctionDto;
import com.swd.ljdw.device.entity.dto.res.OilCutLogDto;
import com.swd.ljdw.device.entity.fleet.CarExData;
import com.swd.ljdw.device.entity.fleet.CarStatusReq;
import com.swd.ljdw.device.entity.fleet.CarStatusResp;
import com.swd.ljdw.device.entity.fleet.FleetDownloadExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarInfoDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarRequestDto;
import com.swd.ljdw.device.entity.fleet.FleetMonitorCarStatusDto;
import com.swd.ljdw.device.entity.fleet.FleetMonitoringCarCountAndCarInfoListVO;
import com.swd.ljdw.device.entity.fleet.FleetMonitoringCarInfoResp;
import com.swd.ljdw.device.entity.fleet.FleetPosition;
import com.swd.ljdw.device.entity.fleet.NotExpireActiveCarVO;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.OrderLog;
import com.swd.ljdw.device.entity.pojo.CarStat;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCar;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarMaintenanceService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.RemoteControlService;
import com.swd.ljdw.device.service.fleet.FleetMachineParamService;
import com.swd.ljdw.device.service.fleet.IFleetCarService;
import com.swd.ljdw.device.util.ExportPDFUtils;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FleetCarServiceImpl implements IFleetCarService {

    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private CarMaintenanceService carMaintenanceService;
    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private FleetMachineParamService fleetMachineParamService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private UserService userService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;

    private static final String OPEN_STATUS_STRING = "openStatusString";

    /**
     * 用作车队版设备缓存field名称
     */
    private static final String ALL = "all";

    @Override
    public List<CarStatusResp> getCarStatusBarV2(CarStatusReq req) {
        List<CarStatusResp> fleetCarStatusList = new ArrayList<>();
        Map<Integer, CarStatusResp> fleetCarStatusMap = generateFleetCarStatus(fleetCarStatusList);
        CarStatusResp fleetCarStatusExpireVO = fleetCarStatusMap.get(FleetStatusTypeEnum.EXPIRE.getStatusType());
        CarStatusResp fleetCarStatusNotActivatedVO = fleetCarStatusMap.get(FleetStatusTypeEnum.NOT_ACTIVATED.getStatusType());
        // 获取用户所有未激活设备
        List<Long> notActionCars = carService.getActiveCarIdsByEnId(req.getEntId(), false);
        fleetCarStatusNotActivatedVO.addCount(notActionCars.size());
        // 获取用户所有激活设备
        List<NotExpireActiveCarVO> cars = carService.getActiveAndNotExpiredCarIdsByDeptId(req.getEntId(), true, null, null);
        // 激活已过期设备
        List<NotExpireActiveCarVO> expiredCars = cars.stream().filter(car -> CarServiceStateConstant.EXPIRED.equals(car.getServiceState())).collect(Collectors.toList());
        fleetCarStatusExpireVO.addCount(expiredCars.size());
        cars.removeAll(expiredCars);
        if (CollUtil.isEmpty(cars) && CollUtil.isEmpty(notActionCars) && CollectionUtils.isEmpty(expiredCars)) {
            return Collections.emptyList();
        }

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        fieldList.add(RedisConstant.CONTINUOUS_STATE);
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        // 分批处理用户激活且未过期设备
        List<List<NotExpireActiveCarVO>> batches = ListUtil.split(cars, BatchLimitConstant.MAX_COUNT_1000);
        // 分批并行处理 运动：1，静止：2，超速：3，怠速：4，离线：5，
        batches.parallelStream().forEach(batch -> {
            processFleetStatusBarCount(batch, fieldList, fleetCarStatusMap);
        });
        // 封装全部状态设备数量
        CarStatusResp userAllCar = fleetCarStatusMap.get(FleetStatusTypeEnum.DEFAULT.getStatusType());
        for (FleetStatusTypeEnum statusType : FleetStatusTypeEnum.values()) {
            if (FleetStatusTypeEnum.DEFAULT.getStatusType().equals(statusType.getStatusType())) {
                continue;
            }
            CarStatusResp fleetCarStatusClassifiedFieldVO = fleetCarStatusMap.get(statusType.getStatusType());
            Integer carCount = fleetCarStatusClassifiedFieldVO.getCarCount().get();
            userAllCar.addCount(carCount);
        }
        return fleetCarStatusList;
    }

    @Override
    public FleetMonitoringCarInfoResp getCarInfo(Long carId, Integer mapType, TokenUser user) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        FleetMonitoringCarInfoResp fleetCarInfoVO = new FleetMonitoringCarInfoResp();
        List<String> fields = new ArrayList<>();
        fields.add(RedisConstant.REDIS_TER_LAST_POS);
        fields.add(RedisConstant.CAR_STATE_CHANGE_TIME);
        fields.add(RedisConstant.CONTINUOUS_STATE);
        Map<String, String> carMap = redisService.hGetFieldsPipeline(RedisConstant.TERMINAL_IMEI_HEAD + car.getImei(), fields);

        FleetMonitoringCarCountAndCarInfoListVO carInfoListVO = new FleetMonitoringCarCountAndCarInfoListVO();
        // 获取车辆状态变更持续时长和校准位置信息
        getFleetMonitoringDurationAndcalPos(mapType, carInfoListVO, carMap);
        BeanUtil.copyProperties(carInfoListVO, fleetCarInfoVO);
        // 设置总里程与今日里程
        setMileageInfo(fleetCarInfoVO.getCarStatus(), car, user);
        fleetCarInfoVO.setCarType(car.getCarType());
        fleetCarInfoVO.setMachineName(car.getMachineName());
        fleetCarInfoVO.setMachineType(car.getMachineType());
        // 设置当前行程里程，当前行程持续时间
        setCurrentJourneyDuration(fleetCarInfoVO, car.getImei());
        // 设置总启动时长
        setTotalStartUpTime(fleetCarInfoVO, car.getImei());
        return fleetCarInfoVO;
    }

    @Override
    public List<FleetCarCountAndCarInfoListVO> getCarInfoListV2(FleetCarInfoListReqDto fleetCarInfoListDTO, TokenUser user) {
        Long entId = fleetCarInfoListDTO.getEntId();
        Integer pageSize = fleetCarInfoListDTO.getPageSize();
        Integer pageIndex = fleetCarInfoListDTO.getPageIndex();
        Integer statusType = fleetCarInfoListDTO.getStatusType();
        String searchContent = fleetCarInfoListDTO.getSearchContent();
        int skipCount = (pageIndex - 1) * pageSize;
        // 车队默认限制3000
        int limitSize = BatchLimitConstant.MAX_COUNT_1000;
        Integer activeFlag = YesOrNoConstant.NO;
        // 当用户拥有设备数量超过3000台时，默认分组优先找已激活的
        String carStatString = redisService.get(RedisUtil.getCarStatKey(entId), RedisConstant.CAR_STAT_SUB_FLAG_NO);
        if (StringUtil.isNotBlank(carStatString)) {
            CarStat carStat = JSONObject.parseObject(carStatString, CarStat.class);
            if (Objects.nonNull(carStat.getAllCount()) && carStat.getAllCount() > 3000) {
                activeFlag = YesOrNoConstant.YES;
            }
        }
        List<MonitorCar> monitorCarList;
        String monitorCarEntKey = RedisConstant.MONITOR_CAR_ENT_FLEET + entId;
        String redisCarsVoList = redisService.get(monitorCarEntKey, ALL);
        if (StringUtil.isNotBlank(redisCarsVoList)) {
            monitorCarList = JSONArray.parseArray(redisCarsVoList, MonitorCar.class);
        } else {
            monitorCarList = carService.getMonitorCarsByEntId(entId, null, activeFlag, limitSize, null, null);
            redisService.hSetNxTTL(monitorCarEntKey, ALL, JSONArray.toJSONString(monitorCarList), 3, TimeUnit.MINUTES);
        }
        if (StringUtil.isNotBlank(searchContent)) {
            monitorCarList = monitorCarList.stream()
                    .filter(car -> car.getMachineName().contains(searchContent) || car.getImei().contains(searchContent))
                    .collect(Collectors.toList());
        }
        // 获取设备状态信息
        List<FleetCarCountAndCarInfoListVO> res = getCarStatusInfoList(fleetCarInfoListDTO, monitorCarList);
        // 按类型分组
        Map<Integer, List<FleetCarCountAndCarInfoListVO>> statusTypeMap = res.stream().collect(Collectors.groupingBy(FleetCarCountAndCarInfoListVO::getStatusType));
        if (!statusType.equals(FleetStatusTypeEnum.DEFAULT.getStatusType())) {
            res = statusTypeMap.get(statusType);
        }
        // 按速度排序
        if (fleetCarInfoListDTO.getOrderRule().equals(0)) {
            if (CollectionUtils.isNotEmpty(res)) {
                res = res.stream()
                        // 按速度排
                        .sorted(Comparator.comparing((FleetCarCountAndCarInfoListVO car) -> car.getCarStatus().getSpeed()).reversed().thenComparing(
                                // 按状态排序
                                (o1, o2) -> getStatusPriority(o1.getStatusType()) - getStatusPriority(o2.getStatusType())
                        ))
                        .skip(skipCount)
                        .limit(pageSize)
                        .collect(Collectors.toList());
            }
        }
        // 按名称排序
        if (fleetCarInfoListDTO.getOrderRule().equals(1)) {
            if (CollectionUtils.isNotEmpty(res)) {
                res = res.stream()
                        // 按名字排
                        .sorted(Comparator.comparing(FleetCarCountAndCarInfoListVO::getMachineName).thenComparing(
                                // 按状态排序
                                (o1, o2) -> getStatusPriority(o1.getStatusType()) - getStatusPriority(o2.getStatusType())
                        ))
                        .skip(skipCount)
                        .limit(pageSize)
                        .collect(Collectors.toList());
            }
        }
        if (CollUtil.isEmpty(res)) {
            return Collections.emptyList();
        }
        // 获取里程
        List<List<FleetCarCountAndCarInfoListVO>> batches = ListUtil.split(res, pageSize / 2);
        batches.parallelStream().forEach(cars -> {
            cars.forEach(carStatusInfo -> {
                String todayMileageKey = RedisConstant.TODAY_MILEAGE_PREFIX + carStatusInfo.getCarId();
                String todayMileage = redisService.get(todayMileageKey);
                Integer todayMileages = StringUtil.isNotBlank(todayMileage) ? Integer.parseInt(todayMileage) : 0;
                if (StringUtil.isEmpty(todayMileage)) {
                    Car car = new Car();
                    car.setMachineName(carStatusInfo.getMachineName());
                    car.setMachineType(carStatusInfo.getMachineType());
                    car.setCarId(carStatusInfo.getCarId());
                    car.setImei(carStatusInfo.getImei());
                    car.setFuelConsumption(carStatusInfo.getFuelConsumption());
                    Integer todayMileageFeign = positionService.getTodayMileage(car.getCarId(), Objects.isNull(user.getTimeZone()) ? 28800 : user.getTimeZone());
                    if (Objects.nonNull(todayMileageFeign)) {
                        todayMileages = todayMileageFeign;
                    }
                    //过期时间为3分钟
                    redisService.setNx(todayMileageKey, String.valueOf(todayMileages), 3, TimeUnit.MINUTES);
                }
                Double oilConsumption = Objects.isNull(carStatusInfo.getFuelConsumption()) ? 0 : carStatusInfo.getFuelConsumption();
                FleetCarStatusDto carStatus = carStatusInfo.getCarStatus();
                BigDecimal oil = BigDecimal.valueOf(todayMileages).multiply(BigDecimal.valueOf(oilConsumption))
                        .divide(BigDecimal.valueOf(PositionConstant.KM100_CONSUMPTION))
                        .setScale(2, BigDecimal.ROUND_HALF_UP);
                carStatus.setOil(oil.doubleValue());
                carStatus.setTodayMileages(todayMileages);
            });
        });
        return res;
    }

    private List<FleetCarCountAndCarInfoListVO> getCarStatusInfoList(FleetCarInfoListReqDto fleetCarInfoListDTO, List<MonitorCar> monitorCarList) {
        if (CollUtil.isEmpty(monitorCarList)) {
            return Collections.emptyList();
        }
        Integer mapType = fleetCarInfoListDTO.getMapType();
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        fieldList.add(RedisConstant.CONTINUOUS_STATE);
        fieldList.add(RedisConstant.CAR_STATE_CHANGE_TIME);

        List<FleetCarCountAndCarInfoListVO> res = new CopyOnWriteArrayList<>();
        List<List<MonitorCar>> batches = ListUtil.split(monitorCarList, BatchLimitConstant.MAX_COUNT_100);
        for (List<MonitorCar> sub : batches) {
            CompletableFuture<List<FleetCarCountAndCarInfoListVO>> completableFuture = CompletableFuture.supplyAsync(() ->
                    processFleetStatus(sub, fieldList, mapType)
            );
            try {
                res.addAll(completableFuture.get());
            } catch (Exception e) {
                log.error("多线程处理{}批次状态异常", sub, e);
            }
        }
        return res;
    }

    private List<FleetCarCountAndCarInfoListVO> processFleetStatus(List<MonitorCar> sub, List<String> fieldList, Integer mapType) {
        if (CollectionUtils.isEmpty(sub)) {
            return Collections.emptyList();
        }
        ArrayList<FleetCarCountAndCarInfoListVO> res = new ArrayList<>();
        List<String> hashIds = sub.stream().map(item -> RedisUtil.getTerHashId(item.getImei())).collect(Collectors.toList());
        Map<String, Map<String, String>> carPosMaps = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (MonitorCar car : sub) {
            FleetCarCountAndCarInfoListVO carInfoVO = new FleetCarCountAndCarInfoListVO();
            BeanUtils.copyProperties(car, carInfoVO);
            FleetCarStatusDto carStatus = carInfoVO.getCarStatus();
            Map<String, String> carMap = carPosMaps.get(RedisUtil.getTerHashId(car.getImei()));
            String positionString = carMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String heartTimeString = carMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = carMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = carMap.get(RedisConstant.REDIS_TER_ONLINE);
            String carAlarmSwitchesString = carMap.get(RedisConstant.REDIS_TER_ALARM);
            String statusType = carMap.get(RedisConstant.CONTINUOUS_STATE);
            String stateChangeStartTimeStr = carMap.get(RedisConstant.CAR_STATE_CHANGE_TIME);

            Position position = JSONObject.parseObject(positionString, Position.class);
            // 未激活
            if (StringUtil.isEmpty(car.getActiveTime()) || StringUtil.isEmpty(heartTimeString)) {
                carInfoVO.setStatusType(FleetStatusTypeEnum.NOT_ACTIVATED.getStatusType());
                statusBuilder(mapType, stateChangeStartTimeStr, carStatus, position, carInfoVO);
                res.add(carInfoVO);
                continue;
            }
            // 过期
            if (car.getServiceState().equals(CarServiceStateConstant.EXPIRED)) {
                carInfoVO.setStatusType(FleetStatusTypeEnum.EXPIRE.getStatusType());
                statusBuilder(mapType, stateChangeStartTimeStr, carStatus, position, carInfoVO);
                res.add(carInfoVO);
                continue;
            }
            // 是否在线
            Integer online = getOnlineStatus(heartTimeString, typeString, onlineString, car.getImei(), carAlarmSwitchesString);

            // 当前状态
            if (!StringUtil.isEmpty(statusType) && online.equals(YesOrNoConstant.YES)) {
                carInfoVO.setStatusType(Integer.valueOf(statusType));
            }
            // 未定位
            if (online.equals(YesOrNoConstant.YES) && Objects.isNull(position)){
                carInfoVO.setStatusType(FleetStatusTypeEnum.STATIC.getStatusType());
            }
            // 离线
            if (online.equals(YesOrNoConstant.NO)) {
                carInfoVO.setStatusType(FleetStatusTypeEnum.OFF_LINE.getStatusType());
            }
            statusBuilder(mapType, stateChangeStartTimeStr, carStatus, position, carInfoVO);
            res.add(carInfoVO);
        }
        return res;
    }

    private void statusBuilder(Integer mapType, String stateChangeStartTimeStr, FleetCarStatusDto carStatus, Position position, FleetCarCountAndCarInfoListVO carInfoVO) {
        if (StringUtil.isNotBlank(stateChangeStartTimeStr)) {
            DateTime changeStartTime = DateUtil.parse(stateChangeStartTimeStr);
            Date curr = DateTimeUtil.getUTCDate();
            long betweenMillis = DateUtil.between(changeStartTime, curr, DateUnit.SECOND);
            carStatus.setDuration(betweenMillis);
        }
        if (!Objects.isNull(position)) {
            // 校准
            calibrateService.calPosition(position, mapType);
            BeanUtils.copyProperties(position, carStatus);
            carStatus.setPointTime(DateTimeUtil.getUTCNowLongTime(Long.valueOf(position.getPointDt())));
            carStatus.setDir(position.getDir());
            Map<String, String> exDataMap = position.getExDataMap();
            CarExData carExData = new CarExData();
            carExData.setAcStatus(0);
            carExData.setVoltageStatus(0);
            carExData.setNetworkStrength(0);
            // 这些状态速度设置为默认值
            if (FleetStatusTypeEnum.SPEED_ZERO_STATUS_LIST.contains(carInfoVO.getStatusType())) {
                carStatus.setSpeed(0);
            }
            if (!org.springframework.util.CollectionUtils.isEmpty(exDataMap)) {
                if (exDataMap.containsKey("AC")) {
                    carExData.setAcStatus(Integer.valueOf(exDataMap.get("AC")));
                }
                if (exDataMap.containsKey("wirelessNetworkStrength")) {
                    carExData.setNetworkStrength(Integer.valueOf(exDataMap.get("wirelessNetworkStrength")));
                }
                if (exDataMap.containsKey("v")) {
                    carExData.setVoltageStatus(Integer.valueOf(exDataMap.get("v")));
                }
            }
            carInfoVO.setExData(carExData);
        }
    }


    private int getStatusPriority(Integer statusType) {
        switch (statusType) {
            case 3:
                return 1; // 超速
            case 1:
                return 2; // 运动
            case 4:
                return 3; // 怠速
            case 2:
                return 4; // 静止
            case 5:
                return 5; // 离线
            case 6:
                return 6; // 到期
            case 7:
                return 7; // 未激活
            default:
                return 8; // 其他情况（如果有）
        }
    }

    /**
     * 设置总启动时长
     *
     * @param fleetCarInfoVO
     * @param imei
     */
    private void setTotalStartUpTime(FleetMonitoringCarInfoResp fleetCarInfoVO, String imei) {
        String allStartTimeStr = redisService.get(RedisConstant.TODAY_ALL_START_TIME + imei);
        if (StringUtil.isEmpty(allStartTimeStr)) {
            fleetCarInfoVO.setAllDuration(fleetCarInfoVO.getCurrentDuration());
        } else {
            fleetCarInfoVO.setAllDuration(Long.valueOf(allStartTimeStr) + fleetCarInfoVO.getCurrentDuration());
        }
    }

    /**
     * 设置当前行程里程，当前行程持续时间
     *
     * @param fleetCarInfoVO
     * @param imei
     */
    private void setCurrentJourneyDuration(FleetMonitoringCarInfoResp fleetCarInfoVO, String imei) {
        fleetCarInfoVO.setCurrentDuration(0L);
        fleetCarInfoVO.setCurrentMileages(0);
        // 这些状态速度设置为默认值
        if (FleetStatusTypeEnum.MILEAGE_ZERO_STATUS_LIST.contains(fleetCarInfoVO.getStatusType())) {
            return;
        }
        // 获取当前行程持续时间
        String curMileageStartTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CURRENT_MILEAGE_START_TIME);
        if (StringUtil.isNotBlank(curMileageStartTimeStr)) {
            Long runStartTime = Long.valueOf(curMileageStartTimeStr);
            Long curMileageStartTime = System.currentTimeMillis() - runStartTime;
            fleetCarInfoVO.setCurrentDuration(curMileageStartTime / 1000);
        }
        // 获取当前行程里程
        String curMileageStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CURRENT_MILEAGE);
        if (StringUtil.isNotBlank(curMileageStr) && StringUtil.isNotBlank(curMileageStartTimeStr)) {
            fleetCarInfoVO.setCurrentMileages(Integer.parseInt(curMileageStr));
        }
    }

    /**
     * 设置总里程与今日里程
     *
     * @param carStatus
     * @param car
     * @param user
     */
    private void setMileageInfo(FleetMonitorCarStatusDto carStatus, CarDto car, TokenUser user) {
        Long carId = car.getCarId();
        String imei = car.getImei();
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        Integer filingMileage = Optional.ofNullable(positionTotalArchive)
                    .map(PositionTotalArchive::getMileages)
                    .orElse(0);
        // 今日里程
        int todayMileages = positionService.getTodayMileage(carId, user.getTimeZone());
        int totalMileages = filingMileage == null ? todayMileages : (todayMileages + filingMileage);
        carStatus.setTodayMileages(todayMileages);
        carStatus.setTotalMileage(totalMileages);
    }

    /**
     * 获取实时监控车辆状态变更持续时长和校准位置信息
     *
     * @param mapType
     * @param carInfoVO
     * @param carMap
     */
    private void getFleetMonitoringDurationAndcalPos(Integer mapType, FleetMonitoringCarCountAndCarInfoListVO carInfoVO, Map<String, String> carMap) {
        String statusType = carMap.get(RedisConstant.CONTINUOUS_STATE);
        carInfoVO.setStatusType(FleetStatusTypeEnum.OFF_LINE.getStatusType());
        if (!StringUtil.isEmpty(statusType)) {
            carInfoVO.setStatusType(Integer.valueOf(statusType));
        }
        FleetMonitorCarStatusDto carStatus = carInfoVO.getCarStatus();
        String positionString = carMap.get(RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtil.isNotBlank(positionString)) {
            Position position = JSONObject.parseObject(positionString, Position.class);
            // 校准
            calibrateService.calPosition(position, mapType);
            BeanUtils.copyProperties(position, carStatus);
            carStatus.setPointTime(DateTimeUtil.getUTCNowLongTime(Long.valueOf(position.getPointDt())));
            carStatus.setHeartTime(DateTimeUtil.StringToNumber(DateTimeUtil.getUTCNowTime(carMap.get(RedisConstant.REDIS_TER_LAST_PKGDT))));
            carStatus.setDir(position.getDir());
            Map<String, String> exDataMap = position.getExDataMap();
            CarExData carExData = new CarExData();
            carExData.setAcStatus(0);
            carExData.setVoltageStatus(0);
            carExData.setNetworkStrength(0);
            if (exDataMap.containsKey("AC")) {
                carExData.setAcStatus(Integer.valueOf(exDataMap.get("AC")));
            }
            if (exDataMap.containsKey("wirelessNetworkStrength")) {
                carExData.setNetworkStrength(Integer.valueOf(exDataMap.get("wirelessNetworkStrength")));
            }
            if (exDataMap.containsKey("v")) {
                carExData.setVoltageStatus(Integer.valueOf(exDataMap.get("v")));
            }
            carInfoVO.setExData(carExData);
        }
    }

    private void processFleetStatusBarCount(List<NotExpireActiveCarVO> batch, List<String> fieldList, Map<Integer, CarStatusResp> fleetCarStatusMap) {
        if (CollectionUtils.isEmpty(batch)) {
            return;
        }
        List<String> hashIds = batch.stream().map(item -> RedisUtil.getTerHashId(item.getImei())).collect(Collectors.toList());
        Map<String, Map<String, String>> carPosMaps = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (NotExpireActiveCarVO car : batch) {
            Map<String, String> carMap = carPosMaps.get(RedisUtil.getTerHashId(car.getImei()));
            String heartTimeString = carMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = carMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = carMap.get(RedisConstant.REDIS_TER_ONLINE);
            String carAlarmSwitchesString = carMap.get(RedisConstant.REDIS_TER_ALARM);
            String statusType = carMap.get(RedisConstant.CONTINUOUS_STATE);
            String positionString = carMap.get(RedisConstant.REDIS_TER_LAST_POS);

            if (Objects.isNull(car.getActiveTime()) || StringUtil.isBlank(heartTimeString)) {
                CarStatusResp classifiedFieldVO = fleetCarStatusMap.get(FleetStatusTypeEnum.NOT_ACTIVATED.getStatusType());
                if (Objects.nonNull(classifiedFieldVO)) {
                    classifiedFieldVO.addCount(1);
                    continue;
                }
            }
            if (CarServiceStateConstant.EXPIRED.equals(car.getServiceState())) {
                CarStatusResp classifiedFieldVO = fleetCarStatusMap.get(FleetStatusTypeEnum.EXPIRE.getStatusType());
                if (Objects.nonNull(classifiedFieldVO)) {
                    classifiedFieldVO.addCount(1);
                    continue;
                }
            }

            Integer online = getOnlineStatus(heartTimeString, typeString, onlineString, car.getImei(), carAlarmSwitchesString);
            // 获取车辆状态变更持续时长和校准位置信息
            if (StringUtil.isNotBlank(statusType) && YesOrNoConstant.YES.equals(online)) {
                CarStatusResp classifiedFieldVO = fleetCarStatusMap.get(Integer.valueOf(statusType));
                if (Objects.nonNull(classifiedFieldVO)) {
                    classifiedFieldVO.addCount(1);
                    continue;
                }
            }

            FleetPosition position = JSONObject.parseObject(positionString, FleetPosition.class);
            if (YesOrNoConstant.YES.equals(online) && Objects.isNull(position)){
                CarStatusResp classifiedFieldVO = fleetCarStatusMap.get(FleetStatusTypeEnum.STATIC.getStatusType());
                if (Objects.nonNull(classifiedFieldVO)) {
                    classifiedFieldVO.addCount(1);
                }
                continue;
            }

            if (YesOrNoConstant.NO.equals(online)) {
                CarStatusResp classifiedFieldVO = fleetCarStatusMap.get(FleetStatusTypeEnum.OFF_LINE.getStatusType());
                if (Objects.nonNull(classifiedFieldVO)) {
                    classifiedFieldVO.addCount(1);
                }
            }
        }
    }

    private Integer getOnlineStatus(String heartTimeString, String typeString, String onlineString, String car, String carAlarmSwitchesString) {
        /**默认是有线*/
        boolean wireless = false;
        if (typeString != null) {
            wireless = CarUtils.checkWireless(typeString);
        }
        // 心跳时间
        if (StringUtil.isEmpty(heartTimeString)){
            return YesOrNoConstant.NO;
        }
        long heartTime = Long.parseLong(heartTimeString);
        /**无线设备就是30分钟，有线设备就是10分钟*/
        Integer online = wireless?CarUtils.getWirelessOnlineStatus(heartTime):CarUtils.getWireOnlineStatus(heartTime);
        if (StringUtil.isNotBlank(onlineString)) {
            online = Integer.valueOf(onlineString);
        } else {
            log.warn("redis车辆无在线状态，imei:{},心跳时间:{}", car, DateTimeUtil.getNowTime(heartTime));
        }
        // 部分设备自定义离线时长处理，通过预警开关控制
        int offLineSwitchValue = getOfflineAlarmSwitchValue(carAlarmSwitchesString);
        if (offLineSwitchValue > 0) {
            online = CarUtils.getCustomOnlineStatus(heartTime, offLineSwitchValue);
        }
        return online;
    }

    private int getOfflineAlarmSwitchValue(String carAlarmSwitches) {
        //初始化状态redis中没有值
        if (StringUtil.isBlank(carAlarmSwitches)) {
            return 0;
        }
        List<CarAlarmSwitch> carAlarmSwitchList = JSONArray.parseArray(carAlarmSwitches, CarAlarmSwitch.class);
        //用户自定义值
        return carAlarmSwitchList.stream().filter(carAlarmSwitch->
                        CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT.equals(carAlarmSwitch.getType())
                        && StringUtil.isNotBlank(carAlarmSwitch.getValue())
                )
                .findFirst()
                .map(carAlarmSwitch->Integer.parseInt(carAlarmSwitch.getValue()))
                .orElse(0);
    }

    /**
     * 生成默认状态栏数据
     *
     * @return
     */
    private Map<Integer, CarStatusResp> generateFleetCarStatus(List<CarStatusResp> fleetCarStatusList) {
        Map<Integer, CarStatusResp> carStatusRespHashMap = new HashMap<>(FleetStatusTypeEnum.values().length);
        for (FleetStatusTypeEnum statusType : FleetStatusTypeEnum.values()) {
            CarStatusResp resp = new CarStatusResp();
            resp.setStatusType(statusType.getStatusType());
            carStatusRespHashMap.put(statusType.getStatusType(), resp);
            fleetCarStatusList.add(resp);
        }
        return carStatusRespHashMap;
    }

    @Override
    public FleetCarDto getFleetCarDetailsByCarId(TokenUser user, Long carId, Integer mapType) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        CarDto car = carService.getByCarId(carId);
        Optional.ofNullable(car).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        //定位状态
        List<CarStatusDto> carStatuses=carStatusService.getStatusByCarIds(Lists.newArrayList(carId), mapType);
        if(CollectionUtils.isNotEmpty(carStatuses)){
            car.setCarStatus(carStatuses.get(0));
        }
        FleetCarDto fleetCarDto = new FleetCarDto();
        FleetCarStatusDto fleetCarStatusDto = new FleetCarStatusDto();
        //获取总里程
        Integer todayMileages = positionService.getTodayMileage(carId, user.getTimeZone());
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        Integer totalMileage = todayMileages;
        if (Objects.nonNull(positionTotalArchive)){
            totalMileage = positionTotalArchive.getMileages() + todayMileages;
        }
        CarStatusDto carStatus = car.getCarStatus();
        if (Objects.nonNull(carStatus)){
            fleetCarStatusDto.setLat(carStatus.getLat());
            fleetCarStatusDto.setLatc(carStatus.getLatc());
            fleetCarStatusDto.setLon(carStatus.getLon());
            fleetCarStatusDto.setLonc(carStatus.getLonc());
            fleetCarStatusDto.setHeartTime(DateTimeUtil.getUTCNowLongTime(carStatus.getHeartTime()));
            fleetCarStatusDto.setPointTime(DateTimeUtil.getUTCNowLongTime(carStatus.getPointTime()));
            fleetCarStatusDto.setSpeed(carStatus.getSpeed());
        }
        if (Objects.nonNull(carStatus) && StringUtil.isNotBlank(car.getActiveTime())){
            fleetCarStatusDto.setStatus(carStatus.getOnline());
        }else {
            //未激活
            fleetCarStatusDto.setStatus(CarServiceStatusConstant.CAR_NOT_OPENED);
        }
        fleetCarStatusDto.setTotalMileage(Objects.isNull(totalMileage) ? 0 :totalMileage);
        MachineType byMachineTypeId = machineTypeService.getByMachineTypeId(car.getMachineType());
        String online = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ONLINE);
        fleetCarDto.setOnline(StringUtil.isNotBlank(online)? Integer.parseInt(online) : 0);
        fleetCarDto.setMachineTypeName(byMachineTypeId.getMachineTypeName());
        fleetCarDto.setCarId(carId);
        fleetCarDto.setMachineType(car.getMachineType());
        fleetCarDto.setMachineName(car.getMachineName());
        fleetCarDto.setImei(car.getImei());
        fleetCarDto.setIccid(car.getIccid());
        fleetCarDto.setCarType(car.getCarType());
        fleetCarDto.setCarNO(car.getCarNO());
        fleetCarDto.setFuelConsumption(Objects.isNull(car.getFuelConsumption())?0D:car.getFuelConsumption());
        fleetCarDto.setActiveTime(car.getActiveTime());
        fleetCarDto.setCarStatus(fleetCarStatusDto);
        return fleetCarDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFleetCarDetails(FleetCarRequestDto fleetCarRequestDto, TokenUser user) {
        if (fleetCarRequestDto.getTotalMileage() != null){
            //更新总里程
            carMaintenanceService.editTotalMileage(fleetCarRequestDto.getCarId(), fleetCarRequestDto.getTotalMileage(), user);
        }
        //更新设备信息
        carService.updateFleetDetails(fleetCarRequestDto);
    }

    @Override
    public RemoteControlResDto setOilCut(OilCutRequestDto oilCutRequestDto, TokenUser tokenUser) {
        CarDto car = carService.getByCarId(oilCutRequestDto.getCarId());
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if(!FleetBusinessTypeEnum.getAllBusinessTypes().contains(oilCutRequestDto.getOpenStatus())){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        String paramName = fleetMachineParamService.selectParamNameByMachineType(car.getMachineType(), oilCutRequestDto.getOpenStatus(), FleetFunctionTypeEnum.LOCK_CAR.getFunctionType());
        if (StringUtil.isBlank(paramName)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //封装指令
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setCarId(car.getCarId());
        remoteControl.setControlType(ControlTypeConstant.CONTROL_TYPE_OIL);
        String paramKv = String.format("{\"openStatusString\":%s}", oilCutRequestDto.getOpenStatus());
        remoteControl.setParamKv(paramKv);
        remoteControl.setParamName(paramName);
        // 设置发送指令用户信息
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setLang(tokenUser.getLang());

        return remoteControlService.control(remoteControl);
    }

    @Override
    public FleetMachineTypeFunctionDto getFleetMachineFunction() {
        FleetMachineTypeFunctionDto fleetMachineTypeFunctionDto = new FleetMachineTypeFunctionDto();
        List<Integer> lockCar = fleetMachineParamService.selectMachineTypeByFunctionType(FleetFunctionTypeEnum.LOCK_CAR.getFunctionType());
        fleetMachineTypeFunctionDto.setLockCar(lockCar);
        List<Integer> waitCar = fleetMachineParamService.selectMachineTypeByFunctionType(FleetFunctionTypeEnum.WAIT_CAR.getFunctionType());
        fleetMachineTypeFunctionDto.setWaitCar(waitCar);
        return fleetMachineTypeFunctionDto;
    }

    @Override
    public FleetCarOilStatusDto getOilCutStatus(Long carId) {
        FleetCarOilStatusDto fleetCarOilStatusDto = new FleetCarOilStatusDto();
        OrderLog oilCutLastLog = orderLogService.getOilCutLastLog(ControlTypeConstant.CONTROL_TYPE_OIL, carId, VoiceConstant.MSG_TYPE_RESULT);
        if (Objects.isNull(oilCutLastLog)) {
            //默认解锁（恢复断油电）
            fleetCarOilStatusDto.setCarOilStatus(0);
            return fleetCarOilStatusDto;
        }
        Map<String, String> stringStringMap = StringUtil.string2Map(oilCutLastLog.getParamKeyValue());
        String openStatus = stringStringMap.get(OPEN_STATUS_STRING);
        if (StringUtil.isNotBlank(openStatus)) {
            fleetCarOilStatusDto.setCarOilStatus(Integer.valueOf(openStatus));
        } else {
            //默认解锁（恢复断油电）
            fleetCarOilStatusDto.setCarOilStatus(0);
        }
        return fleetCarOilStatusDto;
    }

    @Override
    public IPage<OilCutLogDto> getOilCutLogPage(OilCutLogRequestDto oilCutLogRequestDto) {
        oilCutLogRequestDto.setOrderType(ControlTypeConstant.CONTROL_TYPE_OIL);
        Page<OrderLog> orderLogPage = orderLogService.getOilCutLogPage(Page.of(oilCutLogRequestDto.getPageIndex(), oilCutLogRequestDto.getPageSize()), oilCutLogRequestDto);
        return orderLogPage.convert(this::orderLogToOilCutLogDto);
    }

    private OilCutLogDto orderLogToOilCutLogDto(OrderLog orderLog) {
        OilCutLogDto oilCutLogDto = new OilCutLogDto();
        Map<String, String> stringStringMap = StringUtil.string2Map(orderLog.getParamKeyValue());
        String openStatus = stringStringMap.get(OPEN_STATUS_STRING);
        if (StringUtil.isNotBlank(openStatus)){
            oilCutLogDto.setOilType(Integer.valueOf(openStatus));
        }else {
            //默认解锁（恢复断油电）
            oilCutLogDto.setOilType(0);
        }
        if (VoiceConstant.MSG_TYPE_RESULT.equals(orderLog.getState())){
            oilCutLogDto.setSendStatus(1);
        }else {
            oilCutLogDto.setSendStatus(0);
        }
        oilCutLogDto.setSendTime(orderLog.getSendTime());
        return oilCutLogDto;
    }

    @Override
    public FleetExpiredCarInfoDto getFleetExpiredCarInfoDto(TokenUser tokenUser, FleetExpiredCarRequestDto fleetExpiredCarRequestDto) {
        Long entId = Objects.isNull(fleetExpiredCarRequestDto.getEntId()) ? tokenUser.getEntId() : fleetExpiredCarRequestDto.getEntId();
        // List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, entId);
        RemoteEnterpriseBriefInfoDto enterprise = userService.getEnterpriseById(entId);
        IPage<FleetExpiredCarInfoListDto> page = carService.getFleetExpiredCarInfoListDto(Page.of(fleetExpiredCarRequestDto.getPageIndex(), fleetExpiredCarRequestDto.getPageSize()), enterprise.getParentLink());
        List<FleetExpiredCarInfoListDto> fleetExpiredCarInfoListDtoList = page.getRecords();
        String currentNowDay = DateTimeUtil.getCurrentNowDay();
        for (FleetExpiredCarInfoListDto fleetExpiredCarInfoListDto : fleetExpiredCarInfoListDtoList) {
            String betweenDay = DateTimeUtil.getBetweenDay(fleetExpiredCarInfoListDto.getCustomExpireTime(), currentNowDay);
            betweenDay = StringUtil.isBlank(betweenDay) ? "0" : betweenDay;
            fleetExpiredCarInfoListDto.setServiceDay(Integer.parseInt(betweenDay));
        }
        FleetExpiredCarInfoDto fleetExpiredCarInfoDto = new FleetExpiredCarInfoDto();
        fleetExpiredCarInfoDto.setExpiredCount(Math.toIntExact(page.getTotal()));
        fleetExpiredCarInfoDto.setExpiredTime(DateTimeUtil.getUTCNowTime());
        fleetExpiredCarInfoDto.setCardList(fleetExpiredCarInfoListDtoList);
        return fleetExpiredCarInfoDto;
    }

    @Override
    public void downloadFleetExpiredCarInfoDto(TokenUser tokenUser, Long entId, Integer exportType, Integer timeZoneSecond, HttpServletResponse response) {
        entId = Objects.isNull(entId) ? tokenUser.getEntId() : entId;
        List<RemoteEnterprise> entList = enterpriseService.queryChildrenByEntId(entId, true).getData();
        Map<Long, String> entMap = entList.stream()
                .collect(Collectors.toMap(RemoteEnterprise::getEntId, RemoteEnterprise::getEntName));
        RemoteEnterpriseBriefInfoDto enterprise = enterpriseService.getEnterpriseById(entId).getData();
        List<FleetDownloadExpiredCarInfoListDto> fleetDownloadExpiredCarInfoListDtos = carService.selectDownloadFleetExpireCarList(enterprise.getParentLink());

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<>();

        List<List<String>> headers = excelHeaderBuilderService.getFleetExpiredCarInfoHeaders(tokenUser);
        List<String> titles = headers.stream()
                .map(org.springframework.util.CollectionUtils::firstElement)
                .collect(Collectors.toList());

        StringBuilder tableHeaders = new StringBuilder();
        tableHeaders.append(titles.get(0)).append("|0,6;")
                .append(titles.get(1)).append("：")
                .append(DateTimeUtil.converUtcLoaclTimeByYmdHm(null, DateTimeUtil.getUTCNowTime(), timeZoneSecond)).append("|0,6;")
                .append(titles.get(2)).append("|0,0#")
                .append(titles.get(3)).append("|1,0#")
                .append(titles.get(4)).append("|2,0#")
                .append(titles.get(5)).append("|3,0#")
                .append(titles.get(6)).append("|4,0#")
                .append(titles.get(7)).append("|5,0#")
                .append(titles.get(8)).append("|6,0#");

        Map<Integer, String> machineTypeMap = machineTypeService.getMachineTypeMapWithName();
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(fleetDownloadExpiredCarInfoListDtos)) {
            int i = 1;
            String currentNowDay = DateTimeUtil.getCurrentNowDay();
            for (FleetDownloadExpiredCarInfoListDto car : fleetDownloadExpiredCarInfoListDtos) {
                String[] paramArray = {i + "", car.getMachineName(), car.getImei(), machineTypeMap.getOrDefault(car.getMachineType(), "")
                        , car.getServiceTime(), DateTimeUtil.getBetweenDay(car.getServiceTime(), currentNowDay), entMap.getOrDefault(car.getEntId(), "")};
                result.add(Arrays.asList(paramArray));
                i++;
            }
        }

        if (FleetExportTypeConstant.PDF_TYPE.equals(exportType)) {
            ExportPDFUtils.exprotPDFByList2(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders.toString(), result, false);
        } else if (FleetExportTypeConstant.Excel_TYPE.equals(exportType)) {
            ExportExcelUtils.exportExcelByList(response, tableHeaders.toString(), DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }
    }
}
