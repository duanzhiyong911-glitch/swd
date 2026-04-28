package com.swd.ljdw.user.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.mapper.sharding.UserMsgDigestDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description ClearUserMsgDigestJob
 * @Author wangyi
 * @Date 2025-03-04
 */
@Slf4j
@Component
@RefreshScope
@CustomJob(cron = "0 0 */1 * * ?",
        shardingTotalCount = 2,
        shardingItemParameters="0=user_service_name_0,1=user_service_name_1",
        jobStrategy = JobStrategy.SIMPLE)
public class ClearUserMsgDigestJob extends BaseSimpleJob {
    @Value("${clearJob.userMsgDigestDay}")
    private Integer userMsgDigestDay;
    
    
    @Autowired
    @Qualifier("shardingSqlSessionFactory")
    private SqlSessionFactory shardingSqlSessionFactory;
    
    private static final String TABLE_NAME = "tusermsgdigest\\_";
    
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        clearUserMsgDigest(shardingContext);
        long end = System.currentTimeMillis();
        log.info("清除userMsgDigest的历史备份数据！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }
    
    private void clearUserMsgDigest(ShardingContext shardingContext) {
        // 获取当前分片索引和总分片数
        int shardingItem = shardingContext.getShardingItem();
        int shardingTotalCount = shardingContext.getShardingTotalCount();
        try (SqlSession session = shardingSqlSessionFactory.openSession()) {
            // 获取所有分表名称
            List<String> tableNames = getShardingTableNames(TABLE_NAME, session);
            // 计算当前分片需要处理的表范围
            int tablesPerShard = tableNames.size() / shardingTotalCount;
            int startTableIndex = shardingItem * tablesPerShard;
            int endTableIndex = (shardingItem == shardingTotalCount - 1) ? tableNames.size() : startTableIndex + tablesPerShard;
            // 处理每个分片对应的表
            for (int i = startTableIndex; i < endTableIndex; i++) {
                String tableName = tableNames.get(i);
                clearTableData(tableName, session);
            }
        }
    }
    private List<String> getShardingTableNames(String logicTableName, SqlSession session) {
        UserMsgDigestDao mapper = session.getMapper(UserMsgDigestDao.class);
        return mapper.getTableNames(logicTableName);
        
    }
    private void clearTableData(String tableName, SqlSession session) {
        UserMsgDigestDao mapper = session.getMapper(UserMsgDigestDao.class);
        // 删除指定天数前的数据
        int deletedRows = mapper.deleteOldData(tableName, userMsgDigestDay);
        log.info("表 {} 已删除 {} 条历史数据", tableName, deletedRows);
    }
}
