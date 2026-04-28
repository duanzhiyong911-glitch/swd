package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.VideoStatusQueryReq;
import com.swd.ljdw.device.entity.dto.res.VideoStatusRes;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.VideoStatusService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/12/22
 */
@Service
public class VideoStatusServiceImpl implements VideoStatusService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;

    @Override
    public List<VideoStatusRes> getVideoStatus(VideoStatusQueryReq req) {
        List<CarDto> carDtos = carService.getByCarIds(req.getCarIds());
        if (CollectionUtils.isEmpty(carDtos)) {
            return Collections.emptyList();
        }

        Set<String> terKeys = carDtos.stream().map(v -> RedisConstant.getTerHashId(v.getImei())).collect(Collectors.toSet());
        Map<String, String> lastPosMap = redisService.hmGetPipeline(terKeys, RedisConstant.REDIS_TER_LAST_POS);
        if (MapUtils.isEmpty(lastPosMap)) {
            return Collections.emptyList();
        }
        return carDtos.stream()
                .map(v -> {
                    String lastPosCache = lastPosMap.get(RedisConstant.getTerHashId(v.getImei()));
                    if (StringUtils.isBlank(lastPosCache)) {
                        return null;
                    }
                    PositionDto positionDto = JSONObject.parseObject(lastPosCache, PositionDto.class);
                    Map<String, String> exDataMap = positionDto.getExDataMap();
                    return new VideoStatusRes(v.getCarId().toString(), exDataMap.get(PositionEumDef.GMS_SIGNAL_LEVEL));
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
