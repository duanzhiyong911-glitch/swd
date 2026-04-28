package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.translate.VersionNameTranslate;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionResDto;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionStatisticsResDto;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.SaasCarVersionMapper;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.FunctionPackageService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class SaasCarVersionServiceImpl extends ServiceImpl<SaasCarVersionMapper, SaasCarVersion> implements SaasCarVersionService {
    @Autowired
    private FunctionPackageService functionPackageService;
    @Autowired
    private CarService carService;
    @Autowired
    private AuthService authService;
    @Autowired
    private SaasCarVersionMapper saasCarVersionMapper;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private RedisService redisService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public SaasCarVersion getByCarId(Long carId) {
        return baseMapper.getByCarId(carId);
    }

    @Override
    public GetCarVersionResDto getCarVersion(TokenUser tokenUser, Long carId) {
        authService.checkDeviceAuth(tokenUser, carId);
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        SaasCarVersion saasCarVersion = baseMapper.getByCarId(carId);
        if (Objects.isNull(saasCarVersion)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        RemoteSaasVersionVo remoteSaasVersionVo = functionPackageService.getVersion(saasCarVersion.getVersionId());
        if (Objects.isNull(remoteSaasVersionVo)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        GetCarVersionResDto getCarVersionResDto = new GetCarVersionResDto();
        getCarVersionResDto.setVersionId(saasCarVersion.getVersionId());
        // 版本名称翻译
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(),
                VersionNameTranslate.TRANS_CODE_LIST,
                tokenUser.getLang());
        Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(remoteSaasVersionVo.getVersionName());
        String versionNameTranslate = translateMap.get(code);
        if (StringUtil.isNotBlank(versionNameTranslate)){
            remoteSaasVersionVo.setVersionName(versionNameTranslate);
        }
        getCarVersionResDto.setVersionName(remoteSaasVersionVo.getVersionName());
        getCarVersionResDto.setStatus(saasCarVersion.getStatus());
        getCarVersionResDto.setLifetime(saasCarVersion.getLifetime());
        getCarVersionResDto.setPlatformTime(car.getServiceTime());
        getCarVersionResDto.setVersionContent(remoteSaasVersionVo.getVersionContent());
        return getCarVersionResDto;
    }

    @Override
    public List<SaasCarVersion> getByImeis(List<String> imeiList) {
        return baseMapper.getByImeis(imeiList);
    }

    @Override
    public List<SaasCarVersion> getByCarIds(List<Long> carIds) {
        return baseMapper.getByCarIds(carIds);
    }

    @Override
    public void del(Long carId) {
        LambdaQueryWrapper<SaasCarVersion> wrapper = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getCarId, carId);
        baseMapper.delete(wrapper);
    }

    @Override
    public void delByCarIds(List<Long> carIds) {
        LambdaQueryWrapper<SaasCarVersion> wrapper = Wrappers.lambdaQuery(SaasCarVersion.class)
                .in(SaasCarVersion::getCarId, carIds);
        baseMapper.delete(wrapper);
    }

    @Override
    public void updateSassCarVersionId(RemoteUpdateSassCarVersionDto dto) {
        List<SaasCarVersion> versionList = saasCarVersionMapper.getByCarIds(dto.getOrderCarIds());
        Map<Long, SaasCarVersion> carVersionMap = Maps.newHashMap();
        versionList.stream().forEach(version->{
            if (carVersionMap.containsKey(version.getCarId())){
                SaasCarVersion saasCarVersion = carVersionMap.get(version.getCarId());
                saasCarVersion = saasCarVersion.getDeleted().equals(1)?version:saasCarVersion;
                carVersionMap.put(version.getCarId(), saasCarVersion);
            } else {
                carVersionMap.put(version.getCarId(), version);
            }
        });
        versionList = carVersionMap.values().stream().collect(Collectors.toList());
        List<Long> allId = versionList.stream().map(SaasCarVersion::getId).collect(Collectors.toList());
        updateVersionIdAndLifeTime(allId, dto.getNewVersionId(), dto.getLifetime());
        List<Long> expiredId = versionList.stream()
                .filter(version -> VersionConstant.VersionStatus.EXPIRED.equals(version.getStatus()))
                .map(SaasCarVersion::getId)
                .collect(Collectors.toList());

        // 过期的修改为启用中
        updateStatus(expiredId, VersionConstant.VersionStatus.ENABLE);

        List<Long> deletedId = versionList.stream()
                .filter(version -> VersionConstant.VersionDel.DELETE.equals(version.getDeleted()))
                .map(SaasCarVersion::getId)
                .collect(Collectors.toList());

        // 删除的修改为未删除
        updateDelete(deletedId, VersionConstant.VersionDel.NOT_DELETE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrSaveSaasCarVersion(List<Long> carIdList, Long versionId, Integer liftTime,
                                           Long betweenSecond, Map<Long, String> carIdImeiMap,
                                           Integer status, Integer deleteStatus) {
        LambdaQueryWrapper<SaasCarVersion> queryWrapper = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getDeleted, YesOrNoConstant.NO)
                .in(SaasCarVersion::getCarId, carIdList);
        List<SaasCarVersion> saasCarVersionList = this.list(queryWrapper);
        boolean isAllLife = Objects.equals(liftTime, YesOrNoConstant.YES);
        Date utcDate = DateTimeUtil.getUTCDate();
        if (CollectionUtils.isEmpty(saasCarVersionList)) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            saasCarVersionList = Lists.newArrayList();
            for (Long carId : carIdList) {
                SaasCarVersion saasCarVersion = new SaasCarVersion();
                saasCarVersion.setId(null);
                saasCarVersion.setCreateTime(utcDate);
                saasCarVersion.setUpdateTime(utcDate);
                saasCarVersion.setVersionId(versionId);
                saasCarVersion.setLifetime(isAllLife);
                saasCarVersion.setStatus(VersionConstant.VersionStatus.NO_ENABLE);
                saasCarVersion.setCarId(carId);
                saasCarVersion.setDeleted(YesOrNoConstant.NO);
                saasCarVersion.setImei(carIdImeiMap.get(carId));
                saasCarVersionList.add(saasCarVersion);
            }
            this.saveBatch(saasCarVersionList);
        }  else {
            List<Long> idList = new ArrayList<>(saasCarVersionList.size());
            for (SaasCarVersion saasCarVersion : saasCarVersionList) {
                idList.add(saasCarVersion.getId());
                // 复用对象用于后续插入
                saasCarVersion.setId(null);
                saasCarVersion.setCreateTime(utcDate);
                saasCarVersion.setUpdateTime(utcDate);
                saasCarVersion.setVersionId(versionId);
                saasCarVersion.setLifetime(isAllLife);
                // 如果原来已经激活设置为启用中，如果原来还未激活，设置为未启用 VersionConstant.VersionStatus.ENABLE
                // YesOrNoConstant.NO
                saasCarVersion.setStatus(status);
                saasCarVersion.setDeleted(deleteStatus);
            }
            LambdaUpdateWrapper<SaasCarVersion> updateWrapper = Wrappers.lambdaUpdate(SaasCarVersion.class)
                    .set(SaasCarVersion::getDeleted, YesOrNoConstant.YES)
                    .set(SaasCarVersion::getStatus, VersionConstant.VersionStatus.EXPIRED)
                    .in(SaasCarVersion::getId, idList);
            // 更新并删除
            this.update(updateWrapper);
            this.saveBatch(saasCarVersionList);
        }
        String newVersionId = String.valueOf(versionId);
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] valByte = valueSerializer.serialize(newVersionId);
            for (Long carId : carIdList) {
                String key = RedisConstant.DEVICE_VERSION_KEY + carId;
                byte[] keyByte = keySerializer.serialize(key);
                connection.del(keyByte);
                connection.set(keyByte, valByte);
                // 终身则不设置过期时间，非终身则按版本生命周期设置过期时间
                if (!isAllLife) {
                    connection.expire(keyByte, betweenSecond);
                }
            }
            return null;
        });
    }

    @Override
    public void updateByWrapper(LambdaUpdateWrapper<SaasCarVersion> updateWrapper){
        // 更新并删除
        this.update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrSaveSaasCarVersion(List<Long> carIdList, Long versionId, Integer liftTime, Long betweenSecond) {
        LambdaQueryWrapper<SaasCarVersion> queryWrapper = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getStatus, VersionConstant.VersionStatus.ENABLE)
                .in(SaasCarVersion::getCarId, carIdList);
        List<SaasCarVersion> saasCarVersionList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(saasCarVersionList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Long> idList = new ArrayList<>(saasCarVersionList.size());
        boolean isAllLife = Objects.equals(liftTime, YesOrNoConstant.YES);
        Date utcDate = DateTimeUtil.getUTCDate();
        for (SaasCarVersion saasCarVersion : saasCarVersionList) {
            idList.add(saasCarVersion.getId());
            // 复用对象用于后续插入
            saasCarVersion.setId(null);
            saasCarVersion.setCreateTime(utcDate);
            saasCarVersion.setUpdateTime(utcDate);
            saasCarVersion.setVersionId(versionId);
            saasCarVersion.setLifetime(isAllLife);
            saasCarVersion.setStatus(VersionConstant.VersionStatus.ENABLE);
            saasCarVersion.setDeleted(YesOrNoConstant.NO);
        }
        LambdaUpdateWrapper<SaasCarVersion> updateWrapper = Wrappers.lambdaUpdate(SaasCarVersion.class)
                .set(SaasCarVersion::getDeleted, YesOrNoConstant.YES)
                .set(SaasCarVersion::getStatus, VersionConstant.VersionStatus.EXPIRED)
                .in(SaasCarVersion::getId, idList);
        // 更新并删除
        this.update(updateWrapper);
        this.saveBatch(saasCarVersionList);

        String newVersionId = String.valueOf(versionId);
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] valByte = valueSerializer.serialize(newVersionId);
            for (Long carId : carIdList) {
                String key = RedisConstant.DEVICE_VERSION_KEY + carId;
                byte[] keyByte = keySerializer.serialize(key);
                connection.del(keyByte);
                connection.set(keyByte, valByte);
                // 终身则不设置过期时间，非终身则按版本生命周期设置过期时间
                if (!isAllLife) {
                    connection.expire(keyByte, betweenSecond);
                }
            }
            return null;
        });
    }


    @Override
    public GetCarVersionStatisticsResDto getCarVersionStatistics(){
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        GetCarVersionStatisticsResDto getCarVersionStatisticsResDto = new GetCarVersionStatisticsResDto();
        EnterpriseDto enterprise = enterpriseService.getBaseEntById(tokenUser.getEntId());
        Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
        String  parentLink = enterprise.getParentLink();

        // 基础版设备数量
        CompletableFuture<Long> basicVersionCarNumFuture = CompletableFuture.supplyAsync(
                () -> carService.countCarVersionStatic(VersionConstant.BASE_VERSION_ID, null, tokenUser.getEntId(), parentLink, 1, null), monitorThreadPool);
        // 标准版设备数量
        CompletableFuture<Long> standardVersionNumFuture = CompletableFuture.supplyAsync(
                () -> carService.countCarVersionStatic(VersionConstant.STANDAR_VERSION_ID, null, tokenUser.getEntId(), parentLink, 1, null), monitorThreadPool);
        // 标准版已经到期设备数量
        CompletableFuture<Long> standardVersionExpiredFuture = CompletableFuture.supplyAsync(
                () -> carService.countCarVersionStatic(VersionConstant.STANDAR_VERSION_ID, 1, tokenUser.getEntId(), parentLink, 1, null), monitorThreadPool);
        // 标准版7天内到期设备数量
        CompletableFuture<Long> standardVersion7DayExpiredFuture = CompletableFuture.supplyAsync(
                () -> carService.countCarVersionStatic(VersionConstant.STANDAR_VERSION_ID, 0, tokenUser.getEntId(), parentLink, 1, 7), monitorThreadPool);
        // 标准版30天内到期设备数量
        CompletableFuture<Long> standardVersion30DayExpiredFuture = CompletableFuture.supplyAsync(
                () -> carService.countCarVersionStatic(VersionConstant.STANDAR_VERSION_ID, 0, tokenUser.getEntId(), parentLink, 1, 30), monitorThreadPool);

        CompletableFuture<Void> allSteps = CompletableFuture.allOf(basicVersionCarNumFuture, standardVersionNumFuture,
                standardVersionExpiredFuture, standardVersion7DayExpiredFuture, standardVersion30DayExpiredFuture);
        Long basicVersionCarNum = 0L;
        Long standardVersionNum = 0L;
        Long standardVersionExpired = 0L;
        Long standardVersion7DayExpired = 0L;
        Long standardVersion30DayExpired = 0L;

        try {
            // 等待所有步骤完成
            allSteps.get();

            // 获取每个步骤的结果
            basicVersionCarNum = basicVersionCarNumFuture.get();
            standardVersionNum = standardVersionNumFuture.get();
            standardVersionExpired = standardVersionExpiredFuture.get();
            standardVersion7DayExpired = standardVersion7DayExpiredFuture.get();
            standardVersion30DayExpired = standardVersion30DayExpiredFuture.get();

        } catch (Exception e) {
            log.error("getCarVersionStatistics error", e);
        }

        getCarVersionStatisticsResDto.setBasicVersionCarNum(basicVersionCarNum);
        getCarVersionStatisticsResDto.setStandardVersionNum(standardVersionNum);
        getCarVersionStatisticsResDto.setStandardVersionExpired(standardVersionExpired);
        getCarVersionStatisticsResDto.setStandardVersion7DayExpired(standardVersion7DayExpired);
        getCarVersionStatisticsResDto.setStandardVersion30DayExpired(standardVersion30DayExpired);
        return getCarVersionStatisticsResDto;
    }

    @Override
    public void delByImeiList(List<String> imeiList) {
        saasCarVersionMapper.delByImeiList(imeiList);
    }

    @Override
    public void delByImeiStr(String imeiStr) {
        saasCarVersionMapper.delByImeiStr(imeiStr);
    }

    private void updateDelete(List<Long> deletedId, Integer deleteStatus) {
        if (Objects.isNull(deletedId) || deletedId.isEmpty()) {
            return;
        }
        saasCarVersionMapper.updateDelete(deletedId, deleteStatus);
    }

    private void updateStatus(List<Long> expiredId, Integer status) {
        if (Objects.isNull(expiredId) || expiredId.isEmpty()){
            return;
        }
        saasCarVersionMapper.updateStatus(expiredId, status);
    }

    private void updateVersionIdAndLifeTime(List<Long> ids, Long newVersionId, Integer lifetime) {
        saasCarVersionMapper.updateVersionIdAndLifeTime(ids, newVersionId, lifetime);
    }
}
