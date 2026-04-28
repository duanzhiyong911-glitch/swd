package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.constant.MachineChannelType;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineRespDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.EhcacheConstant;
import com.swd.ljdw.device.entity.dto.req.MachineSettingReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeImportRes;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineSettingResDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.MachineTypeDao;
import com.swd.ljdw.device.schedule.MachineTypeCacheJob;
import com.swd.ljdw.device.service.MachineFunctionService;
import com.swd.ljdw.device.service.MachineManageAliasService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.dealyAlarm.DelayAlarmService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Slf4j
@Service
public class MachineTypeServiceImpl implements MachineTypeService {
    @Autowired
    private RedisService redisService;
    @Autowired
    private MachineTypeDao machineTypeDao;
    @Autowired
    private CarDao carDao;
    @Autowired
    private MachineFunctionService machineFunctionService;
    @Autowired
    private MachineManageAliasService machineManageAliasService;
    @Autowired
    private RemoteSaasVersionService remoteSaasVersionService;
    @Autowired
    private DelayAlarmService delayAlarmService;

    @Override
    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, key = "'getByMachineTypeId_'+#machineTypeId", cacheManager = "ehCacheCacheManager")
    public MachineType getByMachineTypeId(Integer machineTypeId) {
        if(machineTypeId==null) {
            return null;
        }
//        String machineTypeString = redisService.get(RedisConstant.REDIS_TABLE_MACHINETYPE, machineTypeId.toString());
//        if(StringUtil.isNotBlank(machineTypeString)) {
//            return JSON.parseObject(machineTypeString, MachineType.class);
//        }
        MachineType machineType = MachineTypeCacheJob.getMachineTypeCacheById(machineTypeId);
        if (Objects.isNull(machineType)){
            machineType = machineTypeDao.getByMachineTypeId(machineTypeId);
            if (Objects.nonNull(machineType)){
                MachineTypeCacheJob.addMachineTypeCache(machineTypeId, machineType);
            }
        }
        return machineType;
    }

    private List<MachineType> doGetByMachineTypeIds(List<Integer> machineTypeIds) {
        if(CollectionUtils.isEmpty(machineTypeIds)) {
            return Collections.emptyList();
        }
//        List<String> idStrs = machineTypeIds.stream().map(id->id.toString()).collect(Collectors.toList());
//        List<MachineType> machineTypeList = redisService.hmget(RedisConstant.REDIS_TABLE_MACHINETYPE, idStrs, MachineType.class);
//        if(CollectionUtils.isNotEmpty(machineTypeList)) {
//            return machineTypeList;
//        }
        List<MachineType> machineTypeList = MachineTypeCacheJob.getMachineTypeCacheByIds(machineTypeIds);
        if (CollectionUtils.isEmpty(machineTypeList) || machineTypeList.size() != machineTypeIds.size()){
            List<Integer> cacheMachineTypeId = machineTypeList.stream().map(MachineType::getMachineTypeId).distinct().collect(Collectors.toList());
            List<Integer> notExitCache = machineTypeIds.stream().filter(machineTypeId -> !cacheMachineTypeId.contains(machineTypeId)).distinct().collect(Collectors.toList());
            List<MachineType> notExitCacheMachineTypeList = machineTypeDao.listByMachineTypeIds(notExitCache);
            if (CollectionUtils.isNotEmpty(notExitCacheMachineTypeList)){
                machineTypeList.addAll(notExitCacheMachineTypeList);
                for (MachineType machineType : notExitCacheMachineTypeList) {
                    MachineTypeCacheJob.addMachineTypeCache(machineType.getMachineTypeId(), machineType);
                }
            }
        }
        return machineTypeList;
    }

    @Override
    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, cacheManager = "ehCacheCacheManager")
    public List<MachineType> getAllByUserBuzType() {
//        List<MachineType> machineTypeList = getAllFromRedis();
//        if(CollectionUtils.isNotEmpty(machineTypeList)) {
//            return machineTypeList;
//        }
        List<MachineType> machineTypeList = MachineTypeCacheJob.getAll();
//        addAllToRedis(machineTypeList);
        return machineTypeList;
    }

    @Override
    public Map<Integer, MachineType> getAllMap() {
        List<MachineType> all = this.getAllByUserBuzType();
        if (CollectionUtils.isEmpty(all)){
            return Collections.EMPTY_MAP;
        }
        return all.stream().collect(
                Collectors.toMap(MachineType::getMachineTypeId, Function.identity())
        );
    }

    @Override
    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, cacheManager = "ehCacheCacheManager")
    public Map<Integer, String> getMachineTypeMapWithName() {
        List<MachineType> machineTypes = getAllByUserBuzType();
        return machineTypes
                .stream()
                .collect(Collectors.toMap(a -> a.getMachineTypeId(), a -> a.getMachineTypeName(), (k1, k2) -> k1));
    }

    /**
     * 根据carId 查询设备类型
     * @author: saiuna
     * @Date: 2020/11/6  13:41
     */
    @Override
    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, key = "'getMachineTypeByCarId_'+#carId", cacheManager = "ehCacheCacheManager")
    public MachineType getByCarId(Long carId) {
        return machineTypeDao.getByCarId(carId);
    }

    @Override
    public List<MachineType> getByMachineTypeIds(List<Integer> machineTypeIds) {
        if (machineTypeIds == null || machineTypeIds.size() == 0){
            return Collections.emptyList();
        }
        if (machineTypeIds.size() < 10) {
            return doGetByMachineTypeIds(machineTypeIds);
//            List<MachineType> collect = machineTypeIds.stream().map(item -> this.getByMachineTypeId(item)).collect(Collectors.toList());
//            return collect;
        }
//        return machineTypeDao.getByMachineTypeIds(machineTypeIds);
        return MachineTypeCacheJob.getMachineTypeCacheByIds(machineTypeIds);
    }

    @Override
    public List<MachineType> getAllByUserBuzType(TokenUser tokenUser) {
        int buzType = tokenUser.getBuzType();
        List<MachineType> machineTypeList = MachineTypeCacheJob.getAll();
//        List<MachineType> machineTypeList = getAllFromRedis();
//        if(CollectionUtils.isEmpty(machineTypeList)) {
//            machineTypeList = machineTypeDao.getAll();
//            addAllToRedis(machineTypeList);
//        }
        machineTypeList.removeIf(machineType -> machineType.getBuzType() != buzType);
        return machineTypeList;
    }

    @Override
    public List<MachineType> getAllByBuzType(Integer buzType) {
        List<MachineType> machineTypeList = MachineTypeCacheJob.getAll();
        machineTypeList.removeIf(machineType -> !machineType.getBuzType().equals(buzType));
        return machineTypeList;
    }

    @Override
    public String getMachineTypeName(TokenUser tokenUser, Integer machineTypeId) {
        Map<Integer/* machineTypeId */, String/* machineAlias */>  machineTypeIdAliasMap = machineManageAliasService.selectMachineAliasByMachineTypeIdWitnMap(tokenUser, Collections.singletonList(machineTypeId));
        String machineTypeName = machineTypeIdAliasMap.get(machineTypeId);
        if (StringUtils.isBlank(machineTypeName)) {
            MachineType machineType = getByMachineTypeId(tokenUser, machineTypeId);
            machineTypeName = Objects.isNull(machineType) ? null : machineType.getMachineTypeName();
        }
        return machineTypeName;
    }

    @Override
    public MachineType getByMachineTypeId(TokenUser tokenUser, Integer machineTypeId) {
        MachineType type = getByMachineTypeId(machineTypeId);
        return Objects.nonNull(type) && Objects.equals(type.getBuzType(), tokenUser.getBuzType()) ? type : null;
    }

    @Override
    public IPage<MachineSettingResDto> getMachineSettingPage(MachineSettingReqDto reqDto) {
        Page<MachineSettingResDto> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        if (Objects.nonNull(reqDto.getVersionId())){
            RemoteSaasMachineReqDto remoteSaasMachineReqDto = new RemoteSaasMachineReqDto();
            List<Long> versionIds = Lists.newArrayList();
            versionIds.add(reqDto.getVersionId());
            remoteSaasMachineReqDto.setVersionIds(versionIds);
            JsonResult<List<RemoteSaasMachineRespDto>> listJsonResult = remoteSaasVersionService.getBoundMachineTypeByVersionId(remoteSaasMachineReqDto);
            List<RemoteSaasMachineRespDto> respDtoList = Optional.ofNullable(listJsonResult).map(JsonResult::getData).orElse(null);
            if (CollectionUtils.isNotEmpty(respDtoList)){
                List<Integer> machineTypeIds = respDtoList.stream().map(RemoteSaasMachineRespDto::getMachineTypeId).distinct().collect(Collectors.toList());
                reqDto.setMachineTypeIds(machineTypeIds);
            }
        }

        return machineTypeDao.getMachineSetting(page, reqDto);
    }

    @Override
    public IPage<MachineSettingResDto> getMachineAliasSettingPage(TokenUser user, MachineSettingReqDto reqDto) {
        IPage<MachineSettingResDto> machineSetting = this.getMachineSettingPage(reqDto);

        List<MachineSettingResDto> machineSettingResDtoList = machineSetting.getRecords();
        if (CollectionUtils.isNotEmpty(machineSettingResDtoList)) {
            List<Integer> machineTypeIdList = machineSettingResDtoList.stream()
                    .map(MachineSettingResDto::getMachineTypeId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(machineTypeIdList)) {
                // 查询型号别名
                Map<Integer/* machineTypeId */, String/* machineAlias */> machineTypeIdAliasMap = machineManageAliasService.selectMachineAliasByMachineTypeIdWitnMap(user, machineTypeIdList);
                // 别名替换
                for (MachineSettingResDto machineSettingRes : machineSettingResDtoList) {
                    String machineTypeName = machineTypeIdAliasMap.get(machineSettingRes.getMachineTypeId());
                    if (StringUtil.isNotBlank(machineTypeName)) {
                        machineSettingRes.setMachineTypeAlias(machineTypeName);
                    }else {
                        machineSettingRes.setMachineTypeAlias(machineSettingRes.getMachineTypeName());
                    }
                }
            }
        }
        return machineSetting;
    }


    @Override
    public MachineType info(Integer machineTypeId) {
        return machineTypeDao.getByMachineTypeId(machineTypeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeleteByMachineType(Integer machineTypeId) {
        int count = carDao.selectCountByMachineTypeId(machineTypeId);
        if (count > 0){
            throw new BaseException(ErrorTranslateCode.MACHINE_TYPE_HAS_BOUND_DEVICE);
        }
        //删除型号表
        machineTypeDao.updateDeleteByMachineTypeId(machineTypeId);
        //删除型号功能关联表
        machineFunctionService.deleteMachineFunctionByMachineTypeId(machineTypeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertMachineType(MachineTypeReqDto machineTypeReqDto) {
        checkMachineName(machineTypeReqDto);
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        machineTypeReqDto.setUpdateTime(utcNowTime);
        machineTypeReqDto.setInsertType(true);
        //插入型号表
        machineTypeDao.insertMachineType(machineTypeReqDto);
        Integer machineTypeId = machineTypeReqDto.getMachineTypeId();
        machineFunctionService.insertFunctionInfo(machineTypeReqDto, machineTypeId);
    }

    /**
     * 校验型号名称
     */
    private void checkMachineName(MachineTypeReqDto machineTypeReqDto) {
        //判断型号名称是否重复
        Integer countByMachineTypeName = machineTypeDao.selectCountByMachineTypeName(machineTypeReqDto.getMachineTypeName());
        if (countByMachineTypeName > 0){
            throw new BaseException(ErrorTranslateCode.MACHINE_TYPE_ALREADY_EXISTS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMachineType(MachineTypeReqDto machineTypeReqDto) {
        //判断型号名称是否重复
        checkMachineName(machineTypeReqDto);

        machineTypeReqDto.setUpdateTime(DateTimeUtil.getUTCNowTime());
        machineTypeDao.updateMachineType(machineTypeReqDto);

        //功能清单进行修改
        if (machineTypeReqDto.getChangeFunction()){
            //删除功能表
            machineFunctionService.deleteMachineFunctionByMachineTypeId(machineTypeReqDto.getMachineTypeId());

            //插入功能表
            machineFunctionService.insertFunctionInfo(machineTypeReqDto, machineTypeReqDto.getMachineTypeId());
            try {
                delayAlarmService.updateMachineTypeAlarmConfig(machineTypeReqDto);
            } catch (Exception e) {
                log.error("同步延迟报警配置失败", e);
            }
            // 删除视频通道配置缓存
            List<String> list = new ArrayList<>();
            list.add(RedisConstant.getMachineChannelInfoKey(String.valueOf(machineTypeReqDto.getMachineTypeId()), MachineChannelType.LIVE_VIDEO));
            list.add(RedisConstant.getMachineChannelInfoKey(String.valueOf(machineTypeReqDto.getMachineTypeId()), MachineChannelType.VIDEO_PLAYBACK));
            redisService.hdel(RedisConstant.machineChannelInfoV2, list);
        }
    }

    @Override
    public List<MachineTypeImportRes> getAllByUser(TokenUser user) {
        List<MachineSettingResDto> machineSettingAll = machineTypeDao.getMachineSettingAll();
        List<Integer> machineTypeIdList = machineSettingAll.stream()
                .map(MachineSettingResDto::getMachineTypeId)
                .collect(Collectors.toList());

        //处理型号最新上下级的型号别名名称
        Map<Integer/* machineTypeId */, String/* machineAlias */>  machineTypeIdAliasMap = machineManageAliasService.selectMachineAliasByMachineTypeIdWitnMap(user, machineTypeIdList);
        List<MachineTypeImportRes> machineTypeImportRes = new ArrayList<>();
        for (MachineSettingResDto machineSettingRes : machineSettingAll){
            MachineTypeImportRes importRes = new MachineTypeImportRes();
            BeanUtils.copyProperties(machineSettingRes,importRes);

            // 别名替换
            String machineTypeName = machineTypeIdAliasMap.get(machineSettingRes.getMachineTypeId());
            if (StringUtil.isNotBlank(machineTypeName)){
                importRes.setMachineTypeName(machineTypeName);
            }
            machineTypeImportRes.add(importRes);
        }

        return machineTypeImportRes;
    }
}
