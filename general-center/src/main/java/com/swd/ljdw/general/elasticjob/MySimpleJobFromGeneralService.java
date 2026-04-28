package com.swd.ljdw.general.elasticjob;

import cn.hutool.core.util.ObjectUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveReqDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveResDto;
import com.swd.ljdw.general.service.TestGeneralService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 简单Job测试类
 * @author ivanhuang
 */
//@Component
//@CustomJob(cron="0 0/5 * * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="0=test_general_name14,1=test_general_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class MySimpleJobFromGeneralService extends BaseSimpleJob {
//
//    @Autowired
//    private TestGeneralService testGeneralService;
//
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        doWork(shardingContext.getShardingParameter());
//    }
//
//    private void doWork(String generalName){
//        TestGeneralSaveReqDto reqDto = new TestGeneralSaveReqDto();
//        reqDto.setName(generalName);
//        reqDto.setDesc(generalName + "Desc");
//        reqDto.setUserId(Long.valueOf(0));
//        TestGeneralSaveResDto resDto = testGeneralService.save(reqDto);
//        if(ObjectUtil.isNotNull(resDto)){
//            log.info("general add successfully : " + generalName);
//        }else {
//            log.info("general add failed : " + generalName);
//        }
//    }
//
//}
