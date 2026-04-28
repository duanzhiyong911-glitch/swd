package com.swd.ljdw.device.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.convertor.CarGroupConvertor;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.po.CarGroup;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarGroupDao;
import com.swd.ljdw.device.service.*;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service("carGroupService")
public class CarGroupServiceImpl implements CarGroupService {
    @Autowired
    private CarGroupDao carGroupDao;
    @Autowired
    @Lazy
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private AuthService authService;

    @Override
    public Long insert(TokenUser tokenUser, CarGroupDto reqDto) {
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
//        Long deptId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
//        if (Objects.isNull(deptId)) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        carGroupDto.setDeptId(deptId);
        CarGroup carGroup = new CarGroup();
        carGroup.setName(reqDto.getName());
        if (Objects.isNull(reqDto.getObjectId())||Objects.isNull(reqDto.getObjectType())){
            carGroup.setObjectType(objectDto.getObjectType());
            carGroup.setObjectId(objectDto.getObjectId());
        } else {
            carGroup.setObjectId(reqDto.getObjectId());
            carGroup.setObjectType(reqDto.getObjectType());
        }
        carGroup.setEntId(carGroup.getObjectId());
        String lockKey = RedisConstant.CAR_GROUP_SORT_LOCK + carGroup.getObjectId()+"_"+carGroup.getObjectType();
        try {
            int retry = 3;
            while (retry > 0) {
                if (redisService.setAndLockIfAbsent(lockKey, "orderGroup", 5, TimeUnit.SECONDS)) {
                    Integer count = carGroupDao.countByObjectTypeAndObjectId(carGroup.getObjectType(), carGroup.getObjectId());
                    carGroup.setSort(count + 1);
//                    carGroupDto.setSort(count + 1);
                    carGroupDao.insertByCarGroup(carGroup);
                    return carGroup.getCarGroupId();
                }
                retry--;
            }
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        } finally {
            redisService.del(lockKey);
//            // 删除缓存的分组数据
//            redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, tokenUser.getEntId(), 1));
//            redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, tokenUser.getEntId(), 0));
//            // 更新排序
//            redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+1);
            delCarGroupCache(tokenUser.getEntId());
        }
    }

    @Override
    public void addBatch(List<CarGroupMsgDto> carGroups) {
        if (CollectionUtils.isEmpty(carGroups)) {
            return;
        }
        String lockKey = RedisConstant.CAR_GROUP_SORT_LOCK+carGroups.get(0).getObjectId()+"_"+carGroups.get(0).getObjectType();
        try {
            int retry = 3;
            while (retry > 0) {
                boolean orderGroup = redisService.setAndLockIfAbsent(lockKey, "orderGroup", 5, TimeUnit.SECONDS);
                if (orderGroup) {
//                    Integer count = carGroupDao.countByDeptId(carGroups.get(0).getUserId());
                    Integer count = carGroupDao.countByObjectTypeAndObjectId(carGroups.get(0).getObjectType(), carGroups.get(0).getObjectId());
                    for (CarGroupMsgDto carGroup : carGroups) {
                        carGroup.setDeptId(0L);
                        carGroup.setSort(++count);
                    }
                    carGroupDao.addBatch(carGroups);
                    return;
                }
                retry--;
            }
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        } finally {
            redisService.del(lockKey);
        }

    }

