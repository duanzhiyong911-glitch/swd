import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.read.metadata.ReadSheet;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.elasticjob.statistical.*;
import com.swd.ljdw.device.entity.po.statistical.DeviceSalesStatistical;
import com.swd.ljdw.device.entity.po.statistical.DeviceWaitRenewalStatistical;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * @description: 设备统计定时任务测试
 * @author: yanliang
 * @create: 2025-05-21 15:01
 **/

@Slf4j
@RunWith (SpringRunner.class)
@SpringBootTest (classes = DeviceApplication.class)
@ActiveProfiles ("test")
public class DeviceStatisticalJobTest {

	@Resource
	private DeviceMauAnalysisStatisticalJob analysisStatisticalJob;

	@Resource
	private DeviceWaitRenewalStatisticalJob renewalStatisticalJob;

	@Resource
	private DeviceDauAnalysisStatisticalJob dauAnalysisStatisticalJob;

	@Resource
	private RedisService                    redisService;
	@Autowired
	private DeviceMauAnalysisStatisticalJob deviceMauAnalysisStatisticalJob;

	@Test
	public void DeviceMauAnalysisStatisticalJobTest() {

		deviceMauAnalysisStatisticalJob.mauAnalysisStatistical("2025-05-20");
	}

	@Test
	public void DauAnalysisStatisticalJobTest() {
		dauAnalysisStatisticalJob.execute(null);
	}


	@Resource
	private DeviceWauAnalysisStatisticalJob wauAnalysisStatisticalJob;

	@Test
	public void WauAnalysisStatisticalJobTest () {

		wauAnalysisStatisticalJob.execute(null);
	}

	@Test
	public void setRedisServiceTest() {

		String key = "statistical:internal:account";
//		redisService.addSet(key, Arrays.asList("123","452"));
//		redisService.addSet(key,Arrays.asList("3232"));


		Set<String> set = redisService.getSet(key);
		System.out.println(set);
	}

	@Resource
	private DeviceWaitRenewalStatisticalJob waitRenewalStatisticalJob;

	@Test
	public void waitRenewalStatisticalJobTest(){
		waitRenewalStatisticalJob.waitRenewalStatistical();
		waitRenewalStatisticalJob.userWaitRenewalStatistical();
	}

	@Resource
	private DeviceSalesStatisticalJob deviceSalesStatisticalJob;

	@Test
	public void setAnalysisStatisticalJobTest(){
		deviceSalesStatisticalJob.salesDeviceStatistical("2025-09-01");

		deviceSalesStatisticalJob.ordinaryUserStatistical("2025-09-01");
	}

	@Test
	public void deviceSalesStatisticalJobTest(){
		DateTime beginOfMonth = DateUtil.beginOfMonth(DateUtil.parseDate("2025-05-20"));
		System.out.println(beginOfMonth);
//		deviceSalesStatisticalJob.syncLatestLossCountByCurrentTime(Arrays.asList(1L),"2025-05-20");

//		deviceMauAnalysisStatisticalJob.summaryLossCountDevice(DateUtil.parseDate("2025-05-20"));

		deviceMauAnalysisStatisticalJob.syncLossCount("2025-05-20");
	}

	@Resource
	private DeviceAnalysisStatisticalService deviceAnalysisStatisticalService;

	@Test
	public void batchUpdateSalesDevice(){

		List<DeviceSalesStatistical> list = deviceAnalysisStatisticalService.getDeviceSalesStatisticalList();
		list.forEach(s->{s.setSalesPerson("测试");s.setLossCount(11);});
		deviceAnalysisStatisticalService.batchSaveSalesDeviceStatistical(list);
	}

	@Test
	public void batchUpdateUserWaitRenewal(){

		List<DeviceWaitRenewalStatistical> list = deviceAnalysisStatisticalService.getUserWaitRenewal();
		list.forEach(s->{s.setWaitRenewalCount(11);});
		deviceAnalysisStatisticalService.batchSaveUserWaitRenewalStatistical(list);

	}

	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;


