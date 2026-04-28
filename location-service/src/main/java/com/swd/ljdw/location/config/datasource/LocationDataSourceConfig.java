package com.swd.ljdw.location.config.datasource;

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
 * @Description 位置数据源配置
 * @Author ZCone
 * @Since 2023/3/13 11:10
 */
@Configuration
@MapperScan(
        basePackages = {"com.swd.ljdw.location.mapper.loc","com.swd.ljdw.location.mapper.pos"},
        sqlSessionTemplateRef = "locationSqlSessionTemplate"
)
public class LocationDataSourceConfig {

    @Primary
    @Bean("locationDataSource")
    @ConfigurationProperties("spring.shardingsphere.datasource.core")
    public DataSource locationDataSource(){
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(locationDataSource(), this.getClass().getSimpleName());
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

    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;

    @Primary
    @Bean(value = "locationSqlSessionFactory")
    public SqlSessionFactory locationSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(locationDataSource());
        bean.setPlugins(mybatisPlusInterceptor);
        bean.setConfiguration(configuration());
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.location.pojo");
        Resource[] locResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/loc/*.xml");
        Resource[] posResources = new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/pos/*.xml");
        Resource[] resources = ArrayUtil.addAll(locResources, posResources);
        bean.setMapperLocations(resources);
        return bean.getObject();
    }

    @Primary
    @Bean("locationTransactionManager")
    public DataSourceTransactionManager locationTransactionManager() {
        return new DataSourceTransactionManager(locationDataSource());
    }

    @Primary
    @Bean("locationSqlSessionTemplate")
    public SqlSessionTemplate locationSqlSessionTemplate(@Qualifier("locationSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
    
    @Primary
    @Bean("locationJdbcTemplate")
    public JdbcTemplate locationJdbcTemplate() {
        return new JdbcTemplate(locationDataSource());
    }

}
