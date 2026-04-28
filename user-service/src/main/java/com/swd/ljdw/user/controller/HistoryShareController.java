package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.HistoryTrajectoryDTO;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.CarStatusDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.HistoryShareResDto;
import com.swd.ljdw.user.entity.dto.res.ShareHistoryResDto;
import com.swd.ljdw.user.entity.dto.res.ShareHistoryTrajectoryResDto;
import com.swd.ljdw.user.entity.pojo.HistoryShare;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.ExportPDFUtils;
import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.*;

/**
 * 历史轨迹分享
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "历史轨迹分享")
@RestController
@RequestMapping("/historyShare")
public class HistoryShareController extends AbstractController{
	@Autowired
	private HistoryShareService historyShareService;
	@Autowired
	private CarService carService;
	@Autowired
	private MapService mapService;
	@Autowired
	private MachineTypeService machineTypeService;
	@Autowired
	private SaasUserService saasUserService;

	@ApiOperation("分享记录列表")
	@PostMapping("/list")
	public JsonResult<List<HistoryShareResDto>> getList(@RequestBody GetHistoryShareListReqDto reqDto) {
		TokenUser tokenUser = getTokenUser();
		Assert.hasLength(reqDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(reqDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
		long diffLocalDate = DateTimeUtil.diffLocalDate(reqDto.getStartTime(), reqDto.getEndTime());
		if (diffLocalDate < 0 || diffLocalDate > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		IPage<HistoryShareResDto> page = historyShareService.getList(tokenUser, reqDto);
		return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
	}


	/**
	 * 导出报表
	 * @author saiuna
	 * @Date: 2021/4/8  13:56
	 */
	@ApiOperation(value = "导出分享记录列表")
	@PostMapping("/listExport")
	@CommonRepeatRequestChecker
	public void listExport(@RequestBody GetHistoryShareListReqDto reqDto, HttpServletResponse response) {
		TokenUser tokenUser = getTokenUser();
		setUserPerfence(tokenUser);
		Assert.hasLength(reqDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(reqDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
		long diffLocalDate = DateTimeUtil.diffLocalDate(reqDto.getStartTime(), reqDto.getEndTime());
		if (diffLocalDate < 0 || diffLocalDate > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		historyShareService.listExport(tokenUser, reqDto, response);
	}

    @ApiOperation("添加轨迹分享（指定起始时间）")
    @PostMapping( "/addNews")
	@FunctionVersionCheck(functionId = 1014, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<String> addNews(@RequestBody AddNewsHistoryShareReqDto reqDto) {
        Assert.hasLength(reqDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(reqDto.getLang(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getTimeZone(), DetailedErrorType.PARAM_IS_NULL);
		if (!DateTimeUtil.compare_date(reqDto.getStartTime(), reqDto.getEndTime())) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
        return JsonResponseUtil.succ(historyShareService.addNews(getTokenUser(), reqDto));
    }

    /**
     * 添加分享
     */
    @ApiOperation("添加轨迹分享（指定有效时长）")
    @PostMapping( "/add")
	@FunctionVersionCheck(functionId = 1014, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<String> add(@RequestBody AddHistoryShareReqDto reqDto) {
		TokenUser tokenUser = getTokenUser();
        Assert.hasLength(reqDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(reqDto.getLang(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getTimeZone(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getHours(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(historyShareService.add(tokenUser, reqDto));
	}

	/**
	 * POST /historyShare/addForTrack : 添加实时位置分享（指定有效时长）
	 *
	 * @param acceptLanguage 语言 (required)
	 * @param reqDto 添加实时轨迹分享（指定有效时长）请求实体
	 * @return 分享链接
	 */
	@ApiOperation(value = "添加实时位置分享（指定有效时长）", tags={ "user-service/历史轨迹分享","历史轨迹分享"})
	@RequestMapping(value = "/addForTrack",
			produces = { "*/*", "application/json" },
			consumes = { "application/json" },
			method = RequestMethod.POST)
	public JsonResult<String> addForTrack(@ApiParam(value = "语言", required = true, defaultValue = "{{ACCEPT_LANGUAGE}}") @RequestHeader("Accept-Language") String acceptLanguage,
										  @ApiParam(value = "appid", required = false) @RequestHeader("appid") String appId,
										  @ApiParam("添加实时轨迹分享（指定有效时长）请求实体") @Valid @RequestBody AddForTrackReqDto reqDto) {
		TokenUser tokenUser = getTokenUser();

		Assert.hasLength(reqDto.getName(), "-120004", "" ,"分享名称不能为空", null);
		Assert.notNull(reqDto.getMapType(), "-120005",  "" ,"地图类型不能为空", null);
		Assert.notNull(reqDto.getTimeZone(), "-120006",  "" ,"时区不能为空", null);
		Assert.notNull(reqDto.getHours(), "-120007", "" ,"有效天数不能为空", null);
		Assert.notNull(reqDto.getCarId(), "-120013", "" ,"carId不能为空", null);

		if (StringUtils.isBlank(reqDto.getLang())) {
			reqDto.setLang(CommonUtil.getLangForPCUrl(acceptLanguage));
		}
		if (Objects.equals(reqDto.getLang(), "cn")
				|| Objects.equals(reqDto.getLang(), "zh_CN")
				|| Objects.equals(reqDto.getLang(), "zh_HK")
				|| Objects.equals(reqDto.getLang(), "zh_TW")) {
			reqDto.setLang("cn");
		} else {
			reqDto.setLang("en");
		}
		reqDto.setAppId(appId);
		return JsonResponseUtil.succ(historyShareService.addForTrack(tokenUser, reqDto));
	}

	/**
	 * POST /historyShare/addForTrackShare : 添加轨迹分享（指定有效时长）
	 *
	 * @param acceptLanguage 语言 (required)
	 * @param reqDto  添加轨迹分享（指定有效时长）请求实体
	 * @return 分享链接
	 */
	@ApiOperation(value = "添加轨迹分享（指定有效时长）", tags={ "user-service/历史轨迹分享","历史轨迹分享"})
	@RequestMapping(value = "/addForTrackShare", produces = { "*/*", "application/json" }, consumes = { "application/json" }, method = RequestMethod.POST)
	@FunctionVersionCheck(functionId = 1014,columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
	public JsonResult<String> addForTrackShare(@ApiParam(value = "语言", required = true, defaultValue = "{{ACCEPT_LANGUAGE}}") @RequestHeader("Accept-Language") String acceptLanguage,
											   @ApiParam(value = "appid", required = false) @RequestHeader("appid") String appId,
											   @ApiParam("添加轨迹分享（指定有效时长）请求实体")  @Valid @RequestBody AddForTrackShareReqDto reqDto) {
		TokenUser tokenUser = getTokenUser();
		Assert.hasLength(reqDto.getName(), "-120004", "" ,"分享名称不能为空", null);
		Assert.notNull(reqDto.getMapType(), "-120005", "" ,"地图类型不能为空", null);
		Assert.notNull(reqDto.getTimeZone(), "-120006", "" ,"时区不能为空", null);
		Assert.notNull(reqDto.getHours(), "-120007", "" ,"有效天数不能为空", null);
		Assert.notNull(reqDto.getPointType(), "-120008", "" ,"定位类型不能为空", null);
		Assert.notNull(reqDto.getInterval(), "-120009", "" ,"停留标识不能为空", null);
		Assert.notNull(reqDto.getTimeFormat(), "-120010", "" ,"时间格式不能为空", null);
		Assert.notNull(reqDto.getStartTime(), "10082", "" ,"开始时间不能为空", null);
		Assert.notNull(reqDto.getEndTime(), "10084", "" ,"结束时间不能为空", null);
		Assert.notNull(reqDto.getCarId(), "-120013", "" ,"carId不能为空", null);
		if (StringUtils.isBlank(reqDto.getLang())) {
			reqDto.setLang(CommonUtil.getLangForPCUrl(acceptLanguage));
		}
		if (Objects.equals(reqDto.getLang(), "cn")
				|| Objects.equals(reqDto.getLang(), "zh_CN")
				|| Objects.equals(reqDto.getLang(), "zh_HK")
				|| Objects.equals(reqDto.getLang(), "zh_TW")) {
			reqDto.setLang("cn");
		} else {
			reqDto.setLang("en");
		}
		reqDto.setAppId(appId);
		return JsonResponseUtil.succ(historyShareService.addForTrackShare(tokenUser, reqDto));
	}

	/* 根据序列号查询 */
	@ApiOperation(value = "根据序列号查询")
	@ApiImplicitParam(name = "shareNO", value = "分享序列号")
	@RequestMapping(value = "/getByShareNO", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getByShareNO(String shareNO) {
		/* 校验 */
		Assert.hasLength(shareNO, DetailedErrorType.PARAM_IS_NULL);
		HistoryShare historyShare=historyShareService.getByShareNO(shareNO);
		return JsonResponseUtil.succ(historyShare);
	}
	
	/* 加载分享轨迹数据 */
	@ApiOperation(value = "获取分享路径")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "shareNO", value = "分享序列号"),
			@ApiImplicitParam(name = "mapType", value = "地图类型")
	})
	@RequestMapping(value = "/getShareHistory", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Map<String,Object>> getShareHistory(String shareNO,@RequestParam(defaultValue = "1", required = false) Integer mapType) {
		Assert.hasLength(shareNO, DetailedErrorType.PARAM_IS_NULL);
		HistoryShare historyShare=historyShareService.getByShareNO(shareNO);
		Optional.ofNullable(historyShare).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		/**有效期判断*/
		if(!DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(),historyShare.getEndTime())){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		} else if (!DateTimeUtil.compare_date(historyShare.getStartTime(), DateTimeUtil.getUTCNowTime())) {
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		Map<String,Object> result=new HashMap<>();
		CarDto carDto = carService.getByCarId(historyShare.getCarId());
		/**获取车辆状态*/
		Optional.ofNullable(carDto).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		if(carDto==null){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		/**是否是无线*/
		MachineTypeDto byMachineTypeId = machineTypeService.getByMachineTypeId(carDto.getMachineType());
		if(byMachineTypeId!=null){
			carDto.setWireless(byMachineTypeId.getWireless());
		}
		result.put("car", carDto);
		/**获取最后状态信息*/
		List<CarStatusResDto> carStatusResDtos = carService.getStatusByCarIds(Lists.newArrayList(historyShare.getCarId()), mapType);
		if(carStatusResDtos.size()==0){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		CarStatusResDto carStatus=carStatusResDtos.get(0);
		result.put("carStatus", carStatus);
		/**获取地址描述*/
		String address=mapService.getAddress(carStatus.getLon(), carStatus.getLat());
		result.put("address", address.equals("位置描述失败")?"":address);
		return JsonResponseUtil.succ(result);
	}

	/* 加载分享轨迹数据 */
	@ApiOperation(value = "获取分享路径")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "shareNO", value = "分享序列号"),
			@ApiImplicitParam(name = "mapType", value = "地图类型")
	})
	@RequestMapping(value = "v2/getShareHistoryV2", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<ShareHistoryResDto> getShareHistoryV2(String shareNO, @RequestParam(defaultValue = "1", required = false) Integer mapType) {
		Assert.hasLength(shareNO, DetailedErrorType.PARAM_IS_NULL);
		HistoryShare historyShare=historyShareService.getByShareNO(shareNO);
		Optional.ofNullable(historyShare).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		/**有效期判断*/
		if(!DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(),historyShare.getEndTime())){
			throw new BaseException(ErrorTranslateCode.SHARE_URL_INVALIDATE);
		}
//		else if (!DateTimeUtil.compare_date(historyShare.getStartTime(), DateTimeUtil.getUTCNowTime())) {
//			throw new BaseException(ErrorTranslateCode.SHARE_URL_INVALIDATE);
//		}
		String shareToken = saasUserService.generateShareToken(historyShare.getFkIdType(), historyShare.getFkId());
		CarDto carDto = carService.getByCarId(historyShare.getCarId());
		/**获取车辆状态*/
		Optional.ofNullable(carDto).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		/**是否是无线*/
		MachineTypeDto machineTypeDto = machineTypeService.getByMachineTypeId(carDto.getMachineType());
		if(machineTypeDto != null){
			carDto.setWireless(machineTypeDto.getWireless());
		}
		/**获取最后状态信息*/
		List<CarStatusResDto> carStatusResDtos = carService.getStatusByCarIds(Lists.newArrayList(historyShare.getCarId()), mapType);
		if(CollectionUtils.isEmpty(carStatusResDtos)){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		CarStatusDto carStatus = BeanUtil.copyProperties(carStatusResDtos.get(0), CarStatusDto.class);
		carDto.setCarStatus(carStatus);
		return JsonResponseUtil.succ(new ShareHistoryResDto(carDto, shareToken));
	}


	/* 加载分享历史轨迹回放数据 */
	@ApiOperation(value = "获取历史轨迹回放数据")
	@RequestMapping(value = "/getShareHistoryTrajectory", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<ShareHistoryTrajectoryResDto> getShareHistoryTrajectory(HistoryTrajectoryDTO historyTrajectoryDTO) {
		return JsonResponseUtil.succ(historyShareService.getHistoryTrajectory(historyTrajectoryDTO));
	}

	/**根据用户id查询数据*/
	@ApiOperation(value = "根据用户id查询数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "userId", value = "用户ID"),
			@ApiImplicitParam(name = "pageNO", value = "页码"),
			@ApiImplicitParam(name = "rowCount", value = "每页记录数"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间")
	})
	@RequestMapping(value = "/getByUserIdPage", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<HistoryShare>> getByUserIdPage(Long userId,String token,
									  @RequestParam(defaultValue = "1", required = false) Integer pageNO,
									  @RequestParam(defaultValue = "20", required = false) Integer rowCount,
									  String startTime,String endTime) {
		TokenUser user = getTokenUser();
		 if (userId==null) {
			userId = user.getUserId();
		}
		Integer count = historyShareService.queryCountByUseId(userId);
		List<HistoryShare> historyShares = count>0?historyShareService.getByUserIdPage(userId, rowCount, pageNO):Collections.emptyList();
		 if (pageNO==null) {
			pageNO=1;
		}
		 if (rowCount==null) {
			rowCount = 20;
		}
		 if (count >0) {
			 historyShares = historyShareService.getByUserIdPage(userId, rowCount, pageNO);
		}
		 /**有限期判断*/
		 // for(HistoryShare historyShare:historyShares) {
			//  if (!DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(),historyShare.getEndTime())) {
			// 	historyShare.setIsExpired(true);
			// }else {
			// 	historyShare.setIsExpired(false);
			// }
		 // }

		 return JsonResponseUtil.succ(historyShares);
	}
	/**更新分享状态*/
	@ApiOperation(value = "更新分享状态")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "shareState", value = "分享轨迹状态"),
			@ApiImplicitParam(name = "shareNO", value = "分享序列号")
	})
	@RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Void> update(Integer shareState,String shareNO) {
		/* 校验 */
		Assert.hasLength(shareNO, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(shareNO, DetailedErrorType.PARAM_IS_NULL);
		/*判断分享接口是否已经过期*/
		HistoryShare historyShare = historyShareService.getByShareNO(shareNO);
		Optional.ofNullable(historyShare).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		//判断时候在有效期
		if (!DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(),historyShare.getEndTime())) {
			throw new BaseException(ErrorTranslateCode.SHARE_URL_INVALIDATE);
		}
		historyShareService.updateShareState(shareNO, shareState);
		return JsonResponseUtil.succ();
	}
	/**根据carId分页查询*/
	@ApiOperation(value = "根据carId分页查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间"),
			@ApiImplicitParam(name = "carId", value = "车辆ID"),
			@ApiImplicitParam(name = "pageNO", value = "页码"),
			@ApiImplicitParam(name = "rowCount", value = "每页数量")
	})
	@RequestMapping(value = "/getBycarIdPage", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<HistoryShare>> getBycarIdPage(String token,String startTime,String endTime,Long carId,
									 @RequestParam(defaultValue = "1", required = false) Integer pageNO,
									 @RequestParam(defaultValue = "20", required = false) Integer rowCount) {
		TokenUser user = getTokenUser();
		/*校验*/
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Integer count =  historyShareService.queryByCarId(carId, startTime, endTime);
		List<HistoryShare> historyShares = count>0?historyShareService.getByCarIdPage(carId, rowCount, pageNO, startTime, endTime):Collections.emptyList();
		return JsonResponseUtil.succ(historyShares, count);
		
	}
	/**根据carId查询分享数据导出Excel*/
	@ApiOperation(value = "根据carId查询分享数据导出Excel")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "carId", value = "车辆ID"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间")
	})
	@RequestMapping(value = "/getByCarIdExport", method = {RequestMethod.POST})
	public void getByCarIdExport(String token,Long carId,String startTime,String endTime,HttpServletResponse response) {
		TokenUser user = getTokenUser();
		setUserPerfence(user);
		String effective = "有效";
		String disabled = "失效";
		/**导出标题国际化*/
		List<String[]> result = new ArrayList<>();
		String lang = user.getLang().toUpperCase();
		if (lang.contains("CN")) {
			String[] titles = {"序号","分享名称","IMEI","开始时间","结束时间","状态","创建时间","备注"};
			result.add(titles);
		}else if (lang.contains("HK")||lang.contains("TW")) {
			String[] titles = {"序號","分享名稱","IMEI","開始時間","結束時間","狀態","創建時間","備註"};
			effective = "有效";
			disabled = "失效";		
			result.add(titles);
		}else {
			String[] titles = {"Serial number", "Share name", "IMEI", "Start time", "End time", "Status", "Creation time", "Remarks"};
			effective = "effective";
			disabled = "expired";
		    result.add(titles);
		}
		List<HistoryShare> historyShares = new ArrayList<>();
		//总数
		Integer count = historyShareService.queryByCarId(carId, startTime, endTime);
		if (count >0) {
			historyShares.addAll(historyShareService.getByCarIdPage(carId, count, 1, startTime, endTime));
		}
		if (historyShares.size()>0) {
			CarDto car = carService.getByCarId(carId);
			int i =1;
			String utcNowTime = DateTimeUtil.getUTCNowTime();
			for(HistoryShare historyShare:historyShares) {
				String[] paramArray = {i+"",historyShare.getName(),car.getImei(),
						DateTimeUtil.convertLocalTimeTo12Scale(historyShare.getStartTime(), user.getTimeScale()),
						DateTimeUtil.convertLocalTimeTo12Scale(historyShare.getEndTime(), user.getTimeScale()),
						DateTimeUtil.compare_date(utcNowTime, historyShare.getEndTime())?effective:disabled,
						DateTimeUtil.convertLocalTimeTo12Scale(historyShare.getCreateTime(), user.getTimeScale()),
						historyShare.getRemark()};
			    result.add(paramArray);
			    i++;
			}
		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
		
	}
	
	/**根据carId导出PDF*/
	@ApiOperation(value = "根据carId查询分享数据导出Excel")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "carId", value = "车辆ID"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间")
	})
	@RequestMapping(value = "/getByCarIdExportPDF", method = {RequestMethod.GET, RequestMethod.POST})
	public void getByCarIdExportPDF(String token,Long carId,String startTime,String endTime,HttpServletResponse response){
		TokenUser user = getTokenUser();
		String effective = "有效";
		String disabled = "失效";
		/**导出标题国际化*/
		List<List<String>> result = new ArrayList<>();
		List<String> allList = new ArrayList<>();
		String lang = user.getLang().toUpperCase();
		if (lang.contains("CN")) {
			String[] titles = {"序号","分享名称","IMEI","开始时间","结束时间","状态","创建时间","备注"};
			allList = Arrays.asList(titles);
		}else if (lang.contains("HK")||lang.contains("TW")) {
			String[] titles = {"序號","分享名稱","IMEI","開始時間","結束時間","狀態","創建時間","備註"};
			effective = "有效";
			disabled = "失效";
			allList = Arrays.asList(titles);
		}else {
			String[] titles = {"Serial number", "Share name", "IMEI", "Start time", "End time", "Status", "Creation time", "Remarks"};
			effective = "effective";
			disabled = "expired";
			allList = Arrays.asList(titles);
		}
		result.add(0, allList);
		List<HistoryShare> historyShares = new ArrayList<HistoryShare>();
		//总数
		Integer count = historyShareService.queryByCarId(carId, startTime, endTime);
		if (count>0) {
			historyShares.addAll(historyShareService.getByCarIdPage(carId, count, 1, startTime, endTime));
		}
		if (historyShares.size()>0) {
			CarDto car = carService.getByCarId(carId);
			int i =1;
			String utcNowTime = DateTimeUtil.getUTCNowTime();
			for(HistoryShare historyShare:historyShares) {
				String[] paramArray = {i+"",historyShare.getName(),car.getImei(),historyShare.getStartTime(),historyShare.getEndTime(),DateTimeUtil.compare_date(utcNowTime, historyShare.getEndTime())?effective:disabled,historyShare.getCreateTime(),historyShare.getRemark()};
				result.add(Arrays.asList(paramArray));
				i++;
			}
		}
		ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
	 }
	
	
	

}