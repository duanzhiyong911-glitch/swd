package com.swd.ljdw.alarm.config.dataSource;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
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
        basePackages = "com.swd.ljdw.alarm.mapper.core",
        sqlSessionTemplateRef = "coreSqlSessionTemplate"
)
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
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.alarm.entity.po");
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/core/*.xml"));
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