    @Override
    public List<CarGroupDto> getByEntId(Long entId) {
        List<CarGroupDto> carGroupDtoList = new ArrayList<>();
        //添加默认分组
        CarGroupDto carGroupDtoDefault = new CarGroupDto(0L, entId, null, null, 0);
        carGroupDtoList.add(carGroupDtoDefault);
        carGroupDtoList.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectId(entId, ObjectTypeEnum.ORGANIZATION.getType())));
        return carGroupDtoList;
    }

    @Override
    public List<CarGroupDto> getByEntIds(ListCarGroupsByEntIdsReq req) {
        TokenUser userToken = UserContextHolder.getCurrentUser().get();
        String lang = userToken.getLang();
        List<Long> entIds = CollectionUtils.isEmpty(req.getEntIds())?Lists.newArrayList(userToken.getEntId()):req.getEntIds();
        for (Long entId : entIds) {
            authService.checkEntAuth(userToken, entId);
        }
        List<CarGroupDto> carGroupDtoList = new ArrayList<>();
        //添加默认分组
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
        CarGroupDto carGroupDtoDefault = new CarGroupDto(0L, 0L, translate, null, 0);
        carGroupDtoList.add(carGroupDtoDefault);
        carGroupDtoList.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectIds(entIds, ObjectTypeEnum.ORGANIZATION.getType())));
        return carGroupDtoList;
    }

    @Override
    public List<CarGroupDto> getByObjectId(Long objectId, Integer objectType, String lang){
        List<CarGroupDto> carGroupDtoList = new ArrayList<>();
        //添加默认分组
        CarGroupDto carGroupDtoDefault = new CarGroupDto();
        carGroupDtoDefault.setCarGroupId(0L);
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
        carGroupDtoDefault.setName(translate);
        carGroupDtoDefault.setObjectId(objectId);
        carGroupDtoDefault.setObjectType(objectType);
        carGroupDtoDefault.setSort(0);
        carGroupDtoList.add(carGroupDtoDefault);
        List<CarGroup> carGroupList = carGroupDao.getByObjectId(objectId, objectType);
        carGroupList = carGroupList.stream()
                .sorted(Comparator.comparingInt(CarGroup::getSort))
                .collect(Collectors.toList());
        // 添加其他分组
        carGroupDtoList.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupList));
        return carGroupDtoList;
    }

    @Override
    public List<CarGroupDto> getByObjectIdsAndGroupIds(Long objectId, Integer objectType, String lang, List<Long> groupIds, Boolean subFlag){
        List<CarGroupDto> carGroupDtoList = new ArrayList<>();
        //添加默认分组
        CarGroupDto carGroupDtoDefault = new CarGroupDto();
        carGroupDtoDefault.setCarGroupId(0L);
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
        carGroupDtoDefault.setName(translate);
        carGroupDtoDefault.setObjectId(0L);
        carGroupDtoDefault.setObjectType(objectType);
        carGroupDtoDefault.setSort(0);
        carGroupDtoList.add(carGroupDtoDefault);
        String parentLink = null;
        if (subFlag && ObjectTypeEnum.ORGANIZATION.getType().equals(objectType)) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(objectId);
            parentLink = enterprise.getParentLink();
        }
        // 添加其他分组
        carGroupDtoList.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectIdsAndGroupIds(objectId, parentLink, groupIds)));
        return carGroupDtoList;
    }

    @Override
    public List<CarGroupDto> getByObjectIds(List<Long> objectIds, Integer objectType, String lang){
        List<CarGroupDto> carGroupDtoList = new ArrayList<>();
        //添加默认分组
        CarGroupDto carGroupDtoDefault = new CarGroupDto();
        carGroupDtoDefault.setCarGroupId(0L);
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
        carGroupDtoDefault.setName(translate);
        carGroupDtoDefault.setObjectId(0L);
        carGroupDtoDefault.setObjectType(objectType);
        carGroupDtoDefault.setSort(0);
        carGroupDtoList.add(carGroupDtoDefault);
        carGroupDtoList.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectIds(objectIds, objectType)));
        return carGroupDtoList;
    }

    @Override
    public CarGroupDto getByCarGroupId(Long carGroupId) {
        return carGroupDao.getByCarGroupId(carGroupId);
    }

    @Override
    public void update(CarGroupDto carGroupDto) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        carGroupDao.update(CarGroupConvertor.INSTANCE.savePoFromDto(carGroupDto));
        // 删除缓存的分组数据
