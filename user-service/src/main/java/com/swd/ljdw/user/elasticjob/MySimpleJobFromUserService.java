package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.util.ObjectUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.entity.dto.TestUserSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveResDto;
import com.swd.ljdw.user.service.TestUserService;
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
//        shardingItemParameters="0=test_user_name14,1=test_user_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class MySimpleJobFromUserService extends BaseSimpleJob {
//
//    @Autowired
//    private TestUserService testUserService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        doWork(shardingContext.getShardingParameter());
//    }
//
//    private void doWork(String userName){
//        TestUserSaveReqDto reqDto = new TestUserSaveReqDto();
//        reqDto.setName(userName);
//        reqDto.setDesc(userName + "Desc");
//        reqDto.setAge(25);
//        TestUserSaveResDto resDto = testUserService.save(reqDto);
//        if(ObjectUtil.isNotNull(resDto)){
//            log.info("user add successfully : " + userName);
//        }else {
//            log.info("user add failed : " + userName);
//        }
//    }
//
//}
