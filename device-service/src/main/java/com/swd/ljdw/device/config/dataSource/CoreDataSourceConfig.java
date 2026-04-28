package com.swd.ljdw.device.config.dataSource;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
import com.swd.ljdw.device.config.mp.injector.MySqlInjector;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

/**
 * @Description 多数据源配置
 * @Author ZCone
 * @Since 2023/3/13 11:00
 */
@Configuration
@MapperScan(
        basePackages = "com.swd.ljdw.device.mapper.core",
        sqlSessionTemplateRef = "coreSqlSessionTemplate"
)
@Slf4j
public class CoreDataSourceConfig {

    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;
    
    @Primary
    @Bean("coreDataSource")
    @ConfigurationProperties("spring.shardingsphere.datasource.core")
    public DataSource coreDataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(coreDataSource(), this.getClass().getSimpleName());
    }
    
    @Primary
    @Bean(value = "coreSqlSessionFactory")
    public SqlSessionFactory coreSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(coreDataSource());
        bean.setPlugins(mybatisPlusInterceptor);
        bean.setTypeAliasesPackage("com.swd.ljdw.device.entity.*");
        Resource[] coreResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/core/*.xml");
        Resource[] fleetResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/fleet/*.xml");
        Resource[] resources = ArrayUtil.addAll(coreResources, fleetResources);
        bean.setMapperLocations(resources);
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setSqlInjector(new MySqlInjector());
        bean.setGlobalConfig(globalConfig);
        return bean.getObject();
    }

    @Primary
    @Bean("coreTransactionManager")
    public DataSourceTransactionManager coreTransactionManager() {
        return new DataSourceTransactionManager(coreDataSource());
    }

    @Primary
    @Bean("coreSqlSessionTemplate")
    public SqlSessionTemplate coreSqlSessionTemplate(@Qualifier("coreSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
    
    @Primary
    @Bean("coreJdbcTemplate")
    public JdbcTemplate coreJdbcTemplate() {
        return new JdbcTemplate(coreDataSource());
    }

}
