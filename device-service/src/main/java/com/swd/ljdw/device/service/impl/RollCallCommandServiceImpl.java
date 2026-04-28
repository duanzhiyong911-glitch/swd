package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.constant.translate.RollCallTranslation;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.pojo.rollCall.*;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RollCallCommandServiceImpl implements RollCallCommandService {

    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarService carService;
    @Autowired
    private RollCallCommandHandler rollCallCommandHandler;
    private RedisService redisService;
    @Autowired
    private ThreadPoolTaskExecutor rollCallThreadPool;

    @Override
    public void pointNameCommandHandler(Long carId, TokenUser tokenUser, Boolean isFirstRequest) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        rollCallCommandHandler.rollCallProcessing(car, tokenUser, isFirstRequest);
    }

    @Override
    public List<RollCallCarGroupVo> getRollCallGroups(RollCallGroupDto reqDto, TokenUser user) {
        String lang = user.getLang();
        Long objectId = -1L;
        Integer objectType = -1;
        if (Objects.isNull(reqDto.getEntId())) {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            objectId = objectDto.getObjectId();
            objectType = objectDto.getObjectType();
        } else {
            objectId = reqDto.getEntId();
            objectType = ObjectTypeEnum.ORGANIZATION.getType();
        }
        List<CarGroupDto> carGroups = carGroupService.getByObjectId(objectId, objectType, lang);
        List<RollCallCarGroupVo> carGroupVos = BeanUtil.copyToList(carGroups, RollCallCarGroupVo.class);

        List<Integer> allSupportRollCallMachineType = rollCallCommandHandler.getAllSupportRollCallMachineType();
        List<CarDto> carDtos = carService.queryCarByEntIdAndNameAndImeiAndGroupId(objectId, null,
                null, allSupportRollCallMachineType, 3000L);

        Map<Long, List<String>> imeiListMap = carDtos.stream().collect(Collectors.groupingBy(CarDto::getCarGroupId,
                Collectors.mapping(CarDto::getImei, Collectors.toList())));

        carGroupVos.forEach(carGroupVo -> {
            List<String> imeiList = CollectionUtils.isEmpty(imeiListMap.get(carGroupVo.getCarGroupId()))
                    ? Collections.emptyList()
                    : imeiListMap.get(carGroupVo.getCarGroupId());
            carGroupVo.setAllCount(imeiList.size());
        });
        return carGroupVos;
    }

    @Override
    public List<RollCallGroupVo> getRollCallCars(RollCallCarsDto rollCallCarsDto, TokenUser user) {

        List<Integer> allSupportRollCallMachineType = rollCallCommandHandler.getAllSupportRollCallMachineType();

        if (CollectionUtil.isEmpty(allSupportRollCallMachineType)) {
            return Collections.emptyList();
        }
        Long entId = UserUtils.singleDevice(user) ? user.getUserId() :
                Optional.ofNullable(rollCallCarsDto.getTargetEntId())
                        .map(Long::valueOf)
                        .orElse(user.getEntId());
        // 如果搜索条件不为空，则默认查询所有分组
        String searchValue = rollCallCarsDto.getName();
        if (StringUtil.isNotBlank(searchValue)) {
            return getSearchValueRollCallGroupVos(rollCallCarsDto, entId, allSupportRollCallMachineType);
        }

        // 查询分组信息
        List<Long> carGroupIds = rollCallCarsDto.getCarGroupIds();
        List<CarGroupDto> carGroupDtoList = null;
        if (CollectionUtil.isNotEmpty(carGroupIds)) {
            carGroupDtoList = carGroupService.getByCarGroupIdBatch(carGroupIds);
        }

        List<RollCallGroupVo> groupVos = new ArrayList<>();

        for (Long carGroupId : carGroupIds) {
            String name = "";
            if (Objects.equals(carGroupId, 0L)) {
                name = "default";
            } else {
                name = carGroupDtoList.stream()
                        .filter(item -> carGroupId.equals(item.getCarGroupId()))
                        .map(CarGroupDto::getName)
                        .findFirst()
                        .orElse("");
            }
            // 查询车辆信息
            List<CarDto> carDtos = null;
            if (UserUtils.singleDevice(user)) {
                carDtos = carService.getByCarIds(Lists.newArrayList(user.getUserId()));
            } else {
                carDtos = carService.queryCarByEntIdAndNameAndImeiAndGroupId(entId, rollCallCarsDto.getName(),
                        carGroupId, allSupportRollCallMachineType, 3000L);
            }
            List<RollCallCarsVo> rollCallCarsVos = new ArrayList<>();
            for (CarDto car : carDtos) {
                RollCallCarsVo carsVo = BeanUtil.copyToEntity(car, RollCallCarsVo.class);
                rollCallCarsVos.add(carsVo);
            }
            RollCallGroupVo groupVo = new RollCallGroupVo(carGroupId);
            groupVo.setCarGroupName(name);
            groupVo.setRollCallCarsVos(rollCallCarsVos);
            groupVos.add(groupVo);
        }
        return groupVos;
    }

    @NotNull
    private List<RollCallGroupVo> getSearchValueRollCallGroupVos(RollCallCarsDto rollCallCarsDto, Long entId, List<Integer> allSupportRollCallMachineType) {
        List<RollCallGroupVo> groupVos = new ArrayList<>();

        List<CarDto> carDtos = carService.queryCarByEntIdAndNameAndImeiAndGroupId(entId, rollCallCarsDto.getName(),
                null, allSupportRollCallMachineType, 3000L);
        List<Long> carGroupIds = carDtos.stream().map(CarDto::getCarGroupId).distinct().collect(Collectors.toList());
        Map<Long, List<CarDto>> collect = carDtos.stream().collect(Collectors.groupingBy(CarDto::getCarGroupId, Collectors.toList()));

        List<CarGroupDto> byCarGroupIdBatch = carGroupService.getByCarGroupIdBatch(carGroupIds);
        byCarGroupIdBatch.forEach(carGroupDto -> {
            List<CarDto> cars = collect.get(carGroupDto.getCarGroupId());
            List<RollCallCarsVo> carsVos = BeanUtil.copyToList(cars, RollCallCarsVo.class);
            RollCallGroupVo rollCallGroupVo = RollCallGroupVo.builder().carGroupId(carGroupDto.getCarGroupId())
                    .carGroupName(carGroupDto.getName())
                    .rollCallCarsVos(carsVos)
                    .build();
            groupVos.add(rollCallGroupVo);
        });
        return groupVos;
    }

    @Override
    public RollCallBatchVo rollCallBatch(RollCallBatchDto reqDto, TokenUser user) {
        String lang = user.getLang();
        Long objectId = -1L;
        if (Objects.isNull(reqDto.getEntId())) {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            objectId = objectDto.getObjectId();
        } else {
            objectId = reqDto.getEntId();
        }

        if (CollectionUtil.isEmpty(reqDto.getImeis())) {
            return new RollCallBatchVo(0, 0, Collections.emptyList());
        }
        // 去重
        List<String> uniqueImeis = reqDto.getImeis().stream()
                .distinct()
                .collect(Collectors.toList());

        carService.getImeiMatchEntId(uniqueImeis, objectId);
        List<CarDto> cars = carService.getCarsMatchentIdAndImes(uniqueImeis, objectId);

        // 获取翻译
        Map<Integer, String> translate = languageTransService.translate(RollCallTranslation.TRANS_TYPE.getType(), RollCallTranslation.TRANS_CODE_LIST, lang);
        String doesNotExistTrans = translate.get(RollCallTranslation.DEVICE_DOES_NOT_EXIST.getTransCode());
        String doesNotSupportTrans = translate.get(RollCallTranslation.DEVICE_DOES_NOT_SUPPORT.getTransCode());


        // 查询支持点名的所有设备类型
        List<Integer> allSupportRollCallMachineType = rollCallCommandHandler.getAllSupportRollCallMachineType();
        Map<String, CarDto> imeiCarMap = cars.stream().collect(Collectors.toMap(CarDto::getImei, car -> car, (existing, replacement) -> existing));
        // 校验设备是否存在/支持
        List<CarDto> validDevice = new ArrayList<>();
        List<RollCallBathFailVo> failCarsReason = new ArrayList<>();
        uniqueImeis.forEach(imei -> {
            CarDto carDto = imeiCarMap.get(imei);
            if (Objects.isNull(carDto)) {
                failCarsReason.add(RollCallBathFailVo.builder().imei(imei).reason(doesNotExistTrans).build());
                return;
            }
            if (!allSupportRollCallMachineType.contains(carDto.getMachineType())) {
                failCarsReason.add(RollCallBathFailVo.builder().imei(imei).reason(doesNotSupportTrans).build());
                return;
            }
            validDevice.add(carDto);
        });

        // 异步下发点名指令
        rollCallThreadPool.execute(() -> {
            validDevice.forEach(car -> {
                rollCallCommandHandler.sendPointNameInstruction(car, user);
            });
        });


        return RollCallBatchVo.builder()
                .successCount(validDevice.size())
                .failCount(failCarsReason.size())
                .failCarsReason(failCarsReason)
                .build();
    }


}


