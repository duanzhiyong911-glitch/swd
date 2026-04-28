import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.util.SqlInjectionGuard;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-12-08 10:04
 **/
@SpringBootTest (classes = DeviceApplication.class)
public class SqlInjectionTest {


	@Resource
	private SqlInjectionGuard sqlInjectionGuard;

	@Test
	public void testSqlInjection(){

		System.out.println(sqlInjectionGuard.isSqlInjection("'e0'XOR(if(now()=sysdate(),sleep(15),0))XOR'Z'"));

	}
}
