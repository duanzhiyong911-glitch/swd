package com.swd.ljdw.pay.config.dataSource;



import javax.sql.DataSource;

//@Configuration
// 扫描 Mapper 接口并容器管理
//@MapperScan(basePackages = RechargeDataSourceConfig.PACKAGE, sqlSessionFactoryRef = "rechargeSqlSessionFactory")
public class RechargeDataSourceConfig {

//    // 精确到 cluster 目录，以便跟其他数据源隔离
//    static final String PACKAGE = "com.swd.paycenter.rechargemapper";
//    static final String MAPPER_LOCATION = "classpath:mybatis/rechargemapper/*.xml";
//
//    @Value("${spring.datasource.recharge.url}")
//    private String url;
//
//    @Value("${spring.datasource.recharge.username}")
//    private String user;
//
//    @Value("${spring.datasource.recharge.password}")
//    private String password;
//
//    @Value("${spring.datasource.recharge.driver-class-name}")
//    private String driverClass;
//
//    //@Bean(name = "rechargeDataSource")
//    //@ConfigurationProperties(prefix = "spring.datasource.recharge")
//    public DruidDataSource clusterDataSource() {
////        DruidDataSource dataSource = new DruidDataSource();
////        dataSource.setDriverClassName(driverClass);
////        dataSource.setUrl(url);
////        dataSource.setUsername(user);
////        dataSource.setPassword(password);
//        return DruidDataSourceBuilder.create().build();
////        return dataSource;
//    }
//
//    //@Bean(name = "rechargeTransactionManager")
//    public DataSourceTransactionManager clusterTransactionManager() {
//        return new DataSourceTransactionManager(clusterDataSource());
//    }
//
//    //@Bean(name = "rechargeSqlSessionFactory")
//    public SqlSessionFactory clusterSqlSessionFactory(@Qualifier("rechargeDataSource") DataSource clusterDataSource)
//            throws Exception {
//        final SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
//        sessionFactory.setDataSource(clusterDataSource);
//        sessionFactory.setMapperLocations(new PathMatchingResourcePatternResolver()
//                .getResources(RechargeDataSourceConfig.MAPPER_LOCATION));
//        return sessionFactory.getObject();
//    }
}

