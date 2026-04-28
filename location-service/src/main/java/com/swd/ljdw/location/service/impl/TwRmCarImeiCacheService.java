package com.swd.ljdw.location.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.UserService;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.swd.ljdw.commons.constant.RedisConstant.TW_RM_CAR_IMEI_CACHE_KEY;

/**
 * @description: 台湾锐猛经销商用户的车辆imei缓存信息handler
 * @author: yanliang
 * @create: 2025-04-18 10:20
 **/

@Slf4j
@Component
public class TwRmCarImeiCacheService {
    @Resource
    private CarService carService;
    @Resource
    private UserService userService;
    @Resource
    private RedisService redisService;

    public static final int BATCH_SIZE = 1000;

    public static final Integer S5L = 60;

    @Value("${twrm.userId}")
    private String userIds;

    @Value("${twrm.pushUserId}")
    private String pushUserIds;

    // 使用事件监听器，在应用完全启动后初始化
    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        handleTwRmImeiToRedis();
    }

    public void handleTwRmImeiToRedis() {

        if (StringUtils.isBlank(userIds) || StringUtils.isBlank(pushUserIds)) {
            log.info("台湾锐猛经销商用户未配置，不设置redis缓存！！");
            return;
        }

        List<String> userIdList = CharSequenceUtil.split(userIds, ",");
        List<String> pushUserIdList = CharSequenceUtil.split(pushUserIds, ",");

        List<String> imeiList = new ArrayList<>();
        try {
            userIdList.stream().parallel().forEach(userId -> {
                Set<String> imeiSet = getImeiSetByUserId(Long.parseLong(userId), pushUserIdList);
                if (CollectionUtils.isNotEmpty(imeiSet)) {
                    imeiList.addAll(imeiSet);
                }
            });
            saveToRedis(imeiList);
        } catch (Exception e) {
            log.info("台湾锐猛经销商车辆imei redis缓存建立失败!!", e);
        } finally {
            //释放
            imeiList.clear();
            userIdList.clear();
            pushUserIdList.clear();
        }
    }

    private void saveToRedis(List<String> imeiList) {

        if (CollectionUtils.isEmpty(imeiList)) {
            return;
        }
        boolean isAppend = false;
        List<List<String>> splitList = CollUtil.split(imeiList, BATCH_SIZE);
        for (List<String> imeiArray : splitList) {
            redisService.resetSet(TW_RM_CAR_IMEI_CACHE_KEY, imeiArray, isAppend);
            isAppend = true;
        }
    }

    private Set<String> getImeiSetByUserId(Long parentId, List<String> pushUserIdList) {
        //获取自身及下级
        List<Long> allChildId = userService.getAllChildId(parentId);
        if (CollectionUtils.isEmpty(allChildId)) {
            return Collections.emptySet();
        }
        //过滤只推送的账户
        allChildId = allChildId
                .stream()
                .filter(s -> pushUserIdList.contains(String.valueOf(s)))
                .collect(Collectors.toList());

        //查询特定S5L型号
        List<CarDto> cars = carService.getCarsByUserIdMachineTypeId(allChildId, S5L);
        if (CollectionUtils.isEmpty(cars)) {
            log.info("台湾锐猛经销商用户{} 账户下，无车辆信息！！", parentId);
            return Collections.emptySet();
        }
        return cars.stream().map(CarDto::getImei).collect(Collectors.toSet());
    }
}
