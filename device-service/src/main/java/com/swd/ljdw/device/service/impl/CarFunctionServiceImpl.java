package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.device.constant.EhcacheConstant;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.SaasCarVersionMapper;
import com.swd.ljdw.device.service.CarFuntionService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.util.RedisUtils;
import jdk.nashorn.internal.runtime.Version;
import com.swd.ljdw.device.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarFunctionServiceImpl implements CarFuntionService {

    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private VersionService versionService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private LanguageService languageService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public List<CarDto> listCarByVersionByMachineTypes(Long functionId, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String searchContent, Integer pageIndex, Integer pageSize) {
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(functionId);
        String parentLink = null;
        if (subFlag != null && subFlag == 1) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(entId);
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        Integer offset = (pageIndex == null || pageSize == null) ? null : (pageIndex - 1) * pageSize;
        List<CarDto> carJoins = carService.listByCondition(versionIdList, entId, subFlag, groupId, active, machineTypes, parentLink, searchContent, offset, pageSize);
        return Optional.ofNullable(carJoins).orElse(Collections.emptyList());
    }

    @Override
    public JsonResult<List<CarDto>> listCarByVersionByMachineTypesPage(Long functionId, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String searchContent, Integer pageIndex, Integer pageSize) {
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(functionId);
        String parentLink = null;
        if (subFlag != null && subFlag == 1) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(entId);
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        Integer offset = (pageIndex == null || pageSize == null) ? null : (pageIndex - 1) * pageSize;
        Long count = carService.listByConditionCount(versionIdList, entId, subFlag, groupId, active, machineTypes, parentLink, searchContent, offset, pageSize);
        if (Objects.nonNull(count) && count > 0){
            List<CarDto> carJoins = carService.listByCondition(versionIdList, entId, subFlag, groupId, active, machineTypes, parentLink, searchContent, offset, pageSize);
            return JsonResponseUtil.succ(carJoins, count.intValue(), pageIndex, pageSize);
        }
        return JsonResponseUtil.succ(Collections.emptyList(), 0, pageIndex, pageSize);
    }


    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, key = "'getFunctionIdSetByVersionId_'+#versionId", cacheManager = "ehCacheCacheManager")
    public Set<String> getFunctionIdSetByVersionId(Long versionId){
        return redisService.members(RedisUtil.getVersionKey(versionId));
    }

    @Override
    public List<RemoteValidCarVersionRespDto> validCarVersion(RemoteValidCarVersionReqDto reqDto){
        if (Objects.isNull(reqDto.getFunctionId()) || CollectionUtils.isEmpty(reqDto.getCarIds())){
            return Lists.newArrayList();
        }
        List<RemoteValidCarVersionRespDto> respDtoList = Lists.newArrayList();
        Map<String, Long> keyCarIdMap = Maps.newHashMap();
        List<String> deviceKeyList = reqDto.getCarIds().stream().map(carId-> {
            keyCarIdMap.put(RedisUtil.getDeviceVersionKey(carId), carId);
            return RedisUtil.getDeviceVersionKey(carId);
        }).collect(Collectors.toList());
        List<List<String>> partition = ListUtil.partition(deviceKeyList, BatchLimitConstant.MAX_COUNT_3000);
        Map<String, String> resultMap = Maps.newHashMap();
        partition.stream().forEach(partitionKey->{
            Map<String, String> temp = redisService.getPipeline(partitionKey);
            if (MapUtils.isNotEmpty(temp)){
                resultMap.putAll(temp);
            }
        });

        String nowTime = DateTimeUtil.getNowTime();
        Map<Long, com.swd.ljdw.device.entity.dto.CarDto> carIdMap = carService.listCustomExpireTimeByCarIds(reqDto.getCarIds())
                .stream().collect(Collectors.toMap(com.swd.ljdw.device.entity.dto.CarDto::getCarId, v -> v, (v1, v2) -> v1));

        boolean present = UserContextHolder.getCurrentUser().isPresent();
        Map<Integer, String> translateMap = new HashMap<>();
        if(present){
            TokenUser user = UserContextHolder.getCurrentUser().get();
            translateMap = languageTransService.translate(TranslationTypeEnum.ERROR,
                    Arrays.asList(Integer.valueOf(ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode()), Integer.valueOf(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode())),
                    user.getLang());
        }

        for (Long carId : reqDto.getCarIds()) {
            com.swd.ljdw.device.entity.dto.CarDto carDto = carIdMap.get(carId);
            String versionId = resultMap.get(RedisUtil.getDeviceVersionKey(carId));
            // 存在版本
            RemoteValidCarVersionRespDto respDto = new RemoteValidCarVersionRespDto();
            respDto.setCarId(carId);
            if (StringUtils.isNotBlank(versionId)){
                Boolean isLife = StringUtils.isBlank(carDto.getCustomExpireTime())?
                        true:
                        DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, carDto.getCustomExpireTime());

                if (isLife){
                    Set<String> functionIdSet = this.getFunctionIdSetByVersionId(NumberUtils.toLong(versionId, 0L));
                    if (CollectionUtils.isNotEmpty(functionIdSet) && functionIdSet.contains(String.valueOf(reqDto.getFunctionId()))){
                        continue;
                    }
                    String msg = translateMap.get(Integer.valueOf(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()));
                    respDto.setRemark(StringUtils.isNotBlank(msg) ? msg : "该设备不支持该功能，请联系服务商升级");
                    respDtoList.add(respDto);
                } else {
                    String msg =  translateMap.get(Integer.valueOf(ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode()));
                    respDto.setRemark(StringUtils.isNotBlank(msg) ? msg: "该设备服务已过期，请联系服务商续订");
                    respDtoList.add(respDto);
                }
            } else {
                String msg =  translateMap.get(Integer.valueOf(ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode()));
                respDto.setRemark(StringUtils.isNotBlank(msg) ? msg: "该设备服务已过期，请联系服务商续订");
                respDtoList.add(respDto);
            }
        }
        return respDtoList;
    }

    @Override
    public List<Long> filterCarVersion(RemoteValidCarVersionReqDto reqDto){
        if (Objects.isNull(reqDto.getFunctionId()) || CollectionUtils.isEmpty(reqDto.getCarIds())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<Long> respDtoList = Lists.newArrayList();
        Map<String, Long> keyCarIdMap = Maps.newHashMap();
        List<String> deviceKeyList = reqDto.getCarIds().stream().map(carId-> {
            keyCarIdMap.put(RedisUtil.getDeviceVersionKey(carId), carId);
            return RedisUtil.getDeviceVersionKey(carId);
        }).collect(Collectors.toList());
        List<List<String>> partition = ListUtil.partition(deviceKeyList, BatchLimitConstant.MAX_COUNT_10000);
        Map<String, String> resultMap = Maps.newHashMap();
        partition.stream().forEach(partitionKey->{
            Map<String, String> temp = redisService.getPipeline(partitionKey);
            if (MapUtils.isNotEmpty(temp)){
                resultMap.putAll(temp);
            }
        });
        for (Long carId : reqDto.getCarIds()) {
            String versionId = resultMap.get(RedisUtil.getDeviceVersionKey(carId));
            // 存在版本
            if (StringUtils.isNotBlank(versionId)){
                Set<String> functionIdSet = this.getFunctionIdSetByVersionId(NumberUtils.toLong(versionId, 0L));
                if (CollectionUtils.isNotEmpty(functionIdSet) && functionIdSet.contains(reqDto.getFunctionId().toString())){
                    respDtoList.add(carId);
                }
            }
        }
        return respDtoList;
    }
    
    @Override
    public Boolean checkEntVersionCar(Long functionId, Long entId, Integer subFlag, Long groupId) {
        com.swd.ljdw.device.entity.dto.CarDto car = carService.checkEntVersionCar(functionId, entId, subFlag, groupId);
        return !Objects.isNull(car);
    }
    
}
