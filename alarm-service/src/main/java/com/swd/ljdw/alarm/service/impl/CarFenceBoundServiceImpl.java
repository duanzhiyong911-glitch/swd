package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.alarm.convertor.CarFenceConvertor;
import com.swd.ljdw.alarm.convertor.TreeCarConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.entity.dto.req.GroupFenceBoundDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import com.swd.ljdw.alarm.feign.DepartmentService;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.CarFenceBoundMapper;
import com.swd.ljdw.alarm.mapper.core.CarFenceMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Service
public class CarFenceBoundServiceImpl implements CarFenceBoundService {
    @Autowired
    private CarFenceBoundMapper carFenceBoundMapper;
    @Autowired
    private CarFenceMapper carFenceMapper;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private UserService userService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private UserCustomeService userCustomeService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteDeviceService remoteDeviceService;


    @Override
    public List<CarFenceSta> groupByCarFenceId(List<Long> carFenceIds) {
        Map<String,Object> params=new HashMap<>();
        params.put("carFenceIds", StringUtil.getLongListString(carFenceIds));
        return carFenceBoundMapper.groupByCarFenceId(params);
    }

    @Override
    public List<CarFenceBound> getByCarId(Long carId) {
        return carFenceBoundMapper.getByCarId(carId);
    }

