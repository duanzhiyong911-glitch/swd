package com.swd.ljdw.position.config.datasource;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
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
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

/**
 * @Description TDengine数据源配置
 * @Author ZCone
 * @Since 2023/3/13 11:10
 */
@Configuration
@MapperScan(
        basePackages = "com.swd.ljdw.position.mapper.tdengine",
        sqlSessionTemplateRef = "tdengineSqlSessionTemplate"
)
public class TdengineDataSourceConfig {

    @Bean("tdengineDataSource")
    @ConfigurationProperties("spring.tdengine")
    public DataSource tDengineDataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }

    @PostConstruct
    public void checkDataSourceConfig() {
        HikariCpConfigInfoUtil.checkDataSourceConfig(tDengineDataSource(), this.getClass().getSimpleName());
    }

    @Bean
    @ConfigurationProperties(prefix = "mybatis-plus.configuration")
    public MybatisConfiguration mybatisConfiguration() {
        return new MybatisConfiguration();
    }

    @Autowired
    private MybatisConfiguration mybatisConfiguration;

    @Bean(value = "tdengineSqlSessionFactory")
    public SqlSessionFactory tdengineSqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(tDengineDataSource());
        bean.setConfiguration(mybatisConfiguration);
        bean.setTypeHandlersPackage("com.swd.ljdw.commons.typehandler");
        bean.setTypeAliasesPackage("com.swd.ljdw.insertLocation.entity");
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/tdengine/*.xml"));
        return bean.getObject();
    }

    @Bean("tdengineSqlSessionTemplate")
    public SqlSessionTemplate tdengineSqlSessionTemplate(@Qualifier("tdengineSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean("tdengineJdbcTemplate")
    public JdbcTemplate tdengineJdbcTemplate() {
        return new JdbcTemplate(tDengineDataSource());
    }

}
