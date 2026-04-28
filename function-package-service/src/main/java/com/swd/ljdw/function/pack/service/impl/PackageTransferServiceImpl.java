package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.CarServiceStatusConstant;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.constant.PackageCategoryConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.UserDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferDetail;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OldEquipmentMarginVo;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.entity.pojo.dto.ResetDeviceDto;
import com.swd.ljdw.function.pack.entity.pojo.function.*;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.enums.AddedFunctionEnum;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarManagerService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.ClientCarServiceService;
import com.swd.ljdw.function.pack.service.feign.UserService;
import com.swd.ljdw.function.pack.strategy.ship.ShipFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author yanzu
 * @description 套餐转移
 * @create 2023-08-24 15:32
 **/
@Service
@Slf4j
public class PackageTransferServiceImpl implements PackageTransferService {

    @Autowired
    private CarService carService;

    @Autowired
    private FunctionService functionService;

    @Autowired
    private CarFunctionService carFunctionService;

    @Autowired
    private ClientCarServiceService clientCarServiceService;

    @Autowired
    private FunctionOverlayService functionOverlayService;

    @Autowired
    private FunctionLevelService functionLevelService;

    @Autowired
    private ClientOrderService clientOrderService;

//    @Autowired
//    private RemoteServiceProviderService serviceProviderService;

    @Autowired
    private IPackageTransferRecordService packageTransferRecordService;

    @Autowired
    private IPackageTransferDetailService packageTransferDetailService;

    @Autowired
    private UserService userService;

    @Autowired
    private ClientOrderPackageFunctionRuleLogService functionRuleLogService;

    @Autowired
    private CarManagerService carManagerService;


    @Override
    public List<OldEquipmentMarginVo> getOldEquipmentMargin(String imei) {
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarFunction carFunction = carFunctionService.getByCarId(car.getCarId());
        return generateMarginInfo(carFunction);
    }

    private List<OldEquipmentMarginVo> generateMarginInfo(CarFunction carFunction) {
        List<OldEquipmentMarginVo> list = new ArrayList<>();
        supplementFunctionList(carFunction);
        Long carId = carFunction.getCarId();
        List<ClientOrderPackageFunctionRuleLog> ruleLogs = getInitFuncRuleLog(carId);
        List<Long> funcIds = functionService.getFuncIdsByFuncCode(carFunction.getFuncCodeList());
        for (Long funcId : funcIds) {
            Integer category = ShipFactory.getCategory(funcId);
            if (category.compareTo(PackageCategoryConstant.ACTIVE) == 0) {
                activeMargin(list, carId, funcId);
            } else if (category.compareTo(PackageCategoryConstant.SERVICE) == 0) {
                serviceMargin(list, carId, funcId);
            } else if (category.compareTo(PackageCategoryConstant.LEVEL) == 0) {
                levelMargin(list, carId, funcId, ruleLogs);
            } else if (category.compareTo(PackageCategoryConstant.OVERLAY) == 0) {
                overlayMargin(list, carId, funcId);
            }
        }
        return list;
    }

    private List<ClientOrderPackageFunctionRuleLog> getInitFuncRuleLog(Long carId) {
        ClientOrder clientOrder = clientOrderService.selectInitOrder(carId);
        if (Objects.isNull(clientOrder)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return functionRuleLogService.selectByPackLogId(clientOrder.getOrderPackLogId());
    }

    public void supplementFunctionList(CarFunction carFunction) {
        String funcCodeList = carFunction.getFuncCodeList();
        // todo 功能自定义
        String serviceActiveFuncCode = functionService.getFuncCodeById(FunctionIdConstant.func_package_active);
        if (!funcCodeList.contains(serviceActiveFuncCode)) {
            //数据库没有服务激活的
            carFunction.setFuncCodeList(funcCodeList + StrPool.COMMA + serviceActiveFuncCode);
        }
    }

    @Override
    public void overlayMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId) {
        List<ClientFunctionOverlay> voiceBalance = functionOverlayService.getAllAvailableVoiceBalance(carId, funcId);
        if (CollUtil.isNotEmpty(voiceBalance)) {
            addOverlayMargin(voiceBalance, funcId, list);
        }
    }

