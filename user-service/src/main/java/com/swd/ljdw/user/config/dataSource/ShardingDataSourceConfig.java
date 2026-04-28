package com.swd.ljdw.user.config.dataSource;

import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
import com.swd.ljdw.user.config.TableMetaObjectHandler;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
 * @Description sharding数据源配置
 * @Author ZCone
 * @Since 2023/3/14 10:28
 */
@Configuration
@MapperScan(
        basePackages = "com.swd.ljdw.user.mapper.sharding",
        sqlSessionTemplateRef = "shardingSqlSessionTemplate"
)
public class ShardingDataSourceConfig {

    @Autowired
    @Qualifier("shardingDataSource")
    private DataSource shardingDataSource;

    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(shardingDataSource, this.getClass().getSimpleName());
    }

    // @Primary
    @Bean("shardingSqlSessionFactory")
    public SqlSessionFactory shardingSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(shardingDataSource);
        bean.setPlugins(mybatisPlusInterceptor);
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.user.entity.po;com.swd.ljdw.user.entity.pojo");
        Resource[] historyResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/sharding/*.xml");
        bean.setMapperLocations(historyResources);
        // 获取mybatis-plus全局配置
        GlobalConfig globalConfig = GlobalConfigUtils.defaults();
        // mybatis-plus全局配置设置元数据对象处理器
        globalConfig.setMetaObjectHandler(new TableMetaObjectHandler());
        // 设置全局配置
        bean.setGlobalConfig(globalConfig);
        return bean.getObject();
    }

    // @Primary
    @Bean("shardingTransactionManager")
    public DataSourceTransactionManager shardingTransactionManager() {
        return new DataSourceTransactionManager(shardingDataSource);
    }

    // @Primary
    @Bean("shardingSqlSessionTemplate")
    public SqlSessionTemplate shardingSqlSessionTemplate(@Qualifier("shardingSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean("shardingJdbcTemplate")
    public JdbcTemplate shardingJdbcTemplate() {
        return new JdbcTemplate(shardingDataSource);
    }

}
