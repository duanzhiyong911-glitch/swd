//package com.swd.ljdw.device.elasticjob;
//
//import cn.hutool.core.text.CharSequenceUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.dangdang.ddframe.job.api.ShardingContext;
//import com.swd.ljdw.base.core.service.BaseSimpleJob;
//import com.swd.ljdw.commons.constant.BatchLimitConstant;
//import com.swd.ljdw.commons.constant.JobStrategy;
//import com.swd.ljdw.commons.constant.RedisConstant;
//import com.swd.ljdw.base.core.annotation.CustomJob;
//import com.swd.ljdw.commons.util.DateTimeUtil;
//import com.swd.ljdw.device.entity.dto.CarListReq;
//import com.swd.ljdw.device.entity.dto.CarGroupStatDto;
//import com.swd.ljdw.device.entity.dto.EnterpriseDto;
//import com.swd.ljdw.device.entity.dto.mid.UserDto;
//import com.swd.ljdw.device.entity.pojo.CarStat;
//import com.swd.ljdw.device.feign.EnterpriseService;
//import com.swd.ljdw.device.service.CarService;
//import com.swd.ljdw.device.service.RedisService;
//import com.swd.ljdw.device.feign.UserService;
//import com.swd.ljdw.device.service.mq.MQProducer;
//import com.swd.ljdw.device.service.tree.TreeRestructionService;
//import com.swd.ljdw.device.util.RedisUtil;
//import com.zzc.treecache.pojo.inner.Group;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * @Description 首页-车辆状态统计
// * @Author ZCone
// * @Since 2023/8/7 20:41
// */
//@Slf4j
//// @Component
//// @CustomJob(cron = "0 40 */1 * * ?",
////         jobStrategy = JobStrategy.SIMPLE)
//public class StatCarStatusCountJob extends BaseSimpleJob {
//
//    @Autowired
//    private CarService carService;
//    @Autowired
//    private TreeRestructionService treeService;
//    @Autowired
//    private RedisService redisService;
//    @Autowired
//    private MQProducer mQProducer;
//    @Autowired
//    private UserService userService;
//    @Autowired
//    private EnterpriseService enterpriseService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        statCarStatusCountByHour();
//        long end = System.currentTimeMillis();
//        log.info("首页-车辆状态统计！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    /**
//     * 首页-车辆状态统计
//     */
//    private void statCarStatusCountByHour() {
//        String startTime = DateTimeUtil.getNowTime();
//        redisService.add(RedisConstant.CAR_STAT, "running," + startTime);
//        int count = 0;
//
//        for (int i = 1; i > 0; i++) {
//            List<Long> entIds = enterpriseService.getAdminAndBizEntIds(i, BatchLimitConstant.MAX_COUNT_500);
//            if (entIds == null || entIds.size() == 0) {
//                break;
//            }
//            count += entIds.size();
//            handleStatCarStatusCount(entIds);
//        }
//        redisService.add(RedisConstant.CAR_STAT, CharSequenceUtil.format("success", count, startTime, DateTimeUtil.getNowTime()));
//    }
//
//    private void handleStatCarStatusCount(List<Long> entIds) {
//        Set<String> hashKey = entIds.stream().map(RedisUtil::getCarStatKey).collect(Collectors.toSet());
//
//        //统计包含下级的
//        Map<String, String> includeSubMap = redisService.hmGetPipeline(hashKey, RedisConstant.CAR_STAT_SUB_FLAG_YES);
//        statIncludeSubCarCount(includeSubMap);
//
//        //统计不包含下级的
//        Map<String, String> excludeSubMap = redisService.hmGetPipeline(hashKey, RedisConstant.CAR_STAT_SUB_FLAG_NO);
//        statExcludeSubCarCount(excludeSubMap);
//    }
//
//    /**
//     * 统计包含下级的车辆状态数量
//     * @param includeSubMap 包含下级车辆统计
//     */
//    private void statIncludeSubCarCount(Map<String, String> includeSubMap) {
//        LinkedList<String> hashKeys = new LinkedList<>();
//        LinkedList<String> values = new LinkedList<>();
//        for (Map.Entry<String, String> entry : includeSubMap.entrySet()) {
//            String hashKey = entry.getKey();
//            hashKeys.add(hashKey);
//            Long userId = Long.valueOf(hashKey.replace(RedisConstant.CAR_STAT + ".", ""));
//            CarStat carStat = JSONObject.parseObject(entry.getValue(), CarStat.class);
//            // todo 完成车辆数量统计缓存，不用树组件
//            UserDto user = userService.getByUserId(userId);
//            Group group = treeService.getGroupInfo(userId);
//            if (group != null) {
//                int allCount = group.totalNode;
//                carStat.setAllCount(allCount);
//                int underCount = group.nodes.length;
//                carStat.setUnderCount(underCount);
//                CarListReq carListReq = new CarListReq();
//                carListReq.setStatus(1);
//                carListReq.setSubFlage(true);
//                carListReq.setTargetUserId(userId);
//                int onlineCount = carService.getOnlineStatusCar(carListReq, user);
//                carStat.setOnlineCount(onlineCount);
//                carListReq.setStatus(3);
//                int notActiveCount = carService.getOnlineStatusCar(carListReq, user);
//                carStat.setNotActiveCount(notActiveCount);
//                int offlineCount = allCount - notActiveCount - onlineCount;
//                carStat.setOfflineCount(offlineCount);
//            }
//            //过期数量
//            int expireCount = carService.queryExpireCarCount(user.getParentId(), userId, true, 1);
//            carStat.setExpireCount(expireCount);
//            values.add(JSONObject.toJSONString(carStat));
//        }
//        redisService.hSetPipeline(hashKeys, RedisConstant.CAR_STAT_SUB_FLAG_YES, values);
//    }
//
//    /**
//     * 统计不包含下级的车辆状态数量
//     * @param excludeSubMap 不包含下级车辆统计
//     */
//    private void statExcludeSubCarCount(Map<String, String> excludeSubMap) {
//        LinkedList<String> hashKeys = new LinkedList<>();
//        LinkedList<String> values = new LinkedList<>();
//        for (Map.Entry<String, String> entry : excludeSubMap.entrySet()) {
//            String hashKey = entry.getKey();
//            hashKeys.add(hashKey);
//            Long entId = Long.valueOf(hashKey.replace(RedisConstant.CAR_STAT + ".", ""));
//            CarStat carStat = JSONObject.parseObject(entry.getValue(), CarStat.class);
//
//            int allCount = 0;
//            int onlineCount = 0;
//            int offlineCount = 0;
//            int notActiveCount = 0;
//            int expireCount = 0;
//            // todo 完成车辆数量统计缓存，不用树组件
//            Map<Integer, CarGroupStatDto> carGroupStat = Optional.ofNullable(treeService.statGroup(entId)).orElse(new HashMap<>());
//            for (Map.Entry<Integer, CarGroupStatDto> groupStat : carGroupStat.entrySet()) {
//                CarGroupStatDto cgs = groupStat.getValue();
//                onlineCount = onlineCount + cgs.getOnlineCount();
//                offlineCount = offlineCount + cgs.getOfflineCount();
//                notActiveCount = notActiveCount + cgs.getNotActiveCount();
//            }
//            allCount = onlineCount + offlineCount + notActiveCount;
//            expireCount = carService.queryExpireCount(entId, 1);
//
//            carStat.setAllCount(allCount);
//            carStat.setOnlineCount(onlineCount);
//            carStat.setOfflineCount(offlineCount);
//            carStat.setNotActiveCount(notActiveCount);
//            carStat.setExpireCount(expireCount);
//            values.add(JSONObject.toJSONString(carStat));
//        }
//        redisService.hSetPipeline(hashKeys, RedisConstant.CAR_STAT_SUB_FLAG_NO, values);
//    }
//
//}
