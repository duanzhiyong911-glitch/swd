package com.swd.ljdw.commons.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Configuration
@ComponentScan("com.swd.ljdw.commons.sync.enterprise")
@MapperScan(value = "com.swd.ljdw.commons.sync.enterprise.mapper",
        sqlSessionTemplateRef = "enterpriseJoinSqlSessionTemplate")
@ConditionalOnProperty(EnterpriseJoinAutoConfiguration.DATASOURCE_NAME)
public class EnterpriseJoinAutoConfiguration {
    public static final String DATASOURCE_NAME = "sync.dataSource.t_enterprise_join";

    private final DataSource shardingDataSource;

    public EnterpriseJoinAutoConfiguration(Environment environment, ApplicationContext applicationContext) {
        String requiredProperty = environment.getRequiredProperty(DATASOURCE_NAME);
        shardingDataSource = applicationContext.getBean(requiredProperty, DataSource.class);
    }

    @Bean
    public DataSourceTransactionManager enterpriseJoinTransactionManager() {
        return new DataSourceTransactionManager(shardingDataSource);
    }

    @Bean
    public SqlSessionFactory enterpriseJoinSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(shardingDataSource);
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/enterprise/*.xml"));
        return bean.getObject();
    }

    @Bean
    public SqlSessionTemplate enterpriseJoinSqlSessionTemplate() throws Exception {
        return new SqlSessionTemplate(enterpriseJoinSqlSessionFactory());
    }
}
