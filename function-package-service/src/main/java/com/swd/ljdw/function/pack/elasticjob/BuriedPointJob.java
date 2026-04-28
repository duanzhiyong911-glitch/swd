package com.swd.ljdw.function.pack.elasticjob;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.ActivityConstant;
import com.swd.ljdw.function.pack.constant.ActivityStatisticsTypeConstant;
import com.swd.ljdw.function.pack.constant.BuriedPointTypeConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.pojo.activity.Activity;
import com.swd.ljdw.function.pack.entity.pojo.activity.ActivityStatistics;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.common.IActivityService;
import com.swd.ljdw.function.pack.service.common.IActivityStatisticsService;
import com.swd.ljdw.function.pack.service.feign.ClientFriendsInviteService;
import com.swd.ljdw.function.pack.service.feign.ClientUserService;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

//2025年2月6日15:13:02 C端定时任务，停掉

/**
 * @author zcone
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 50 */1 * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="0=test_location_name14,1=test_location_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//public class BuriedPointJob extends BaseSimpleJob {
//
//    @Autowired
//    private IActivityService activityService;
//    @Autowired
//    private IActivityStatisticsService activityStatisticsService;
//    @Autowired
//    private RedisService redisService;
//    @Autowired
//    private ClientFriendsInviteService clientFriendsInviteService;
//    @Autowired
//    private ClientUserService clientUserService;
//    @Autowired
//    private ClientOrderService clientOrderService;
//    @Autowired
//    private RedissonUtils redissonUtils;
////    @Override
////    public void execute(ShardingContext shardingContext) {
////        long start = System.currentTimeMillis();
////        buriedPointJob();
////        long end = System.currentTimeMillis();
////        log.info("埋点数据统计入库！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
////    }
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        buriedPointJob();
//        long end = System.currentTimeMillis();
//        log.info("埋点数据统计入库！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    private void buriedPointJob() {
//        try {
//            Boolean lockFlag = redissonUtils.tryLockWithDog(RedisConstant.BURIED_POINT_LOCK);
//            if (!lockFlag) {
//                return;
//            }
//            log.info("埋点数据统计入库开始==================");
//            LambdaQueryWrapper<Activity> wrapper = Wrappers.lambdaQuery(Activity.class)
//                    .eq(Activity::getStatus, YseOrNoConstant.YES);
//            Activity activity = activityService.getOne(wrapper);
//            Date utcDate = DateTimeUtil.getUTCDate();
//            Date activityStartTime = activity.getStartTime();
//            Date activityEndTime = activity.getEndTime();
//            // 判断是否在活动时间内
//            boolean activityIn = DateUtil.isIn(utcDate, activityStartTime, activityEndTime);
//            // 注册满30天的为老用户
//            DateTime oldCustomerTime = DateUtil.offsetDay(utcDate, -30);
//            List<Long> userIds = clientUserService.getUserIdByTime(oldCustomerTime);
//            // 统计结束时间=活动时间x天+用户首次登录(7+3)天
//            long between = DateUtil.between(activityStartTime, activityEndTime, DateUnit.DAY);
//            DateTime statEndTime = DateUtil.offsetDay(activityStartTime, (int) between + 10);
//            // 判断是否在活动期间x天+用户首次登录（7+3）天内
//            boolean activityAndUserIn = DateUtil.isIn(utcDate, activityStartTime, statEndTime);
//
//            for (BuriedPointTypeConstant.BuriedPointEnum buriedPointEnum : BuriedPointTypeConstant.BuriedPointEnum.values()) {
//                Integer buriedPointType = buriedPointEnum.getBuriedPointType();
//                String redisKey = buriedPointEnum.getRedisKey();
//                // 活动点击、h5页面点击、首页-亲友守护点击、我的-亲友守护点击、邀请次数、邀请好友点击、接受邀请次数需要在活动期间内才统计
//                if (activityIn) {
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.ACTIVITY_POINT)) {
//                        Long count = redisService.scard(redisKey);
//                        insertActivityPoint(buriedPointType, count.intValue(), utcDate);
//                        log.info("统计活动点击数量是{}", count);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.INVITATION_COUNT)) {
//                        String count = redisService.get(redisKey);
//                        insertNumber(buriedPointType, Integer.parseInt(count), utcDate);
//                        log.info("统计邀请数量是{}", count);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.H5_POINT)
//                            || Objects.equals(buriedPointType, BuriedPointTypeConstant.HOME_PAGE_RELATIVE_PROTECTION_POINT)
//                            || Objects.equals(buriedPointType, BuriedPointTypeConstant.MYSELF_PAGE_RELATIVE_PROTECTION_POINT)
//                            || Objects.equals(buriedPointType, BuriedPointTypeConstant.INVITE_FRIEND_POINT)) {
//                        Long count = redisService.scard(redisKey);
//                        insertNumber(buriedPointType, count.intValue(), utcDate);
//                        log.info("统计【2.h5页面点击，3.首页-亲友守护点击，4.我的-亲友守护点击，6.邀请好友点击】类型是{}，数量是{}", buriedPointType, count);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.ACCEPT_INVITATION_COUNT)) {
//                        Long invitedFriendCount = clientFriendsInviteService.countInvitedFriend(activityStartTime, activityEndTime);
//                        insertNumber(buriedPointType, invitedFriendCount.intValue(), utcDate);
//                        log.info("统计接受邀请数量是{}", invitedFriendCount);
//                    }
//                }
//                if (activityAndUserIn) {
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.OLD_CUSTOMER_PAY_COUNT)) {
//                        List<Long> withinActivityUserIds = userIds.stream()
//                                .filter(userId -> CharSequenceUtil.isNotBlank(redisService.get(RedisUtil.getClientActivityKey(userId), RedisConstant.WARM_UP_EXPIRE_TIME)))
//                                .collect(Collectors.toList());
//                        Integer count = clientOrderService.countBoughtPPPackOrder(withinActivityUserIds, activityStartTime, statEndTime);
//                        insertNumber(buriedPointType, count, utcDate);
//                        log.info("统计老用户{}，购买数量是{}", withinActivityUserIds, count);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.OLD_CUSTOMER_PAY_TOTAL_AMOUNT)) {
//                        List<Long> withinActivityUserIds = userIds.stream()
//                                .filter(userId -> CharSequenceUtil.isNotBlank(redisService.get(RedisUtil.getClientActivityKey(userId), RedisConstant.WARM_UP_EXPIRE_TIME)))
//                                .collect(Collectors.toList());
//                        List<ClientOrder> boughtPPPackClientOrder = clientOrderService.getBoughtPPPackOrder(withinActivityUserIds, activityStartTime, statEndTime);
//                        BigDecimal sumOfOrderAmount = BigDecimal.ZERO;
//                        if (CollectionUtil.isNotEmpty(boughtPPPackClientOrder)) {
//                            sumOfOrderAmount = boughtPPPackClientOrder.stream().map(ClientOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
//                        }
//                        insertAmount(buriedPointType, sumOfOrderAmount, utcDate);
//                        log.info("统计老用户{}，购买金额是{}", withinActivityUserIds, sumOfOrderAmount);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.INVITED_CUSTOMER_PAY_COUNT)) {
//                        List<Long> invitedFriendUserIds = clientFriendsInviteService.getInvitedFriendUserIds(activityStartTime, statEndTime);
//                        Integer count = clientOrderService.countBoughtPPPackOrder(invitedFriendUserIds, activityStartTime, statEndTime);
//                        insertNumber(buriedPointType, count, utcDate);
//                        log.info("统计受邀用户{}，购买数量是{}", invitedFriendUserIds, count);
//                    }
//                    if (Objects.equals(buriedPointType, BuriedPointTypeConstant.INVITED_CUSTOMER_PAY_TOTAL_AMOUNT)) {
//                        List<Long> invitedFriendUserIds = clientFriendsInviteService.getInvitedFriendUserIds(activityStartTime, statEndTime);
//                        List<ClientOrder> boughtPPPackClientOrder = clientOrderService.getBoughtPPPackOrder(invitedFriendUserIds, activityStartTime, statEndTime);
//                        BigDecimal sumOfOrderAmount = BigDecimal.ZERO;
//                        if (CollectionUtil.isNotEmpty(boughtPPPackClientOrder)) {
//                            sumOfOrderAmount = boughtPPPackClientOrder.stream().map(ClientOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
//                        }
//                        insertAmount(buriedPointType, sumOfOrderAmount, utcDate);
//                        log.info("统计受邀用户{}，购买总额是{}", invitedFriendUserIds, sumOfOrderAmount);
//                    }
//                }
//            }
//            log.info("埋点数据统计入库结束==================");
//        } catch (Exception e) {
//            log.error("埋点数据统计入库异常：" + e);
//        } finally {
//            redissonUtils.unlock(RedisConstant.BURIED_POINT_LOCK);
//        }
//    }
//
//    private void insertActivityPoint(Integer category, Integer count, Date time) {
//        ActivityStatistics activityStatistics = new ActivityStatistics();
//        activityStatistics.setId(IdUtil.getSnowflakeNextId());
//        activityStatistics.setActivityId(ActivityConstant.WARM_UP_BUTTON_7_DAYS_FREE);
//        activityStatistics.setType(ActivityStatisticsTypeConstant.NUMBER);
//        activityStatistics.setCategory(category);
//        activityStatistics.setCount(count);
//        activityStatistics.setCreateTime(time);
//        activityStatistics.setUpdateTime(time);
//        activityStatisticsService.save(activityStatistics);
//    }
//
//    private void insertNumber(Integer category, Integer count, Date time) {
//        ActivityStatistics activityStatistics = new ActivityStatistics();
//        activityStatistics.setId(IdUtil.getSnowflakeNextId());
//        activityStatistics.setType(ActivityStatisticsTypeConstant.NUMBER);
//        activityStatistics.setCategory(category);
//        activityStatistics.setCount(count);
//        activityStatistics.setCreateTime(time);
//        activityStatistics.setUpdateTime(time);
//        activityStatisticsService.save(activityStatistics);
//    }
//
//    private void insertAmount(Integer category, BigDecimal price, Date time) {
//        ActivityStatistics activityStatistics = new ActivityStatistics();
//        activityStatistics.setId(IdUtil.getSnowflakeNextId());
//        activityStatistics.setType(ActivityStatisticsTypeConstant.AMOUNT);
//        activityStatistics.setCategory(category);
//        activityStatistics.setPrice(price);
//        activityStatistics.setCreateTime(time);
//        activityStatistics.setUpdateTime(time);
//        activityStatisticsService.save(activityStatistics);
//    }
//
//}