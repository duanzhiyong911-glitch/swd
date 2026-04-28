package com.swd.ljdw.function.pack.strategy.saas.ship.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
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
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author zcone
 */
@Slf4j
@Component
public class VersionRenewIncludeSimCardOrderShipHandler implements SaasOrderShipStrategy {

    @Autowired
    private CarService carService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private SimCardsService simCardsService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private CarBatchService carBatchService;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType();
    }

    /**
     * 版本续订（含SIM卡续费）发货，延长设备到期时间，调用CMP批量卡续费接口
     */
    @Override
    public void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList) {
        List<CarDto> carDtoList = carService.getByImeisForShip(orderImeiList);
        // 延长设备到期时间
        List<String> renewSimCardIccIdList = extendCarExpTime(carDtoList, orderVersionLog);
        // 调用CMP批量卡续费接口
        renewSimCard(renewSimCardIccIdList, saasOrder);
        // 删除批次
        deleteBatchAndBatchDetail(saasOrder.getCarBatchId());
    }

    private void deleteBatchAndBatchDetail(Long carBatchId) {
        carBatchService.deleteCarPrefillBatch(carBatchId);
    }

    private List<String> extendCarExpTime(List<CarDto> carDtoList, SaasOrderVersionLog orderVersionLog) {
        // 延长设备到期时间
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        List<RemotePlatformUpdateReqDto> reqDtoList = new ArrayList<>();
        List<Long> orderCarIds = new ArrayList<>();
        List<String> emptyImeiList = new ArrayList<>();
        List<String> renewSimCardIccIdList = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            Long carId = carDto.getCarId();
            orderCarIds.add(carId);
            SaasCarVersion carVersion = saasCarVersionService.getByCarIdAndVersionId(carId, orderVersionLog.getVersionId());
            if (Objects.isNull(carVersion)) {
                emptyImeiList.add(carDto.getImei());
                continue;
            } else if (Objects.nonNull(carDto.getIccid())) {
                renewSimCardIccIdList.add(carDto.getIccid());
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
            reqDtoList.add(reqDto);
        }
        carService.batchUpdateServiceTime(reqDtoList);
        if (CollUtil.isNotEmpty(emptyImeiList)) {
            log.info("版本续订（含SIM卡续费）发货，设备{}没有关联所购买版本的信息，无法延长该版本服务周期", emptyImeiList);
        }
        // 更新设备版本缓存有效期
        extendCarVersionCacheExpire(orderCarIds, orderVersionLog);
        return renewSimCardIccIdList;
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

    private void renewSimCard(List<String> renewSimCardIccIdList, SaasOrder saasOrder) {
        if (CollUtil.isEmpty(renewSimCardIccIdList)) {
            log.info("版本续订（含SIM卡续费）发货，不存在需要续费卡接口的iccId");
            return;
        }
        if (CollUtil.isNotEmpty(renewSimCardIccIdList)) {
            log.info("版本续订（含SIM卡续费）发货，调用CMP批量卡续费接口，发起调用的设备iccId={}", renewSimCardIccIdList);
            simCardsService.batchRenewSimCards(renewSimCardIccIdList, saasOrder.getBusTradeNo());
        }
    }


}
