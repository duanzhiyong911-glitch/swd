package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.device.constant.OneNetConstant;
import com.swd.ljdw.device.util.OneNetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Description 给移动设备发送心跳数据
 * @Author ZCone
 * @Since 2023/8/4 14:01
 */
@Slf4j
@Component
@CustomJob(cron = "0 */30 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class UpdateCarOnlineStateToOneNetJob extends BaseSimpleJob {

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        updateCarOnlineStateToOneNet();
        long end = System.currentTimeMillis();
        log.info("给移动设备发送心跳数据！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 给移动设备发送心跳数据
     * */
    private void updateCarOnlineStateToOneNet() {
        Map<String,String> imeiAndDevIds = OneNetConstant.IMEIS;
        int totalCount = 0;
        for(Map.Entry<String,String> imeiAndDevId:imeiAndDevIds.entrySet()) {
            String imei = imeiAndDevId.getKey();
            String devId = imeiAndDevId.getValue();
            try {
                OneNetUtil.sendHeartbeat(Integer.parseInt(devId));
                totalCount++;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        log.info("发送心跳数据"+totalCount+"条");
    }

}
