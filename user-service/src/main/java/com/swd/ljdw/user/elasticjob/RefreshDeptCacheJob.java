package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.service.DepartmentService;
import com.swd.ljdw.user.service.EnterpriseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

//2025年2月6日15:37:50，无用，停掉

/**
 * @author LSY
 * @since 2024/5/23
 */
//@Slf4j
//// @Component
//// @CustomJob(cron = "0 */30 * * * ?", jobStrategy = JobStrategy.SIMPLE)
//public class RefreshDeptCacheJob extends BaseSimpleJob {
//    @Autowired
//    private EnterpriseService enterpriseService;
//    @Autowired
//    private DepartmentService departmentService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        refreshDeptCache();
//        long end = System.currentTimeMillis();
//        log.info(CharSequenceUtil.format("刷新部门相关缓存数据！耗时：{}毫秒",(end-start)));
//    }
//
//    private void refreshDeptCache() {
//        Long lastEntId;
//        List<Long> entIdList = Collections.emptyList();
//        do {
//            lastEntId = CollectionUtils.lastElement(entIdList);
//            entIdList = enterpriseService.getEntIdAfterId(lastEntId, BatchLimitConstant.MAX_COUNT_500);
//            departmentService.refreshDeptCache(entIdList);
//        } while (!CollectionUtils.isEmpty(entIdList));
//    }
//}
