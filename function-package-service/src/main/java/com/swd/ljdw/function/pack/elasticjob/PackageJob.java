package com.swd.ljdw.function.pack.elasticjob;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.ImageService;
import com.swd.ljdw.function.pack.service.feign.OssService;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.*;

//2025年2月6日15:35:07，停掉

/**
 * @author Jaffer
 */
//@Component
//@Slf4j
//@CustomJob(cron = "0 0/10 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class PackageJob extends BaseSimpleJob {
//
//    @Autowired
//    private RedisService redisService;
//    @Autowired
//    private UserImageService userImageService;
//    @Autowired
//    private ImageService imageService;
//    @Autowired
//    private CarFunctionService carFunctionService;
//    @Value("${oss.virtualAvatarPath}")
//    private String virtualAvatarPath;
//    @Value("${oss.avatarPoor}")
//    private Integer avatarPoor;
//    @Autowired
//    private RedissonUtils redissonUtils;
//    @Autowired
//    private OssService ossService;
//
//    private static final String EXPIRE_KEY = "PackageUserIconAndCountJobExpireTime";
//
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        // 用户图标表格废弃
//        // packageUserIconAndCountJob();
//        long end = System.currentTimeMillis();
//        log.info("用户图标和数量递增！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    private void packageUserIconAndCountJob() {
//        SecureRandom r = new SecureRandom();
//        String lockName = "PackageUserIconAndCountJob";
//        Boolean lockFlag = redissonUtils.tryLockWithDog(lockName);
//        try {
//            long expireTime = redisService.getExpire(EXPIRE_KEY);
//            if(expireTime > 0){
//                return;
//            }
//            if (Boolean.TRUE.equals(lockFlag)) {
//                String count = redisService.get(RedisConstant.PURCHASED_USER_ICON_AND_COUNT, RedisConstant.USER_COUNT);
//                List<String> imageUrlList = this.getUserImageUrlRandom();
//                if (imageUrlList.size() < avatarPoor) {
//                    List<String> virtualAvatarList = ossService.listFileUrl(virtualAvatarPath);
//                    HashSet<Integer> randomNum = new HashSet<>();
//                    //取不重复的坐标
//                    while (randomNum.size() < (avatarPoor - imageUrlList.size())) {
//                        int rand = r.nextInt(virtualAvatarList.size());
//                        randomNum.add(rand);
//                    }
//                    Iterator<Integer> iterator = randomNum.iterator();
//                    while (imageUrlList.size() < avatarPoor) {
//                        imageUrlList.add(virtualAvatarList.get(iterator.next()));
//                    }
//                }
//                StringBuilder randomUrl = new StringBuilder();
//                HashSet<Integer> randomNum = new HashSet<>();
//                while (randomNum.size() < 5) {
//                    int rand = r.nextInt(imageUrlList.size());
//                    randomNum.add(rand);
//                }
//                Iterator<Integer> iterator = randomNum.iterator();
//                for (int i = 0; i < 5; i++) {
//                    randomUrl.append(imageUrlList.get(iterator.next())).append(";");
//                }
//                HashMap<String, String> map = new HashMap<>(3);
//                QueryWrapper<CarFunction> toClientCarFunctionQueryWrapper = new QueryWrapper<>();
//                toClientCarFunctionQueryWrapper.eq("funcId", FunctionIdConstant.phone_service_relate);
//                //实际用户数量
//                long countReal = carFunctionService.count(toClientCarFunctionQueryWrapper);
//                map.put(RedisConstant.USER_COUNT, String.valueOf(count == null ? 500 : Integer.parseInt(count) + 20));
//                map.put(RedisConstant.ICON_LIST, randomUrl.toString());
//                map.put(RedisConstant.USER_COUNT_REAL, String.valueOf(countReal));
//                redisService.setAll(RedisConstant.PURCHASED_USER_ICON_AND_COUNT, map);
//                log.info(">>>>>>>>>>好友关联套餐购买定时任务<<<<<<<<<<");
//                redisService.add(EXPIRE_KEY, "scheduled.PackageUserIconAndCountJob", 10*60);
//            }
//        } finally {
//            if (Boolean.TRUE.equals(lockFlag)) {
//                redissonUtils.unlock(lockName);
//            }
//        }
//
//    }
//
//    private List<String> getUserImageUrlRandom() {
//        List<String> userImageIds = userImageService.getUserImageIdRandom(avatarPoor);
//        if(CollectionUtils.isEmpty(userImageIds)){
//            return Collections.EMPTY_LIST;
//        }
//        return imageService.selectUnionUserImageLatest(userImageIds);
//    }
//
//}