//        redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, tokenUser.getEntId(), 0));
        delCarGroupCache(tokenUser.getEntId());
    }

    private void delCarGroupCache(Long entId){
        // 删除缓存的分组数据  Integer type = Objects.isNull(deviceType)?2:deviceType;
        //        String key = RedisConstant.MONITOR_GROUP_USER + objectId+":"+type;
        redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, entId, 1));
        redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, entId, 0));
        redisService.del(String.format(RedisConstant.MONITOR_CAR_ENT, entId, 2));
        // 更新排序
        redisService.del(RedisConstant.MONITOR_GROUP_USER + entId+":"+1);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + entId+":"+0);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + entId+":"+2);
    }

    /**
     * 前端拖拽改变顺序
     * 1. source.sort == target.sort return
     * 2. source.sort = target.sort
     * 3. source.sort < target.sort 向下拖：
     * target之前的sort全部减1
     * 4. source.sort > target.sort 向上拖：
     * target之前的sort全部加1
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(CarGroupDragSortDto carGroupDragSortDto, TokenUser user) {
        CarGroupDto source = carGroupDragSortDto.getSource();
        CarGroupDto target = carGroupDragSortDto.getTarget();
        Assert.notNull(source, DetailedErrorType.DATA_NOT_EXISTS);
        Assert.notNull(target, DetailedErrorType.DATA_NOT_EXISTS);
        CarGroupDto sourceCarGroup = carGroupDao.getByCarGroupId(source.getCarGroupId());
        CarGroupDto targetCarGroup = carGroupDao.getByCarGroupId(target.getCarGroupId());
        if (Objects.isNull(sourceCarGroup)||Objects.isNull(targetCarGroup)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!(sourceCarGroup.getObjectId().equals(targetCarGroup.getObjectId()) &&
                sourceCarGroup.getObjectType().equals(targetCarGroup.getObjectType()))
                || source.getSort().equals(target.getSort())) {
            return;
        }
        CarGroupDragUpdateDto carGroupDragUpdateDto;
        if (source.getSort() < target.getSort()) {
            carGroupDragUpdateDto = new CarGroupDragUpdateDto(source.getSort(),target.getSort(),sourceCarGroup.getObjectId(),sourceCarGroup.getObjectType());
            carGroupDao.updateSortDecr(carGroupDragUpdateDto);
        } else {
            carGroupDragUpdateDto = new CarGroupDragUpdateDto(target.getSort(), source.getSort(),sourceCarGroup.getObjectId(),sourceCarGroup.getObjectType());
            carGroupDao.updateSortIncr(carGroupDragUpdateDto);
        }
        source.setSort(target.getSort());
        carGroupDao.updateSort(CarGroupConvertor.INSTANCE.savePoFromDto(source));
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        // 更新排序
//        String key = RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+1;
//        redisService.del(key);
        delCarGroupCache(objectDto.getObjectId());
    }

    @Override
    public void updateBatch(List<CarGroupDto> carGroupDtoList) {
        List<CarGroup> carGroups = CarGroupConvertor.INSTANCE.savePoListFromDto(carGroupDtoList);
        for (CarGroup carGroup : carGroups) {
            carGroupDao.update(carGroup);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(Long carGroupId, TokenUser tokenUser) {
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        CarGroupDto carGroupDto = getByCarGroupId(carGroupId);
        if (Objects.isNull(carGroupDto)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //删除分组
        carGroupDao.delete(carGroupId);
        carGroupDao.deleteAndUpdateSort(new CarGroupDragUpdateDto(carGroupDto.getSort(),null,objectDto.getObjectId(),objectDto.getObjectType()));
        //重置分组id
        // 修改分组和设备的关联关系
        carService.resetCarGroupId(carGroupId);

//                //发送通知给树服务器全部重置
//                for (CarGroupSimpleDto cgs : cars) {
//                    treeService.setCarGroup(cgs.getCarId(), 0);
//                }
        delCarGroupCache(tokenUser.getEntId());
    }

    @Override
    public void reSetCarAndGroupRelation(Long carGroupId, Long carId) {
        carService.setCarGroupId(carId, carGroupId);
    }

    @Override
    @GlobalTransactional
    public void moveCarToGroup(Long carGroupId, Long carId, TokenUser user) {
        //判断是否有权限
        if (carGroupId > 0L) {
            checkCarAndGroup(carGroupId, carId, user);
        } else {
            // 默认分组校验
            CarDto carDto = carService.getByCarId(carId);
            if (carDto == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            if (carDto.getCarGroupId().equals(carGroupId)){
                throw new BaseException(ErrorTranslateCode.MOVE_CAR_GROUP_ERROR);
            }
        }
        //修改设备与组关系
        reSetCarAndGroupRelation(carGroupId, carId);
        delCarGroupCache(user.getEntId());
    }

    @Override
    public void moveCarToGroupBatch(Long carGroupId, List<Long> carIds, TokenUser tokenUser) {
        //判断是否有权限
        if (carGroupId > 0L) {
            checkCarAndGroupBatch(carGroupId, carIds, tokenUser);
        }
        //  修改设备和组的关联关系
        //修改数据库
        carService.setCarGroupIdBatch(carIds, carGroupId);
        // 删除缓存的分组数据
//        Integer type = 2;
//        String key = String.format(RedisConstant.MONITOR_CAR_ENT, tokenUser.getEntId(), type);
//        redisService.del(key);
        delCarGroupCache(tokenUser.getEntId());


//        //通知树组件
//        for (Long carId : carIds) {
//            treeService.setCarGroup(carId, carGroupId);
//        }
    }

    @Override
    public void checkCarAndGroup(Long carGroupId, Long carId, TokenUser tokenUser) {
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        CarGroupDto carGroupDto = getByCarGroupId(carGroupId);
        if (carGroupDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto carDto = carService.getByCarId(carId);
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (carDto.getCarGroupId().equals(carGroupId)){
            throw new BaseException(ErrorTranslateCode.MOVE_CAR_GROUP_ERROR);
        }
        //查询分组和车辆是否属于同部门 3868878
        if (ObjectTypeEnum.ORGANIZATION.getType().equals(carGroupDto.getObjectType()) &&
                !carDto.getEntId().equals(carGroupDto.getObjectId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (ObjectTypeEnum.DEPARTMENT.getType().equals(carGroupDto.getObjectType()) &&
                !carDto.getDeptId().equals(carGroupDto.getObjectId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (ObjectTypeEnum.PERSONAL.getType().equals(carGroupDto.getObjectType()) &&
                !carDto.getUserId().equals(carGroupDto.getObjectId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        //查询个数有没有超过限制
        List<CarDto> cars = carService.getByObjectIdsAndGroupId(Lists.newArrayList(objectDto.getObjectId()),objectDto.getObjectType(),carGroupId, null);
        if (cars.size() > 999) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }

    }

    @Override
    public List<CarGroupDto> getByCarGroupIdBatch(List<Long> carGroupIds) {
        Long entId = 0L;
        String defaultCarGroupName = "默认";
        try {
            TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
            entId = tokenUser.getEntId();
            entId = Objects.isNull(entId) ? 0L : entId;
            // 添加默认分组
            defaultCarGroupName = languageTransService.translateWithDefaultValue(
                    ParameterTranslate.TRANS_TYPE,
                    ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                    tokenUser.getLang(),
                    "default"
            );
        } catch (Exception e){
            log.warn("getByCarGroupIdBatch 登录用户失败，carGroupIds：{}", carGroupIds, e);
        }
        List<CarGroupDto> all = Lists.newArrayList();
        if (carGroupIds.contains(0L)){
            all.add(new CarGroupDto(0L, entId, defaultCarGroupName, null, 0));
        }
        List<Long> carGroupIdsTemp = carGroupIds.stream().filter(groupId-> !groupId.equals(0L)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(carGroupIdsTemp)){
            all.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.listByCarGroupIdBatch(carGroupIdsTemp)));
        }
        return all;
    }

    @Override
    public void checkCarAndGroupBatch(Long carGroupId, List<Long> carIds, TokenUser tokenUser) {
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        CarGroupDto carGroupDto = getByCarGroupId(carGroupId);
        Optional.ofNullable(carGroupDto).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        // 新加入这个的那组的car
        List<CarDto> carDtoList = carService.getByCarIds(carIds);
        // 查询个数有没有超过限制
//        List<CarGroupSimpleDto> groupCars = carService.getCarByGroupId(carGroupDto.getDeptId(), carGroupId);
        // 原来在这个分组的car
        List<CarDto> carDtos = carService.getByObjectIdsAndGroupId(Lists.newArrayList(objectDto.getObjectId()),objectDto.getObjectType(),carGroupId, null);
        if ((carDtos.size() + carDtoList.size()) > 999) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        for (CarDto carDto : carDtoList) {
            Optional.ofNullable(carDto).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
            // 查询分组和车辆是否属于同一用户
//            if (!carDto.getDeptId().equals(carGroupDto.getDeptId())) {
//                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//            }
            if (ObjectTypeEnum.ORGANIZATION.getType().equals(carGroupDto.getObjectType()) &&
                    !carDto.getEntId().equals(carGroupDto.getEntId())) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
//            if (ObjectTypeEnum.DEPARTMENT.getType().equals(carGroupDto.getObjectType()) &&
//                    !carDto.getDeptId().equals(carGroupDto.getObjectId())) {
//                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//            }
            if (ObjectTypeEnum.PERSONAL.getType().equals(carGroupDto.getObjectType()) &&
                    !carDto.getUserId().equals(carGroupDto.getObjectId())) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
        }
    }

    @Override
    public List<CarGroupDto> getCarGroups(CarGroupReq req, String lang) {
        Long userId = req.getUserId();
        if (userId == null) {
            return Collections.emptyList();
        }
//        List<CarGroupDto> carGroupDtos = this.getByUserId(userId);
        List<CarGroupDto> carGroupDtos = this.getByObjectId(req.getObjectId(), req.getObjectType(), lang);
        Long carGroupId = req.getCarGroupId();
        boolean isDefault = false;
        //划拨到默认分组
        if (carGroupId == null||Objects.equals(carGroupId, 0L)) {
            carGroupId = 0L;
            isDefault = true;
        }
        Set<Long> groupSet = new HashSet<>();
        carGroupDtos.forEach(carGroup -> groupSet.add(carGroup.getCarGroupId()));
        if (!isDefault) {
            //传了不存在的分组则返回默认分组
            if (!groupSet.contains(carGroupId)) {
                carGroupId = 0L;
            }
        }
        req.setCarGroupId(carGroupId);
        Boolean isAll = req.getAllGroupFlag() == null ? Boolean.FALSE : req.getAllGroupFlag();
        for (CarGroupDto group : carGroupDtos) {
            group.setAllCount(null);
            group.setNotActiveCount(null);
            group.setOnlineCount(null);
            group.setOfflineCount(null);
            if (isAll) {
                req.setCarGroupId(group.getCarGroupId());
            }
            req.setCarGroupId(group.getCarGroupId());
            List<TreeCar> treeCars = carService.getCarsByBaseCndition(req);
            group.setCars(treeCars);
        }
        return carGroupDtos;
    }

    @Override
    public List<Long> getCarGroupIdsByDeptId(Long entId) {
        List<Long> carGroupIds = Lists.newArrayList(0L);
        // 添加默认分组id
        carGroupIds.addAll(carGroupDao.getCarGroupIdsByEntId(entId));
        return carGroupIds;
    }

    @Override
    public List<CarGroupDto> getCarGroupByEntId(Long entId, String lang) {
        Optional.ofNullable(entId).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"default");
        List<CarGroupDto> all = Lists.newArrayList(new CarGroupDto(0L, entId, translate, null, 0));
        all.addAll(carGroupDao.getAll(entId));
        return all;
    }

    @Override
    public List<CarGroupDto> getAllCarGroup(TokenUser tokenUser) {
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        Long entId = tokenUser.getEntId();
        entId = Objects.isNull(entId) ? 0L : entId;
        // 添加默认分组
        String defaultCarGroupName = languageTransService.translateWithDefaultValue(
                ParameterTranslate.TRANS_TYPE,
                ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                tokenUser.getLang(),
                "default"
        );
        List<CarGroupDto> all = Lists.newArrayList(new CarGroupDto(0L, entId, defaultCarGroupName, null, 0));
        all.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectId(objectDto.getObjectId(), objectDto.getObjectType())));
        return all;
    }

    @Override
    public List<CarGroupDto> getAllCarGroupByEntId(Long entId, String lang) {
        // 添加默认分组
        String defaultCarGroupName = languageTransService.translateWithDefaultValue(
                ParameterTranslate.TRANS_TYPE,
                ParameterTranslate.DEFAULT_GROUP.getTransCode(), lang,
                "default"
        );
        List<CarGroupDto> all = Lists.newArrayList(new CarGroupDto(0L, entId, defaultCarGroupName, null, 0));
        all.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectId(entId, ObjectTypeEnum.ORGANIZATION.getType())));
        return all;
    }

    @Override
    public List<CarGroupDto> listCarGroupByEntId(TokenUser tokenUser, Long entId){
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        if (Objects.isNull(entId)){
            entId = tokenUser.getEntId();
        }
//        Long deptId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
        entId = Objects.isNull(entId) ? 0L : entId;
        // 添加默认分组
        String defaultCarGroupName = languageTransService.translateWithDefaultValue(
                ParameterTranslate.TRANS_TYPE,
                ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                tokenUser.getLang(),
                "default"
        );
        List<CarGroupDto> all = Lists.newArrayList(new CarGroupDto(0L, entId, defaultCarGroupName, null, 0));
        all.addAll(CarGroupConvertor.INSTANCE.saveDtoListFromPo(carGroupDao.getByObjectId(entId, objectDto.getObjectType())));
        return all;
    }

}