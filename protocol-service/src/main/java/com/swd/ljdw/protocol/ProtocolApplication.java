package com.swd.ljdw.protocol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;

/**
 * @author LSY
 * 需禁止数据源自动配置
 */
@EnableCaching
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class ProtocolApplication {
	
	/**
	 * 程序启动 Server
	 * @param args
	 */
	public static void main(String[] args) {
		SpringApplication.run(ProtocolApplication.class, args);
	}

}
