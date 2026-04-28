//package com.swd.ljdw.pay.elasticjob;
//
//import cn.hutool.core.util.ObjectUtil;
//import com.dangdang.ddframe.job.api.ShardingContext;
//import com.swd.ljdw.commons.constant.JobStrategy;
//import com.swd.ljdw.pay.anno.CustomJob;
//import com.swd.ljdw.pay.entity.dto.TestPaySaveReqDto;
//import com.swd.ljdw.pay.entity.dto.TestPaySaveResDto;
//import com.swd.ljdw.pay.service.TestPayService;
//import com.swd.ljdw.pay.util.BaseSimpleJob;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
///**
// * 简单Job测试类
// * @author ivanhuang
// */
//@Component
//@CustomJob(cron="0 0/5 * * * ?",
//        shardingTotalCount = 2,
//        shardingItemParameters="0=test_pay_name14,1=test_pay_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class MySimpleJobFromPayService extends BaseSimpleJob {
//
//    @Autowired
//    private TestPayService testPayService;
//
//    @Override
//    public void execute(ShardingContext shardingContext) {
//        doWork(shardingContext.getShardingParameter());
//    }
//
//    private void doWork(String payName){
//        TestPaySaveReqDto reqDto = new TestPaySaveReqDto();
//        reqDto.setName(payName);
//        reqDto.setDesc(payName + "Desc");
//        reqDto.setUserId(Long.valueOf(0));
//        TestPaySaveResDto resDto = testPayService.save(reqDto);
//        if(ObjectUtil.isNotNull(resDto)){
//            log.info("pay add successfully : " + payName);
//        }else {
//            log.info("pay add failed : " + payName);
//        }
//    }
//
//}
