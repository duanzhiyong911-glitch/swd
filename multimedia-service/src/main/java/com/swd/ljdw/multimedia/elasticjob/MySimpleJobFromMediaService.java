package com.swd.ljdw.multimedia.elasticjob;

import cn.hutool.core.util.ObjectUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveReqDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveResDto;
import com.swd.ljdw.multimedia.service.TestMediaService;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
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
//        shardingItemParameters="0=test_media_name14,1=test_media_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class MySimpleJobFromMediaService extends BaseSimpleJob {
//
//    @Autowired
//    private TestMediaService testMediaService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        doWork(shardingContext.getShardingParameter());
//    }
//
//    private void doWork(String name){
//        TestMediaSaveReqDto reqDto = new TestMediaSaveReqDto();
//        reqDto.setName(name);
//        reqDto.setDesc(name + "Desc");
//        reqDto.setUserId(Long.valueOf(0));
//        TestMediaSaveResDto resDto = testMediaService.save(reqDto);
//        if(ObjectUtil.isNotNull(resDto)){
//            log.info("media add successfully : " + name);
//        }else {
//            log.info("media add failed : " + name);
//        }
//    }
//
//}
