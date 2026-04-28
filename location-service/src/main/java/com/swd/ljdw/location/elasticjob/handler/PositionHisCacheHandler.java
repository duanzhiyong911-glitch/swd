package com.swd.ljdw.location.elasticjob.handler;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class PositionHisCacheHandler {


    @Autowired
    private RedisService redisService;
    @Autowired
    private PositionService positionService;

    public void posHisProcess() {
        Long size = redisService.listSize(RedisConstant.POSITION_HIS_CACHE);
        if(size==null||size==0) {
            log.info("无pos his cache需要处理");
            return;
        }
        log.info("pos his cache需要处理数据量={}", size);

        int sectionCount = size.intValue()/RedisConstant.BATCH_SIZE_VALUE + 1;
        for(int i=1;i<=sectionCount;i++) {
            List<Position> positions = redisService.popLeftBatch(RedisConstant.POSITION_HIS_CACHE, RedisConstant.BATCH_SIZE_VALUE, Position.class);
            if(positions==null||positions.size()==0) {
                return;
            }
            try {
                positionService.insertBatch(positions);
                log.info("历史轨迹批量入库数【{}】",positions.size());
            } catch (Exception e) {
                log.error("历史轨迹批量入库错误,数据{}，异常{}", positions, e);
            }
        }
    }
}
