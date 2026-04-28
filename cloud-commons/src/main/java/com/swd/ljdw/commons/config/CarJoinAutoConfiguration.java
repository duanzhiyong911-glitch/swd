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
@ComponentScan("com.swd.ljdw.commons.sync.car")
@MapperScan(value = "com.swd.ljdw.commons.sync.car.mapper",
        sqlSessionTemplateRef = "carJoinSqlSessionTemplate")
@ConditionalOnProperty(CarJoinAutoConfiguration.DATASOURCE_NAME)
public class CarJoinAutoConfiguration {

    public static final String DATASOURCE_NAME = "sync.dataSource.tcar_join";

    private final DataSource shardingDataSource;

    public CarJoinAutoConfiguration(Environment environment, ApplicationContext applicationContext) {
        String requiredProperty = environment.getRequiredProperty(DATASOURCE_NAME);
        shardingDataSource = applicationContext.getBean(requiredProperty, DataSource.class);
    }

    @Bean
    public DataSourceTransactionManager carJoinTransactionManager() {
        return new DataSourceTransactionManager(shardingDataSource);
    }

    @Bean
    public SqlSessionFactory carJoinSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(shardingDataSource);
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/car/*.xml"));
        return bean.getObject();
    }

    @Bean
    public SqlSessionTemplate carJoinSqlSessionTemplate() throws Exception {
        return new SqlSessionTemplate(carJoinSqlSessionFactory());
    }
}
