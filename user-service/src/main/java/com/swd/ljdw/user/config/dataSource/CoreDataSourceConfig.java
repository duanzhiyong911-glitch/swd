package com.swd.ljdw.user.config.dataSource;

import cn.hutool.core.util.ArrayUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

/**
 * @Description CoreDataSourceConfig
 * @Author wangyi
 * @Date 2025-01-18
 */
@Configuration
@MapperScan(
        basePackages = {"com.swd.ljdw.user.mapper.core", "com.swd.ljdw.user.mapper.cocr", "com.swd.ljdw.user.mapper.fleet"},
        sqlSessionTemplateRef = "coreSqlSessionTemplate"
)
public class CoreDataSourceConfig {
    @Primary
    @Bean("coreDataSource")
    @ConfigurationProperties("spring.shardingsphere.datasource.core")
    public DataSource coreDataSource(){
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(coreDataSource(), this.getClass().getSimpleName());
    }
    
    /**
     * 通用mybatis-plus分页插件
     */
    @Primary
    @Bean("mybatisPlusInterceptor")
    public MybatisPlusInterceptor mybatisPlusInterceptor(){
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return mybatisPlusInterceptor;
    }
    @Bean
    @Primary
    @Scope(scopeName= ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    @ConfigurationProperties(prefix = "mybatis-plus.configuration")
    public MybatisConfiguration configuration() {
        return new MybatisConfiguration();
    }
    
    @Primary
    @Bean(value = "coreSqlSessionFactory")
    public SqlSessionFactory coreSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(coreDataSource());
        bean.setPlugins(mybatisPlusInterceptor());
        bean.setConfiguration(configuration());
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.user.entity.po;com.swd.ljdw.user.entity.pojo");
        Resource[] coreResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/core/*.xml");
        Resource[] cocrResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/cocr/*.xml");
        Resource[] fleetResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/fleet/*.xml");
        Resource[] resources = ArrayUtil.addAll(coreResources, cocrResources, fleetResources);
        bean.setMapperLocations(resources);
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