    private void addOverlayMargin(List<ClientFunctionOverlay> voiceBalance, Long funcId, List<OldEquipmentMarginVo> list) {
        for (ClientFunctionOverlay clientFunctionOverlay : voiceBalance) {
            Long voiceTotalTime = clientFunctionOverlay.getVoiceTotalTime();
            Long voiceUsedTime = clientFunctionOverlay.getVoiceUsedTime();
            Long availableTime = voiceTotalTime - voiceUsedTime;
            OldEquipmentMarginVo vo = new OldEquipmentMarginVo();
            StringBuffer sb = new StringBuffer();
            sb.append(AddedFunctionEnum.getFunctionName(funcId));
            if (YseOrNoConstant.YES.equals(clientFunctionOverlay.getUnlimited())) {
                sb.append("-无限录音");
                vo.setAllowance("-");
            } else {
                ToClientFunctionVo functionVo = new ToClientFunctionVo();
                availableTime = this.calcVoiceTime(availableTime);
                if (funcId.equals(FunctionIdConstant.func_voice_hd_balance)) {
                    functionVo.setHdVoiceBalance(availableTime);
                    functionService.longTimeChangeMB(functionVo);
                    vo.setAllowance(functionVo.getHdVoiceBalanceMB() + "MB");
                } else if (funcId.equals(FunctionIdConstant.func_voice_balance)) {
                    functionVo.setVoiceBalance(availableTime);
                    functionService.longTimeChangeMB(functionVo);
                    vo.setAllowance(functionVo.getVoiceBalanceMB() + "MB");
                }
            }
            vo.setFuncName(sb.toString());
            vo.setValidTime(clientFunctionOverlay.getValidTime());
            vo.setExpireTime(clientFunctionOverlay.getExpireTime());
            vo.setFuncId(funcId);
            list.add(vo);
        }
    }

    public Long calcVoiceTime(Long voiceTime) {
        if (Objects.isNull(voiceTime)) {
            return null;
        }
        BigDecimal voiceTimeDecimal = new BigDecimal(voiceTime);
        BigDecimal unitDecimal = new BigDecimal(60000L);
        voiceTime = voiceTimeDecimal.divide(unitDecimal, 0, BigDecimal.ROUND_HALF_UP).longValue();
        return voiceTime;
    }

