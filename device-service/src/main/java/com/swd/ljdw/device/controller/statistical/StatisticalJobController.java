package com.swd.ljdw.device.controller.statistical;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.location.RemotePositionArchiveService;
import com.swd.ljdw.api.feign.location.RemotePositionTotalArchiveService;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveStatisticalDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.translate.SupervisorRelatedDeviceHeaders;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.handler.ManuallyJobFactory;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.LastPositionService;
import com.swd.ljdw.device.service.statistical.DeviceAnalysisStatisticalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @description: 手动触发归档定时器
 * @author: yanliang
 * @create: 2025-05-23 16:24
 **/

@Api (tags = "手动触发设备统计数据")
@RestController
@Slf4j
@RequestMapping ("/statistical")
public class StatisticalJobController {

	@Resource
	private DeviceAnalysisStatisticalService analysisStatisticalService;

	@Resource
	private RemotePositionArchiveService remotePositionArchiveService;

	@Resource
	private LastPositionService lastPositionService;

	@Resource
	private ThreadPoolTaskExecutor salesStatisticalThreadPool;


	//设备激活carIds归档类型
	public static final Integer ACTIVE_CAR_IDS_ARCHIVE_TYPE = 0;

	//设备流失carIds归档类型
	public static final Integer LOSS_CAR_IDS_ARCHIVE_TYPE = 1;

	@GetMapping("/executeJobByJobType")
	@ApiImplicitParams ({
			@ApiImplicitParam (name = "jobType", required = true, value = "定时器类型 " +
					"0 设备Mau定时器" +
					"1 设备Wau" +
					"2 设备Dau" +
					"3 设备待续费" +
					"4 经销商销售设备统计"),
			@ApiImplicitParam (name = "date", required = false, value = "统计时间点，定义为该时间点自然周的活跃设备，当type=1时，该字段必传格式为yyyy-MM-dd"),
			@ApiImplicitParam (name = "statisticalType", required = false, value = "统计类型 （0待续费统计  1按客户维度待续费统计），当jobType==3时，待续费类型必传")})

	public JsonResult executeTaskByJobType (@RequestParam ("jobType") Integer jobType, @RequestParam (value = "date",required = false) String date,
			@RequestParam (value = "statisticalType", required = false) String statisticalType) {

		String extendField = "";

		if (jobType == 1 && StringUtils.isBlank(date)) {
			return JsonResponseUtil.fail("设备Wau统计，统计时间点date参数必传");
		}
		if (jobType == 3 && StringUtils.isBlank(statisticalType)) {
			return JsonResponseUtil.fail("设备Wau统计，统计时间点date参数必传");
		}
		extendField = jobType == 1 ? date : jobType == 3 ? statisticalType : "";
		ManuallyJobFactory.manuallyExecuteJob(jobType, extendField);
		return JsonResponseUtil.succ("手动执行定时器成功");
	}


	@ApiOperation("此接口用来mau写入 t_device_monthly_statistical_archive 数据使用，谨慎操作")
	@GetMapping("/statisticalArchive")
	@ApiImplicitParams ({
			@ApiImplicitParam (name = "date", required = true, value = "统计时间点，定义为该时间点自然月的活跃设备，当type=1时，该字段必传格式为yyyy-MM-dd"),
			@ApiImplicitParam (name = "type", required = true, value = "统计类型  0导入激活设备 1流失设备 "),
	})
	public JsonResult statisticalArchive(@RequestParam ("date") String date, @RequestParam ("type") Integer type){

		DateTime current = DateUtil.parseDate(date);
		//根据date 查询写入激活导入设备 carId
		if(ACTIVE_CAR_IDS_ARCHIVE_TYPE.equals(type)){
			String   currentMonthBeginTime = DateTimeUtil.getUTCTime(DateUtil.beginOfMonth(current));
			String   currentMonthEndTime   = DateTimeUtil.getUTCTime(DateUtil.endOfMonth(current));
			List<Long> lossCarIds = analysisStatisticalService.summaryNewImportCarIds(currentMonthBeginTime, currentMonthEndTime);
			log.info("查询{}写入激活导入设备 carId数量 {} ", date, lossCarIds.size());
			if(CollectionUtils.isNotEmpty(lossCarIds)){
				analysisStatisticalService.saveCarIdsArchive(lossCarIds, DateUtil.beginOfMonth(current), ACTIVE_CAR_IDS_ARCHIVE_TYPE);
			}
		}

		//根据date 查询写入流失设备 carId
		if(LOSS_CAR_IDS_ARCHIVE_TYPE.equals(type)){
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

			log.info("查询{}写入流失设备 carId数量 {} ", date, carIds.size());
			if(CollectionUtils.isNotEmpty(carIds)){
				//归档设备流失量具体有哪些设备
				analysisStatisticalService.saveCarIdsArchive(carIds, DateUtil.beginOfMonth(current), LOSS_CAR_IDS_ARCHIVE_TYPE);
			}
		}
		return JsonResponseUtil.succ("设备归档操作成功");
	}


	public static final int SPLIT_SIZE = 10000;

