package com.swd.ljdw.function.pack.elasticjob;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.StrPool;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.service.CarFunctionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author LSY
 * @since 2023/12/18
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 */5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE,
//        shardingTotalCount = 10,
//        shardingItemParameters = "0=0,1=1,2=2,3=3,4=4,5=5,6=6,7=7,8=8,9=9")
//public class RefreshFunctionCacheJob extends BaseSimpleJob {
//    @Autowired
//    private RemoteCarService carService;
//    @Autowired
//    private CarFunctionService carFunctionService;
//    @Autowired
//    private StringRedisTemplate redisTemplate;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        String shardingParameter = shardingContext.getShardingParameter();
//        refreshFunctionCache(shardingParameter);
//        long end = System.currentTimeMillis();
//        log.info("刷新设备功能缓存分片任务[imei以{}结尾]完成！耗时：{}毫秒", shardingParameter, (end-start));
//    }
//
//    private void refreshFunctionCache(String imeiEnd) {
//        // todo 考虑接口滚动分页获取
//        JsonResult<List<Long>> jsonResult = carService.getActiveCarIdByImeiEnd(imeiEnd);
//        List<Long> carIdList = jsonResult.getData();
//        if (CollectionUtils.isEmpty(carIdList)) {
//            log.warn("无imei号以{}结尾的激活设备, 此分片任务无需刷新设备功能缓存", imeiEnd);
//            return;
//        }
//        for (List<Long> carIdSubList : ListUtil.partition(carIdList, BatchLimitConstant.MAX_COUNT_500)) {
//            refreshFunctionCache(carIdSubList);
//        }
//    }
//
//    private void refreshFunctionCache(List<Long> carIdSubList) {
//        // TODO 刷新设备功能缓存
//        List<CarFunction> list = carFunctionService.getByCarIds(carIdSubList);
//        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
//        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
//        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
//            for (CarFunction carFunction : list) {
//                String carFuncKey = RedisConstant.getCarFuncKey(carFunction.getCarId());
//                String funcCodeList = carFunction.getFuncCodeList();
//                String[] split = funcCodeList.split(StrPool.COMMA);
//                byte[][] ret = new byte[split.length][];
//                for (int i = 0; i < ret.length; i++) {
//                    ret[i] = valueSerializer.serialize(split[i]);
//                }
//                byte[] keyByteArr = keySerializer.serialize(carFuncKey);
//                connection.del(keyByteArr);
//                connection.sAdd(keyByteArr, ret);
//            }
//            return null;
//        });
//    }
//}
