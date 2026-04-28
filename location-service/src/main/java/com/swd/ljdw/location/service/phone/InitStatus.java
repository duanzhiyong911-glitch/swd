package com.swd.ljdw.location.service.phone;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.PhonePositionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yanzu
 * @description 状态初始化
 * @create 2023-06-27 10:01
 **/
@Slf4j
@Component
public class InitStatus implements PositionBehaviour {

    @Autowired
    private PhonePositionService phonePositionService;

    @Autowired
    private RedisService redisService;

    @Override
    public void changeStatus(PhonePosition phonePosition, List<PhonePosition> list) {
        String[] strs = redisService.getAllByScores(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + phonePosition.getImei()).stream().toArray(String[] :: new );
        //加入入库缓存
        redisService.addArrayToList(RedisConstant.PHONE_POSITION_SAVE_DATA,strs);
        //清空列表
        redisService.zremArray(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + phonePosition.getImei(),strs);
        //新定位进入缓存
        phonePositionService.inputStatusChangeCache(phonePosition);
        //更新运动状态
        String ter = RedisConstant.getTerHashId(phonePosition.getImei());
        redisService.set(ter, RedisConstant.REDIS_TER_RUN, PhonePositionStatus.MOTIONLESS);
        log.info("用户 {} 切换了设备登录。。。。。。。。。。。。。",phonePosition.getImei());
    }
}
