package com.swd.ljdw.function.pack.strategy.saas.ship.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.dto.feign.SaasCarVersion;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.service.feign.CarBatchService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SaasCarVersionService;
import com.swd.ljdw.function.pack.service.feign.VideoDataPeriodService;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
public class VersionRenewOrderShipHandler implements SaasOrderShipStrategy {

    @Autowired
    private CarService carService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private CarBatchService carBatchService;
    @Autowired
    private VideoDataPeriodService videoDataPeriodService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType();
    }

    /**
     * 版本续订发货，延长设备到期时间
     */
    @Override
    public void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList) {
        List<CarDto> carDtoList = carService.getByImeisForShip(orderImeiList);
        List<Long> orderCarIds = carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
        // 延长设备版本有效期
        extendCarVersion(carDtoList, orderVersionLog,saasOrder.getIsSyncCustomerExpire());
        // 更新设备版本缓存有效期
        extendCarVersionCacheExpire(orderCarIds, orderVersionLog);
        // 删除批次
        deleteBatchAndBatchDetail(saasOrder.getCarBatchId());
        // 处理视频设备流量周期
        videoDataPeriodService.handleVideoVersionCarRenew(carDtoList, orderVersionLog.getLifetime());
    }

    private void deleteBatchAndBatchDetail(Long carBatchId) {
        carBatchService.deleteCarPrefillBatch(carBatchId);
    }

    private void extendCarVersion(List<CarDto> carDtoList, SaasOrderVersionLog orderVersionLog,Integer isSyncCustomerExpire) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        List<RemotePlatformUpdateReqDto> reqDtoList = new ArrayList<>();
        List<String> emptyImeiList = new ArrayList<>();
        List<Long> carIds = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            SaasCarVersion carVersion = saasCarVersionService.getByCarIdAndVersionId(carDto.getCarId(), orderVersionLog.getVersionId());
            if (Objects.isNull(carVersion)) {
                emptyImeiList.add(carDto.getImei());
                continue;
            }
            RemotePlatformUpdateReqDto reqDto = new RemotePlatformUpdateReqDto();
            reqDto.setCarId(carDto.getCarId());
            reqDto.setUpdateTime(utcNowTime);
            String expTime = CarUtils.calServiceTimeForRenew(
                    orderVersionLog.getLifetime(), utcNowTime, carDto.getServiceTime(),
                    orderVersionLog.getStartTime(), orderVersionLog.getEndTime()
            );
            reqDto.setServiceTime(expTime);
            reqDto.setCustomExpireTime(expTime);
            reqDto.setVersionId(orderVersionLog.getVersionId());
            reqDto.setIsSyncCustomerExpire(isSyncCustomerExpire);
            reqDtoList.add(reqDto);
            carIds.add(carDto.getCarId());
        }
        // 更新版本状态
        saasCarVersionService.updateSassCarVersionId(new RemoteUpdateSassCarVersionDto(carIds, orderVersionLog.getVersionId(), orderVersionLog.getLifetime()));
        carService.batchUpdateServiceTime(reqDtoList);
        if (CollUtil.isNotEmpty(emptyImeiList)) {
            log.warn("版本续订发货，设备{}没有关联所购买版本的信息，无法延长该版本服务周期", emptyImeiList);
        }
    }

    @SuppressWarnings("unchecked")
    private void extendCarVersionCacheExpire(List<Long> orderCarIds, SaasOrderVersionLog orderVersionLog) {
        String versionIdStr = String.valueOf(orderVersionLog.getVersionId());
        boolean isAllLife = YesOrNoConstant.YES.equals(orderVersionLog.getLifetime());
        long betweenSecond = DateUtil.between(orderVersionLog.getStartTime(), orderVersionLog.getEndTime(), DateUnit.SECOND);

        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] valByte = valueSerializer.serialize(versionIdStr);
            for (Long carId : orderCarIds) {
                String key = RedisConstant.DEVICE_VERSION_KEY + carId;
                byte[] keyByte = keySerializer.serialize(key);
                // 先查询，没有的则设置，有的则延长过期时间
                byte[] cacheVal = connection.get(keyByte);
                if (Objects.isNull(cacheVal)) {
                    // 终身则不设置过期时间，非终身则按版本生命周期设置过期时间
                    if (isAllLife) {
                        connection.set(keyByte, valByte);
                    } else {
                        connection.setEx(keyByte, betweenSecond, valByte);
                    }
                } else {
                    // 终身则不设置过期时间，非终身则按版本生命周期设置过期时间
                    if (isAllLife) {
                        connection.persist(keyByte);
                    } else {
                        Long ttl = connection.ttl(keyByte);
                        ttl = Optional.ofNullable(ttl).orElse(0L);
                        connection.expire(keyByte, ttl + betweenSecond);
                    }
                }
            }
            return null;
        });
    }

}
