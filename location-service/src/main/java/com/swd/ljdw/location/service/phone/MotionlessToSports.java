package com.swd.ljdw.location.service.phone;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.PhonePositionService;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yanzu
 * @description 静止转运动
 * @create 2023-06-20 10:13
 **/
@Slf4j
@Component
public class MotionlessToSports implements PositionBehaviour {

    @Autowired
    private PhonePositionService phonePositionService;

    @Autowired
    private RedisService redisService;

    /**
     * 持续运动时间
     */
    private static final Long KEEP_SPORT_TIME = 3L;

    @Override
    public void changeStatus(PhonePosition phonePosition, List<PhonePosition> hisPositions) {
        //筛出静止转运动的点
        List<PhonePosition> mToS = hisPositions.stream().filter(p -> PhonePositionStatus.MOTIONLESS_TO_SPORTS.equals(p.getStatus())).collect(Collectors.toList());
        if (CollUtil.isEmpty(mToS)){
            phonePosition.setStatus(PhonePositionStatus.MOTIONLESS_TO_SPORTS);
            phonePositionService.inputStatusChangeCache(phonePosition);
            log.info("设备 {} 开始静止转运动中。。。。。。。。。。。。。",phonePosition.getImei());
            return;
        }
        List<Double> distanceList = phonePositionService.getDistanceList(phonePosition,hisPositions);
        distanceList = distanceList.stream().filter(d -> d.compareTo(PositionBehaviourFactory.MIN_DISTANCE) > 0).collect(Collectors.toList());
        //和前面的点位对比距离都小于50，恢复到静止状态
        if (CollUtil.isEmpty(distanceList) || distanceList.size() < hisPositions.size() / 2){
            //旧数据移除缓存
            phonePositionService.batchRemoveStatusChangeCache(mToS);
            phonePositionService.batchInputStatusChangeCache(mToS,PhonePositionStatus.MOTIONLESS);
            phonePosition.setStatus(PhonePositionStatus.MOTIONLESS);
            phonePositionService.inputStatusChangeCache(phonePosition);
            log.info("设备 {} 静止转运动中断，继续保持静止。。。。。。。。。。。。。",phonePosition.getImei());
        }else {
            PhonePosition firstPosition = mToS.get(0);
            //持续时间
            Long timeSpan = phonePositionService.calculateTimeSpan(firstPosition.getPointDt(), phonePosition.getPointDt());
            if (timeSpan.compareTo(KEEP_SPORT_TIME) < 0){
                phonePosition.setStatus(PhonePositionStatus.MOTIONLESS_TO_SPORTS);
                phonePositionService.inputStatusChangeCache(phonePosition);
                log.info("设备 {} 静止转运动中。。。。。。。。。。。。。",phonePosition.getImei());
            }else {
                //旧数据移除缓存
                phonePositionService.batchRemoveStatusChangeCache(mToS);
                phonePositionService.batchInputStatusChangeCache(mToS,PhonePositionStatus.SPORTS);
                phonePosition.setStatus(PhonePositionStatus.SPORTS);
                phonePositionService.inputStatusChangeCache(phonePosition);
                //更新运动状态
                String ter = RedisConstant.getTerHashId(phonePosition.getImei());
                redisService.set(ter, RedisConstant.REDIS_TER_RUN,PhonePositionStatus.SPORTS);
                redisService.del(ter, RedisConstant.REDIS_TER_STOP);
                log.info("设备 {} 成功由静止转为运动。。。。。。。。。。。。。",phonePosition.getImei());
            }
        }
    }
}
