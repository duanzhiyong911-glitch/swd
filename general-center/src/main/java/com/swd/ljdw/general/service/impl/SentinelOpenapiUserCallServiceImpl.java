package com.swd.ljdw.general.service.impl;

import cn.hutool.core.date.DateTime;
import com.google.api.client.util.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.OssTypeConstant;
import com.swd.ljdw.general.entity.po.Image;
import com.swd.ljdw.general.entity.po.SentinelOpenapiUserCall;
import com.swd.ljdw.general.mapper.core.ImageDao;
import com.swd.ljdw.general.mapper.core.SentinelOpenapiUserCallMapper;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.ImageService;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.SentinelOpenapiUserCallService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
@Slf4j
public class SentinelOpenapiUserCallServiceImpl implements SentinelOpenapiUserCallService {

    @Autowired
    private SentinelOpenapiUserCallMapper sentinelOpenapiUserCallMapper;
    @Autowired
    private RedisService redisService;


    @Override
    public int insertBatch(List<SentinelOpenapiUserCall> sentinelOpenapiUserCalls) {
        return sentinelOpenapiUserCallMapper.insertBatch(sentinelOpenapiUserCalls);
    }

    @Override
    public void userCallNumToDB(){
        List<SentinelOpenapiUserCall> userCalls = Lists.newArrayList();
        for (int i = 0; i < RedisConstant.SENTINEL_CALL_TOTAL_NUM; i++) {
            String key = String.format(RedisConstant.SENTINEL_CALL_TOTAL_LIST, i);
            Set<ZSetOperations.TypedTuple<String>> allWithScore = redisService.getAllWithScore(key);
            if (Objects.isNull(allWithScore) || allWithScore.isEmpty()){
                continue;
            }
            // 使用Java 8 Stream提取所有的value
            Set<String> members = allWithScore.stream()
                    .map(ZSetOperations.TypedTuple::getValue)
                    .collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(members)){
                continue;
            }
            Map<String, String> stringStringMap = redisService.mGet(new ArrayList<>(members));
            List<SentinelOpenapiUserCall> exitKeys = sentinelOpenapiUserCallMapper.getByKeys(new ArrayList<>(members));
            Map<String, SentinelOpenapiUserCall> keyMap = Maps.newHashMap();
            List<String> exitKey = null;
            if (CollectionUtils.isNotEmpty(exitKeys)){
                keyMap = exitKeys.stream().collect(Collectors.toMap(SentinelOpenapiUserCall::getRedisKey, Function.identity()));
                exitKey = exitKeys.stream().map(SentinelOpenapiUserCall::getRedisKey).collect(Collectors.toList());
            }
            for (String member : members) {
                String[] split = member.split(":");
                SentinelOpenapiUserCall userCall;
                if (keyMap.containsKey(member)){
                    userCall = keyMap.get(member);
                    userCall.setCallNum(Long.valueOf(stringStringMap.get(member)));
                } else {
                    userCall = new SentinelOpenapiUserCall();
                    userCall.setRedisKey(member);
                    userCall.setCallNum(Long.valueOf(stringStringMap.get(member)));
                    userCall.setEntId(Long.valueOf(split[2]));
                    userCall.setCallTime(split[4]);
                    userCall.setCreateTime(DateTimeUtil.getNowTime());
                }
                userCalls.add(userCall);
            }
            if (CollectionUtils.isNotEmpty(exitKey)){
                deleteUserCall(exitKey);
            }
            redisService.zrem(key, new ArrayList<>(members));
        }
        if (CollectionUtils.isNotEmpty(userCalls)){
            insertBatch(userCalls);
        }
    }

    private void deleteUserCall(List<String> keys){
        sentinelOpenapiUserCallMapper.deleteByRedisKeys(keys);
    }
}
