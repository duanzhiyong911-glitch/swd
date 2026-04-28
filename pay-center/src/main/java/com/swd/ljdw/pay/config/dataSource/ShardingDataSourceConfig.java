package com.swd.ljdw.pay.config.dataSource;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
import com.swd.ljdw.pay.config.TableMetaObjectHandler;
import com.zaxxer.hikari.HikariDataSource;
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
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

/**
 * @Description ljdw_core数据源配置
 * @Author ZCone
 * @Since 2023/3/13 11:10
 */
@Configuration
@MapperScan(
        basePackages = "com.swd.ljdw.pay.mapper.sharding",
        sqlSessionTemplateRef = "shardingSqlSessionTemplate"
)
public class ShardingDataSourceConfig {
    
    @Autowired
    private DataSource shardingDataSource;

    @Autowired
    private MybatisConfiguration configuration;

    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(shardingDataSource, this.getClass().getSimpleName());
    }
    
    @Bean(value = "shardingSqlSessionFactory")
    public SqlSessionFactory shardingSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(shardingDataSource);
        bean.setPlugins(mybatisPlusInterceptor);
        bean.setConfiguration(configuration);
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.pay.entity.po;com.swd.ljdw.pay.entity.pojo");
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/sharding/*.xml"));
        // 获取mybatis-plus全局配置
        GlobalConfig globalConfig = GlobalConfigUtils.defaults();
        // mybatis-plus全局配置设置元数据对象处理器
        globalConfig.setMetaObjectHandler(new TableMetaObjectHandler());
        // 设置全局配置
        bean.setGlobalConfig(globalConfig);
        return bean.getObject();
    }

    @Bean("shardingTransactionManager")
    public DataSourceTransactionManager shardingTransactionManager() {
        return new DataSourceTransactionManager(shardingDataSource);
    }

    @Bean("shardingSqlSessionTemplate")
    public SqlSessionTemplate shardingSqlSessionTemplate(@Qualifier("shardingSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean("shardingJdbcTemplate")
    public JdbcTemplate shardingJdbcTemplate() {
        return new JdbcTemplate(shardingDataSource);
    }

}
