package com.swd.ljdw.location.service.impl;

import cn.hutool.core.map.MapUtil;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TdenginePositionServiceImpl {

    @Autowired
    private PositionTdengineDao positionTdengineDao;
    @Autowired
    private RedisService redisService;

    /**
     * 轨迹查询
     * @param params
     * @return
     */
    public List<Position> getByImeiAndTime(Map<String,Object> params){
        if (!params.containsKey("imei")) {
            return Lists.newArrayList();
        }
//        List<String> fields = Lists.newArrayList();
//        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
//        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME);
//        Map<String, String> fieldMap = redisService.hmget(RedisConstant.TERMINAL_IMEI_HEAD + params.get("imei"), fields);
//        if (MapUtils.isEmpty(fieldMap) ||
//                (StringUtils.isBlank(fieldMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD)) &&
//                        StringUtils.isBlank(fieldMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME)))){
//            return Lists.newArrayList();
//        }
        return positionTdengineDao.getByImeiAndTime(params);
    }

    public Integer getByImeiAndTimeCount(Map<String, Object> params){
        if (!params.containsKey("imei")) {
            return 0;
        }
//        String activeTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + params.get("imei"), RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
//        if (StringUtils.isBlank(activeTimeStr)){
//            return 0;
//        }
        return positionTdengineDao.getByImeiAndTimeCount(params);
    }

    public List<Position> getByImeisAndTime(Map<String, Object> params){
        if (!params.containsKey("imeis")) {
            return Lists.newArrayList();
        }
        List<String> imeis = (List<String>) params.get("imeis");
        List<String> keys = Lists.newArrayList();
        List<String> fields = Lists.newArrayList();
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME);
        imeis.stream().forEach(imei -> keys.add(RedisConstant.TERMINAL_IMEI_HEAD + imei));
        Map<String, Map<String, String>> terImeiMap = redisService.getByHashIdsSlave(keys, fields);
        if (MapUtil.isEmpty(terImeiMap)){
            return Lists.newArrayList();
        }
        List<String> newImeis = Lists.newArrayList();
        for (String imei : imeis) {
            String key = RedisConstant.TERMINAL_IMEI_HEAD + imei;
            if (terImeiMap.containsKey(key) &&
                    MapUtils.isNotEmpty(terImeiMap.get(key))){
                newImeis.add(imei);
            }
        }
        if (CollectionUtils.isEmpty(newImeis)){
            return Lists.newArrayList();
        }
        params.put("imeis",newImeis);
        return positionTdengineDao.getByImeisAndTime(params);
    }

    public List<PositionDistance> getByImeiAndTimePaged(Map<String, Object> params) {
        if (!params.containsKey("imei")) {
            return Lists.newArrayList();
        }
        return positionTdengineDao.getByImeiAndTimePaged(params);
    }

    public List<Position> getByImeiAndTimePagedForMil(Map<String, Object> params) {
        if (!params.containsKey("imei")) {
            return Lists.newArrayList();
        }
        return positionTdengineDao.getByImeiAndTimePagedFormil(params);
    }


}
