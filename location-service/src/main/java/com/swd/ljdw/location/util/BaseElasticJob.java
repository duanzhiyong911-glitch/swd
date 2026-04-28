package com.swd.ljdw.location.util;

import com.dangdang.ddframe.job.api.ElasticJob;
import com.dangdang.ddframe.job.config.JobCoreConfiguration;
import com.dangdang.ddframe.job.config.JobTypeConfiguration;
import com.dangdang.ddframe.job.config.dataflow.DataflowJobConfiguration;
import com.dangdang.ddframe.job.config.simple.SimpleJobConfiguration;
import com.dangdang.ddframe.job.event.JobEventConfiguration;
import com.dangdang.ddframe.job.event.rdb.JobEventRdbConfiguration;
import com.dangdang.ddframe.job.lite.config.LiteJobConfiguration;
import com.dangdang.ddframe.job.lite.spring.api.SpringJobScheduler;
import com.dangdang.ddframe.job.reg.zookeeper.ZookeeperRegistryCenter;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.util.Objects;

/**
 * ElasticJob 基础类
 * @author ivanhuang
 */
//public abstract class BaseElasticJob implements ElasticJob {
//
//    @Autowired
//    private ZookeeperRegistryCenter registryCenter;
//    @Autowired
//    @Qualifier("shardingDataSource")
//    private DataSource dataSource;
//
//    @PostConstruct
//    public void initSimpleElasticJob(){
//
//        // 获取注册信息
//        CustomJob customJob = this.getClass().getAnnotation(CustomJob.class);
//        if (Objects.isNull(customJob)) {
//            throw new RuntimeException("need @CustomJob on job");
//        }
//        JobEventConfiguration jobEventConfiguration = new JobEventRdbConfiguration(dataSource);
//        new SpringJobScheduler(this,registryCenter,
//                createJobConfiguration(
//                    this.getClass(),
//                    customJob.cron(),
//                    customJob.shardingTotalCount(),
//                    customJob.shardingItemParameters(),
//                    customJob.jobStrategy()
//                ),
//                jobEventConfiguration
//
//        ).init();
//    }
//
//    public LiteJobConfiguration createJobConfiguration(Class<? extends BaseElasticJob> jobClass,
//                                                       String cron,
//                                                       int shardingTotalCount,
//                                                       String shardingItemParameters,
//                                                       JobStrategy jobStrategy) {
//        // 定义作业核心配置
//        JobCoreConfiguration.Builder jobCoreConfigurationBuilder = JobCoreConfiguration.newBuilder(jobClass.getSimpleName(), cron, shardingTotalCount);
//        if(StringUtils.isNotBlank(shardingItemParameters)){
//            jobCoreConfigurationBuilder.shardingItemParameters(shardingItemParameters);
//        }
//
//        // 自定义job类型
//        JobTypeConfiguration jobTypeConfiguration = null;
//        switch (jobStrategy) {
//            // 定义SIMPLE类型配置
//            case SIMPLE: jobTypeConfiguration = new SimpleJobConfiguration(jobCoreConfigurationBuilder.build(), this.getClass().getCanonicalName());break;
//            // 定义DATAFLOW类型配置
//            case DATAFLOW: jobTypeConfiguration = new DataflowJobConfiguration(jobCoreConfigurationBuilder.build(),jobClass.getCanonicalName(),true);
//        }
//        // 定义Lite作业根配置
//        LiteJobConfiguration simpleJobRootConfig = LiteJobConfiguration.newBuilder(jobTypeConfiguration).overwrite(true).build();
//        return simpleJobRootConfig;
//    }
//}