    @Override
    public void levelMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId, List<ClientOrderPackageFunctionRuleLog> ruleLogs) {
        List<ClientFunctionLevel> levels = functionLevelService.getAllAvailableLevel(carId, funcId);
        for (ClientOrderPackageFunctionRuleLog ruleLog : ruleLogs) {
            levels.removeIf(level -> level.getParam().compareTo(ruleLog.getParam()) == 0 && funcId.compareTo(ruleLog.getFuncId()) == 0);
        }
        if (CollUtil.isNotEmpty(levels)) {
            addLevelMargin(levels, funcId, list);
        }
    }

    private void addLevelMargin(List<ClientFunctionLevel> levels, Long funcId, List<OldEquipmentMarginVo> list) {
        for (ClientFunctionLevel level : levels) {
            OldEquipmentMarginVo vo = new OldEquipmentMarginVo();
            StringBuffer sb = new StringBuffer();
            sb.append(AddedFunctionEnum.getFunctionName(funcId));
            sb.append("-");
            sb.append(level.getParam());
            if (funcId.equals(FunctionIdConstant.func_location_duration)) {
                sb.append("s");
            } else if (funcId.equals(FunctionIdConstant.func_track_range)) {
                sb.append("天");
            } else if (funcId.equals(FunctionIdConstant.func_voice_range)) {
                sb.append("天");
            }
            vo.setFuncName(sb.toString());
            vo.setValidTime(level.getValidTime());
            vo.setExpireTime(level.getExpireTime());
            vo.setAllowance("-");
            vo.setFuncId(funcId);
            list.add(vo);
        }
    }

    private void serviceMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId) {
        Date utc = DateTimeUtil.getUTCDate();
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(carId);
        String expTime = carServiceVo.getExpTime();
        if (StrUtil.isNotEmpty(expTime)) {
            DateTime time = DateUtil.parse(expTime, "yyyy-MM-dd HH:mm:ss");
            if (time.isAfter(utc)) {
                addServiceMargin(time, funcId, list);
            }
        }
    }

    private void addServiceMargin(Date expTime, Long funcId, List<OldEquipmentMarginVo> list) {
        OldEquipmentMarginVo vo = new OldEquipmentMarginVo();
        vo.setExpireTime(expTime);
        vo.setAllowance("-");
        vo.setFuncName(AddedFunctionEnum.getFunctionName(funcId));
        vo.setFuncId(funcId);
        list.add(vo);
    }

    private void activeMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId) {
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(carId);
        Integer serviceStatus = carServiceVo.getServiceStatus();
        if (CarServiceStatusConstant.CAR_OPENED.equals(serviceStatus)) {
            addActiveMargin(funcId, list);
        }

    }

    private void addActiveMargin(Long funcId, List<OldEquipmentMarginVo> list) {
        OldEquipmentMarginVo vo = new OldEquipmentMarginVo();
        vo.setFuncName(AddedFunctionEnum.getFunctionName(funcId));
        vo.setFuncId(funcId);
        vo.setAllowance("-");
        list.add(vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(PackageTransferDTO dto, TokenUser user) {
        String oldImei = dto.getOldImei();
        String newImei = dto.getNewImei();
        CarDto oldCar = carService.getByImei(oldImei);
        CarDto newCar = carService.getByImei(newImei);
        checkTransfer(oldCar, newCar, user);
        Long transferRecordId = saveTransferRecord(oldCar, newCar, user);
        List<OldEquipmentMarginVo> list = transferFunction(oldCar, newCar);
        //记录转移内容
        saveTransferDetail(list, transferRecordId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                //重置旧设备
                resetDevice(oldImei, user);
            }
        });
        log.info("旧设备 {} 转移到新设备 {} 成功", oldImei, newImei);
    }

    private void resetDevice(String oldImei, TokenUser user) {
        ResetDeviceDto resetDeviceDto = new ResetDeviceDto();
        resetDeviceDto.setUserId(user.getUserId());
//        resetDeviceDto.setUserType(user.getUserType());
        ArrayList<String> imeis = new ArrayList<>();
        imeis.add(oldImei);
        resetDeviceDto.setImeiArray(imeis);
        //写死套餐id为-2的套餐
        resetDeviceDto.setClientPackId(-2L);
        carManagerService.resetDevice(resetDeviceDto);
    }

    private void saveTransferDetail(List<OldEquipmentMarginVo> list, Long transferRecordId) {
        List<PackageTransferDetail> details = new ArrayList<>();
        for (OldEquipmentMarginVo vo : list) {
            PackageTransferDetail packageTransferDetail = new PackageTransferDetail();
            packageTransferDetail.setRecordId(transferRecordId);
            packageTransferDetail.setFuncId(vo.getFuncId());
            packageTransferDetail.setFuncName(vo.getFuncName());
            packageTransferDetail.setValidTime(vo.getValidTime());
            packageTransferDetail.setExpireTime(vo.getExpireTime());
            packageTransferDetail.setAllowance(vo.getAllowance());
            details.add(packageTransferDetail);
        }
        packageTransferDetailService.insertBatch(details);
    }

    private Long saveTransferRecord(CarDto oldCar, CarDto newCar, TokenUser user) {
        PackageTransferRecord build = PackageTransferRecord.builder()
                .oldImei(oldCar.getImei())
                .oldCarId(oldCar.getCarId())
                .newImei(newCar.getImei())
                .newCarId(newCar.getCarId())
                .operateUser(user.getNickName())
                .operateAccount(user.getUserName())
                .deleted(YseOrNoConstant.NO)
                .operateUserId(user.getUserId())
                .build();
        packageTransferRecordService.insert(build);
        return build.getId();
    }

    @Override
    public List<OldEquipmentMarginVo> transferFunction(CarDto oldCar, CarDto newCar) {
        List<OldEquipmentMarginVo> list = new ArrayList<>();
        CarFunction carFunction = carFunctionService.getByCarId(oldCar.getCarId());
        supplementFunctionList(carFunction);
        List<ClientOrderPackageFunctionRuleLog> ruleLogs = getInitFuncRuleLog(carFunction.getCarId());
        List<Long> funcIds = functionService.getFuncIdsByFuncCode(carFunction.getFuncCodeList());
        for (Long funcId : funcIds) {
            Integer category = ShipFactory.getCategory(funcId);
            if (category.compareTo(PackageCategoryConstant.ACTIVE) == 0) {
                transferActiveFunction(oldCar, newCar, funcId, list);
            } else if (category.compareTo(PackageCategoryConstant.SERVICE) == 0) {
                transferServiceFunction(oldCar, newCar, funcId, list);
            } else if (category.compareTo(PackageCategoryConstant.LEVEL) == 0) {
                transferLevelFunction(oldCar, newCar, funcId, list, ruleLogs);
            } else if (category.compareTo(PackageCategoryConstant.OVERLAY) == 0) {
                transferOverlayFunction(oldCar, newCar, funcId, list);
            }
        }
        return list;
    }

    @Override
    public void verificationImei(TokenUser user, String imei, ErrorType imeiNotExist) {
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Integer clientServiceStatus = car.getClientServiceStatus();
        if (Objects.isNull(clientServiceStatus) || clientServiceStatus.compareTo(0) == 0) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // todo 微服务待改造，车辆关联的userId已变更为所关联的
        UserDto u = userService.getByUserId(car.getUserId());
        String[] userIds = Arrays.stream(u.getParentLink().split("\\."))
                .filter(id -> StrUtil.isNotEmpty(id) && user.getUserId().compareTo(Long.valueOf(id)) == 0)
                .toArray(String[]::new);
        if (userIds.length == 0) {
            throw new BaseException(imeiNotExist);
        }
    }

    private void transferServiceFunction(CarDto oldCar, CarDto newCar, Long funcId, List<OldEquipmentMarginVo> list) {
        Date utc = DateTimeUtil.getUTCDate();
        Long oldCarId = oldCar.getCarId();
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(oldCarId);
        String expTime = carServiceVo.getExpTime();
        if (StrUtil.isNotEmpty(expTime)) {
            DateTime time = DateUtil.parse(expTime, "yyyy-MM-dd HH:mm:ss");
            if (!time.isAfter(utc)) {
                return;
            }
            addServiceMargin(time, funcId, list);
        }
        Long newCarId = newCar.getCarId();
        ClientOrderPackageFunctionRuleLog ruleLog = ClientOrderPackageFunctionRuleLog.builder().funcId(funcId).build();
        //绑定设备和功能
        functionService.bindCarAndFunction(ruleLog, newCarId);
        //转移服务到期时间
        clientCarServiceService.updateExpTime(newCarId, DateTimeUtil.stringToDateTime(expTime));
        log.info("旧设备 {} 转移服务型功能到新设备 {} 成功", oldCar.getImei(), newCar.getImei());
    }

    private void transferLevelFunction(CarDto oldCar, CarDto newCar, Long funcId, List<OldEquipmentMarginVo> list, List<ClientOrderPackageFunctionRuleLog> ruleLogs) {
        List<ClientFunctionLevel> levels = functionLevelService.getAllAvailableLevel(oldCar.getCarId(), funcId);
        for (ClientOrderPackageFunctionRuleLog ruleLog : ruleLogs) {
            levels.removeIf(level -> level.getParam().compareTo(ruleLog.getParam()) == 0 && funcId.compareTo(ruleLog.getFuncId()) == 0);
        }
        if (CollUtil.isEmpty(levels)) {
            return;
        }
        addLevelMargin(levels, funcId, list);
        Long newCarId = newCar.getCarId();
        //绑定设备和功能
        ClientOrderPackageFunctionRuleLog ruleLog = ClientOrderPackageFunctionRuleLog.builder().funcId(funcId).build();
        functionService.bindCarAndFunction(ruleLog, newCarId);
        functionLevelService.batchInsert(newCarId, funcId, levels);
        log.info("旧设备 {} 转移等级型功能到新设备 {} 成功", oldCar.getImei(), newCar.getImei());
    }

    private void transferActiveFunction(CarDto oldCar, CarDto newCar, Long funcId, List<OldEquipmentMarginVo> list) {
        Long oldCarId = oldCar.getCarId();
        ToClientCarServiceVo carServiceVo = clientCarServiceService.getByCarId(oldCarId);
        Integer serviceStatus = carServiceVo.getServiceStatus();
        if (CarServiceStatusConstant.CAR_NOT_OPENED.equals(serviceStatus)) {
            return;
        }
        addActiveMargin(funcId, list);
        Long newCarId = newCar.getCarId();
        //绑定设备和功能
        ClientOrderPackageFunctionRuleLog ruleLog = ClientOrderPackageFunctionRuleLog.builder().funcId(funcId).build();
        functionService.bindCarAndFunction(ruleLog, newCarId);
        clientCarServiceService.updateCarServiceInfo(newCarId);
        log.info("旧设备 {} 转移激活型功能到新设备 {} 成功", oldCar.getImei(), newCar.getImei());
    }

    private void transferOverlayFunction(CarDto oldCar, CarDto newCar, Long funcId, List<OldEquipmentMarginVo> list) {
        List<ClientFunctionOverlay> voiceBalance = functionOverlayService.getAllAvailableVoiceBalance(oldCar.getCarId(), funcId);
        if (CollUtil.isEmpty(voiceBalance)) {
            return;
        }
        addOverlayMargin(voiceBalance, funcId, list);
        Long newCarId = newCar.getCarId();
        //绑定设备和功能
        ClientOrderPackageFunctionRuleLog ruleLog = ClientOrderPackageFunctionRuleLog.builder().funcId(funcId).build();
        functionService.bindCarAndFunction(ruleLog, newCarId);
        functionOverlayService.batchInsert(newCarId, funcId, voiceBalance);
        log.info("旧设备 {} 转移叠加型功能到新设备 {} 成功", oldCar.getImei(), newCar.getImei());
    }

    private void checkTransfer(CarDto oldCar, CarDto newCar, TokenUser user) {
        Assert.notNull(oldCar, DetailedErrorType.DATA_NOT_EXISTS);
        Assert.notNull(newCar, DetailedErrorType.DATA_NOT_EXISTS);
        verificationImei(user, oldCar.getImei(), DetailedErrorType.DATA_NOT_EXISTS);
        verificationImei(user, newCar.getImei(), DetailedErrorType.DATA_NOT_EXISTS);
        Integer oldServiceStatus = oldCar.getClientServiceStatus();
        Integer newServiceStatus = newCar.getClientServiceStatus();
        if (Objects.isNull(oldServiceStatus) || oldServiceStatus.compareTo(0) == 0) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        if (Objects.isNull(newServiceStatus) || newServiceStatus.compareTo(0) == 0) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        List<ClientOrder> list = clientOrderService.selectByCarIdExcludeInit(oldCar.getCarId());
        if (CollUtil.isEmpty(list)) {
            //是否有被转移过套餐
            List<PackageTransferRecord> records = packageTransferRecordService.selectTransferedRecord(oldCar.getCarId());
            if (CollUtil.isEmpty(records)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }
        List<ClientOrder> newCarPackageList = clientOrderService.selectByCarIdExcludeInit(newCar.getCarId());
        if (CollUtil.isNotEmpty(newCarPackageList)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        } else {
            //是否有被转移过套餐
            List<PackageTransferRecord> records = packageTransferRecordService.selectTransferedRecord(newCar.getCarId());
            if (CollUtil.isNotEmpty(records)) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
        }
    }
}