	@ApiOperation ("查询指定时间范围内的设备位置数据导出 (只导出一次)")
	@GetMapping (value = "/export/statisticalPositionArchive")
	@ApiImplicitParams ({
			@ApiImplicitParam (name = "startTime", required = true, value = "开始时间，格式为yyyy-MM-dd"),
			@ApiImplicitParam (name = "endTime", required = true, value = "结束时间，格式为yyyy-MM-dd"),
			@ApiImplicitParam (name = "staStart", required = true, value = "里程归档查询开始时间，格式为yyyy-MM-dd"),
			@ApiImplicitParam (name = "staEnd", required = true, value = "里程归档查询结束时间，格式为yyyy-MM-dd")
	})
	public JsonResult<String> exportStatisticalPositionArchive (@RequestParam ("startTime") String startTime, @RequestParam ("endTime") String endTime,
			@RequestParam (value = "staStart") String staStart, @RequestParam ("staEnd") String staEnd, HttpServletResponse response) {

		DateTime startDate = DateUtil.beginOfDay(DateUtil.parseDate(startTime));
		DateTime endDate   = DateUtil.endOfDay(DateUtil.parseDate(endTime));
		String start = DateTimeUtil.getUTCTime(startDate);
		String end   = DateTimeUtil.getUTCTime(endDate);
		int deviceCount = lastPositionService.countDeviceByRange(start, end);
		if (deviceCount == 0) {
			return JsonResponseUtil.fail("查询指定时间范围内的设备位置数据导出失败 无数据");
		}

		//计算分页
		int pageCount = (deviceCount + SPLIT_SIZE - 1) / SPLIT_SIZE;

		//根据
		DateTime staStartDate = DateUtil.beginOfDay(DateUtil.parseDate(staStart));
		DateTime endEndDate   = DateUtil.endOfDay(DateUtil.parseDate(staEnd));
		String staStartTime = DateTimeUtil.getUTCTime(staStartDate);
		String staEndTime   = DateTimeUtil.getUTCTime(endEndDate);

		List<CompletableFuture<List<PositionArchiveStatisticalDto>>> allFutures = new ArrayList<>();

		for (int i = 0; i < pageCount; i++) {
			int offset = i * SPLIT_SIZE;
			OverViewMileageReqDto reqDto = new OverViewMileageReqDto()
					.setStartTime(staStartTime)
					.setEndTime(staEndTime);
			CompletableFuture<List<PositionArchiveStatisticalDto>> listCompletableFuture = CompletableFuture.supplyAsync(() -> {
				//分页查询设备imei列表
				List<String> imeiList = lastPositionService.queryImeiListByTimePage(start, end, offset, SPLIT_SIZE);
				log.info("查询指定时间范围内的设备位置数据导出 分页查询设备imei列表 offset={} size={}  imeiList size={}", offset, SPLIT_SIZE, imeiList.size());

				//分页查询里程归档
				reqDto.setImeis(imeiList);
				JsonResult<List<PositionArchiveStatisticalDto>> jsonResult = remotePositionArchiveService.queryStatisticalPositionArchive(reqDto);
				if (Objects.isNull(jsonResult) || CollectionUtils.isEmpty(jsonResult.getData())) {
					log.info("查询指定时间范围内的设备位置数据导出失败 offset={} size={} 数据为{}", offset, SPLIT_SIZE, JSON.toJSONString(jsonResult));
					return Collections.emptyList();
				}
				return jsonResult.getData();
			}, salesStatisticalThreadPool);
			allFutures.add(listCompletableFuture);
		}
		//等待所有异步任务完成
		CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

		//处理为最终list  按statTime 分组
		Map<String, List<PositionArchiveStatisticalDto>> groupByStatTime = allFutures
				.stream()
				.map(CompletableFuture::join)
				.flatMap(List::stream)
				.collect(Collectors.groupingBy(PositionArchiveStatisticalDto::getStatTime));

		//汇总
		List<PositionArchiveStatisticalDto> statisticalResults = new ArrayList<>();
		groupByStatTime.forEach((sta,list)->{
			long totalDevice = list.stream().mapToLong(PositionArchiveStatisticalDto::getDeviceCount).sum();
			int totalMileage = list.stream().mapToInt(PositionArchiveStatisticalDto::getTotalMileage).sum();
			PositionArchiveStatisticalDto dto = new PositionArchiveStatisticalDto()
					.setDeviceCount(totalDevice)
					.setTotalMileage(totalMileage)
					.setStatTime(sta);
			statisticalResults.add(dto);
		});


		List<List<String>> result = new ArrayList<>();
		List<String> items;
		for (PositionArchiveStatisticalDto dto : statisticalResults) {
			items = new ArrayList<>();
			items.add(String.valueOf(dto.getDeviceCount()));
			items.add(String.valueOf(dto.getTotalMileage()));
			items.add(dto.getStatTime());
			result.add(items);
		}

		String tableHeaders = "运动设备数" + "|0,0#"
				+ "运动里程数" + "|1,0#"
				+ "统计时间" + "|2,0#";
		ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
		return JsonResponseUtil.succ("设备位置数据导出成功");
	}

}
