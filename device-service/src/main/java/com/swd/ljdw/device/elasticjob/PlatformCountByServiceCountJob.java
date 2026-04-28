package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.CarPast;
import com.swd.ljdw.device.entity.pojo.TreeExpireUser;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.feign.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @Description 统计用户or平台即将过期数量
 * @Author ZCone
 * @Since 2023/8/16 9:47
 */
@Slf4j
// @Component
// @CustomJob(cron = "0 5 0 */1 * ?",
//         jobStrategy = JobStrategy.SIMPLE)
public class PlatformCountByServiceCountJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        platformCountByserviceCount();
        long end = System.currentTimeMillis();
        log.info("统计用户or平台即将过期数量！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }

    /**
     * 统计 用户or平台即将过期数量
     */
    private void platformCountByserviceCount() {
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_USER_CLUSTER, "running," + startTime);
        int count;
        log.info("<<< ------获取用户树开始执行------>>>");
        long s = System.currentTimeMillis();
        List<CarPast> allCarList = carService.getList();
        log.info("<<< ------获取用户树开始完成，耗时：{}------>>>", System.currentTimeMillis() -s);
        count = allCarList.size();

        List<Long> userIds = allCarList.stream().distinct().map(CarPast::getUserId).collect(toList());
        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
        Map<Long, UserDto> userIdAndUserMap = userDtoList.stream().collect(Collectors.toMap(UserDto::getUserId, val -> val));
        allCarList.forEach(val -> {
            UserDto userDto = userIdAndUserMap.get(val.getUserId());
            val.setUserType(userDto.getUserType());
            val.setParentId(userDto.getParentId());
            val.setName(userDto.getName());
            val.setParentLink(userDto.getParentLink());
        });

        Map<Long, List<CarPast>> allUserIdCarsMap = allCarList.parallelStream().collect(Collectors.groupingBy(CarPast::getUserId));

        // 计算每个用户的直属的过期数量
        List<TreeExpireUser> treeExpireUserList = clacUnderExpireTimeNum(allUserIdCarsMap);
        Map<Long, TreeExpireUser> userIdTreeExpireUserMap = treeExpireUserList.parallelStream().collect(Collectors.toMap(TreeExpireUser::getUserId, v -> v));

        TreeExpireUser curUser;
        List<Long> childUserIdList;
        for (Long userId : userIdTreeExpireUserMap.keySet()) {
            curUser = userIdTreeExpireUserMap.get(userId);
            //获取所有下级
            childUserIdList = allCarList.stream()
                    .filter(v -> v.getParentLink().contains("."+userId+"."))
                    .map(CarPast::getUserId)
                    .collect(toList());
            List<Long> collect1 = childUserIdList.stream().distinct().collect(Collectors.toList());
            if(collect1.size()==1){
                curUser.setHasChild(false);
            }
            TreeExpireUser childUser;
            for (Long childUserId : collect1) {
                childUser = userIdTreeExpireUserMap.get(childUserId);
                setTotalExpireNum(curUser, childUser);
            }

            saveRedis(userId, curUser);


        }
        log.info("<<< 大吉大利，获取用户树执行完毕，日期： {} >>>", DateTimeUtil.getNowTime());
        redisService.add(RedisConstant.CALC_USER_CLUSTER, CharSequenceUtil.format("success", count, startTime, DateTimeUtil.getNowTime()));

    }

    /**
     * 计算每个用户的直属的过期数量
     * */
    private List<TreeExpireUser> clacUnderExpireTimeNum(Map<Long, List<CarPast>> allUserIdCarsMap) {
        List<TreeExpireUser> result = new ArrayList<>();

        TreeExpireUser expireUser;
        List<CarPast> carPastList;
        for (Long userId : allUserIdCarsMap.keySet()) {
            expireUser = new TreeExpireUser();
            carPastList = allUserIdCarsMap.get(userId);
            overServiceCount(expireUser, carPastList);
            result.add(expireUser);
        }

        return result;
    }

    private void saveRedis(Long userId, TreeExpireUser treeExpireUser) {
        redisService.set(RedisConstant.REDIS_PAST_DUE, userId.toString(), JSON.toJSONString(treeExpireUser));
    }

    private void overServiceCount(TreeExpireUser expireUser, List<CarPast> carPastList){
        // 设置用户属性, 无需判断空，用户一定存在
        CarPast carPast0 = carPastList.get(0);
        expireUser.setUserId(carPast0.getUserId());
        expireUser.setUserType(carPast0.getUserType());
        expireUser.setParentId(carPast0.getParentId());
        expireUser.setName(carPast0.getName());

        // 没有直属车辆
        if(carPastList.size() == 1 && carPast0.getServiceCount() == null){
            return;
        }

        expireUser.setTotalNum(carPastList.size());

        for (CarPast carPast : carPastList) {
            if(carPast.getActiveTime()!=null){
                //用户 已过期数量
                if (carPast.getServiceCount() < 0) {
                    expireUser.setUnderServiceTimeExpireNum(expireUser.getUnderServiceTimeExpireNum() + 1);
                    expireUser.setUnderServerTimeExpireNum(expireUser.getUnderServerTimeExpireNum() + 1);
                }
                //用户 即将过期7
                if (carPast.getServiceCount() <= 7 && carPast.getServiceCount() >= 0) {
                    expireUser.setUnderServiceTime7ExpireNum(expireUser.getUnderServiceTime7ExpireNum() + 1);
                    expireUser.setUnderServerTime7ExpireNum(expireUser.getUnderServerTime7ExpireNum() + 1);
                }
                //用户 即将过期30
                if (carPast.getServiceCount() <= 30 && carPast.getServiceCount() >= 0) {
                    expireUser.setUnderServiceTime30ExpireNum(expireUser.getUnderServiceTime30ExpireNum() + 1);
                    expireUser.setUnderServerTime30ExpireNum(expireUser.getUnderServerTime30ExpireNum() + 1);
                }
                //平台 已过期数量
                if (carPast.getPlatformCount() < 0) {
                    expireUser.setUnderPlatformTimeExpireNum(expireUser.getUnderPlatformTimeExpireNum() + 1);
                }
                //平台 即将过期7
                if (carPast.getPlatformCount() <= 7 && carPast.getPlatformCount() >= 0) {
                    expireUser.setUnderPlatformTime7ExpireNum(expireUser.getUnderPlatformTime7ExpireNum() + 1);
                }
                //平台 即将过期30
                if (carPast.getPlatformCount() <= 30 && carPast.getPlatformCount() >= 0) {
                    expireUser.setUnderPlatformTime30ExpireNum(expireUser.getUnderPlatformTime30ExpireNum() + 1);
                }
            }
        }

        expireUser.setTotalServiceTimeExpireNum(expireUser.getUnderServiceTimeExpireNum());
        expireUser.setTotalServiceTime7ExpireNum(expireUser.getUnderServiceTime7ExpireNum());
        expireUser.setTotalServiceTime30ExpireNum(expireUser.getUnderServiceTime30ExpireNum());
        expireUser.setTotalPlatformTimeExpireNum(expireUser.getUnderPlatformTimeExpireNum());
        expireUser.setTotalPlatformTime7ExpireNum(expireUser.getUnderPlatformTime7ExpireNum());
        expireUser.setTotalPlatformTime30ExpireNum(expireUser.getUnderPlatformTime30ExpireNum());
        expireUser.setTotalServerTimeExpireNum(expireUser.getUnderServerTimeExpireNum());
        expireUser.setTotalServerTime7ExpireNum(expireUser.getUnderServerTime7ExpireNum());
        expireUser.setTotalServerTime30ExpireNum(expireUser.getUnderServerTime30ExpireNum());

    }

    private void setTotalExpireNum(TreeExpireUser parent, TreeExpireUser child){
        if(Objects.equals(parent.getUserId(), child.getUserId())){
            return;
        }
        parent.setTotalServiceTimeExpireNum(parent.getTotalServiceTimeExpireNum() + child.getUnderServiceTimeExpireNum());
        //用户 即将过期7
        parent.setTotalServiceTime7ExpireNum(parent.getTotalServiceTime7ExpireNum() + child.getUnderServiceTime7ExpireNum());
        //用户 即将过期30
        parent.setTotalServiceTime30ExpireNum(parent.getTotalServiceTime30ExpireNum() + child.getUnderServiceTime30ExpireNum());
        //平台 已过期数量
        parent.setTotalPlatformTimeExpireNum(parent.getTotalPlatformTimeExpireNum() + child.getUnderPlatformTimeExpireNum());
        //平台 即将过期7
        parent.setTotalPlatformTime7ExpireNum(parent.getTotalPlatformTime7ExpireNum() + child.getUnderPlatformTime7ExpireNum());
        //平台 即将过期30
        parent.setTotalPlatformTime30ExpireNum(parent.getTotalPlatformTime30ExpireNum() + child.getUnderPlatformTime30ExpireNum());
        //服务 已过期数量
        parent.setTotalServerTimeExpireNum(parent.getTotalServerTimeExpireNum() + child.getUnderServerTimeExpireNum());
        //服务 即将过期7
        parent.setTotalServerTime7ExpireNum(parent.getTotalServerTime7ExpireNum() + child.getUnderServerTime7ExpireNum());
        //服务 即将过期30
        parent.setTotalServerTime30ExpireNum(parent.getTotalServerTime30ExpireNum() + child.getUnderServerTime30ExpireNum());
    }

}
