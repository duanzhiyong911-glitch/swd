package com.swd.ljdw.location.service.phone;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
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
 * @description 运动转静止
 * @create 2023-06-20 10:13
 **/
@Slf4j
@Component
public class SportsToMotionless implements PositionBehaviour {

    @Autowired
    private PhonePositionService phonePositionService;

    @Autowired
    private RedisService redisService;

    /**
     * 持续静止时间
     */
    private static final Long KEEP_MOTIONLESS_TIME = 4L;

    @Override
    public void changeStatus(PhonePosition phonePosition, List<PhonePosition> hisPositions) {
        List<PhonePosition> sToMs = hisPositions.stream().filter(p -> PhonePositionStatus.SPORTS_TO_MOTIONLESS.equals(p.getStatus())).collect(Collectors.toList());
        if (CollUtil.isEmpty(sToMs)){
            phonePosition.setStatus(PhonePositionStatus.SPORTS_TO_MOTIONLESS);
            phonePositionService.inputStatusChangeCache(phonePosition);
            log.info("设备 {} 开始运动转静止中。。。。。。。。。。。。。",phonePosition.getImei());
            return;
        }
        List<Double> distanceList = phonePositionService.getDistanceList(phonePosition,hisPositions);
        distanceList = distanceList.stream().filter(d -> d.compareTo(PositionBehaviourFactory.MIN_DISTANCE) < 0).collect(Collectors.toList());
        //和前面的点位对比距离存在大于50，恢复到运动状态
        if (CollUtil.isNotEmpty(distanceList) && distanceList.size() > hisPositions.size() / 2){
            PhonePosition firstPosition = sToMs.get(0);
            //持续时间
            Long timeSpan = phonePositionService.calculateTimeSpan(firstPosition.getPointDt(), phonePosition.getPointDt());
            if (timeSpan.compareTo(KEEP_MOTIONLESS_TIME) < 0){
                phonePosition.setStatus(PhonePositionStatus.SPORTS_TO_MOTIONLESS);
                phonePositionService.inputStatusChangeCache(phonePosition);
                log.info("设备 {} 运动转静止中。。。。。。。。。。。。。",phonePosition.getImei());
            }else {
                //旧数据移除缓存
                phonePositionService.batchRemoveStatusChangeCache(sToMs);
                phonePositionService.batchInputStatusChangeCache(sToMs,PhonePositionStatus.MOTIONLESS);
                phonePosition.setStatus(PhonePositionStatus.MOTIONLESS);
                phonePositionService.inputStatusChangeCache(phonePosition);
                //更新运动状态
                String now = String.valueOf(DateUtil.current());
                String ter = RedisConstant.getTerHashId(phonePosition.getImei());
                redisService.set(ter, RedisConstant.REDIS_TER_RUN,PhonePositionStatus.MOTIONLESS);
                redisService.set(ter, RedisConstant.REDIS_TER_STOP,now);
                log.info("设备 {} 成功由运动转为静止。。。。。。。。。。。。。",phonePosition.getImei());
            }
        }else {
            //旧数据移除缓存
            phonePositionService.batchRemoveStatusChangeCache(sToMs);
            phonePositionService.batchInputStatusChangeCache(sToMs,PhonePositionStatus.SPORTS);
            phonePosition.setStatus(PhonePositionStatus.SPORTS);
            phonePositionService.inputStatusChangeCache(phonePosition);
            log.info("设备 {} 运动转静止中断，继续保持运动状态。。。。。。。。。。。。。",phonePosition.getImei());
        }
    }
}