	//设备激活carIds归档类型
	public static final Integer ACTIVE_CAR_IDS_ARCHIVE_TYPE = 0;

	//设备流失carIds归档类型
	public static final Integer LOSS_CAR_IDS_ARCHIVE_TYPE = 1;

	@Test
	public void test(){

		DateTime current               = DateUtil.parseDate("2025-06-01");
		//根据date 查询写入激活导入设备 carId
		if(ACTIVE_CAR_IDS_ARCHIVE_TYPE.equals(0)){
			String   currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(current));
			String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));
			List<Long> lossCarIds = analysisStatisticalService.summaryNewImportCarIds(currentMonthBeginTime, currentMonthEndTime);
			log.info("查询{}写入激活导入设备 carId数量 {} ", current, lossCarIds.size());
			if(CollectionUtils.isNotEmpty(lossCarIds)){
				analysisStatisticalService.saveCarIdsArchive(lossCarIds, DateUtil.beginOfMonth(current), ACTIVE_CAR_IDS_ARCHIVE_TYPE);
			}
		}

		//根据date 查询写入流失设备 carId
		if(LOSS_CAR_IDS_ARCHIVE_TYPE.equals(1)){
			// 获取上个月的时间
			DateTime lastMonth = DateUtil.offsetMonth(current, -1);

			// 获取上个月开始时间的UTC格式
			String currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(lastMonth));
			// 获取当前月结束时间的UTC格式
			String currentMonthEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));

			// 获取上上个月的时间
			DateTime twoMonthsAgo = DateUtil.offsetMonth(current, -2);
			// 获取上上个月开始时间的UTC格式
			String twoMonthsAgoStartTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(twoMonthsAgo));
			// 获取上上个月结束时间的UTC格式
			String twoMonthsAgoEndTime = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(twoMonthsAgo));

			List<Long> carIds = analysisStatisticalService.summaryLossCarIds(currentMonthBeginTime, currentMonthEndTime, twoMonthsAgoStartTime, twoMonthsAgoEndTime);

			log.info("查询{}写入流失设备 carId数量 {} ", current, carIds.size());
			if(CollectionUtils.isNotEmpty(carIds)){
				//归档设备流失量具体有哪些设备
				analysisStatisticalService.saveCarIdsArchive(carIds, DateUtil.beginOfMonth(current), LOSS_CAR_IDS_ARCHIVE_TYPE);
			}
		}


	}




	@Test
	public void importExcel(){

		String filePath = "C:\\Users\\Mayn\\Desktop\\海外\\普通用户.xlsx";

		String outputPath = "C:\\Users\\Mayn\\Desktop\\海外\\普通用户_去重.xlsx";

		// 1. 校验文件
		File inputFile = new File(filePath);
		if (!inputFile.exists()) {
			log.error("源文件不存在：{}", filePath);
			throw new RuntimeException("源文件不存在！");
		}

		// 2. 创建监听器
		ExcelDeduplicationListener listener = new ExcelDeduplicationListener();

		// 3. 读取源Excel并逐行去重（自动兼容.xlsx/.xls）
		log.info("开始读取源Excel：{}", filePath);
		ExcelReader build = EasyExcel.read(inputFile, ExcelTest.class, listener).build();
		List<ReadSheet> readSheets = build.excelExecutor().sheetList();
		log.info("工作表数量：{}", readSheets.size());
		for (ReadSheet readSheet : readSheets) {
			build.read(readSheet);
		}

		// 4. 写入去重后的数据到新Excel
		log.info("开始写入去重后Excel：{}", outputPath);
		EasyExcel.write(outputPath, ExcelTest.class).sheet("去重后数据") // 新sheet名称
		         .doWrite(listener.getDeduplicatedData());

		log.info("Excel去重完成！去重后数据行数：{}", listener.getDeduplicatedData().size());

	}
}


