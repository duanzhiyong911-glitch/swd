package com.swd.ljdw.function.pack.strategy.saas.ship.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.FuncPackType;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.service.feign.CarManagerService;
import com.swd.ljdw.function.pack.service.feign.VideoDataPeriodService;
import com.swd.ljdw.function.pack.strategy.saas.ship.SaasOrderShipStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
public class DeviceImportOrderShipHandler implements SaasOrderShipStrategy {
    @Autowired
    private CarManagerService carManagerService;
    @Autowired
    private VideoDataPeriodService videoDataPeriodService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Override
    public Integer getOperateType() {
        return SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType();
    }

    @Override
    public void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList) {
        // 设备导入操作类型，先导入设备再发货
        List<RemoteCarAddBatchDetailDto> detailDtoList = carImportBatch(saasOrder, orderVersionLog);
//        List<RemoteCarAddBatchDetailDto> detailDtoList = JSON.parseArray("[{\"carId\":1836680822355132416,\"deptId\":1815933504538542081}] ", RemoteCarAddBatchDetailDto.class);
        if (CollUtil.isEmpty(detailDtoList)) {
            log.error("设备导入发货，没有可以操作的设备");
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
        }
        Long deptId = detailDtoList.get(0).getDeptId();
        List<Long> carIdList = detailDtoList.stream().map(RemoteCarAddBatchDetailDto::getCarId).collect(Collectors.toList());
        // 添加版本缓存
        handleCarVersionRedisCache(deptId, carIdList, orderVersionLog);
        // 添加视频周期规则
        videoDataPeriodService.handleVideoVersionCar(carIdList, orderVersionLog.getVersionId(), orderVersionLog.getLifetime());
    }

    private List<RemoteCarAddBatchDetailDto> carImportBatch(SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String serviceTime;
        if (YesOrNoConstant.YES.equals(orderVersionLog.getLifetime())) {
            serviceTime = CarConstant.lifeLongFreeTime;
        } else {
            // 到期日期=当前日期+版本服务周期
            long between = DateUtil.between(orderVersionLog.getStartTime(), orderVersionLog.getEndTime(), DateUnit.DAY, true);
            serviceTime =  DateTimeUtil.addDays(utcNowTime, (int) between);
        }
        RemoteCarAddBatchReqDto reqDto = new RemoteCarAddBatchReqDto();
        reqDto.setBatchId(saasOrder.getCarBatchId());
        reqDto.setFuncPackType(FuncPackType.VERSION);
        reqDto.setFuncPackId(orderVersionLog.getVersionId());
        reqDto.setFuncPackName(orderVersionLog.getVersionName());
        reqDto.setServiceTime(serviceTime);
        reqDto.setLifetime(orderVersionLog.getLifetime());
        reqDto.setBusTradeNo(saasOrder.getBusTradeNo());
        List<MutiError> mutiErrors = carManagerService.carAddBatch(reqDto);
        if (CollectionUtils.isEmpty(mutiErrors)) {
            return null;
        }
        for (MutiError mutiError : mutiErrors) {
            if ("200".equals(mutiError.getCode())) {
                String result = String.valueOf(mutiError.getData());
                log.info("设备导入发货，返回的数据体：" + result);
                return JSONArray.parseArray(result, RemoteCarAddBatchDetailDto.class);
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void handleCarVersionRedisCache(Long deptId, List<Long> orderCarIds, SaasOrderVersionLog orderVersionLog) {
        log.info("handleCarVersion deptId:{}, orderCarIds:{}, orderVersionLog:{}", deptId, orderCarIds, JSON.toJSONString(orderVersionLog));
        String versionIdStr = String.valueOf(orderVersionLog.getVersionId());
        boolean lifelong = Objects.equals(orderVersionLog.getLifetime(), YesOrNoConstant.YES);
        long betweenSecond = DateUtil.between(orderVersionLog.getStartTime(), orderVersionLog.getEndTime(), DateUnit.SECOND);
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] valByte = valueSerializer.serialize(versionIdStr);
            for (Long carId : orderCarIds) {
                String key = RedisConstant.DEVICE_VERSION_KEY + carId;
                byte[] keyByte = keySerializer.serialize(key);
                connection.set(keyByte, valByte);
                // 终身则不设置过期时间，非终身则按版本生命周期设置过期时间
                if (!lifelong) {
                    connection.expire(keyByte, betweenSecond);
                }
            }
            return null;
        });
    }


}
