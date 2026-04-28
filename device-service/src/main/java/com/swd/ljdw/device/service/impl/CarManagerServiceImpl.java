package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.api.pojo.device.api.TransferBatchReqDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.MachineTypeConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.device.config.SnowFlakeComponent;
import com.swd.ljdw.device.constant.CarTypeConstant;
import com.swd.ljdw.device.constant.FuncPackType;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarMachineTypeReq;
import com.swd.ljdw.device.entity.dto.CarModifyExcelDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.SaleBatchDto;
import com.swd.ljdw.device.entity.dto.req.AllocateBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.SaleBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateCustomExpireTimeBatchReqDto;
import com.swd.ljdw.device.entity.dto.res.SaleBatchResDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarPreimportBatch;
import com.swd.ljdw.device.entity.po.CarPreimportBatchDetail;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ToClientCarServiceDto;
import com.swd.ljdw.device.enums.DistributorCarModifyExcelFieldEnum;
import com.swd.ljdw.device.enums.ServiceProviderCarModifyExcelFieldEnum;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarPreimportBatchDao;
import com.swd.ljdw.device.mapper.core.CarPreimportBatchDetailDao;
import com.swd.ljdw.device.mapper.core.CarPrerefillBatchDao;
import com.swd.ljdw.device.mapper.core.CarPrerefillBatchDetailDao;
import com.swd.ljdw.device.mapper.core.CarPreupgradeBatchDao;
import com.swd.ljdw.device.mapper.core.CarPreupgradeBatchDetailDao;
import com.swd.ljdw.device.mapper.core.SaasCarVersionMapper;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarAllocateService;
import com.swd.ljdw.device.service.CarImportService;
import com.swd.ljdw.device.service.CarManagerService;
import com.swd.ljdw.device.service.CarSaleService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarTransferService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.service.ToClientCarService;
import com.swd.ljdw.device.service.VideoDataPeriodService;
import com.swd.ljdw.device.service.VoiceService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.CarStatusUtil;
import com.swd.ljdw.device.util.ImeiUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service("carManagerService")
public class CarManagerServiceImpl implements CarManagerService {
    @Autowired
    private CarService carService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private CarTransferService carTransferService;
    @Autowired
    private CarImportService carImportService;
    @Autowired
    private UserService userService;
    @Autowired
    private ToClientCarService toClientCarService;
    @Autowired
    private CarSaleService carSaleService;
    @Autowired
    private CarAllocateService carAllocateService;

    public static final String ERROR_MSG = "第%d行：%s";
    @Autowired
    private CarPreimportBatchDao carPreimportBatchDao;
    @Autowired
    private CarPreimportBatchDetailDao carPreimportBatchDetailDao;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private SaasCarVersionMapper saasCarVersionMapper;
    @Autowired
    private CarPrerefillBatchDao carPrerefillBatchDao;
    @Autowired
    private CarPrerefillBatchDetailDao carPrerefillBatchDetailDao;
    @Autowired
    private CarPreupgradeBatchDao carPreupgradeBatchDao;
    @Autowired
    private CarPreupgradeBatchDetailDao carPreupgradeBatchDetailDao;
    @Autowired
    private AuthService authServiceImpl;
    @Autowired
    private VideoDataPeriodService videoDataPeriodService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private CarManagerService carManagerService;
    @Autowired
    private RenewalManageServiceImpl renewalManageService;

    private static final Integer INSERT = 1;
    private static final Integer UPDATE = 2;
    private static final Integer DELETE = 3;

