package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteCarUpgradeService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteUpgradeLogRequest;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.CarConvertor;
import com.swd.ljdw.function.pack.convertor.SaasOrderConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * @author zcone
 */
@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private RemoteCarService remoteCarService;
    
    @Autowired
    private RemoteCarUpgradeService remoteCarUpgradeService;

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public CarDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByImeis(List<String> imeis) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByImeis(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarDto getByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public CarDto getByCarIdServiceTime(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdServiceTime(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByUserId(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer queryExpireCount(Long userId, Integer serviceState) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto(userId, serviceState);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public Integer queryExpireCarPageCount(Long userId, Boolean recursion, Integer serviceState, Integer type, Integer startTime, Integer endTime) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto();
        reqDto.setUserId(userId);
        reqDto.setRecursion(recursion);
        reqDto.setServiceState(serviceState);
        reqDto.setType(type);
        reqDto.setStartTime(startTime);
        reqDto.setEndTime(endTime);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCarPageCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public Integer queryExpireCarCount(Long parentId, Long userId, Boolean recursion, Integer serviceState) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto(userId, parentId, recursion, serviceState);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCarCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public List<CarDto> getActiveImeiAndCarIdByUser(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getActiveImeiAndCarIdByUser(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getBaseByCarIds(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto(carIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getBaseByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public int selectDeviceType(String imei) {
        JsonResult<RemoteDeviceTypeResDto> jsonResult = remoteCarService.selectDeviceType(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteDeviceTypeResDto::getDeviceType)
                .orElse(0);
    }

    @Override
    public void updatePlatformTime(RemotePlatformUpdateReqDto platformUpdateReqDto) {
        remoteCarService.updatePlatformTime(platformUpdateReqDto);
    }

    @Override
    public void batchUpdateServiceTime(List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList) {
        remoteCarService.batchUpdateServiceTime(platformUpdateReqDtoList);
    }

//    @Override
//    public List<RemoteCarResDto> getCarsByUserAndId(RemoteCarsByUserAndIdReqDto reqDto) {
//        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByUserAndId(reqDto);
//        return Optional.ofNullable(jsonResult)
//                .map(JsonResult::getData)
//                .orElse(Collections.emptyList());
//    }

    @Override
    public void fallbackVersion(List<Long> carIdList, LocalDateTime serviceTime, Long versionId) {
        RemoteFallbackVersionReqDto remoteFallbackVersionReqDto = new RemoteFallbackVersionReqDto(carIdList, serviceTime, versionId);
        remoteCarService.fallbackVersion(remoteFallbackVersionReqDto);
    }

    @Override
    public List<CarDto> getByImeisForShip(List<String> imeis) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByImeisForShip(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public JsonResult<RemoteValidInfoResVo> validImei(RemoteValidImeiReqDto reqDto, TokenUser tokenUser) {
        JsonResult<RemoteValidInfoResVo> validImei = remoteCarService.validImei(reqDto);

        // 翻译
        List<Integer> codes = validImei.getData().getInvalidList().stream()
                .map(RemoteInvalidInfoResDto::getCode)
                .collect(toList());
        Map<Integer, String> translateMap = languageTransService.translateByCodes(codes, tokenUser.getLang());
        validImei.getData().getInvalidList().forEach(invalidInfoRes -> {
            Integer code = invalidInfoRes.getCode();
            Optional.ofNullable(code)
                    .map(translateMap::get)
                    .filter(StringUtil::isNotBlank)
                    .ifPresent(invalidInfoRes::setMsg);
        });
        return validImei;
    }
    
    @Override
    public void saveUpgradeLog(List<CarDto> carDtoList, SaasOrder saasOrder) {
        List<RemoteCarResDto> remoteCarResDtos = CarConvertor.INSTANCE.remoteDtoListToResList(carDtoList);
        RemoteSaasOrderResDto remoteSaasOrderResDto = SaasOrderConvertor.INSTANCE.toRemoteSaasOrderResDto(saasOrder);
        remoteCarUpgradeService.saveUpgradeLog(new RemoteUpgradeLogRequest(remoteCarResDtos, remoteSaasOrderResDto));
    }
    
    @Override
    public void deleteImportRecord(Long batchId, Integer operateType) {
        remoteCarService.deleteRecord(batchId, operateType);
    }
    
}
