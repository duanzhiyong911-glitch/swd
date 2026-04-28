package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteSupervisorService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorDto;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorQueryDto;
import com.swd.ljdw.commons.constant.CarAlarmConstant;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.CarServiceStateConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.constant.PositionRunStatusConstant;
import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.FicMonitorCarsDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceAddDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceDeleteDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceQueryDto;
import com.swd.ljdw.device.entity.dto.res.FicMonitorCarGroupVo;
import com.swd.ljdw.device.entity.dto.res.FicMonitorCarsVo;
import com.swd.ljdw.device.entity.dto.res.FicMonitorStatusVo;
import com.swd.ljdw.device.entity.dto.res.SearchDistributorDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceAddResDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceOverviewDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.S711LApi.PositionExDataView;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;
import com.swd.ljdw.device.enums.PointTypeEnum;
import com.swd.ljdw.device.mapper.core.SupervisorDeviceRelationDao;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SupervisorDeviceRelationService;
import com.swd.ljdw.device.service.SupervisorDeviceService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.MapUtils;
import com.swd.ljdw.device.util.PositionBusinessUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/6/19
 */
@Slf4j
@Service
public class SupervisorDeviceServiceImpl implements SupervisorDeviceService {

    private static final Integer DEFAULT_GROUP_ID = 0;

    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;

    @Autowired
    private SupervisorDeviceRelationDao supervisorDeviceRelationDao;

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private SupervisorDeviceRelationService supervisorDeviceRelationService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteSupervisorService remoteSupervisorService;
    @Autowired
    private RemoteLanguageTransService remoteLanguageTransService;