    @Override
    public IPage<CarFenceVo> queryCarFencePage(Page<CarFenceBound> page, Long carId, Integer mapType) {
        IPage<CarFenceBound> carFenceBoundPage = carFenceBoundMapper.queryBoundPageByCarId(page, carId);
        IPage<Long> carFenceIdPage = carFenceBoundPage.convert(CarFenceBound::getCarFenceId);
        List<Long> carFenceIdList = carFenceIdPage.getRecords();
        List<CarFence> carFenceList = Collections.emptyList();
        if (!CollectionUtils.isEmpty(carFenceIdList)) {
            carFenceList = carFenceService.getByIds(carFenceIdList);
        }
        List<CarFenceVo> carFenceVoList = carFenceList.stream()
                .peek(carFence -> calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, mapType))
                .map(CarFenceConvertor.INSTANCE::toVo)
                .collect(Collectors.toList());
        return carFenceIdPage.convert(id -> (CarFenceVo) null)
                .setRecords(carFenceVoList);
    }

    @Override
    public List<CarFenceBound> getByCarFenceId(Long carFenceId) {
        return carFenceBoundMapper.getByCarFenceId(carFenceId);
    }

    @Override
    public CarFenceBound getByCarFenceIdAndCarId(Long carFenceId, Long carId) {
        Map<String,Object> params=new HashMap<>();
        params.put("carFenceId", carFenceId);
        params.put("carId", carId);
        return carFenceBoundMapper.getByCarFenceIdAndCarId(params);
    }

    @Override
    public List<CarFenceBound> getByCarIdsAndFencId(List<Long> carIds, Long carFenceId) {
        Map<String,Object> params = new HashMap<>();
        params.put("carFenceId", carFenceId);
        params.put("carIds", StringUtil.getCollectToString(carIds));
        return carFenceBoundMapper.getByCarIdsAndFencId(params);
    }

    @Override
    public JsonResult<List<TreeCarVo>> queryCarFenceBoundPage(Long entId, Long carFenceId, Boolean bound, Integer pageIndex, Integer pageSize, Long carId, TokenUser userToken) {
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        /** 权限判断 */
        if(entId != null){
            DataPermissions dataPermissions = userService.getDataPermissions(userToken, true);
            if (CollectionUtils.isEmpty(dataPermissions.getEntIds()) || !dataPermissions.getEntIds().contains(entId)){
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
        } else {
            entId = userToken.getEntId();
        }
        // 设备操作权限
        if (carId != null && !userService.checkDeviceAuth(userToken, carId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        carId = UserUtils.singleDevice(userToken)?userToken.getUserId():carId;
        // 查询单台车
        Map<Long, Long> carIdMap = Maps.newHashMap();
        if (carId != null) {
            CarVo carVo = deviceService.getByCarId(carId);
            if (carVo == null) {
                return JsonResponseUtil.succ(Collections.emptyList(), 0, pageIndex, pageSize);
            }
            Map<Long, String> customName = Maps.newHashMap();
            if (UserUtils.singleDevice(userToken)){
                customName.put(carVo.getCarId(), userToken.getUserName());
            } else if (Objects.equals(userToken.getEntType(), EntType.GOVERNMENT_ENTERPRISE.getValue())){
                carIdMap.put(carId, carVo.getEntId());
                customName = userCustomeService.getCustomeName(carIdMap, userToken);
            } else {
                carIdMap.put(carId, carVo.getEntId());
                customName = userCustomeService.getCustomeName(carIdMap, userToken);
            }
            TreeCarVo treeCar = new TreeCarVo();
            BeanUtil.copyProperties(carVo, treeCar);
            CarFenceBound carFenceBound = this.getByCarFenceIdAndCarId(carFenceId, carId);
            treeCar.setBoundFence(carFenceBound == null ? Boolean.FALSE : Boolean.TRUE);
            if (Objects.nonNull(bound)){
                if (!bound.equals(treeCar.getBoundFence())){
                    return JsonResponseUtil.succ(Collections.emptyList(), 0, pageIndex, pageSize);
                }
            }
            treeCar.setCustomName(customName.get(carId));
            List<Integer> machineTypeIds = Lists.newArrayList(treeCar.getMachineType());
            RemoteMachineTypeReqDto remoteMachineTypeReqDto = new RemoteMachineTypeReqDto();
            remoteMachineTypeReqDto.setMachineTypeIds(machineTypeIds);
            List<RemoteMachineTypeResDto> machineTypeResDtoList = remoteDeviceService.listMachineTypeByIds(remoteMachineTypeReqDto).getData();
            treeCar.setMachineTypeName(CollectionUtils.isNotEmpty(machineTypeResDtoList)?machineTypeResDtoList.get(0).getMachineTypeName():"");
            return JsonResponseUtil.succ(Collections.singletonList(treeCar), 1, pageIndex, pageSize);
        }
        JsonResult<List<RemoteCarResDto>> queryPageJsonResult = this.queryPage(entId, carFenceId, bound, pageIndex, pageSize);
        List<RemoteCarResDto> data = queryPageJsonResult.getData();
        List<TreeCarVo> records = TreeCarConvertor.INSTANCE.remoteCarResDtoListToVoList(data);
        if (CollectionUtils.isEmpty(records)) {
            return JsonResponseUtil.succ(records, 0, pageIndex, pageSize);
        }
        if (Objects.equals(userToken.getEntType(), EntType.GOVERNMENT_ENTERPRISE.getValue())){
            data.stream().forEach(car->carIdMap.put(car.getCarId(), car.getEntId()));
        } else {
            data.stream().forEach(car->carIdMap.put(car.getCarId(), car.getEntId()));
        }
        Map<Long, String> customName = userCustomeService.getCustomeName(carIdMap, userToken);
        if (bound == null) {
            List<Long> carIds = records.stream().map(TreeCarVo::getCarId).collect(Collectors.toList());
            List<CarFenceBound> carFenceBounds = this.getByCarIdsAndFencId(carIds, carFenceId);
            if (CollectionUtils.isNotEmpty(carFenceBounds)) {
                Set<Long> carIdSet = new HashSet<>();
                carFenceBounds.forEach(fenceBound -> carIdSet.add(fenceBound.getCarId()));
                records.forEach(car -> car.setBoundFence(carIdSet.contains(car.getCarId())));
            } else {
                records.forEach(car -> car.setBoundFence(Boolean.FALSE));
            }
        } else {
            records.forEach(car -> car.setBoundFence(bound));
        }
        List<Integer> machineTypeIds = records.stream().map(TreeCarVo::getMachineType).distinct().collect(Collectors.toList());
        RemoteMachineTypeReqDto remoteMachineTypeReqDto = new RemoteMachineTypeReqDto();
        remoteMachineTypeReqDto.setMachineTypeIds(machineTypeIds);
        List<RemoteMachineTypeResDto> machineTypeResDtoList = remoteDeviceService.listMachineTypeByIds(remoteMachineTypeReqDto).getData();
        Map<Integer, RemoteMachineTypeResDto> machineTypeResDtoMap = machineTypeResDtoList.stream()
                .collect(Collectors.toMap(RemoteMachineTypeResDto::getMachineTypeId, Function.identity()));
        records.forEach(record->{
            record.setCustomName(customName.get(record.getCarId()));
            record.setMachineTypeName(machineTypeResDtoMap.containsKey(record.getMachineType())?machineTypeResDtoMap.get(record.getMachineType()).getMachineTypeName():"");
        });
        return JsonResponseUtil.succ(records, Math.toIntExact(queryPageJsonResult.getTotal()), pageIndex, pageSize);
    }


    @Override
    public JsonResult<List<RemoteCarResDto>> queryPage(Long entId, Long carFenceId, Boolean bound, Integer pageIndex, Integer pageSize) {
        List<Long> inCarIds = null, notInCarIds = null;
        if (Objects.isNull(bound)) {
            return deviceService.getCarByEntIdPage(entId, inCarIds, notInCarIds, pageIndex, pageSize);
        }
        List<CarFenceBound> carFenceBoundList = getByCarFenceId(carFenceId);
        List<Long> carIds = carFenceBoundList.stream().map(CarFenceBound::getCarId).collect(Collectors.toList());
        if (bound) {
            if (CollectionUtils.isEmpty(carIds)){
                return JsonResponseUtil.succ(Collections.emptyList(),0);
            }
            inCarIds = carIds;
        } else {
            notInCarIds = carIds;
        }
        return deviceService.getCarByEntIdPage(entId, inCarIds, notInCarIds, pageIndex, pageSize);
    }

    @Override
    public IPage<CarFenceBound> queryBoundPageByCarFenceId(Page<CarFenceBound> page, Long carFenceId) {
        return carFenceBoundMapper.queryBoundPageByFenceId(page, carFenceId);
    }

    @Override
    public List<CarFenceBound> getByCarFenceIdAndUserId(Long carFenceId, Boolean includeSubFlag, TokenUser user) {
//        List<RemoteCarResDto> remoteCarResDtos = deviceService.getByToken(includeSubFlag, user);
//        List<Long> carIdList = remoteCarResDtos.stream().map(RemoteCarResDto::getCarId).collect(Collectors.toList());
        Map<String,Object> params=new HashMap<>();
        params.put("carFenceId", carFenceId);
        params.put("entId", user.getEntId());
        params.put("subFlag", 0);
        if (includeSubFlag){
            EnterpriseDto enterprise = enterpriseService.getEnterpriseById(user.getEntId());
            params.put("subFlag", 1);
            params.put("parentLink", enterprise.getParentLink());
        }
        return carFenceBoundMapper.getByCarFenceIdAndSubFlag(params);
    }

//    @Override
//    public List<CarVo> getCarByFenceIdAndUserId(Long userId, Long carFenceId, Integer mapType, String search) {
//        List<CarFenceBound> carFenceBoundList = getByCarFenceId(carFenceId);
//        List<Long> carIdList = carFenceBoundList.stream().map(CarFenceBound::getCarId)
//                .collect(Collectors.toList());
//        if (CollectionUtils.isEmpty(carIdList)) {
//            return Collections.emptyList();
//        }
//        List<CarVo> cars = deviceService.getCarsByUserAndId(userId, search, carIdList);
//        if (CollectionUtils.isEmpty(cars)) {
//            return cars;
//        }
//        if (mapType == null) {
//            mapType = MapConstant.MAP_BAIDU;
//        }
//        List<Long> carIds = cars.stream().map(CarVo::getCarId).collect(Collectors.toList());
//        List<CarStatusVo> carStatuses = deviceService.getStatusByCarIds(carIds, mapType);
//        Map<Long, CarStatusVo> carStatuseMap = new HashMap<>();
//        carStatuses.forEach(item -> carStatuseMap.put(item.getCarId(), item));
//        for (CarVo car : cars) {
//            car.setCarStatus(carStatuseMap.get(car.getCarId()));
//        }
//        return cars;
//    }

    @Override
    public List<CarVo> getCarByFenceIdAndObjectType(Long objectId, Integer objectType , Long carFenceId, Integer mapType, String search) {
        List<CarFenceBound> carFenceBoundList = getByCarFenceId(carFenceId);
        List<Long> carIdList = carFenceBoundList.stream().map(CarFenceBound::getCarId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(carIdList)) {
            return Collections.emptyList();
        }
        List<CarVo> cars = deviceService.getCarsByObjectTypeAndId(objectId, objectType, search, carIdList);
        if (CollectionUtils.isEmpty(cars)) {
            return cars;
        }
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        List<Long> carIds = cars.stream().map(CarVo::getCarId).collect(Collectors.toList());
        List<CarStatusVo> carStatuses = deviceService.getStatusByCarIds(carIds, mapType);
        Map<Long, CarStatusVo> carStatuseMap = new HashMap<>();
        carStatuses.forEach(item -> carStatuseMap.put(item.getCarId(), item));
        for (CarVo car : cars) {
            car.setCarStatus(carStatuseMap.get(car.getCarId()));
        }
        return cars;
    }

    @Override
    public List<CarFenceBound> getByCarFenceIdAndCarIds(Long carFenceId, List<Long> carIdList) {
        Map<String,Object> params=new HashMap<>();
        params.put("carFenceId", carFenceId);
        params.put("carIds", StringUtil.getListStringLong(carIdList));
        return carFenceBoundMapper.getByCarFenceIdAndCarIds(params);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBatchAndSyn(List<CarFenceBound> carFenceBounds) {
        List<String> imeis = new ArrayList<>();
        List<Long> boundCarIds = new ArrayList<>();
        List<Long> boundCarFenceIds = new ArrayList<>();
        for(CarFenceBound carFenceBound : carFenceBounds){
            boundCarIds.add(carFenceBound.getCarId());
            boundCarFenceIds.add(carFenceBound.getCarFenceId());
        }
        /**汽车金融公有围栏只需存redis，不需要入库和发送mq*/
        Long publicCarFenceId = carFenceBounds.get(0).getCarFenceId();
        CarFence publicCarFence = carFenceMapper.getById(publicCarFenceId);
        if (Objects.isNull(publicCarFence)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (publicCarFence.getPublicFlag().equals(CarFenceConstant.PUBLIC_FENCE)) {
            /**同步每辆车的电子围栏到redis*/
            for (Long carId : boundCarIds) {
                CarVo car = deviceService.getByCarId(carId);
                List<Long> dbCarFenceIds = new ArrayList<>();
                List<CarFenceBound> carFenceBoundSingles = getByCarId(carId);
                for (CarFenceBound cfb : carFenceBoundSingles) {
                    dbCarFenceIds.add(cfb.getCarFenceId());
                    dbCarFenceIds.add(publicCarFenceId);
                }
                /**同步到redis中车辆的标注*/
                redisUtils.hset(RedisConstant.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(dbCarFenceIds));
            }
            return;
        }
        /**入库操作*/
        List<List<CarFenceBound>> lists = ListUtil.partition(carFenceBounds, 200);
        for (List<CarFenceBound> sub : lists) {
            addBatch(sub);
        }
        /**同步每辆车的电子围栏到redis*/
        for(Long carId:boundCarIds){
            CarVo car= deviceService.getByCarId(carId);
            imeis.add(car.getImei());
            List<Long> carFenceIds=new ArrayList<>();
            List<CarFenceBound>  carFenceBoundSingles=getByCarId(carId);
            for(CarFenceBound cfb:carFenceBoundSingles){
                carFenceIds.add(cfb.getCarFenceId());
            }
            /**同步到redis中车辆的标注*/
            redisUtils.hset(RedisConstant.getTerHashId(car.getImei()),RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(carFenceIds));
        }
    }

    @Override
    public void addBatch(List<CarFenceBound> carFenceBounds) {
        carFenceBoundMapper.addBatch(carFenceBounds);
    }

    /**
     * 批量绑定，如果有一个已经绑定，抛出异常
     *
     * @param carId           车辆id
     * @param carFenceIdArray 围栏id列表
     */
    @Override
    @Transactional
    public void boundBatchFence(Long carId, List<Long> carFenceIdArray){
        for(Long carFenceId:carFenceIdArray){
            //判断是否有已经绑定
            CarFenceBound carFenceBound = getByCarFenceIdAndCarId(carFenceId, carId);
            if(carFenceBound!=null){
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }
        addBatchAndSyn(carId, carFenceIdArray);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBatchAndSyn(Long carId, List<Long> carFenceIds) {
        List<String> imeis = new ArrayList<>();
        List<Long> boundCarFenceIds = new ArrayList<>();
        List<Long> publicCarFenceIds = new ArrayList<>();
        List<Long> collectCarFenceIds = new ArrayList<>();
        List<List<Long>> lists = ListUtil.partition(carFenceIds, 200);
        /**同步每辆车的电子围栏到redis*/
        CarVo car = deviceService.getByCarId(carId);
        if (Objects.isNull(car)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        for (List<Long> sub : lists) {
            /**检查绑定关系，如存在则剔除*/
            List<CarFenceBound> dbCarFenceBounds = getByCarFenceIdsAndCarId(carId, sub);
            if (!CollectionUtils.isEmpty(dbCarFenceBounds)) {
                List<Long> dbCarFenceIds = dbCarFenceBounds.stream().map(CarFenceBound::getCarFenceId).collect(Collectors.toList());
                sub.removeAll(dbCarFenceIds);
            }
            /**汽车金融公有围栏只需存redis，不需要入库和发送mq*/
            List<Long> newSub = Lists.newArrayList();
            for (Long carFenceId : sub) {
                CarFence publicFenceCarFence = carFenceMapper.getById(carFenceId);
                if (Objects.isNull(publicFenceCarFence)){
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                if (publicFenceCarFence.getPublicFlag().equals(CarFenceConstant.PUBLIC_FENCE)) {
                    publicCarFenceIds.add(carFenceId);
                    // 清除公有围栏id
//                    sub.remove(carFenceId);
                } else {
                    newSub.add(carFenceId);
                }
            }
            addCarFenceBoundBatch(carId, newSub);
        }
        imeis.add(car.getImei());
        List<CarFenceBound> carFenceBounds = getByCarId(carId);
        for(CarFenceBound cfb : carFenceBounds){
            boundCarFenceIds.add(cfb.getCarFenceId());
        }
        collectCarFenceIds.addAll(boundCarFenceIds);
        collectCarFenceIds.addAll(publicCarFenceIds);
        /**同步到redis中车辆的标注*/
        redisUtils.hset(RedisConstant.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(collectCarFenceIds));
    }

    @Override
    public List<CarFenceBound> getByCarFenceIdsAndCarId(Long carId, List<Long> carFenceIds) {
        Map<String, Object> params = new HashMap<>();
        params.put("carId", carId);
        params.put("carFenceIds", carFenceIds);
        return carFenceBoundMapper.getByCarFenceIdsAndCarId(params);
    }

    @Override
    public void addCarFenceBoundBatch(Long carId, List<Long> carFenceIds) {
        for (Long carFenceId : carFenceIds) {
            CarFenceBound carFenceBound = new CarFenceBound(carFenceId, carId);
            carFenceBoundMapper.insert(carFenceBound);
        }
    }

    @Override
    @Transactional
    public void delAndSynForCarBatch(Long carFenceId, List<Long> carIds) {
        // 公有围栏不删除绑定关系
        CarFence carFence = carFenceMapper.getById(carFenceId);
        if (carFence.getPublicFlag().equals(CarFenceConstant.PUBLIC_FENCE)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 围栏解绑多台设备
        delBatch(carFenceId,carIds);
        List<String> imeis=new ArrayList<String>();
        for(Long carId:carIds){
            CarVo car= deviceService.getByCarId(carId);
            imeis.add(car.getImei());

            List<Long> carFenceIds=new ArrayList<>();
            List<CarFenceBound>  carFenceBoundSingles=getByCarId(carId);
            for(CarFenceBound cfb:carFenceBoundSingles){
                carFenceIds.add(cfb.getCarFenceId());
            }
            /**同步到redis中车辆的标注*/
            redisUtils.hset(RedisConstant.getTerHashId(car.getImei()),RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(carFenceIds));
        }
    }

    @Override
    public void delBatch(Long carFenceId, List<Long> carIds) {
        Map<String,Object> params=new HashMap<>();
        params.put("carFenceId", carFenceId);
        params.put("carIds", StringUtil.getListStringLong(carIds));
        carFenceBoundMapper.delBatch(params);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delBatchAndSyn(Long carId, List<Long> carFenceIds) {
        // 公有围栏不删除绑定关系
        List<CarFence> carFences = carFenceMapper.getByIds(carFenceIds);
        List<CarFence> filterCarFences = carFences.stream().filter(carFence -> !carFence.getPublicFlag().equals(CarFenceConstant.PUBLIC_FENCE)).collect(Collectors.toList());
        List<Long> filterCarFenceIds = filterCarFences.stream().map(CarFence::getCarFenceId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterCarFenceIds)) {
            return;
        }
        // 设备解绑多个围栏
        delByCarFenceIdsAndCarId(filterCarFenceIds, carId);
        List<String> imeis=new ArrayList<>();
        CarVo car= deviceService.getByCarId(carId);
        imeis.add(car.getImei());
        List<Long> carFenceIdDBs=new ArrayList<>();
        List<CarFenceBound>  carFenceBoundSingles=getByCarId(carId);
        for(CarFenceBound cfb:carFenceBoundSingles){
            carFenceIdDBs.add(cfb.getCarFenceId());
        }
        /**同步到redis中车辆的标注*/
        redisUtils.hset(RedisConstant.getTerHashId(car.getImei()),RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(carFenceIdDBs));
    }

    @Override
    public void delByCarFenceIdsAndCarId(List<Long> carFenceIds, Long carId) {
        Map<String, Object> params = new HashMap<>();
        params.put("carFenceIds", carFenceIds);
        params.put("carId", carId);
        carFenceBoundMapper.delByCarFenceIdsAndCarId(params);
    }

    @Override
    public List<Long> getCarFenceIdsByUserIdAndCarId(Long userId, Long carId) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("carId", carId);
        return carFenceBoundMapper.getCarFenceIdsByUserIdAndCarId(params);
    }

    @Override
    public List<GroupFenceBoundVo> queryGroupBound(Long carFenceId, Long carId, String search) {
        List<Long> carIds = carFenceBoundMapper.getCarIdsByCarFenceIdAndCarId(carFenceId, carId);
        if (CollectionUtils.isEmpty(carIds)) {
            return Collections.emptyList();
        }
        return deviceService.queryGroup(search, carIds);
    }

    @Override
    public void boundBatch(Long carFenceId, String carIds) {
        List<Long> carIdArray = StringUtil.getLongList(carIds);
        RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
        remoteValidCarVersionReqDto.setCarIds(carIdArray);
        remoteValidCarVersionReqDto.setFunctionId(1001L);
        JsonResult<List<Long>> listJsonResult = remoteCarFunctionService.filterCarVersion(remoteValidCarVersionReqDto);
        List<Long> carIdList = Optional.ofNullable(listJsonResult).map(JsonResult::getData).orElse(Collections.emptyList());
        if (carIdArray.size() != carIdList.size()){
            TokenUser user = UserContextHolder.getCurrentUser().get();
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        /* 判断是否有已经绑定*/
        List<CarFenceBound> carFenceBoundDBs = this.getByCarFenceIdAndCarIds(carFenceId, carIdArray);
        if(CollectionUtils.isNotEmpty(carFenceBoundDBs)){
            Set<Long> carIdSet = new HashSet<>();
            carFenceBoundDBs.forEach(fenceBound -> carIdSet.add(fenceBound.getCarId()));
            List<Long> newArray = new ArrayList<>();
            carIdArray.forEach(carId -> {
                if (!carIdSet.contains(carId)){
                    newArray.add(carId);
                }
            });
            carIdArray = newArray;
        }
        List<CarFenceBound> carFenceBounds= new ArrayList<>();
        for(Long carId:carIdArray){
            carFenceBounds.add(new CarFenceBound(carFenceId,carId));
        }
        if (CollectionUtils.isNotEmpty(carFenceBounds)) {
            this.addBatchAndSyn(carFenceBounds);
        }
    }

    @Override
    public List<CarGroupVo> getCarGroupAndStatusByObjectType(Long objectId, Integer objectType, Integer orderType, Long groupId, Integer mapType, Long carFenceId, TokenUser userToken) {
        if (objectId == null||objectType==null) {
            ObjectDto objectDto = UserUtils.getObjectDto(userToken);
            objectId = objectDto.getObjectId();
            objectType = objectDto.getObjectType();
        }
        List<CarGroupVo> carGroups= deviceService.getCarGroupAndStatusV2(null, groupId, mapType, orderType, objectId, objectType);
        /**设置是否绑定电子围栏数据*/
        if (CollectionUtils.isEmpty(carGroups)){
            return carGroups;
        }
        /**加载绑定数据*/
        List<CarFenceBound> carFenceBounds=new ArrayList<>();
        /**判断是代理商用户还是个人用户*/
        if(Objects.equals(UserConstant.USER_TYPE_CAR, userToken.getUserType())){
            CarFenceBound carFenceBound = this.getByCarFenceIdAndCarId(carFenceId, userToken.getUserId());
            if(carFenceBound != null){
                carFenceBounds.add(carFenceBound);
            }
        } else {
            carFenceBounds.addAll(this.getByCarFenceIdAndUserId(carFenceId, false, userToken));
        }
        Map<Long,CarFenceBound> boundCarMap = carFenceBounds.stream().collect(Collectors.toMap(CarFenceBound::getCarId, Function.identity()));;
        for(CarGroupVo cg:carGroups){
            if(cg.getCarGroupId().equals(groupId)){
                cg.getCars().forEach(tc->{tc.setBoundFence(boundCarMap.containsKey(tc.getCarId()));});
                break;
            }
        }
        return carGroups;
    }

    @Override
    public List<GroupFenceBoundVo> getBoundGroup(GroupFenceBoundDto req, TokenUser user) {
        Long carFenceId = req.getCarFenceId();
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        Long targetObjectId = req.getTargetObjectId();
        List<GroupFenceBoundVo> groupFenceBounds = this.queryGroupBound(carFenceId, req.getCarId(), req.getSearch());
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if (CollectionUtils.isEmpty(groupFenceBounds)) {
            return Collections.emptyList();
        }
        //优先 模糊搜索
        if (StringUtils.isNotBlank(req.getSearch())) {
            for (GroupFenceBoundVo fenceBound : groupFenceBounds) {
                List<CarVo> cars = this.getCarByFenceIdAndObjectType(fenceBound.getObjectId(), objectDto.getObjectType(), carFenceId, req.getMapType(), req.getSearch());
                fenceBound.setBoundCars(cars);
            }
        } else if (targetObjectId != null){
            for (GroupFenceBoundVo fenceBound : groupFenceBounds) {
                if (fenceBound.getObjectId().equals(targetObjectId)) {
                    List<CarVo> cars = this.getCarByFenceIdAndObjectType(fenceBound.getObjectId(), objectDto.getObjectType(), carFenceId, req.getMapType(), req.getSearch());
                    fenceBound.setBoundCars(cars);
                    break;
                }
            }
        } else {
            List<CarVo> cars = this.getCarByFenceIdAndObjectType(groupFenceBounds.get(0).getObjectId(), objectDto.getObjectType(), carFenceId, req.getMapType(), req.getSearch());
            groupFenceBounds.get(0).setBoundCars(cars);
        }
        return groupFenceBounds;
    }

    @Override
    public List<TreeCarVo> searchCarWithStatus(Long entId, Boolean recursion, String name, Integer mapType, Long carFenceId, TokenUser userToken) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        List<TreeCarVo> treeCars = deviceService.searchCars(entId, recursion, name, mapType);
        if(CollectionUtils.isEmpty(treeCars)){
            return treeCars;
        }
        List<CarFenceBound> carFenceBounds=new ArrayList<>();
        /**判断是代理商用户还是个人用户*/
        if(userToken.getUserType().equals(UserConstant.USER_TYPE_CAR)){
            CarFenceBound carFenceBound=this.getByCarFenceIdAndCarId(carFenceId, userToken.getUserId());
            if(carFenceBound!=null){
                carFenceBounds.add(carFenceBound);
            }
        } else {
            carFenceBounds.addAll(recursion?this.getByCarFenceId(carFenceId):
                    this.getByCarFenceIdAndUserId(carFenceId,false, userToken));
        }
        Map<Long, CarFenceBound> boundCarMap = carFenceBounds.stream()
                .collect(Collectors.toMap(CarFenceBound::getCarId, obj -> obj));
        treeCars.stream().forEach(tc->tc.setBoundFence(boundCarMap.containsKey(tc.getCarId())));
        return treeCars;
    }

    @Override
    public void boundBatch(Long carFenceId, String carIds, Long entId) {
        // carFenceId=1000066&carIds=1820658456533663700
        List<Long> carIdArray = StringUtil.getLongList(carIds);
        // 校验版本
        List<RemoteValidCarVersionRespDto> invalidCar = remoteCarFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(carIdArray, 1001L)).getData();

        List<Long> validateCarIds = invalidCar.stream().map(RemoteValidCarVersionRespDto::getCarId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(validateCarIds) && validateCarIds.size() == carIdArray.size()) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    entId,
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        carIdArray = carIdArray.stream().filter(carId->!validateCarIds.contains(carId)).collect(Collectors.toList());
        /* 判断是否有已经绑定*/
        List<CarFenceBound> carFenceBoundDBs=getByCarFenceIdAndCarIds(carFenceId, carIdArray);
        if(CollectionUtils.isNotEmpty(carFenceBoundDBs)){
            Set<Long> carIdSet = new HashSet<>();
            carFenceBoundDBs.forEach(fenceBound -> carIdSet.add(fenceBound.getCarId()));
            List<Long> newArray = new ArrayList<>();
            carIdArray.forEach(carId -> {
                if (!carIdSet.contains(carId)){
                    newArray.add(carId);
                }
            });
            carIdArray = newArray;
        }
        List<CarFenceBound> carFenceBounds = carIdArray.stream().map(carId -> new CarFenceBound(carFenceId, carId)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(carFenceBounds)) {
            addBatchAndSyn(carFenceBounds);
        }
    }

    @Override
    public boolean isBoundCar (Long carId, Long carFenceId, Long fenceObjectId) {
        CarFenceBound boundFenceRecord = carFenceBoundMapper.getBoundFenceRecord(carId, carFenceId, fenceObjectId);
        return Objects.nonNull(boundFenceRecord);
    }

    @Override
    public List<CarFenceBound> getFenceBoundCarsByFenceIds (List<Long> fenceIds) {

        if (CollectionUtils.isEmpty(fenceIds)) {
            return Collections.emptyList();
        }
        return new LambdaQueryChainWrapper<>(carFenceBoundMapper).in(CarFenceBound::getCarFenceId, fenceIds).list();
    }

    static List<MonitorGroupVo> remoteToDto(List<RemoteMonitorGroupVo> remoteMonitorGroupVos) {
        if (CollectionUtils.isEmpty(remoteMonitorGroupVos)){
            return Collections.emptyList();
        }
        List<MonitorGroupVo> groupVoList = Lists.newArrayList();
        remoteMonitorGroupVos.forEach(item->{
            MonitorGroupVo monitorGroupVo = new MonitorGroupVo();
            monitorGroupVo.setCarGroupId(item.getCarGroupId());
            monitorGroupVo.setCars(item.getMonitorCarsVoList());
            groupVoList.add(monitorGroupVo);
        });
        return groupVoList;
    }
}
