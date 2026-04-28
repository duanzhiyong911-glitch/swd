package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.controller.TestUserController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author xJh
 * @date 2025/11/21
 * 每日定时刷新组织树
 **/
@Slf4j
@Component
@CustomJob(cron = "${elasticJob.job.refresh.entTree}", jobStrategy = JobStrategy.SIMPLE)
public class RefreshEntTree extends BaseSimpleJob {

    @Autowired
    private TestUserController testUserController;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        testUserController.countAllChildrenDeviceByParentLinkByEntId(1L);
    }

}
