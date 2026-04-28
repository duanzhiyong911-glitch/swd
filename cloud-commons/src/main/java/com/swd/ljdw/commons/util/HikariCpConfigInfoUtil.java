package com.swd.ljdw.commons.util;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;

import javax.sql.DataSource;

/**
 * @Description HikariCpConfigInfo
 * @Author wangyi
 * @Date 2025-01-17
 */
@Slf4j
public class HikariCpConfigInfoUtil {
    public static void checkDataSourceConfig(DataSource dataSource, String name) {
        if (dataSource instanceof HikariDataSource) {
            logDataInfo((HikariDataSource) dataSource, name);
        } else if (dataSource instanceof ShardingDataSource) {
            ShardingDataSource shardingDataSource = (ShardingDataSource) dataSource;
            DataSource shardDataSource = shardingDataSource.getDataSourceMap().get("sharding");
            if (!(shardDataSource instanceof HikariDataSource)) {
                System.out.println("DataSource is not an instance of HikariDataSource!");
                return;
            }
            logDataInfo((HikariDataSource) shardDataSource, name);
        } else {
            log.info("{} is not an instance of HikariDataSource!", name);
        }
    }
    
    private static void logDataInfo(HikariDataSource dataSource, String name) {
        log.info("\n========================{}======================" +
                        "\nHikariCP Configuration:" +
                        "\nMaximum Pool Size:{}" +
                        "\nMinimum Idle: {}" +
                        "\nIdle Timeout: {}" +
                        "\nConnection Timeout: {}" +
                        "\nMax Lifetime: {}",
                name,
                dataSource.getMaximumPoolSize(),
                dataSource.getMinimumIdle(),
                dataSource.getIdleTimeout(),
                dataSource.getConnectionTimeout(),
                dataSource.getMaxLifetime()
        );
    }
}
