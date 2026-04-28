package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RemoteControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description 删除过期的离线指令
 * @Author ZCone
 * @Since 2023/8/7 18:04
 */
@Slf4j
@Component
@CustomJob(cron = "20 20 3 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class HandleOfflineCmdJob extends BaseSimpleJob {

    @Value("${maintain.offline-command-threshold}")
    private Long offlineCommandThreshold;

    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private OrderLogService orderLogService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        handleOfflineCmd();
        long end = System.currentTimeMillis();
        log.info("删除过期的离线指令！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 删除过期的离线指令
     * */
    private void handleOfflineCmd() {
        List<MqMsg<TerControl>> mqMsgs = remoteControlService.getAllOfflineCmdMqMsg();

        log.info("加载离线指令数量="+mqMsgs.size());

        Long timeoutMillis = 30*24*60*60*1000L;//超时阀值30天
        Long currentTime = System.currentTimeMillis();
        int timeoutSize = 0;
        for(MqMsg<TerControl> mqMsg:mqMsgs) {
            long intervalMillis = currentTime - mqMsg.getSendTime();
            //离线指令过期处理
            if(intervalMillis>timeoutMillis){
                String serNo = mqMsg.getSerNo();
                TerControl terControl = mqMsg.getData();
                remoteControlService.delCmdAndMsgCache(serNo);
                remoteControlService.delOfflineCmdMqMsg(terControl.getImei());
                orderLogService.updateToOffline(serNo, RemoteControlConstant.STATE_CONTROL_INVALID);//离线指令，已失效
                timeoutSize++;
            }
        }
        if(timeoutSize>0) {
            log.info("删除过期离线指令数量="+timeoutSize);
        }
    }

}
