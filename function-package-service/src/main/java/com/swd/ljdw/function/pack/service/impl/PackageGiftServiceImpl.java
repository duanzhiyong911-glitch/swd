package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.constant.UploadTypeConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageFunction;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.SettingPackageDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.SettingPackageErrorDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.util.CVSUtil;
import com.swd.ljdw.function.pack.util.ExcelUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class PackageGiftServiceImpl implements PackageGiftService {

    @Autowired
    private ClientPackageService clientPackageService;
    @Autowired
    private ClientPackageFunctionService clientPackageFunctionService;
    @Autowired
    private ClientOrderService clientOrderService;
    @Autowired
    private ClientPayService clientPayService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private ClientImeiPackageUpdateRecordService imeiPackageUpdateRecordService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private CarService carService;

    @Override
    public void settingPackage(TokenUser userToken, MultipartFile file, Long packId, Integer uploadType, String[] imeis, HttpServletResponse response) {
        SettingPackageDTO settingPackageDTO = this.checkImei(file, packId, uploadType, imeis);
        List<String> notBelongHDImeis = settingPackageDTO.getNotBelongHDImeis();
        List<String> notBelongImeis = settingPackageDTO.getNotBelongImeis();
        List<String> notInitImeis = settingPackageDTO.getNotInitImeis();
        List<SettingPackageErrorDTO> errorDTOS = this.buildErrorExcel(notBelongImeis, notBelongHDImeis, notInitImeis);
        if (CollectionUtil.isNotEmpty(errorDTOS)) {
            /*导出标题*/
            List<String[]> result = new ArrayList<>();
            String lang = userToken.getLang().toUpperCase();
            if (lang.contains(LangConstant.Chinese.toUpperCase())) {
                String[] titles = {"IMEI", "套餐赠送失败原因"};
                result.add(titles);
            }
            for (SettingPackageErrorDTO dto : errorDTOS) {
                String[] item = {
                        dto.getImei(),
                        dto.getErrorMsg()
                };
                result.add(item);
            }
            ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        } else {
            List<String> successImeis = settingPackageDTO.getSuccessImeis();
            if (CollectionUtil.isNotEmpty(successImeis)) {
                this.settingPackage(userToken, settingPackageDTO);
            }
        }
    }

    private SettingPackageDTO checkImei(MultipartFile file, Long packId, Integer uploadType, String[] imeis) {
        if (Objects.isNull(packId)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<String> fileImeis = getImei(uploadType, file, imeis);
        if (CollectionUtil.isEmpty(fileImeis)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //imei去重
        fileImeis = fileImeis.stream().map(String::trim).distinct().collect(Collectors.toList());
        //不属于C端的imeis
        List<String> notBelongImeis = new ArrayList<>();
        //未激活的imeis
        List<String> notActiveImeis = new ArrayList<>();
        //属于C端的imeis
        List<String> belongImeis = new ArrayList<>();
        //属于C端的carIds
        List<Long> belongCarIds = new ArrayList<>();
        //不属于高清录用的imeis
        List<String> notBelongHDImeis = new ArrayList<>();
        //还没初始化完成的imeis
        List<String> notInitImeis = new ArrayList<>();
        Map<String, Long> maps = new HashMap<>();

        List<CarDto> cars = carService.getByImeis(fileImeis);
        ClientPackage aClientPackage = clientPackageService.getById(packId);
        if (CollectionUtil.isEmpty(cars)) {
            notBelongImeis.addAll(fileImeis);
        } else {
            List<Long> carIds = cars.stream().map(CarDto::getCarId).collect(Collectors.toList());
            List<String> initImeis = clientOrderService.selectInitCarId(carIds, cars);
            maps = cars.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));
            Set<String> keySet = maps.keySet();
            for (String imei : fileImeis) {
                if (!keySet.contains(imei)) {
                    notBelongImeis.add(imei);
                } else {
                    belongImeis.add(imei);
                    belongCarIds.add(maps.get(imei));
                }
            }
            //筛选未初始化的imei
            for (String imei : belongImeis) {
                if (!initImeis.contains(imei)) {
                    notInitImeis.add(imei);
                }
            }
            isHDVoiceImei(aClientPackage, cars, notBelongHDImeis, belongImeis, belongCarIds, notActiveImeis);
        }
        //有多台设备异常以excel方式导出
        if (fileImeis.size() == 1) {
            if (notBelongImeis.size() > 0) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            } else if (notBelongHDImeis.size() > 0) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            } else if (notInitImeis.size() > 0) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            } else {
                return SettingPackageDTO.builder().notBelongImeis(notBelongImeis)
                        .notBelongHDImeis(notBelongHDImeis)
                        .successImeis(belongImeis)
                        .notActiveImeis(notActiveImeis)
                        .notInitImeis(notInitImeis)
                        .customClientPackage(aClientPackage)
                        .maps(maps).build();
            }
        } else {
            return SettingPackageDTO.builder().notBelongImeis(notBelongImeis)
                    .notBelongHDImeis(notBelongHDImeis)
                    .successImeis(belongImeis)
                    .notActiveImeis(notActiveImeis)
                    .notInitImeis(notInitImeis)
                    .customClientPackage(aClientPackage)
                    .maps(maps).build();
        }
    }

    private void isHDVoiceImei(ClientPackage aClientPackage, List<CarDto> cars, List<String> notBelongHDImeis, List<String> belongImeis, List<Long> belongCarIds, List<String> notActiveImeis) {
        //赋予的是否是高清录音套餐
        Boolean isHDVoice = Boolean.FALSE;
        if (aClientPackage != null) {
            Long packId = aClientPackage.getPackId();
            List<ClientPackageFunction> clientPackageFunctions = clientPackageFunctionService.selectByPackId(packId);
            if (CollectionUtil.isNotEmpty(clientPackageFunctions)) {
                for (ClientPackageFunction clientPackageFunction : clientPackageFunctions) {
                    if (clientPackageFunction.getFuncId().equals(FunctionIdConstant.func_voice_hd_balance)) {
                        isHDVoice = Boolean.TRUE;
                        break;
                    }
                }
            }
        }
        for (CarDto car : cars) {
            String imei = car.getImei();
            //未激活的imei
            if (Objects.isNull(car.getActiveTime())) {
                notActiveImeis.add(imei);
            }
            //如果赋予的是高清录音套餐，筛选不是高清录音的设备
            if (isHDVoice) {
                isBelongHDVoice(car, notBelongHDImeis, belongImeis, belongCarIds);
            }
        }
    }

    private List<String> getImei(Integer uploadType, MultipartFile file, String[] imeis) {
        List<String> fileImeis;
        if (UploadTypeConstant.FILE_UPLOAD.equals(uploadType)) {
            String originalFilename = file.getOriginalFilename();
            int lastIndexOf = originalFilename.lastIndexOf(".");
            if (lastIndexOf < 0 || !ExcelUtil.isExcelFile(originalFilename)) {
                throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
            }
            // 读取Excel数据获取imei
            if (file.getOriginalFilename().endsWith(".csv")) {
                fileImeis = CVSUtil.readCVS(file);
            } else {
                fileImeis = ExcelUtil.readExcel(file);
            }
        } else {
            fileImeis = Arrays.stream(imeis).map(String::trim).distinct().collect(Collectors.toList());
        }
        return fileImeis;
    }

    private void isBelongHDVoice(CarDto car, List<String> notBelongHDImeis, List<String> belongImeis, List<Long> belongCarIds) {
        if (!MachineTypeID.filterHDVoiceMachineIds.contains(car.getMachineType())) {
            notBelongHDImeis.add(car.getImei());
            belongImeis.remove(car.getImei());
            belongCarIds.remove(car.getCarId());
        }
    }

    public List<SettingPackageErrorDTO> buildErrorExcel(List<String> notBelongImeis, List<String> notBelongHDImeis, List<String> notInitImeis) {
        List<SettingPackageErrorDTO> errorDTOS = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(notBelongImeis)) {
            for (String notBelongImei : notBelongImeis) {
                SettingPackageErrorDTO errorDTO = new SettingPackageErrorDTO();
                errorDTO.setImei(notBelongImei);
                errorDTO.setErrorMsg(DetailedErrorType.NOT_SUPPORT_OPERATING.getErrorDesc());
                errorDTOS.add(errorDTO);
            }
        }
        if (CollectionUtil.isNotEmpty(notBelongHDImeis)) {
            for (String notBelongHDImei : notBelongHDImeis) {
                SettingPackageErrorDTO errorDTO = new SettingPackageErrorDTO();
                errorDTO.setImei(notBelongHDImei);
                errorDTO.setErrorMsg(DetailedErrorType.NOT_SUPPORT_OPERATING.getErrorDesc());
                errorDTOS.add(errorDTO);
            }
        }
        if (CollectionUtil.isNotEmpty(notInitImeis)) {
            for (String notInitImei : notInitImeis) {
                SettingPackageErrorDTO errorDTO = new SettingPackageErrorDTO();
                errorDTO.setImei(notInitImei);
                errorDTO.setErrorMsg(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS.getErrorDesc());
                errorDTOS.add(errorDTO);
            }
        }
        return errorDTOS;
    }

    @Transactional(rollbackFor = Exception.class)
    public void settingPackage(TokenUser userToken, SettingPackageDTO settingPackageDTO) {
        List<String> notActiveImeis = settingPackageDTO.getNotActiveImeis();
        ClientPackage aClientPackage = settingPackageDTO.getCustomClientPackage();
        List<String> belongImeis = settingPackageDTO.getSuccessImeis();
        Map<String, Long> maps = settingPackageDTO.getMaps();
        Long packId = aClientPackage.getPackId();
        if (CollectionUtil.isNotEmpty(notActiveImeis)){
            // 未激活的也可以设置套餐，但当设备激活时不初始化数据，防止被覆盖
            redisService.sAddPipeline(RedisConstant.TO_CLIENT_NOT_ACTIVE_IMEI_SET, notActiveImeis);
        }
        //套餐日志
        Long packageLogId = clientPayService.saveVirtualOrderPackageLog(aClientPackage);
        //生成虚拟订单
        VirtualOrderDTO virtualOrderDTO = clientOrderService.generateVirtualOrder(belongImeis, packId, maps, packageLogId, aClientPackage);
        //记录套餐修改操作信息
        imeiPackageUpdateRecordService.recordImeiPackageUpdateInfo(userToken,belongImeis,packId,virtualOrderDTO.getImeiAndOrderId(), null);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 事务提交后操作
                //发送mq
                for (String busTradeNo : virtualOrderDTO.getBusTradeNos()) {
                    mQProducer.sendEndowPackageToQueue(RocketMQConstant.TOPIC_CLIENT_ENDOW_PACKAGE, busTradeNo);
                }
            }
        });
    }

}