    @Override
    public void transferBatch(TokenUser user, TransferBatchReqDto reqDto) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Long entId = reqDto.getEntId();
        SaleBatchDto saleBatchDto = carService.changeEnterpriseBatch(user, reqDto.getImeiList(), entId, utcNowTime);
        List<CarChangeInfoDto> carDtoList = saleBatchDto.getSuccess();
        if (CollectionUtils.isNotEmpty(carDtoList)) {
            // 转移记录
            CarTransfer transfer = new CarTransfer();
            transfer.setTransferCount(carDtoList.size());
            transfer.setOperateEntId(user.getEntId());
            transfer.setOperateEmployeeId(user.getUserId());
            transfer.setOperateEmployeeName(user.getUserName());
            transfer.setTargetEntId(entId);
            transfer.setCreateTime(utcNowTime);
            transfer.setCars(carDtoList);
            carTransferService.asyncHandleAndSave(transfer);

            List<Long> carIds = carDtoList.stream().map(CarChangeInfoDto::getCarId).collect(Collectors.toList());
            renewalManageService.updateEntId(entId, carIds);
        }
    }
    
    @Override
    public List<Long> updateCustomExpireTimeBatch(TokenUser tokenUser, UpdateCustomExpireTimeBatchReqDto reqDto) {
        List<Long> carIdList = reqDto.getCarIdList();
        //判断对车辆是否有权限
        for (Long carId : carIdList) {
            authServiceImpl.checkDeviceAuth(tokenUser, carId);
        }

        return carService.updateCustomExpireTimeBatch(carIdList, reqDto.getCustomExpireTime(), tokenUser);
    }

    @Override
    @GlobalTransactional
    public List<String> editCarBatch(TokenUser user, List<String> carStrings) {
        List<String> errorMsgList = new ArrayList<>();
        int size = carStrings.size();
        if (size < 2) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        List<CarModifyExcelDto> importCars = new ArrayList<>();

        if (EntType.DISTRIBUTOR.getValue().equals(user.getEntType())) {
            extractedDistributor(carStrings, errorMsgList, importCars);
        } else if (EntType.SERVICE_PROVIDER.getValue().equals(user.getEntType())) {
            extractedServiceProvider(carStrings, errorMsgList, importCars);
        }

        if (CollectionUtils.isEmpty(importCars)) {
            return errorMsgList;
        }

        Map<String, CarModifyExcelDto> imeiMap = importCars.stream().collect(Collectors.toMap(CarModifyExcelDto::getImei, Function.identity(), (v1, v2) -> v1));
        List<CarDto> carDtoList = carService.getByImeis(new ArrayList<>(imeiMap.keySet()));
        if (CollectionUtils.isEmpty(carDtoList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Map<String, CarDto> existCars = carDtoList.stream().collect(Collectors.toMap(CarDto::getImei, Function.identity()));

        for (String imei : imeiMap.keySet()) {
            if (!existCars.containsKey(imei)) {
                errorMsgList.add(String.format(ERROR_MSG, imeiMap.get(imei).getXh(), "imei不存在"));
            }
        }

        //修改车辆信息
        List<CarDto> updatedCarList = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            BeanUtil.copyPropertiesIgnoreNull(imeiMap.get(carDto.getImei()), carDto);
//            carService.update(carDto);
            carDto.setCustomExpireTime(null); // 避免sendCarJoinMQ中getCarJoinsByDto用户到期时间解析错误
            updatedCarList.add(carDto);
        }
        // 使用500条作为批量大小
        if (!updatedCarList.isEmpty()) {
            List<List<CarDto>> batches = com.google.common.collect.Lists.partition(updatedCarList, BatchLimitConstant.MAX_COUNT_500);
            for (List<CarDto> batch : batches) {
                carService.updateBatch(batch);
            }
        }
        
        // 发送更新消息
        sendCarJoinMQ(carDtoList, UPDATE);
        return errorMsgList;
    }

    private void extractedDistributor(List<String> carStrings, List<String> errorMsgList, List<CarModifyExcelDto> importCars) {
        CarModifyExcelDto importCar;
        List<String> fields = new ArrayList<>();
        for (int i = 0; i < carStrings.size(); i++) {
            String[] carFields = carStrings.get(i).split(",");
            // 解析属性
            if (i == 0) {
                DistributorCarModifyExcelFieldEnum.check(carFields);
                for (String carFiel : carFields) {
                    fields.add(DistributorCarModifyExcelFieldEnum.getField(carFiel));
                }
                continue;
            }
            importCar = new CarModifyExcelDto(i + 1);

            Field declaredField;
            boolean occurError = false;
            for (int j = 0; j < carFields.length; j++) {
                try {
                    declaredField = importCar.getClass().getDeclaredField(fields.get(j));
                    // 对imei特殊处理
                    if (fields.get(j).equals(DistributorCarModifyExcelFieldEnum.IMEI.getField())) {
                        if (StringUtil.isBlank(carFields[j])) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "imei为空"));
                            occurError = true;
                            break;
                        }
                        try {
                            carFields[j] = new BigDecimal(carFields[j]).toPlainString();
                        } catch (Exception e) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法imei"));
                            occurError = true;
                            break;
                        }
                        if (!ImeiUtil.isImei(carFields[j])) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法imei"));
                            occurError = true;
                            break;
                        }
                    }
                    // 对simNo特殊处理
                    if (fields.get(j).equals(DistributorCarModifyExcelFieldEnum.SIM_NO.getField())
                            && StringUtil.isNotBlank(carFields[j])) {
                        try {
                            carFields[j] = new BigDecimal(carFields[j]).toPlainString();
                        } catch (Exception e) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法simNo"));
                            occurError = true;
                            break;
                        }
                    }
                    if (StringUtil.isBlank(carFields[j])) {
                        continue;
                    }
                    declaredField.setAccessible(true);
                    declaredField.set(importCar, carFields[j]);
                } catch (Exception e) {
                    occurError = true;
                    errorMsgList.add(String.format(ERROR_MSG, i + 1, e.getMessage()));
                }

            }
            if (!occurError) {
                importCars.add(importCar);
            }
        }
    }

    private void extractedServiceProvider(List<String> carStrings, List<String> errorMsgList, List<CarModifyExcelDto> importCars) {
        CarModifyExcelDto importCar;
        List<String> fields = new ArrayList<>();
        for (int i = 0; i < carStrings.size(); i++) {
            String[] carFields = carStrings.get(i).split(",");
            // 解析属性
            if (i == 0) {
                ServiceProviderCarModifyExcelFieldEnum.check(carFields);
                for (String carFiel : carFields) {
                    fields.add(ServiceProviderCarModifyExcelFieldEnum.getField(carFiel));
                }
                continue;
            }
            importCar = new CarModifyExcelDto(i + 1);

            Field declaredField;
            boolean occurError = false;
            for (int j = 0; j < carFields.length; j++) {
                try {
                    declaredField = importCar.getClass().getDeclaredField(fields.get(j));
                    // 对imei特殊处理
                    if (fields.get(j).equals(ServiceProviderCarModifyExcelFieldEnum.IMEI.getField())) {
                        if (StringUtil.isBlank(carFields[j])) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "imei为空"));
                            occurError = true;
                            break;
                        }
                        try {
                            carFields[j] = new BigDecimal(carFields[j]).toPlainString();
                        } catch (Exception e) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法imei"));
                            occurError = true;
                            break;
                        }
                        if (!ImeiUtil.isImei(carFields[j])) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法imei"));
                            occurError = true;
                            break;
                        }
                    }
                    // 对simNo特殊处理
                    if (fields.get(j).equals(ServiceProviderCarModifyExcelFieldEnum.SIM_NO.getField())
                            && StringUtil.isNotBlank(carFields[j])) {
                        try {
                            carFields[j] = new BigDecimal(carFields[j]).toPlainString();
                        } catch (Exception e) {
                            errorMsgList.add(String.format(ERROR_MSG, i + 1, "非法simNo"));
                            occurError = true;
                            break;
                        }
                    }
                    if (StringUtil.isBlank(carFields[j])) {
                        continue;
                    }
                    declaredField.setAccessible(true);
                    declaredField.set(importCar, carFields[j]);
                } catch (Exception e) {
                    occurError = true;
                    errorMsgList.add(String.format(ERROR_MSG, i + 1, e.getMessage()));
                }

            }
            if (!occurError) {
                importCars.add(importCar);
            }
        }
    }

    @Override
    public void resetBatch(Long userId, List<String> imeis, Long funcPackId) {
        imeis = imeis.stream().distinct().collect(Collectors.toList());
        List<String> errorImeis = ListUtils.partition(imeis, 25).stream().parallel().flatMap(batchImeis -> {
            try {
                log.info("正在分批重置设置，批次imei：[{}]", JSON.toJSONString(batchImeis));
                List<CarDto> cars = carService.getByImeisServiceTimeOrigin(batchImeis);
                if (CollectionUtils.isEmpty(cars)) {
                    return Stream.empty();
                }

                // C端设备
                List<CarDto> clientCars = cars.stream().filter(car -> Objects.nonNull(car.getClientServiceStatus()) && car.getClientServiceStatus() != 0).collect(Collectors.toList());
                Map<String, Long> imei2OldCarId = clientCars.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));

                // 批量重置
                carManagerService.resetBatch(cars);

                clientCars.forEach(clientCar -> {
                    handlePack(imei2OldCarId.get(clientCar.getImei()), clientCar, userId, funcPackId);
                });
                log.info("设备重置成功，imei：[{}]", JSON.toJSONString(batchImeis));
                return Stream.empty();
            } catch (Exception e) {
                log.error("重置设备失败，批次imei：[{}]", JSON.toJSONString(batchImeis), e);
                return batchImeis.stream();
            }
        }).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(errorImeis)) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    @GlobalTransactional
    public void resetBatch(List<CarDto> cars) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowTime = DateTimeUtil.getNowTime();

        List<Long> oldCarIds = cars.stream().map(CarDto::getCarId).collect(Collectors.toList());
        List<SaasCarVersion> saasCarVersions = saasCarVersionService.getByCarIds(oldCarIds);
        log.info("批量重置设备 设备信息：{}", JSON.toJSONString(oldCarIds));
        // 删除设备
        carService.del(oldCarIds);

        for (CarDto car : cars) {
            //重置平台到期时间
            String oldServiceTime = car.getServiceTime();
            Integer lifeTime = CarConstant.LIFE_LONG;
            if (StringUtil.isNotBlank(oldServiceTime)) {
                if (!DateTimeUtil.compare_date(sdf, CarStatusUtil.comparelifeLongFreeTime, oldServiceTime)) {
                    String newServiceTime = DateTimeUtil.add(nowTime, 1, Calendar.YEAR);
                    car.setServiceTime(newServiceTime);
                    car.setCustomExpireTime(car.getServiceTime());
                    lifeTime = CarConstant.ONE_YEAR;
                }
            }
            //更新redis
            car.setSaleTime(null);
            car.setCreateTime(nowTime);
            car.setUpdateTime(nowTime);
            car.setJoinTime(nowTime);
            car.setActiveTime(null);

            //入库DB
            car.setRemark("");
            car.setImeiLoginFlag(null);
            car.setFuelConsumption(null);

            // 添加视频周期规则
            videoDataPeriodService.handleVideoVersionCar(Collections.singletonList(car.getCarId()), car.getVersionId(), lifeTime);
        }

        // 重新添加设备
        carService.batchInsert(cars);

        // 删除原来的版本信息
        LambdaUpdateWrapper<SaasCarVersion> updateWrapper = Wrappers.lambdaUpdate(SaasCarVersion.class)
                .set(SaasCarVersion::getDeleted, YesOrNoConstant.YES)
                .set(SaasCarVersion::getStatus, VersionConstant.VersionStatus.EXPIRED)
                .in(SaasCarVersion::getCarId, oldCarIds);
        saasCarVersionService.updateByWrapper(updateWrapper);

        // 重新插入版本信息
        Date utcDate = DateTimeUtil.getUTCDate();
        Map<String, Long> newCarIdMap = cars.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));
        saasCarVersions.forEach(saasCarVersion -> {
            Long id = IdUtil.getSnowflakeNextId();
            saasCarVersion.setId(id);
            saasCarVersion.setCreateTime(utcDate);
            saasCarVersion.setUpdateTime(utcDate);
            saasCarVersion.setCarId(newCarIdMap.get(saasCarVersion.getImei()));
            saasCarVersion.setStatus(VersionConstant.VersionStatus.NO_ENABLE);
            saasCarVersion.setDeleted(YesOrNoConstant.NO);
        });
        saasCarVersionService.saveBatch(saasCarVersions);

        String[] deviceVersionKeys = oldCarIds.stream().map(oldCarId -> RedisConstant.DEVICE_VERSION_KEY + oldCarId).toArray(String[]::new);
        redisService.delPipeline(deviceVersionKeys);
        Map<Long, SaasCarVersion> saasCarVersionMap = saasCarVersions.stream().collect(Collectors.toMap(SaasCarVersion::getCarId, Function.identity()));
        for (CarDto car : cars) {
            Boolean isLifeCard = DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), CarStatusUtil.comparelifeLongFreeTime, car.getServiceTime());
            if (isLifeCard){
                redisService.add(RedisConstant.DEVICE_VERSION_KEY+car.getCarId(), saasCarVersionMap.get(car.getCarId()).getVersionId().toString());
            } else {
                long seconds = DateTimeUtil.diffSeconds(car.getCustomExpireTime(), DateTimeUtil.getNowTime());
                if (seconds > 0){
                    redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+car.getCarId(), saasCarVersionMap.get(car.getCarId()).getVersionId().toString(), seconds, TimeUnit.SECONDS);
                }
            }
        }
        delCarJoin(oldCarIds);
    }

    private void delCarJoin(List<Long> oldCarIds) {
        List<CarJoin> delCarJoins = oldCarIds.stream()
                .map(v -> {
                    CarJoin carJoin = new CarJoin();
                    carJoin.setCarId(v);
                    return carJoin;
                })
                .collect(Collectors.toList());
        mQProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(null, null, delCarJoins));
    }

    @Override
    @GlobalTransactional
    public void resetBatch(CarDto car) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowTime = DateTimeUtil.getNowTime();
        /** 删除设备录音及消息 */
        voiceService.delByImei(car.getImei());
        
        Long deletedCarId = car.getCarId();
        SaasCarVersion saasCarVersion = saasCarVersionService.getByCarId(deletedCarId);

        /**删除设备*/
        carService.del(deletedCarId);

        //重置平台到期时间
        String oldServiceTime = car.getServiceTime();
        Integer lifeTime = CarConstant.LIFE_LONG;
        if (StringUtil.isNotBlank(oldServiceTime)) {
            if (!DateTimeUtil.compare_date(sdf, CarStatusUtil.comparelifeLongFreeTime, oldServiceTime)) {
                String newServiceTime = DateTimeUtil.add(nowTime, 1, Calendar.YEAR);
                car.setServiceTime(newServiceTime);
                car.setCustomExpireTime(car.getServiceTime());
                lifeTime = CarConstant.ONE_YEAR;
            }
        }
        //更新redis
        car.setSaleTime(null);
        car.setCreateTime(nowTime);
        car.setUpdateTime(nowTime);
        car.setJoinTime(nowTime);
        car.setActiveTime(null);

        //入库DB
        car.setRemark("");
        car.setImeiLoginFlag(null);
        car.setFuelConsumption(null);

        /**重新添加设备*/
        carService.insert(car);

        // 添加视频周期规则
        ArrayList<Long> carIdList = Lists.newArrayList();
        carIdList.add(car.getCarId());
        videoDataPeriodService.handleVideoVersionCar(carIdList, car.getVersionId(), lifeTime);

        // 删除原来的版本信息
        List<Long> deletedCarIds = Lists.newArrayList();
        deletedCarIds.add(deletedCarId);
        LambdaUpdateWrapper<SaasCarVersion> updateWrapper = Wrappers.lambdaUpdate(SaasCarVersion.class)
                .set(SaasCarVersion::getDeleted, YesOrNoConstant.YES)
                .set(SaasCarVersion::getStatus, VersionConstant.VersionStatus.EXPIRED)
                .in(SaasCarVersion::getCarId, deletedCarIds);
        saasCarVersionService.updateByWrapper(updateWrapper);


        // 重新插入版本信息
        Date utcDate = DateTimeUtil.getUTCDate();
        Long id = IdUtil.getSnowflakeNextId();
        saasCarVersion.setId(id);
        saasCarVersion.setCreateTime(utcDate);
        saasCarVersion.setUpdateTime(utcDate);
        saasCarVersion.setCarId(car.getCarId());
        saasCarVersion.setStatus(VersionConstant.VersionStatus.NO_ENABLE);
        saasCarVersion.setDeleted(YesOrNoConstant.NO);
        saasCarVersionService.save(saasCarVersion);

        redisService.del(RedisConstant.DEVICE_VERSION_KEY+deletedCarId);
        Boolean isLifeCard = DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), CarStatusUtil.comparelifeLongFreeTime, car.getServiceTime());
        if (isLifeCard){
            redisService.add(RedisConstant.DEVICE_VERSION_KEY+car.getCarId(), saasCarVersion.getVersionId().toString());
        } else {
            long seconds = DateTimeUtil.diffSeconds(car.getCustomExpireTime(), DateTimeUtil.getNowTime());
            if (seconds > 0){
                redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+car.getCarId(), saasCarVersion.getVersionId().toString(), seconds, TimeUnit.SECONDS);
            }
        }
        sendCarJoinMQ(Collections.singletonList(CarDto.builder().carId(deletedCarId).build()), DELETE);
    }

    /**
     * 属于C端设备,则重新添加设备服务信息和设备功能
     */
    private void handlePack(Long oldCarId, CarDto car, Long userId, Long funcPackId) {
        ToClientCarServiceDto carServiceDto = new ToClientCarServiceDto(Collections.singletonList(car));
        carServiceDto.setUserId(userId);
        carServiceDto.setFuncPackType(FuncPackType.PACKAGE);
        carServiceDto.setFuncPackId(funcPackId);
        toClientCarService.asyncHandleAndSave(carServiceDto);
        log.info("C端设备重置,旧carId={}重置成新carId={},重置时间(UTC)={}", oldCarId, car.getCarId(), DateTimeUtil.getUTCNowTime());
    }

    @Override
    @GlobalTransactional
    public JsonResult<Map<String, Object>> updateCarMachineTypeBatch(TokenUser tokenUser, CarMachineTypeReq params) {
        MachineType byMachineTypeId = machineTypeService.getByMachineTypeId(params.getNewMachineTypeId());
        if (byMachineTypeId == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<String> imeis = params.getImeis();
        List<String> imeis2 = new ArrayList<>();
        String lang = params.getLang();
        
        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(tokenUser.getEntId());
        String[] arr = imeis.toArray(new String[0]);
        List<CarDto> carDtoList = carService.getActiveTimeByImeiBatch(arr, enterprise.getParentLink());
        if (carDtoList.isEmpty()) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (carDtoList.size() != imeis.size()) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }

        //终生卡设备无法修改成视频设备型号
        List<String> lifeVerToVideo = new ArrayList<>();
        //视频Pro版设备无法修改成非视频设备型号
        List<String> videoProVerToNonVideo = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            Boolean isLifeCard = DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), CarStatusUtil.comparelifeLongFreeTime, carDto.getServiceTime());

            MachineType machineType = machineTypeService.getByMachineTypeId(carDto.getMachineType());
            if (machineType != null) {
                String type = machineType.getMachineTypeName();
                String imei = carDto.getImei().substring(carDto.getImei().length() - 6, carDto.getImei().length());
                String typeByimei = type + "-" + imei;
                if (!typeByimei.equals(carDto.getMachineName())) {
                    imeis2.add(carDto.getImei());
                    imeis.remove(carDto.getImei());
                }

                if (MachineTypeConstant.MACHINE_TYPE_VIDEO.equals(byMachineTypeId.getMachineType())) {
                    if(Objects.equals(carDto.getPackVersion(), VersionConstant.BASE_VERSION)){
                        continue;
                    }
                    if (isLifeCard) {
                        lifeVerToVideo.add(carDto.getImei());
                        imeis.remove(carDto.getImei());
                        imeis2.remove(carDto.getImei());
                    }
                } else {
                    if (Objects.equals(carDto.getPackVersion(), VersionConstant.VIDEO_VERSION)) {
                        videoProVerToNonVideo.add(carDto.getImei());
                        imeis.remove(carDto.getImei());
                        imeis2.remove(carDto.getImei());
                    }
                }
            }
        }

        //查询是否是视频设备
        Integer deviceType = null;
        if (MachineTypeID.MACHINE_TYPE_VIDEO.equals(byMachineTypeId.getMachineType())) {
            deviceType = CarConstant.DEVICE_TYPE_VIDEO;
        } else {
            deviceType = CarConstant.DEVICE_TYPE_OTHER;
        }

        if (!imeis.isEmpty()) {
            //1.批量修改设备类型
            carService.updateCarMachineTypeBatch(byMachineTypeId.getMachineTypeName(), imeis, params.getNewMachineTypeId(), byMachineTypeId.getWireless(), deviceType);
        }
        if (!imeis2.isEmpty()) {
            //2.自定义的设备名称的不修改设备名称
            carService.updateTcarTypeBatch(byMachineTypeId.getMachineTypeName(), imeis2, params.getNewMachineTypeId(), byMachineTypeId.getWireless(), deviceType);
            imeis.addAll(imeis2);
        }
        
        List<CarDto> validCarDtos = carDtoList.stream().filter(car ->
                (!imeis.isEmpty() && imeis.contains(car.getImei())) ||
                        (!imeis2.isEmpty() && imeis2.contains(car.getImei()))).collect(Collectors.toList());
        this.sendCarJoinMQ(validCarDtos, UPDATE);
        
        if (!imeis.isEmpty() || !imeis2.isEmpty()) {
            //2. 批量更新至redis
            carService.updateBatchCarToRedis(imeis, params.getNewMachineTypeId(), byMachineTypeId.getWireless());
        }

        Map<String, Object> res = new HashMap<>();
        res.put("success", imeis);
        res.put("lifeVerToVideo", lifeVerToVideo);
        res.put("videoProVerToNonVideo", videoProVerToNonVideo);
        res.put("successCount", imeis.size());
        res.put("failCount", lifeVerToVideo.size() + videoProVerToNonVideo.size());
        return JsonResponseUtil.succ(res);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaleBatchResDto saleBatch(TokenUser tokenUser, SaleBatchReqDto reqDto) {
        SaleBatchResDto saleBatchResDto = new SaleBatchResDto();
        Set<String> imeiSet = reqDto.getImeiList();
        List<String> outServiceTimeList = Collections.emptyList();
        String customExpireTime = reqDto.getCustomExpireTime();
        if (StringUtils.isNotBlank(customExpireTime)) {
            List<CarDto> carList = carService.getByImeis(new ArrayList<>(imeiSet));
            Map<Long, String> carIdImeiMap = carList.stream()
                    .collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei, (oldValue, newValue) -> oldValue));
            List<Long> invalidCustomExpireTimeCarIdList = carService.filterAndGetInvalidCustomExpireTimeCarIdList(carList, customExpireTime);
            outServiceTimeList = invalidCustomExpireTimeCarIdList.stream()
                    .map(carIdImeiMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            carService.updateCustomExpireTimeBatchByCar(carList, customExpireTime, tokenUser);
            outServiceTimeList.forEach(imeiSet::remove);
        }

        if (CollectionUtils.isNotEmpty(imeiSet)) {
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            Long entId = reqDto.getEntId();
            SaleBatchDto saleBatchDto = carService.changeEnterpriseBatch(tokenUser, imeiSet, entId, utcNowTime);
            List<CarChangeInfoDto> carDtoList = saleBatchDto.getSuccess();

            if (CollectionUtils.isNotEmpty(carDtoList)) {
                // 销售记录
                CarSale carSale = new CarSale();
                carSale.setSaleCount(carDtoList.size());
                carSale.setOperateEntId(tokenUser.getEntId());
                carSale.setOperateEmployeeId(tokenUser.getUserId());
                carSale.setOperateEmployeeName(tokenUser.getUserName());
                carSale.setTargetEntId(entId);
                carSale.setCreateTime(utcNowTime);
                carSale.setCars(carDtoList);
                carSale.setRemark(reqDto.getRemark());
                carSaleService.asyncHandleAndSave(carSale);
                saleBatchResDto.setSuccess(carDtoList.stream().map(CarChangeInfoDto::getImei).collect(Collectors.toList()));
            }
            if (CollectionUtils.isNotEmpty(saleBatchDto.getExist())) {
                saleBatchResDto.setExist(saleBatchDto.getExist());
            }
        }
        if (CollectionUtils.isNotEmpty(outServiceTimeList)) {
            saleBatchResDto.setOutServiceTime(outServiceTimeList);
        }
        return saleBatchResDto;
    }

    @Override
    @Deprecated
    public void allocateBatch(TokenUser tokenUser, AllocateBatchReqDto reqDto) {
        Long deptIdByEmployeeId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Long deptId = reqDto.getDeptId();
        List<CarChangeInfoDto> carDtoList = carService.changeDepartmentBatch(reqDto.getImeiList(), deptId, utcNowTime);

        CarAllocate carAllocate = new CarAllocate();
        carAllocate.setAllocateCount(carDtoList.size());
        carAllocate.setOperateDeptId(deptIdByEmployeeId);
        carAllocate.setOperateEmployeeId(tokenUser.getUserId());
        carAllocate.setOperateEmployeeName(tokenUser.getUserName());
        carAllocate.setTargetDeptId(deptId);
        carAllocate.setCreateTime(utcNowTime);
        carAllocate.setCars(carDtoList);
        carAllocateService.asyncHandleAndSave(carAllocate);
    }


    @Override
    public List<MutiError> addBatch(RemoteCarAddBatchReqDto reqDto) {
        Long batchId = reqDto.getBatchId();
        CarPreimportBatch carPreimportBatch = carPreimportBatchDao.get(batchId);
        if (Objects.isNull(carPreimportBatch)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long entId = carPreimportBatch.getEntId();
        Long targetEntId = carPreimportBatch.getTargetEntId();
        RemoteEnterpriseBriefInfoDto operateEnt = userService.getEnterpriseById(entId);
        if (Objects.isNull(operateEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        RemoteEnterpriseBriefInfoDto targetEnt = userService.getEnterpriseById(targetEntId);
        if (Objects.isNull(targetEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
//        RemoteDepartmentDto departmentDto = userService.getRootDepartment(targetEntId);
        RemoteEmployeeBriefInfoDto employee = userService.getEmployee(carPreimportBatch.getEmployeeId());
        if (Objects.isNull(employee)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        // 导入异常的imei
        List<String> errorImeiList = new LinkedList<>();
        // 处理设备导入
        Integer packVersion = VersionConstant.getPackVersion(reqDto.getFuncPackId());
        List<CarDto> successCarList = handleCarImport(carPreimportBatch, reqDto.getServiceTime(), packVersion, reqDto.getFuncPackId());
        // 删除客户树缓存
        List<Long> successEntIds = successCarList.stream().map(CarDto::getEntId).distinct().collect(Collectors.toList());
//        enterpriseService.deleteRedisTreeBatch(successEntIds);
        
        // 处理设备导入记录
        handleCarImportLog(successCarList, employee, reqDto, operateEnt, targetEnt);
        handleFuncPack(successCarList, reqDto.getFuncPackId(), reqDto.getLifetime());
        List<MutiError> multiErrors = new LinkedList<>();
        handleErrorImei(multiErrors, successCarList, null, errorImeiList);
        int affected = carPreimportBatchDao.delete(batchId);
        if (affected > 0) {
            int size = successCarList.size();
            int index = size/BatchLimitConstant.MAX_COUNT_1000 +1;
            for (int i = 0; i < index; i++) {
                carPreimportBatchDetailDao.deleteBatch(batchId, BatchLimitConstant.MAX_COUNT_1000);
            }
        }
        return multiErrors;
    }


    @Override
    public void deleteCarPrefillBatch(Long carBatchId){
        int affected = carPrerefillBatchDao.delete(carBatchId);
        if (affected > 0) {
            carPrerefillBatchDetailDao.deleteBatch(carBatchId);
        }
    }

    @Override
    public void deleteCarPreUpgradeBatch(Long carBatchId){
        int affected = carPreupgradeBatchDao.delete(carBatchId);
        if (affected > 0) {
            carPreupgradeBatchDetailDao.deleteBatch(carBatchId);
        }
    }

    @Override
    public void updateCarJoin(List<Long> carIds) {
        List<CarDto> carDtos = carService.getByCarIds(carIds);
        sendCarJoinMQ(carDtos, UPDATE);
    }

    private void handleFuncPack(List<CarDto> successCarList, Long funcPackId, Integer lifetime) {
        List<SaasCarVersion> saasCarVersionList = successCarList.stream()
                .map(car -> SaasCarVersion.getInstanceForImport(car, funcPackId, lifetime))
                .collect(Collectors.toList());
        // 保存车辆版本关联表 5000条数据
        List<List<SaasCarVersion>> partition = com.google.common.collect.Lists.partition(saasCarVersionList, BatchLimitConstant.MAX_COUNT_1000);
        for (List<SaasCarVersion> orderCarBatches : partition) {
            saasCarVersionMapper.insertBatch(orderCarBatches);
//            saasOrderCarBatchMapper.insertBatch(orderCarBatches);
        }
//        saasCarVersionService.saveBatch(saasCarVersionList);
    }

    private void handleCarImportLog(List<CarDto> successCarList, RemoteEmployeeBriefInfoDto employee, RemoteCarAddBatchReqDto reqDto, RemoteEnterpriseBriefInfoDto operateEnt, RemoteEnterpriseBriefInfoDto targetEnt) {
        if (CollUtil.isEmpty(successCarList)) {
            return;
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        List<List<CarDto>> subList = ListUtils.subList(successCarList, BatchLimitConstant.MAX_COUNT_5000);
//        for (List<CarDto> sub : subList) {
        CarImport carImport = new CarImport();
        carImport.setOperateEntId(operateEnt.getEntId());
        carImport.setOperateEntName(operateEnt.getEntName());
        carImport.setOperateEmployeeId(employee.getEmployeeId());
        carImport.setOperateEmployeeName(employee.getUserName());
        carImport.setTargetEntId(targetEnt.getEntId());
        carImport.setTargetEntName(targetEnt.getEntName());
        carImport.setImportCount(successCarList.size());
        carImport.setCreateTime(utcNowTime);
        carImport.setFuncPackType(reqDto.getFuncPackType());
        carImport.setFuncPackId(reqDto.getFuncPackId());
        carImport.setFuncPackName(reqDto.getFuncPackName());
        carImport.setPackVersion(VersionConstant.getPackVersion(reqDto.getFuncPackId()));
        carImport.setLifetime(reqDto.getLifetime());
        carImport.setCars(successCarList);
        carImport.setBusTradeNo(reqDto.getBusTradeNo());
//        }
        carImportService.asyncHandleAndSave(carImport);
    }

    private List<CarDto> handleCarImport(CarPreimportBatch carPreimportBatch, String serviceTime, Integer packVersion, Long versionId) {
        List<CarDto> carDtoList = new LinkedList<>();
        List<CarPreimportBatchDetail> detailList = carPreimportBatchDetailDao.getBatchDetail(carPreimportBatch.getBatchId());
        String nowTime = DateTimeUtil.getNowTime();
        List<Car> carList = Lists.newArrayList();
        List<Long> deleteEntIds = Lists.newArrayList();
        List<CarJoin> insertList = Lists.newArrayList();
        Map<String, Map<String, String>> hsetBatchMap = new HashMap<>();
        for (CarPreimportBatchDetail detail : detailList) {
            String imei = detail.getImei();
            String imeiSuffix = imei.substring(9, 15);
            CarDto carDto = new CarDto();
            carDto.setEntId(carPreimportBatch.getTargetEntId());
            carDto.setImei(imei);
            carDto.setIccid(detail.getIccid());
            // 密码默认为IMEI号后6位
            carDto.setPassword(MD5PasswordUtil.MD5(imeiSuffix));
            carDto.setMachineType(carPreimportBatch.getMachineTypeId());
            Integer machineTypeId = carDto.getMachineType();
            carDto.setMachineName(detail.getMachineName());
            carDto.setCarNO(carDto.getMachineName());
            carDto.setServiceTime(serviceTime);
            carDto.setCustomExpireTime(serviceTime);
            carDto.setPackVersion(packVersion);
            carDto.setVersionId(versionId);
            carDto.setJoinTime(nowTime);
            carDto.setCreateTime(nowTime);
            carDto.setUpdateTime(nowTime);
            // 分别设置carType默认值
            if (MachineTypeConstant.PET_TYPES.contains(machineTypeId)) {
                carDto.setCarType(CarTypeConstant.PET);
            } else if (MachineTypeConstant.ANIMAL_TYPES.contains(machineTypeId)) {
                carDto.setCarType(CarTypeConstant.LIVESTOCK);
            } else {
                carDto.setCarType(CarTypeConstant.CAR);
            }
            MachineType machineType = machineTypeService.getByMachineTypeId(carDto.getMachineType());
            if (machineType == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Integer type = machineType.getMachineType();
            Long carId = SnowFlakeComponent.getInstance().nextId();
            carDto.setCarId(carId);
            //默认不是C端设备
            carDto.setClientServiceStatus(0);
            carDto.setCarGroupId(0L);
            CarStatusUtil.setServiceState(carDto);
            carDto.setDeviceType(MachineTypeID.MACHINE_TYPE_VIDEO.equals(type) ? CarConstant.DEVICE_TYPE_VIDEO : CarConstant.DEVICE_TYPE_OTHER);
            carDto.setJoinTime(carDto.getJoinTime() == null ? DateTimeUtil.getNowTime() : carDto.getJoinTime());

            // 添加设备
            Car car = CarConvertor.INSTANCE.savePoFromDto(carDto);
            // imeiReverse, machineNameReverse, carNOReverse, simNOReverse
            car.setImeiReverse(StringUtils.reverse(carDto.getImei()));
            car.setMachineNameReverse(StringUtils.reverse(carDto.getMachineName()));
            car.setCarNOReverse(StringUtils.reverse(carDto.getCarNO()));
            car.setSimNOReverse(StringUtils.reverse(carDto.getSimNO()));
            carList.add(car);
            deleteEntIds.add(carDto.getEntId());
            insertList.add(CarConvertor.INSTANCE.carDtoToCarJoin(carDto));

            // 添加车辆id到redis RedisUtil.getTerHashId(carDto.getImei()), map
            HashMap<String, String> map = new HashMap<>();
            map.put(RedisConstant.REDIS_TER_ID, String.valueOf(carDto.getCarId()));
            map.put(RedisConstant.REDIS_TER_TYPE, machineType.getMachineTypeId() + "," + (Boolean.TRUE.equals(machineType.getWireless()) ? "1" : "0"));
            hsetBatchMap.put(RedisConstant.getTerHashId(carDto.getImei()), map);
            carDtoList.add(carDto);
        }
        // 批量插入car
        List<List<Car>> partition = com.google.common.collect.Lists.partition(carList, BatchLimitConstant.MAX_COUNT_1000);
        for (List<Car> cars : partition) {
            carService.insertBatch(cars);
        }
        // 异步处理缓存不影响主流程
        monitorThreadPool.submit(()->{
            redisService.hsetBatch(hsetBatchMap);
            SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
            syncCarJoinMsg.setInsertList(insertList);
            mQProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
        });
        return carDtoList;
    }


    private void handleErrorImei(List<MutiError> multiErrors, List<CarDto> successCarList, List<String> existsImeiList, List<String> errorImeiList) {
        if (CollectionUtils.isNotEmpty(successCarList)) {
            List<RemoteCarAddBatchDetailDto> detailDtoList = BeanUtil.copyToList(successCarList, RemoteCarAddBatchDetailDto.class);
            multiErrors.add(new MutiError("200", "成功导入的imei号", JSONArray.toJSONString(detailDtoList)));
        }
        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            multiErrors.add(new MutiError("-20008", "IMEI号已经存在", existsImeiList));
        }
        if (CollectionUtils.isNotEmpty(errorImeiList)) {
            multiErrors.add(new MutiError("-20020", "车辆导入失败的imei", errorImeiList));
        }
    }
    
    /**
     * 发送车辆连表更新消息
     * @param carDto 车辆实例
     * @param operateType 操作类型： 1：插入， 2：更新， 3：删除
     */
    private void sendCarJoinMQ(List<CarDto> carDto, Integer operateType) {
        sendCarJoinMQ(carDto, null, operateType, null);
    }
    
    /**
     * 发送车辆连表更新消息
     * @param carDto 车辆实例
     * @param operateType 操作类型： 1：插入， 2：更新， 3：删除
     */
    private void sendCarJoinMQ(List<CarDto> carDto, List<CarDto> carDto2, Integer operateType, Integer operateType2) {
        sendCarJoinMQ(carDto, carDto2, null, operateType, operateType2, null);
    }
    
    /**
     * 发送车辆连表更新消息
     * @param carDto 车辆实例
     * @param operateType 操作类型： 1：插入， 2：更新， 3：删除
     */
    private void sendCarJoinMQ(List<CarDto> carDto, List<CarDto> carDto2, List<CarDto> carDto3, Integer operateType, Integer operateType2, Integer operateType3) {
        List<CarJoin> carJoinsInsert = new ArrayList<>();
        List<CarJoin> carJoinsUpdate = new ArrayList<>();
        List<CarJoin> carJoinsDelete = new ArrayList<>();
        
        processCarJoins(carDto, operateType, carJoinsInsert, carJoinsUpdate, carJoinsDelete);
        processCarJoins(carDto2, operateType2, carJoinsInsert, carJoinsUpdate, carJoinsDelete);
        processCarJoins(carDto3, operateType3, carJoinsInsert, carJoinsUpdate, carJoinsDelete);
        
        mqProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(
                carJoinsInsert,
                carJoinsUpdate,
                carJoinsDelete
        ));
    }
    
    private void processCarJoins(List<CarDto> carDto, Integer operateType, List<CarJoin> carJoinsInsert, List<CarJoin> carJoinsUpdate, List<CarJoin> carJoinsDelete) {
        if (CollectionUtils.isEmpty(carDto) || operateType == null) {
            return;
        }
        // 拼接发送渠道
        List<CarJoin> carJoins = getCarJoinsByDto(carDto, operateType);
        if (operateType.equals(INSERT)) {
            carJoinsInsert.addAll(carJoins);
        } else if (operateType.equals(UPDATE)) {
            carJoinsUpdate.addAll(carJoins);
        } else if (operateType.equals(DELETE)) {
            carJoinsDelete.addAll(carJoins);
        }
    }
    
    private List<CarJoin> getCarJoinsByDto(List<CarDto> carDto, Integer operateType) {
        List<CarJoin> carJoins = new ArrayList<>();
        carDto.forEach(car ->{
            CarJoin carJoin = new CarJoin();
            BeanUtils.copyProperties(car, carJoin);
            if (StringUtils.isNotBlank(car.getCustomExpireTime())) {
                carJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(car.getCustomExpireTime()));
            }
            LocalDateTime utcNowTime = DateTimeUtil.string2LocalDateTime(DateTimeUtil.getUTCNowTime());
            if (INSERT.equals(operateType)) {
                carJoin.setCreateTime(utcNowTime);
            }
            carJoin.setUpdateTime(utcNowTime);
            carJoins.add(carJoin);
        });
        return carJoins;
    }
}