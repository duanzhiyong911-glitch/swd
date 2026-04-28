package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.constant.EhcacheConstant;
import com.swd.ljdw.alarm.service.EhcacheService;
import com.swd.ljdw.alarm.service.SassFunctionService;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.SassFunction;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SassFunctionServiceImpl implements SassFunctionService {

    @Autowired
    private EhcacheService ehcacheService;
    @Autowired
    private RedisUtils redisUtils;

    private Map<String, List<SassFunction>> funMap = new HashMap<>();

    public List<SassFunction> getFunctionConfig(String url){
        Set<String> configs = (Set<String>)ehcacheService.get(EhcacheConstant.ALARM_CACHE, RedisConstant.getSassUrlsFunctionAllKey());
        if(CollectionUtils.isEmpty(configs)) {
            configs = redisUtils.sGet(RedisConstant.getSassUrlsFunctionAllKey());
            if(configs!=null && configs.size()>0){
                ehcacheService.put(EhcacheConstant.ALARM_CACHE, RedisConstant.getSassUrlsFunctionAllKey(),configs);
            }
            buildFunctionMap(configs);
        }
        if(CollectionUtils.isEmpty(configs)) {
            return null;
        }
        //兜底，防止异常情况
        if(funMap.keySet().size()==0) {
            buildFunctionMap(configs);
        }
        return funMap.get(url);
    }

    private void buildFunctionMap(Set<String> configs){
        if(CollectionUtils.isEmpty(configs)){
            funMap = new HashMap<>();
        } else {
            Map<String, List<SassFunction>> tmpMap = new HashMap<>();
            List<SassFunction> fs = configs.stream()
                    .map(config -> JSON.parseObject(config, SassFunction.class))
                    .collect(Collectors.toList());
            for(SassFunction dto :fs){
                String urlStr = dto.getUrl();
                if(StringUtils.isEmpty(urlStr)){
                    continue;
                }
                String[] urls = urlStr.split(";");
                for(String url:urls){
                    if (tmpMap.containsKey(url)){
                        tmpMap.get(url).add(dto);
                    } else {
                        tmpMap.put(url, Lists.newArrayList(dto));
                    }
                }
            }
            funMap = tmpMap;
        }
    }
}
