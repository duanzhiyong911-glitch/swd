package com.swd.ljdw.function.pack.strategy.saas.ship.handler;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.service.feign.CarBatchService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SaasCarVersionService;
import com.swd.ljdw.function.pack.service.feign.VideoDataPeriodService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 版本升级发货
 * @author zcone
 */
@Slf4j
@Component
public class VersionUpgradeOrderShipHandler implements SaasOrderShipStrategy {

    @Autowired
    private CarService carService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private CarBatchService carBatchService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private VideoDataPeriodService videoDataPeriodService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType();
    }

    /**
     * 版本升级发货，更新设备功能，修改设备到期时间
     */
    @Override
    public void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList) {
        List<CarDto> carDtoList = carService.getByImeisForShip(orderImeiList);
        // 更新设备版本缓存x
        updateCarVersionCache(carDtoList, orderVersionLog);
        // 更新部门版本缓存
//        updateDeptVersionCache(carDtoList);
        // 修改设备到期时间
        updateCarServiceTimeAndVersion(carDtoList, orderVersionLog);
        // 删除批次
        deleteBatchAndBatchDetail(saasOrder.getCarBatchId());
        // 升级记录
        carService.saveUpgradeLog(carDtoList, saasOrder);
        // 添加视频周期规则
        List<Long> carIdList = carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
        videoDataPeriodService.handleVideoVersionCar(carIdList, orderVersionLog.getVersionId(), orderVersionLog.getLifetime());
        saveCarJoin(carDtoList, saasOrder.getVersionId());
    }

    private void saveCarJoin(List<CarDto> carDtoList, Long versionId) {
        if (CollectionUtils.isEmpty(carDtoList)) return;
        SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
        List<CarJoin> carJoinArrayList = Lists.newArrayList();
        for (CarDto carDto : carDtoList) {
            CarJoin carJoin = new CarJoin();
            carJoin.setCarId(carDto.getCarId());
            carJoin.setVersionId(versionId);
            carJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            carJoinArrayList.add(carJoin);
        }
        syncCarJoinMsg.setUpdateList(carJoinArrayList);
        mqProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
    }


    private void deleteBatchAndBatchDetail(Long carBatchId) {
        carBatchService.deleteCarPreUpgradeBatch(carBatchId);
    }

    @SuppressWarnings("unchecked")
    private void updateCarVersionCache(List<CarDto> carDtoList, SaasOrderVersionLog orderVersionLog) {
        List<Long> orderCarIds = carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
        String newVersionId = String.valueOf(orderVersionLog.getVersionId());
        boolean isAllLife = YesOrNoConstant.YES.equals(orderVersionLog.getLifetime());
        long betweenSecond = DateUtil.between(orderVersionLog.getStartTime(), orderVersionLog.getEndTime(), DateUnit.SECOND);

        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] valByte = valueSerializer.serialize(newVersionId);
            for (Long carId : orderCarIds) {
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
        // 更新t_saas_car_version关系
        updateSassCarVersion(orderCarIds, orderVersionLog.getVersionId(), orderVersionLog.getLifetime());
    }

    private void updateSassCarVersion(List<Long> orderCarIds, Long newVersionId, Integer lifetime) {
        saasCarVersionService.updateSassCarVersionId(
                RemoteUpdateSassCarVersionDto.builder()
                        .orderCarIds(orderCarIds)
                        .newVersionId(newVersionId)
                        .lifetime(lifetime)
                        .build()
        );
    }

    public void updateCarServiceTimeAndVersion(List<CarDto> carDtoList, SaasOrderVersionLog orderVersionLog) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        List<RemotePlatformUpdateReqDto> reqDtoList = new ArrayList<>();
        Integer packVersion = VersionConstant.getPackVersion(orderVersionLog.getVersionId());
        carDtoList.forEach(carDto -> {
            RemotePlatformUpdateReqDto reqDto = new RemotePlatformUpdateReqDto();
            reqDto.setCarId(carDto.getCarId());
            reqDto.setUpdateTime(utcNowTime);
            String expTime = CarUtils.calServiceTimeForUpgrade(
                    orderVersionLog.getLifetime(), utcNowTime, carDto.getActiveTime(), carDto.getJoinTime(),
                    orderVersionLog.getStartTime(), orderVersionLog.getEndTime()
            );
            reqDto.setServiceTime(expTime);
            reqDto.setCustomExpireTime(expTime);
            reqDto.setPackVersion(packVersion);
            reqDto.setVersionId(orderVersionLog.getVersionId());
            reqDtoList.add(reqDto);
        });
        carService.batchUpdateServiceTime(reqDtoList);
    }

}
