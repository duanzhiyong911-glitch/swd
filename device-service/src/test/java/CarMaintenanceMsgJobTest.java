import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.elasticjob.GenerateCarMaintenanceMsgJob;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-12-04 10:43
 **/
@Slf4j
@RunWith (SpringRunner.class)
@SpringBootTest (classes = DeviceApplication.class)
@ActiveProfiles ("test")
public class CarMaintenanceMsgJobTest {

	@Resource
	private GenerateCarMaintenanceMsgJob generateCarMaintenanceMsgJob;

	@Test
	public void generateCarMaintenanceMsgJob(){
		generateCarMaintenanceMsgJob.generateCarMaintenanceMsg();
	}


}
