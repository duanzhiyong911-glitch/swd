package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.util.ObjectUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveResDto;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.device.service.TestDeviceService;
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
//        shardingItemParameters="0=test_device_name14,1=test_device_name15",
//        jobStrategy = JobStrategy.SIMPLE)
//@Slf4j
//public class MySimpleJobFromDeviceServiceJob extends BaseSimpleJob {
//
//    @Autowired
//    private TestDeviceService testDeviceService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        doWork(shardingContext.getShardingParameter());
//    }
//
//    private void doWork(String deviceName){
//        TestDeviceSaveReqDto reqDto = new TestDeviceSaveReqDto();
//        reqDto.setName(deviceName);
//        reqDto.setDesc(deviceName + "Desc");
//        reqDto.setUserId(Long.valueOf(0));
//        TestDeviceSaveResDto resDto = testDeviceService.save(reqDto);
//        if(ObjectUtil.isNotNull(resDto)){
//            log.info("device add successfully : " + deviceName);
//        }else {
//            log.info("device add failed : " + deviceName);
//        }
//    }
//
//}
