package com.swd.ljdw.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import com.swd.ljdw.user.mapper.core.PunchRecordDao;
import com.swd.ljdw.user.service.EnterpriseService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 设备考勤单元测试
 * @author: yanliang
 * @create: 2025-06-19 09:30
 **/

@SpringBootTest(classes = UserApplication.class)
public class DeviceAttendanceTest {


	@Resource
	private PunchRecordDao punchRecordDao;
	@Test
	public void pageQueryAttendance (){
		Map<String, Object> params = new HashMap<>();
		params.put("imei", "867597018120326");

		IPage<PunchRecord> punchRecordPage = punchRecordDao.getListByParams(Page.of(1, 20), params);
		if (Objects.nonNull(punchRecordPage)) {
			long totalCount = punchRecordPage.getTotal();
			List<PunchRecord> records = punchRecordPage.getRecords();
		}


	}

	@Resource
	private EnterpriseService enterpriseService;
	@Test
	public void getEnterpriseByName(){

		Enterprise enterprise = enterpriseService.getEnterpriseByName("安娜苏");

		System.out.println(enterprise);

	}
}
