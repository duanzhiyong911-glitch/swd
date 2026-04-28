package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.mid.PathPlanAlarmSwitchRedisDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchAddOrUpdateDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.alarm.entity.po.CarPathPlanAlarmSwitchRelation;
import com.swd.ljdw.alarm.entity.po.PathPlan;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.alarm.mapper.core.CarPathPlanAlarmSwitchRelationMapper;
import com.swd.ljdw.alarm.mapper.core.PathPlanAlarmSwitchMapper;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.CarPathPlanAlarmSwitchService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.PathPlanService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.api.pojo.alarm.CarBusinessPathPlanVo;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CarPathPlanAlarmSwitchServiceImpl implements CarPathPlanAlarmSwitchService {

    @Autowired
    private PathPlanAlarmSwitchMapper pathPlanAlarmSwitchMapper;
    @Autowired
    private CarPathPlanAlarmSwitchRelationMapper carPathPlanAlarmSwitchRelationMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    @Lazy
    private PathPlanService pathPlanService;
    @Autowired
    private AuthService authService;
    @Autowired
    private DeviceService deviceService;

    @Override
    public List<PathPlanAlarmSwitch> queryByPathPlanIds(List<Long> pathPlanIds, Long userId){
        Assert.notNull(pathPlanIds, DetailedErrorType.PARAM_IS_NULL);
        if(CollectionUtils.isEmpty(pathPlanIds)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        return pathPlanAlarmSwitchMapper.queryByPathPlanIds(pathPlanIds, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPathPlanId(Long pathPlanId, Long userId) {
        Assert.notNull(pathPlanId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);

        List<PathPlanAlarmSwitch> alarmSwitches = pathPlanAlarmSwitchMapper.queryByPathPlanId(pathPlanId, userId);
        for (PathPlanAlarmSwitch alarmSwitch : alarmSwitches) {
            deleteById(alarmSwitch.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);

        List<CarPathPlanAlarmSwitchRelation> cars = carPathPlanAlarmSwitchRelationMapper.findByPathPlanAlarmSwitchId(id);
        List<String> carIds = cars.stream().map(v -> v.getCarId().toString()).collect(Collectors.toList());

        pathPlanAlarmSwitchMapper.deleteById(id);
        carPathPlanAlarmSwitchRelationMapper.deleteByPathPlanAlarmSwitchId(id);

        // redis删除
        // 删除路线告警
        redisUtils.hmdel(RedisConstant.PATH_PLAN_ALARM, id.toString());
        // 删除绑定该路线的车辆
        if(!CollectionUtils.isEmpty(carIds)){
            redisUtils.hmdel(
                    carIds.stream().map(v -> RedisConstant.CAR_PATH_PLAN_ALARM+v).collect(Collectors.toList()),
                    Arrays.asList(id.toString())
            );
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<Long> ids) {
        if(CollectionUtils.isEmpty(ids)){
            return;
        }
        // 所有车辆告警
        List<CarPathPlanAlarmSwitchRelation> cars = carPathPlanAlarmSwitchRelationMapper.findAllByPathPlanAlarmSwitchIds(ids);
        List<String> carIds = cars.stream().map(v -> v.getCarId().toString()).collect(Collectors.toList());
        // 删除路线告警数据
        pathPlanAlarmSwitchMapper.deleteByIds(ids);
        // 删除路线告警车辆关联数据
        carPathPlanAlarmSwitchRelationMapper.deleteByPathPlanAlarmSwitchIds(ids);

        // redis删除
        // 删除路线告警
        List<String> idStrList = ids.stream().map(Objects::toString).collect(Collectors.toList());
        redisUtils.hmdel(RedisConstant.PATH_PLAN_ALARM, idStrList.toArray());
        // 删除绑定该路线的车辆
        if(!CollectionUtils.isEmpty(carIds)){
            redisUtils.hmdel(
                    carIds.stream().map(v -> RedisConstant.CAR_PATH_PLAN_ALARM+v).collect(Collectors.toList()),
                    idStrList
            );
        }
    }


    @Override
    public IPage<CarPathPlanAlarmVo> queryList(CarPathPlanAlarmSwitchQueryDto dto) {
        Page<CarPathPlanAlarmVo> page = Page.of(PageUtils.toCurrentPage(dto.getOffset(), dto.getPageSize()), dto.getPageSize());
        IPage<CarPathPlanAlarmVo> carPathPlanAlarmVoPage;
        List<CarPathPlanAlarmVo> records;
        if (Objects.isNull(dto.getCarId())) {
            carPathPlanAlarmVoPage = pathPlanAlarmSwitchMapper.queryNoCarIdByPage(page, dto);
            records = carPathPlanAlarmVoPage.getRecords();
            if (CollectionUtils.isEmpty(records)) {
                return carPathPlanAlarmVoPage;
            }
            // 获取告警关联车辆
            List<Long> idList = records.stream()
                    .map(CarPathPlanAlarmVo::getId)
                    .collect(Collectors.toList());
            List<CarPathPlanAlarmSwitchRelation> carPathPlanAlarmSwitchRelationList = carPathPlanAlarmSwitchRelationMapper.findAllByPathPlanAlarmSwitchIds(idList);
            populateCarInfo(records, carPathPlanAlarmSwitchRelationList);
        } else {
            carPathPlanAlarmVoPage = pathPlanAlarmSwitchMapper.queryHaveCarIdByPage(page, dto);
            records = carPathPlanAlarmVoPage.getRecords();
            if (CollectionUtils.isEmpty(records)) {
                return carPathPlanAlarmVoPage;
            }
            // 设置车辆名称
            List<CarBusinessPathPlanVo> cars = deviceService.getCarBusinessPathPlanByCarIds(Collections.singletonList(dto.getCarId()));
            for (CarPathPlanAlarmVo carPathPlanAlarmVo : records) {
                carPathPlanAlarmVo.setCars(cars);
            }
        }
        return carPathPlanAlarmVoPage;
    }


    /**
     * 填充车辆信息
     */
    private void populateCarInfo(List<CarPathPlanAlarmVo> data, List<CarPathPlanAlarmSwitchRelation> carPathPlanAlarmSwitchRelationList) {
        // key: pathPlanAlarmSwitch id
        // value: carId集合
        Map<Long, List<Long>> alarmSwitchMap = new HashMap<>();
        Long id;
        for (CarPathPlanAlarmSwitchRelation carPathPlanAlarmSwitchRelation : carPathPlanAlarmSwitchRelationList) {
            id = carPathPlanAlarmSwitchRelation.getPathPlanAlarmSwitchId();
            List<Long> carIds = alarmSwitchMap.get(id);
            if (carIds == null) {
                carIds = new ArrayList<>();
                alarmSwitchMap.put(id, carIds);
            }
            carIds.add(carPathPlanAlarmSwitchRelation.getCarId());
        }

        // 根据carId获取车辆信息
        List<Long> allCarIds = carPathPlanAlarmSwitchRelationList.stream().map(CarPathPlanAlarmSwitchRelation::getCarId).distinct().collect(Collectors.toList());
        List<CarBusinessPathPlanVo> allCars = deviceService.getCarBusinessPathPlanByCarIds(allCarIds);
        Map<Long, CarBusinessPathPlanVo> carIdMap = allCars.stream().collect(Collectors.toMap(CarBusinessPathPlanVo::getCarId, v -> v));

        // 根据 alarmSwitchMap、carIdMachineNameMap 查找对应的machineName
        List<Long> carIds;
        List<CarBusinessPathPlanVo> cars;
        for (CarPathPlanAlarmVo vo : data) {
            cars = new ArrayList<>();
            carIds = alarmSwitchMap.get(vo.getId());
            for (Long carId : carIds) {
                cars.add(carIdMap.get(carId));
            }
            vo.setCars(cars);
        }
    }

    @Override
    public CarPathPlanAlarmVo query(Long id) {
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);
        CarPathPlanAlarmVo vo = pathPlanAlarmSwitchMapper.queryPathPlanAndAlarmById(id);
        if(vo == null){
            return null;
        }
        List<CarPathPlanAlarmSwitchRelation> carAlarmSwitchList = carPathPlanAlarmSwitchRelationMapper.findByPathPlanAlarmSwitchId(vo.getId());
        List<Long> carIds = carAlarmSwitchList.stream().map(CarPathPlanAlarmSwitchRelation::getCarId).collect(Collectors.toList());
        List<CarBusinessPathPlanVo> cars = deviceService.getCarBusinessPathPlanByCarIds(carIds);
        vo.setCars(cars);
        return vo;
    }

    @Override
    public Map<Long, CarPathPlanAlarmVo> queryIds(List<Long> ids) {
        Assert.notEmptyCollect(ids, DetailedErrorType.PARAM_IS_NULL);
        List<CarPathPlanAlarmVo> vos = pathPlanAlarmSwitchMapper.queryPathPlanAndAlarmByIds(ids);
        if(CollectionUtils.isEmpty(vos)){
            return Collections.EMPTY_MAP;
        }
        Map<Long, CarPathPlanAlarmVo> voMap = vos.stream()
                .collect(Collectors.toMap(CarPathPlanAlarmVo::getId, Function.identity()));
        List<Long> voIds = vos.stream().map(CarPathPlanAlarmVo::getId).collect(Collectors.toList());
        List<CarPathPlanAlarmSwitchRelation> carAlarmSwitchList = carPathPlanAlarmSwitchRelationMapper.findAllByPathPlanAlarmSwitchIds(voIds);

        Map<Long, List<Long>> groupedMap = carAlarmSwitchList.stream()
                .collect(Collectors.groupingBy(
                        CarPathPlanAlarmSwitchRelation::getPathPlanAlarmSwitchId,
                        Collectors.mapping(CarPathPlanAlarmSwitchRelation::getCarId, Collectors.toList())
                ));

        List<Long> carIds = carAlarmSwitchList.stream().map(CarPathPlanAlarmSwitchRelation::getCarId).collect(Collectors.toList());
        List<CarBusinessPathPlanVo> cars = deviceService.getCarBusinessPathPlanByCarIds(carIds);
        for (Map.Entry<Long, CarPathPlanAlarmVo> entry : voMap.entrySet()) {
            Long key = entry.getKey();
            CarPathPlanAlarmVo value = entry.getValue();
            List<Long> carIdList = groupedMap.get(key);
            List<CarBusinessPathPlanVo> collect = cars.stream().filter(car->carIdList.contains(car.getCarId())).collect(Collectors.toList());
            value.setCars(collect);
        }
        return voMap;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(CarPathPlanAlarmSwitchAddOrUpdateDto dto, boolean update, TokenUser user) {
        /** 一、 校验参数 */
        dto.checkParam();
        if(update){
            Assert.notNull(dto.getId(), DetailedErrorType.PARAM_IS_NULL);
        }
        if (CollectionUtils.isEmpty(dto.getCarIds())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        PathPlan pathPlan = pathPlanService.queryById(dto.getPathPlanId());
        if(pathPlan == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        /** 二、属性赋予默认值 */
        if (dto.getMainSwitch() == null) {
            dto.setMainSwitch(1);
        }
        if (dto.getOverSpeedOpen() == null) {
            dto.setOverSpeedOpen(0);
        }
        
        // 米转公里
        if (dto.getOverSpeedThreshold() != null) {
            dto.setOverSpeedThreshold(dto.getOverSpeedThreshold() / 1000);
        }
        
        /* 三、更新或添加路线告警 */
        addOrUpdate(dto, update, user, pathPlan);
    }



    /**
     * 更新路线告警
     * @param dto 更新或添加的对象
     * @param update 是否更新
     * @param user
     * @param pathPlan 绑定的路线
     * */
    private void addOrUpdate(CarPathPlanAlarmSwitchAddOrUpdateDto dto, boolean update,
                             TokenUser user, PathPlan pathPlan){
        if(!update){
            /** 添加路线告警数据  */
            PathPlanAlarmSwitch pathPlanAlarmSwitch = BeanUtil.copyProperties(dto, PathPlanAlarmSwitch.class);
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            pathPlanAlarmSwitch.setObjectId(objectDto.getObjectId());
            pathPlanAlarmSwitch.setObjectType(objectDto.getObjectType());
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            pathPlanAlarmSwitch.setCreateTime(utcNowTime);
            pathPlanAlarmSwitch.setUpdateTime(utcNowTime);

            // 保存报警设置
            pathPlanAlarmSwitchMapper.insert(pathPlanAlarmSwitch);
            Long pathPlanAlarmSwitchId = pathPlanAlarmSwitch.getId();

            // 保存车辆报警映射关系
            carPathPlanAlarmSwitchRelationMapper.insertBatch(pathPlanAlarmSwitchId, dto.getCarIds());

            /** 缓存到Redis */
            // 报警线路、开关信息
            PathPlanAlarmSwitchRedisDto redisVo = BeanUtil.copyProperties(pathPlanAlarmSwitch, PathPlanAlarmSwitchRedisDto.class);
            redisVo.setId(pathPlanAlarmSwitchId);
            redisVo.setPoints(pathPlan.getPoints());
            redisUtils.hset(RedisConstant.PATH_PLAN_ALARM, pathPlanAlarmSwitchId.toString(), JacksonUtils.getBeanToJson(redisVo));
            // 线路告警与车辆关联关系
            Map<String, String> keyValues = new HashMap<>();
            keyValues.put(pathPlanAlarmSwitchId.toString(), "");
            redisUtils.hmset(
                    dto.getCarIds().stream().map(v -> RedisConstant.CAR_PATH_PLAN_ALARM+v).collect(Collectors.toList()),
                    keyValues
            );
        }else {
            /** 数据更新 */
            PathPlanAlarmSwitch pathPlanAlarmSwitch = pathPlanAlarmSwitchMapper.queryById(dto.getId());
            if(pathPlanAlarmSwitch == null){
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            pathPlanAlarmSwitch.setUpdateTime(utcNowTime);
            BeanUtil.copyProperties(dto, pathPlanAlarmSwitch);
            pathPlanAlarmSwitchMapper.update(pathPlanAlarmSwitch);

            // 更新关联车辆
            List<CarPathPlanAlarmSwitchRelation> cars = carPathPlanAlarmSwitchRelationMapper.findByPathPlanAlarmSwitchId(dto.getId());
            List<Long> existCarIds = cars.stream().map(CarPathPlanAlarmSwitchRelation::getCarId).distinct().collect(Collectors.toList());

            List<Long> saveCarIds = new ArrayList<>(dto.getCarIds());
            saveCarIds.removeAll(existCarIds);
            if(!saveCarIds.isEmpty()){
                carPathPlanAlarmSwitchRelationMapper.insertBatch(dto.getId(), saveCarIds);
            }

            List<Long> deleteCarIds = new ArrayList<>(existCarIds);
            deleteCarIds.removeAll(dto.getCarIds());
            if(!deleteCarIds.isEmpty()){
                carPathPlanAlarmSwitchRelationMapper.deleteBatch(dto.getId(), deleteCarIds);
            }

            // 更新告警开关信息和保存映射关系
            PathPlanAlarmSwitchRedisDto redisVo = BeanUtil.copyProperties(pathPlanAlarmSwitch, PathPlanAlarmSwitchRedisDto.class);
            redisVo.setPoints(pathPlan.getPoints());
            redisUtils.hset(RedisConstant.PATH_PLAN_ALARM, redisVo.getId().toString(), JacksonUtils.getBeanToJson(redisVo));
            if(!saveCarIds.isEmpty()) {
                Map<String, String> keyValues = new HashMap<>();
                keyValues.put(redisVo.getId().toString(), "");
                redisUtils.hmset(
                        saveCarIds.stream().map(v -> RedisConstant.CAR_PATH_PLAN_ALARM + v).collect(Collectors.toList()),
                        keyValues
                );
            }

            if(!deleteCarIds.isEmpty()){
                List<String> delField = Collections.singletonList(redisVo.getId().toString());
                redisUtils.hmdel(
                        deleteCarIds.stream().map(v -> RedisConstant.CAR_PATH_PLAN_ALARM+v).collect(Collectors.toList()),
                        delField
                );
            }

        }
    }

}