    @Override
    public SupervisorDeviceAddResDto bind(TokenUser user, SupervisorDeviceAddDto addDto) {
        addDto.setImeis(addDto.getImeis().stream().map(String::trim).filter(StringUtils::isNotBlank).collect(Collectors.toList()));
        List<CarDto> carDtos = carService.getByImeis(addDto.getImeis(), user);
        if (CollectionUtils.isEmpty(carDtos)) {
            return SupervisorDeviceAddResDto.builder().failedImeis(addDto.getImeis()).build();
        }
        Set<String> belongImeis = carDtos.stream().map(CarDto::getImei).collect(Collectors.toSet());
        // 筛出不属于这个账号的imei
        List<String> failedImeis = addDto.getImeis().stream()
                .filter(v -> !belongImeis.contains(v))
                .distinct()
                .collect(Collectors.toList());
        List<SupervisorDeviceRelation> relations = carDtos.stream()
                .map(v -> SupervisorDeviceRelation.builder()
                        .carId(v.getCarId())
                        .supervisorEmpId(addDto.getSupervisorEmpId())
                        .createEmpId(user.getUserId())
                        .entId(user.getEntId())
                        .imei(v.getImei())
                        .machineName(v.getMachineName())
                        .machineType(v.getMachineType())
                        .build())
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(relations)) {
            supervisorDeviceRelationDao.insertIgnore(relations);
            deleteFicMonitorCache(addDto.getSupervisorEmpId());
        }
        return SupervisorDeviceAddResDto.builder().failedImeis(failedImeis).build();
    }

    @Override
    public void unbind(TokenUser user, SupervisorDeviceDeleteDto deleteDto) {
        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<SupervisorDeviceRelation>();
        queryWrapper.eq("supervisor_emp_id", deleteDto.getSupervisorEmpId());
        if (BooleanUtils.isNotTrue(deleteDto.getIsAll())) {
            List<CarDto> carDtos = carService.getByImeis(deleteDto.getImeis(), user);
            Set<String> belongImeis = carDtos.stream().map(CarDto::getImei).collect(Collectors.toSet());
            queryWrapper.in("imei", belongImeis);
        }
        supervisorDeviceRelationService.remove(queryWrapper);
        deleteFicMonitorCache(deleteDto.getSupervisorEmpId());
    }

    @Override
    public IPage<SupervisorDeviceOverviewDto> supervisorDeviceOverview(SupervisorDeviceQueryDto queryDto, TokenUser user) {
        List<RemoteSupervisorDto> supervisors = getBelongSupervisors(queryDto, user);
        if (CollectionUtils.isEmpty(supervisors)) {
            return new Page<>();
        }

        Page<SupervisorDeviceOverviewDto> page = new Page<>();
        page.setTotal(supervisors.size());
        int fromIndex = queryDto.getOffset();
        int endIndex = Math.min((queryDto.getOffset() + queryDto.getPageSize()), supervisors.size());
        if (fromIndex >= supervisors.size()) {
            return page;
        }

        List<RemoteSupervisorDto> pageSupervisorDtos = supervisors.subList(fromIndex, endIndex);
        List<SupervisorDeviceOverviewDto> overviews = supervisorDeviceRelationService.queryOverview(queryDto, pageSupervisorDtos);
        page.setRecords(overviews);
        return page;
    }

    @Override
    public IPage<SupervisorDeviceDto> queryRelatedDevice(SupervisorDeviceQueryDto queryDto, TokenUser user) {
        List<RemoteSupervisorDto> supervisors = getBelongSupervisors(queryDto, user);
        if (CollectionUtils.isEmpty(supervisors)) {
            return new Page<>();
        }

        List<Long> supervisorEmpIds = supervisors.stream().map(RemoteSupervisorDto::getSupervisorEmpId).collect(Collectors.toList());
        if (!supervisorEmpIds.contains(queryDto.getSupervisorEmpId())) {
            return new Page<>();
        }

        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("supervisor_emp_id", queryDto.getSupervisorEmpId());
        if (StringUtils.isNotBlank(queryDto.getSearchValue())) {
            queryWrapper.apply("(imei like concat('%',{0},'%') or machine_name like concat('%',{1},'%'))", queryDto.getSearchValue(), queryDto.getSearchValue());
        }

        long total = supervisorDeviceRelationService.count(queryWrapper);
        if (total <= 0) {
            return new Page<>();
        }

        queryWrapper.last("limit " + queryDto.getOffset() + "," + queryDto.getPageSize());
        Page<SupervisorDeviceDto> page = new Page<>();
        page.setTotal(total);
        List<SupervisorDeviceDto> records = supervisorDeviceRelationService.list(queryWrapper)
                .stream()
                .map(v -> SupervisorDeviceDto.builder()
                        .machineType(v.getMachineType())
                        .machineName(v.getMachineName())
                        .imei(v.getImei())
                        .supervisorEmpId(v.getSupervisorEmpId().toString())
                        .build())
                .collect(Collectors.toList());
        page.setRecords(records);
        return page;
    }

    @Override
    public IPage<SupervisorDeviceDto> queryUnrelatedDevice(SupervisorDeviceQueryDto queryDto, TokenUser user) {
        List<Long> entIds = remoteEnterpriseService.queryChildrenIdListByEntIdAndSelf(user.getEntId(), true, true).getData();
        List<Long> existCarIds = supervisorDeviceRelationService.list(new QueryWrapper<SupervisorDeviceRelation>()
                        .eq("supervisor_emp_id", queryDto.getSupervisorEmpId())
                        .in("ent_id", entIds)
                ).stream()
                .map(SupervisorDeviceRelation::getCarId)
                .collect(Collectors.toList());

        int total = carService.countByEntIdsAndExcludeCarIds(entIds, existCarIds, queryDto.getSearchValue());
        if (total <= 0) {
            return new Page<>();
        }

        List<CarDto> cars = carService.pageListByEntIdsAndExcludeCarIds(entIds, existCarIds, queryDto.getSearchValue(), queryDto.getOffset(), queryDto.getPageSize());
        Page<SupervisorDeviceDto> page = new Page<>();
        page.setTotal(total);
        page.setRecords(cars.stream().map(SupervisorDeviceDto::convert).collect(Collectors.toList()));
        return page;
    }

    @Override
    public List<String[]> queryExportData(SupervisorDeviceQueryDto queryDto, TokenUser user) {
        List<RemoteSupervisorDto> supervisors = getBelongSupervisors(queryDto, user);
        List<Long> supervisorEmpIds = supervisors.stream().map(RemoteSupervisorDto::getSupervisorEmpId).collect(Collectors.toList());
        if (!supervisorEmpIds.contains(queryDto.getSupervisorEmpId())) {
            return Collections.emptyList();
        }

        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("supervisor_emp_id", queryDto.getSupervisorEmpId());
        if (StringUtils.isNotBlank(queryDto.getSearchValue())) {
            queryWrapper.apply("(imei like concat('%',{0},'%') or machine_name like concat('%',{1},'%'))", queryDto.getSearchValue(), queryDto.getSearchValue());
        }
        Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
        return supervisorDeviceRelationService.list(queryWrapper)
                .stream()
                .map(v -> {
                    String[] str = new String[3];
                    str[0] = v.getMachineName();
                    str[1] = v.getImei();
                    str[2] = machineTypeMap.get(v.getMachineType()).getMachineTypeName();
                    return str;
                })
                .collect(Collectors.toList());
    }

    @Override
    public FicMonitorCarGroupVo getMonitorCarsCountInfo(TokenUser user) {
        String redisVal = redisService.get(RedisConstant.FIC_MONITOR_CAR_STATUS_COUNT + user.getUserId());
        if (StringUtils.isNotBlank(redisVal)) {
            return JSONArray.parseObject(redisVal, FicMonitorCarGroupVo.class);
        }

        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("supervisor_emp_id", user.getUserId());
        List<SupervisorDeviceRelation> deviceRelations = supervisorDeviceRelationService.list(queryWrapper);
        FicMonitorCarGroupVo carGroupVo = statistics(deviceRelations);
        redisService.setNx(RedisConstant.FIC_MONITOR_CAR_STATUS_COUNT + user.getUserId(), JSONArray.toJSONString(carGroupVo), 5, TimeUnit.MINUTES);
        return carGroupVo;
    }

    @Override
    public List<CarDto> searchByNameOrImei(TokenUser user, String searchValue) {
        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(SupervisorDeviceRelation.SUPERVISOR_EMP_ID_COLUMN, user.getUserId());
        queryWrapper.apply("(imei like concat('%',{0},'%') or machine_name like concat('%',{1},'%'))", searchValue, searchValue);
        List<SupervisorDeviceRelation> relations = supervisorDeviceRelationService.list(queryWrapper);
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        List<String> imeis = relations.stream().map(SupervisorDeviceRelation::getImei).collect(Collectors.toList());
        return carService.getByImeis(imeis);
    }

    @Override
    public List<FicMonitorCarsVo> getMonitorCars(FicMonitorCarsDto monitorCarsDto, TokenUser user) {
        Integer mapType = Optional.ofNullable(monitorCarsDto.getMapType()).orElse(MapConstant.MAP_BAIDU);
        Integer centerPointFlag = Optional.ofNullable(monitorCarsDto.getCenterPointFlag()).orElse(YesOrNoConstant.NO);
        // 处理查询车辆信息
        FicMonitorCarsVo queryCarInfoVo = null;
        if (Objects.nonNull(monitorCarsDto.getCarId())) {
            CarDto carDto = carService.getByCarId(monitorCarsDto.getCarId());
            if (Objects.nonNull(carDto)) {
                queryCarInfoVo = BeanUtil.copyToEntity(carDto, FicMonitorCarsVo.class);
                // 更新车辆服务、激活状态
                updateCarStatus(queryCarInfoVo, carDto);
            }
        }
        // 默认限制3000，国内在这儿链路下的限制1000
        int limitSize = 3000;
        // 当用户拥有设备数量超过3000台时，默认分组优先找已激活的
        Integer activeFlag = getActiveFlag(user.getUserId());

        List<FicMonitorCarsVo> monitorCarsVoList = new ArrayList<>();
        String redisCarsVoList = redisService.get(RedisConstant.FIC_MONITOR_CAR_USER + user.getUserId(),
                String.valueOf(DEFAULT_GROUP_ID));
        List<String> imeiList = new ArrayList<>();
        if (StringUtil.isNotBlank(redisCarsVoList)) {
            monitorCarsVoList = JSONArray.parseArray(redisCarsVoList, FicMonitorCarsVo.class);
            imeiList = monitorCarsVoList.stream().map(FicMonitorCarsVo::getImei).collect(Collectors.toList());
        } else {
            List<CarDto> monitorCarList = supervisorDeviceRelationService.getFicMonitorCarsByUserId(user.getUserId(), activeFlag, limitSize);
            for (CarDto car : monitorCarList) {
                FicMonitorCarsVo carsVo = BeanUtil.copyToEntity(car, FicMonitorCarsVo.class);
                imeiList.add(carsVo.getImei());
                // 更新车辆服务、激活状态
                updateCarStatus(carsVo, car);
                monitorCarsVoList.add(carsVo);
            }
            redisService.hSetNxTTL(RedisConstant.FIC_MONITOR_CAR_USER + user.getUserId(), String.valueOf(DEFAULT_GROUP_ID),
                    JSONArray.toJSONString(monitorCarsVoList), 5, TimeUnit.MINUTES);
        }
        // 查询车辆状态
        Map<String, FicMonitorStatusVo> monitorStatusVoMap = getMonitorStatus(imeiList, mapType);
        // 数量限制，并设置车辆状态
        monitorCarsVoList = groupCarsFilterCount(monitorCarsVoList, monitorStatusVoMap, queryCarInfoVo);
        // 排序
        Collections.sort(monitorCarsVoList);
        // 第一次请求，进行中心点筛选
        if (Objects.equals(centerPointFlag, YesOrNoConstant.YES)) {
            processCenterPoint(monitorCarsVoList);
        }

        return monitorCarsVoList;
    }

    @Override
    public List<CarDto> getCarList(CarUserDTO carUserDTO, TokenUser user) {
        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(SupervisorDeviceRelation.SUPERVISOR_EMP_ID_COLUMN, user.getUserId());
        queryWrapper.eq("car_id", carUserDTO.getCarId());
        List<SupervisorDeviceRelation> relations = supervisorDeviceRelationService.list(queryWrapper);
        List<String> imeis = relations.stream().map(SupervisorDeviceRelation::getImei).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(imeis)) {
            return Collections.emptyList();
        }
        return carService.getByImeis(imeis);
    }

    @Override
    public String getExportHeader(String lang) {
        List<Integer> transCodes = Lists.newArrayList(
                TabelHeadersTranscodeConstant.DEVICE_NAME,
                TabelHeadersTranscodeConstant.IMEI,
                TabelHeadersTranscodeConstant.MACHINE_TYPE
        );
        List<LanguageTransVo> transVos = remoteLanguageTransService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder().codes(transCodes).build()).getData();
        Map<Integer, String> code2Trans = transVos.stream().collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
        return transCodes.stream().map(code2Trans::get).collect(Collectors.joining("#"));
    }

    @Override
    public JsonResult<List<SearchDistributorDevicePageResDto>> searchSupervisorDevicePage(TokenUser tokenUser, SearchDistributorDevicePageReqDto reqDto) {
        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(SupervisorDeviceRelation.SUPERVISOR_EMP_ID_COLUMN, tokenUser.getUserId());
        long count = supervisorDeviceRelationService.count(queryWrapper);
        if (count <= 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        queryWrapper.last("limit " + reqDto.getOffset() + "," + reqDto.getPageSize());
        List<SupervisorDeviceRelation> relations = supervisorDeviceRelationService.list(queryWrapper);
        if (CollectionUtils.isEmpty(relations)) {
            return JsonResponseUtil.succ(Collections.emptyList(), (int) count, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        List<CarDto> carDtos = carService.getByImeis(relations.stream().map(SupervisorDeviceRelation::getImei).collect(Collectors.toList()));
        return JsonResponseUtil.succ(BeanUtil.copyToList(carDtos, SearchDistributorDevicePageResDto.class), (int) count, reqDto.getPageIndex(), reqDto.getPageSize());
    }

    private void deleteFicMonitorCache(Long userId) {
        redisService.del(RedisConstant.FIC_MONITOR_CAR_USER + userId);
        redisService.del(RedisConstant.FIC_MONITOR_CAR_STATUS_COUNT + userId);
        redisService.del(RedisConstant.FIC_MONITOR_CARS_COUNT + userId);
        // 记录删除缓存信息的日志
        log.info("删除虚拟账号：{}，缓存数据", userId);
    }

    /**
     * 中心点判断
     */
    private void processCenterPoint(List<FicMonitorCarsVo> monitorCarsVoList) {
        if (CollUtil.isEmpty(monitorCarsVoList)) {
            return;
        }
        List<FicMonitorStatusVo> statusVoList = new ArrayList<>();
        for (FicMonitorCarsVo carsVo : monitorCarsVoList) {
            FicMonitorStatusVo statusVo = carsVo.getCarStatus();
            if (Objects.isNull(statusVo)) {
                continue;
            }
            if (!Objects.equals(statusVo.getLon(), 0.0D) || !Objects.equals(statusVo.getLat(), 0.0D)) {
                statusVoList.add(statusVo);
            }
        }
        // 筛选出离中心点最近的80%点
        int total = statusVoList.size();
        double centerX = 0.0;
        double centerY = 0.0;

        // 计算中心坐标
        for (FicMonitorStatusVo statusVo : statusVoList) {
            centerX += statusVo.getLon();
            centerY += statusVo.getLat();
        }
        centerX /= total;
        centerY /= total;

        // 计算每个位置到中心点的距离
        for (FicMonitorStatusVo statusVo : statusVoList) {
            double distance = MapUtils.GetDistance(statusVo.getLon(), statusVo.getLat(), centerX, centerY);
            statusVo.setDistance(distance);
        }

        // 根据距离排序
        Collections.sort(statusVoList, (o1, o2) -> o2.getDistance() - o1.getDistance() > 0 ? -1 : 1);
        // 找到距离最近的80%位置
        int closest80PercentIndex = (int) (total * 0.8);
        closest80PercentIndex = (closest80PercentIndex == 0 && total == 1) ? total : closest80PercentIndex;
        // 检查最近的80%位置的状态
        for (int i = 0; i < closest80PercentIndex; i++) {
            FicMonitorStatusVo statusVo = statusVoList.get(i);
            statusVo.setShow(YesOrNoConstant.YES);
        }
    }

    /**
     * 对分组的全量数据进行过滤，在线离线各200，未用100
     */
    private List<FicMonitorCarsVo> groupCarsFilterCount(List<FicMonitorCarsVo> monitorCarsVoList,
                                                        Map<String, FicMonitorStatusVo> monitorStatusVoMap, FicMonitorCarsVo retainCarsVo) {
        List<FicMonitorCarsVo> filterCars = new ArrayList<>();
        //在线最多450条、离线最多450条，未用最多100条
        Set<FicMonitorCarsVo> notActiveCars = new HashSet<>(100);
        Set<FicMonitorCarsVo> onlineCars = new HashSet<>(450);
        Set<FicMonitorCarsVo> offlineCars = new HashSet<>(450);

        boolean isMax = monitorCarsVoList.size() > CarConstant.CAR_MONITOR_MAX;
        for (FicMonitorCarsVo carsVo : monitorCarsVoList) {
            //未激活
            if (Objects.equals(carsVo.getActive(), YesOrNoConstant.NO)) {
                if (isMax && notActiveCars.size() >= 100) {
                    continue;
                }
                notActiveCars.add(carsVo);
            } else {
                FicMonitorStatusVo statusVo = monitorStatusVoMap.get(carsVo.getImei());
                if (Objects.nonNull(statusVo)) {
                    carsVo.setCarStatus(statusVo);
                    if (Objects.equals(statusVo.getOnline(), YesOrNoConstant.YES)) {
                        if (isMax && onlineCars.size() >= 450) {
                            continue;
                        }
                        onlineCars.add(carsVo);
                    } else {
                        if (isMax && offlineCars.size() >= 450) {
                            continue;
                        }
                        offlineCars.add(carsVo);
                    }
                }
            }
            int totalSize = notActiveCars.size() + onlineCars.size() + offlineCars.size();
            if (totalSize >= 1000) {
                break;
            }

        }
        filterCars.addAll(notActiveCars);
        filterCars.addAll(onlineCars);
        filterCars.addAll(offlineCars);
        if (retainCarsVo != null && !filterCars.contains(retainCarsVo)) {
            FicMonitorStatusVo monitorStatusVo = monitorStatusVoMap.get(retainCarsVo.getImei());
            retainCarsVo.setCarStatus(monitorStatusVo);
            filterCars.add(retainCarsVo);
        }
        return filterCars;
    }

    private Map<String, FicMonitorStatusVo> getMonitorStatus(List<String> imeiList, Integer mapType) {
        Map<String, FicMonitorStatusVo> monitorStatusVoMap = new HashMap<>();

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);

        List<List<String>> lists = ListUtils.subList(imeiList, 100);
        for (List<String> sub : lists) {
            CompletableFuture<Map<String, FicMonitorStatusVo>> completableFuture = CompletableFuture.supplyAsync(() ->
                    processPositionStatus(sub, fieldList, mapType), monitorThreadPool
            );
            try {
                monitorStatusVoMap.putAll(completableFuture.get());
            } catch (ExecutionException | InterruptedException e) {
                LogUtil.error("多线程处理{}批次状态异常", sub, e);
            }
        }
        return monitorStatusVoMap;
    }

    private Map<String, FicMonitorStatusVo> processPositionStatus(List<String> imeiList, List<String> fieldList, Integer mapType) {
        Map<String, FicMonitorStatusVo> monitorStatusVoMap = new HashMap<>();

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
//				LogUtil.warn("redis有定位，无心跳，异常数据，imei=" + imei);
                continue;
            }

            FicMonitorStatusVo statusVo = new FicMonitorStatusVo();
            statusVo.setOnline(0);
            // 心跳时间
            long heartTime = Long.parseLong(heartTimeString);
            int machineType = 0;
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                String[] field = typeString.split(",");
                if (field.length == 2) {
                    wireless = Integer.parseInt(field[1]) == 1;
                    machineType = Integer.parseInt(field[0]);
                }
            }
            Integer online;
            /**无线设备就是30分钟，有线设备就是10分钟*/
            if (wireless) {
                online = (Math.abs(System.currentTimeMillis() - heartTime)) < 1800000 ? YesOrNoConstant.YES : YesOrNoConstant.NO;
            } else {
                online = (Math.abs(System.currentTimeMillis() - heartTime)) < 600000 ? YesOrNoConstant.YES : YesOrNoConstant.NO;
            }
            if (StringUtil.isNotBlank(onlineString)) {
                online = Integer.valueOf(onlineString);
            } else {
                LogUtil.warn("redis车辆无在线状态，imei=" + imei + "心跳时间=" + DateTimeUtil.getNowTime(heartTime));
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = getOfflineAlarmSwitchValue(carAlarmSwitchesString);
            if (offLineSwitchValue > 0) {
                online = (Math.abs(System.currentTimeMillis() - heartTime)) < offLineSwitchValue * 60000L ? YesOrNoConstant.YES : YesOrNoConstant.NO;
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
                LogUtil.warn("redis查询定位数据异常，imei=" + imei);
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
            if (speed > 120) {
                runStatus = PositionRunStatusConstant.OVER_SPEED;
            }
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
                boolean idleOpen = false;
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                if (StringUtil.isNotEmpty(alarmSwitchStr)) {
                    List<CarAlarmSwitch> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
                    for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                        if (carAlarmSwitch.getType().equals(CarAlarmConstant.CAR_IDLE_SHOW_OPEN)) {
                            idleOpen = carAlarmSwitch.getIsOpen();
                        }
                    }
                }
                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if (idleOpen
                        && "1".equals(accArray[1])
                        && statusVo.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                    long idleTime = DateTimeUtil.StringToNumber(accArray[0]) < staticTime ? staticTime : DateTimeUtil.StringToNumber(accArray[0]);
                    //怠速超过3分钟才算
                    if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                        exData += ";idleTime=" + idleTime;
                        runStatus = PositionRunStatusConstant.IDLE;
                    }
                }
            } else if (StringUtil.isBlank(accChange)) {
                statusVo.setAccStatus(-1);
                if (exData != null && !Objects.equals(machineType, MachineTypeID.S312L)) {
                    //FIXME 不知道什么时候的硬编码，去除掉s=0和s=1
                    exData = exData.replaceAll("[;]s=0|^s=0", "").replaceAll("[;]s=1|^s=1", "");
                }
            }
            statusVo.setRunStatus(runStatus);
            statusVo.setExData(exData);

            /**OBD2型号字段特殊处理*/
            if (MachineTypeID.OBD2MachineIds.contains(machineType)) {
                PositionExDataView dataView = ExDataUtil.autoParseToBean(position, PositionExDataView.class, false);
                if (Objects.nonNull(dataView)) {
                    // 设置S711L总里程和总里程类型
                    if (StringUtil.isNotBlank(dataView.getMeterMileage())) {
                        statusVo.setTotalMileageMeter(Long.parseLong(dataView.getMeterMileage()));
                        statusVo.setTotalMileage(Long.parseLong(dataView.getMeterMileage()) / 1000D);
                        statusVo.setTotalMileageType(1);
                    } else if (StringUtil.isNotBlank(dataView.getSpeedMileage())) {
                        statusVo.setTotalMileageMeter(Long.parseLong(dataView.getSpeedMileage()));
                        statusVo.setTotalMileage(Long.parseLong(dataView.getSpeedMileage()) / 1000D);
                        statusVo.setTotalMileageType(2);
                    } else if (StringUtil.isNotBlank(dataView.getGpsMileage())) {
                        statusVo.setTotalMileageMeter(Long.parseLong(dataView.getGpsMileage()));
                        statusVo.setTotalMileage(Long.parseLong(dataView.getGpsMileage()) / 1000D);
                        statusVo.setTotalMileageType(3);
                    }
                }
            }
            monitorStatusVoMap.put(imei, statusVo);
        }
        return monitorStatusVoMap;
    }

    private int getOfflineAlarmSwitchValue(String carAlarmSwitches) {
        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if (StringUtil.isNotBlank(carAlarmSwitches)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carAlarmSwitches, CarAlarmSwitch.class);
            //用户自定义值
            for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitchList) {
                if (Objects.equals(CarAlarmConstant.CAR_OFFLINE_SWITCH, carAlarmSwitch.getType())
                        && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())) {
                    return Integer.parseInt(carAlarmSwitch.getValue());
                }
            }
        }
        return 0;
    }

    private Integer getActiveFlag(Long userFicId) {
        // 默认激活标志为否
        Integer activeFlag = YesOrNoConstant.NO;
        // 从Redis中获取用户设备数量字符串
        String machineCountStr = redisService.get(RedisConstant.FIC_MONITOR_CARS_COUNT + userFicId);
        // 如果设备数量字符串不为空
        if (StringUtil.isNotBlank(machineCountStr)) {
            // 转换为Long类型
            Long machineCount = Long.valueOf(machineCountStr);
            // 如果设备数量超过3000台，激活标志设为是
            if (machineCount > 3000) {
                activeFlag = YesOrNoConstant.YES;
            }
        } else {
            // 创建查询条件构造器
            QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
            // 设定查询条件为用户FicID等于参数值
            queryWrapper.eq(SupervisorDeviceRelation.SUPERVISOR_EMP_ID_COLUMN, userFicId);  // 设定查询条件
            // 查询符合条件的数据条数
            long machineCount = supervisorDeviceRelationService.count(queryWrapper);
            // 将设备数量字符串存入Redis，有效期为5分钟
            redisService.setNx(RedisConstant.FIC_MONITOR_CARS_COUNT + userFicId.toString(), String.valueOf(machineCount), 5, TimeUnit.MINUTES);
        }
        // 返回激活标志
        return activeFlag;
    }

    private void updateCarStatus(FicMonitorCarsVo monitorCarsVo, CarDto monitorCar) {
        // 更新车辆激活状态
        monitorCarsVo.setActive(Objects.nonNull(monitorCar.getActiveTime()) ? YesOrNoConstant.YES : YesOrNoConstant.NO);
        // 更新车辆服务状态、计算过期天数
        String nowTime = DateTimeUtil.getNowTime();
        Integer serviceState = monitorCar.getServiceState();
        String serviceTime = monitorCar.getServiceTime();
        long betweenDay = Math.abs(DateTimeUtil.diffDays(nowTime, serviceTime));
        if (!Objects.equals(serviceState, CarServiceStateConstant.NORMAL)) {
            // serviceState为1/2时，0<天数差≤7天更新为缓冲期，天数差>7更新为已过期
            if (betweenDay > PlatformConstant.EXPIRE_DELAY_DAYS) {
                monitorCarsVo.setServiceState(CarServiceStateConstant.EXPIRED);
            } else if (betweenDay > 0) {
                monitorCarsVo.setServiceState(CarServiceStateConstant.BUFFER_PERIOD);
            }
            monitorCarsVo.setExpireDay((int) betweenDay);
        } else {
            // serviceState为0时，0<=天数差<15为即将到期
            if (betweenDay >= 0 && betweenDay < 15) {
                monitorCarsVo.setServiceState(CarServiceStateConstant.DUE);
                monitorCarsVo.setExpireDay((int) betweenDay);
            }
        }
    }

    private FicMonitorCarGroupVo statistics(List<SupervisorDeviceRelation> deviceRelations) {
        int onlineCount = 0;//在线数量
        int offlineCount = 0;//离线数量
        int notActiveCount = 0;//未激活数量

        List<String> imeiList = deviceRelations.stream().map(SupervisorDeviceRelation::getImei).collect(Collectors.toList());
        List<String> hashIds = imeiList.stream().map(RedisUtil::getTerHashId).collect(Collectors.toList());
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (String imei : imeiList) {
            Map<String, String> redisFieldValue = result.get(RedisUtil.getTerHashId(imei));
            if (Objects.isNull(redisFieldValue)) {
                notActiveCount++;
                continue;
            }
            String heartTimeString = redisFieldValue.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            if (StringUtils.isBlank(heartTimeString)) {
                notActiveCount++;
                continue;
            }
            String typeString = redisFieldValue.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = redisFieldValue.get(RedisConstant.REDIS_TER_ONLINE);
            String carAlarmSwitchesString = redisFieldValue.get(RedisConstant.REDIS_TER_ALARM);
            // 默认是有线
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
            }
            // 心跳时间
            long heartTime = Long.parseLong(heartTimeString);
            // 根据心跳包判断在线/离线：无线设备30分钟，有线设备10分钟
            int online = wireless?CarUtils.getWirelessOnlineStatus(heartTime):CarUtils.getWireOnlineStatus(heartTime);
            if (StringUtil.isNotBlank(onlineString)) {
                online = Integer.parseInt(onlineString);
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = carStatusService.getOfflineAlarmSwitchValue(carAlarmSwitchesString);
            if (offLineSwitchValue > 0) {
                online = CarUtils.getCustomOnlineStatus(heartTime, offLineSwitchValue);
            }
            if (online == 1) {
                onlineCount++;
            } else {
                offlineCount++;
            }
        }

        FicMonitorCarGroupVo carGroupVo = new FicMonitorCarGroupVo();
        carGroupVo.setOnlineCount(onlineCount);//设备在线数量
        carGroupVo.setOfflineCount(offlineCount);//设备离线数量
        carGroupVo.setNotActiveCount(notActiveCount);//设备未激活数量
        carGroupVo.setAllCount(imeiList.size());//设置总数量,应等于用户下所持有的设备总数
        return carGroupVo;
    }

    /**
     * 查询属于该用户的监管员账号（包含下级）
     */
    private List<RemoteSupervisorDto> getBelongSupervisors(SupervisorDeviceQueryDto queryDto, TokenUser user) {
        return remoteSupervisorService.querySupervisorFeign(
                        RemoteSupervisorQueryDto.builder()
                                .entId(user.getEntId())
                                .deptId(queryDto.getTargetDeptId())
                                .supervisorEmpId(queryDto.getSupervisorEmpId())
                                .build())
                .getData();
    }
}
