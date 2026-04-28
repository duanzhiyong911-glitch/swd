package com.swd.ljdw.multimedia.config.dataSource;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.swd.ljdw.commons.util.HikariCpConfigInfoUtil;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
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
       basePackages = {"com.swd.ljdw.multimedia.mapper.sharding"},
       sqlSessionTemplateRef = "shardingSqlSessionTemplate"
)
public class ShardingDataSourceConfig {
    
    @Autowired
    @Qualifier("shardingDataSource")
    private DataSource shardingDataSource;

    public static final String TRANSACTION_MANAGER = "shardingTransactionManager";
    
    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(shardingDataSource, this.getClass().getSimpleName());
    }

    /**
     * 通用mybatis-plus分页插件
     */
    @Bean("mybatisPlusInterceptor")
    public MybatisPlusInterceptor mybatisPlusInterceptor(){
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return mybatisPlusInterceptor;
    }

    @Bean
    @Scope(scopeName= ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    @ConfigurationProperties(prefix = "mybatis-plus.configuration")
    public MybatisConfiguration configuration() {
        return new MybatisConfiguration();
    }
    
    @Bean("shardingSqlSessionFactory")
    public SqlSessionFactory shardingSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(shardingDataSource);
        bean.setPlugins(mybatisPlusInterceptor());
        bean.setConfiguration(configuration());
        bean.setTypeAliasesPackage("com.swd.ljdw.multimedia.entity.po");
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:/mapper/sharding/*.xml"));
        return bean.getObject();
    }
    
    @Bean(TRANSACTION_MANAGER)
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
