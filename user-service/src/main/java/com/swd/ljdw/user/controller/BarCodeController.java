/**
 * 
 */
package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteBarCodeService;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCode;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCodeQueryDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.constant.translate.BarCodeExportTableHeaders;
import com.swd.ljdw.user.constant.translate.DriverPunchTableHeaders;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.BarCode;
import com.swd.ljdw.user.entity.pojo.Coordinate;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**条形码
 *  @author gsb
 *
 * @date 2020年1月2日  
 */
@Api(tags = "条形码")
@RestController
@RequestMapping(RemoteBarCodeService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class BarCodeController extends AbstractController implements RemoteBarCodeService {

	@Autowired
	private AuthService authService;
	@Autowired
	private BarCodeService barCodeService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private CarService carService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private MapService mapService;

	/*单个删除*/
	@ApiOperation(value = "单个删除")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "barCodeId", value = "条形码ID", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult del(Integer barCodeId) {
		TokenUser user = getTokenUser();
		Assert.notNull(barCodeId, DetailedErrorType.PARAM_IS_NULL);
    	BarCode barCode = barCodeService.getByBarCodeId(barCodeId);
    	if (barCode != null) {
			barCodeService.del(barCodeId);
		}
    	return JsonResponseUtil.succ();
    		
    }
    
    /*根据用户删除*/
	@ApiOperation(value = "根据用户删除")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "imei", value = "IMEI号", dataType = "String", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/delByIMEI", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult delByIMEI(String imei) {
//		User user = getUser();
		TokenUser user = getTokenUser();
		Assert.hasLength(imei, DetailedErrorType.PARAM_IS_NULL);
        /**用户间权限判断*/
		CarDto carDto = carService.getByImei(imei);
		authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carDto.getCarId());
    	barCodeService.delByIMEI(imei);
    	return JsonResponseUtil.succ();
    }
    
    /*根据用户ID查询*/
	@ApiOperation(value = "根据用户ID查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "pageSize", value = "每页显示数量", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageIndex", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getByUserId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getByUserId(Long userId,Integer pageSize,Integer pageIndex) {
		TokenUser user = getTokenUser();
    	if (userId == null) {
			userId = user.getUserId();
		}
    	if (pageSize == null) {
			pageSize = 20;
		}
    	if (pageIndex == null) {
			pageIndex = 1;
		}
    	List<BarCode> barCodes = new ArrayList<BarCode>();
    	/**用户间权限判断*/
    	authService.authUserOperaCar(user.getUserType(), user.getUserId(), null, userId);
    	Integer count = barCodeService.queryByUserIdPageCount(userId);
    	if (count >0) {
			barCodes.addAll(barCodeService.queryByUserIdPage(userId, pageSize, pageIndex));
		}
    	JsonResult  result = JsonResponseUtil.succ(barCodes);
    	result.setTotal(count);
    	return result;
    }
    
    /*根据时间查询*/
	@ApiOperation("根据时间查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "carId", value = "设备id", dataType = "Long", dataTypeClass = String.class),
			@ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "barCode", value = "条形码", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "pageSize", value = "请求页数（默认第一页）", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageIndex", value = "每页显示数量（默认20）", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", dataType = "Integer", dataTypeClass = Integer.class)
	})
	// todo shiro
//	@RequiresPermissions("device:report:profession:code")
	@FunctionVersionCheck(functionId = 1043, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @RequestMapping(value = "/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult queryDetail(Long carId, String startTime, String barCode, String endTime,
								  @RequestParam(required = false, defaultValue = "20") Integer pageSize,
								  @RequestParam(required = false,defaultValue = "1") Integer pageIndex,
								  @RequestParam(required = false, defaultValue = "1") Integer mapType) {
    	Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
    	Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		TokenUser tokenUser = getTokenUser();
		CarDto carDto = UserUtils.singleDevice(tokenUser)?carService.getCarDtoByCarId(tokenUser.getUserId()):carService.getCarDtoByCarId(carId);
		if (carDto == null) {
			return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
		}
		String imei = carDto.getImei();
    	/**权限判断*/
//    	authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carDto.getCarId());
    	Integer count = barCodeService.queryCount(imei, startTime, endTime,barCode);
    	List<BarCode> barCodes = new ArrayList<>();
    	if (count >0) {
			List<BarCode> query = barCodeService.query(imei, startTime, endTime, barCode, pageSize, pageIndex);
			Enterprise enterprise = enterpriseService.getEnterpriseByEntId(carDto.getEntId());
			for (BarCode code : query) {
				code.setCarNO(carDto.getCarNO());
				code.setEntName(enterprise.getEntName());
				Coordinate coor = calibrateService.calCoordinate(code.getLat(), code.getLon(), mapType);
				code.setLatc(coor.getLatc());
				code.setLonc(coor.getLonc());
			}
			barCodes.addAll(query);
		}
    	return JsonResponseUtil.succ(barCodes, count);
    }
    
    /**导出*/
	@ApiOperation(value = "导出条码信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "imei", value = "IMEI号", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "barCode", value = "条码", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryBarCodeExport", method = {RequestMethod.GET, RequestMethod.POST})
	@FunctionVersionCheck(functionId = 1043, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
	@CommonRepeatRequestChecker
    public void queryBarCodeExport(Long carId,String imei,String startTime,String endTime,String barCode,
								   @RequestParam(required = false, defaultValue = "1") Integer mapType,
								   HttpServletResponse response) {

		TokenUser user = getTokenUser();
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
    	Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		if (Objects.isNull(carId) && StringUtils.isBlank(imei)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		CarDto carDto = null;
		if (carId != null){
			carDto = carService.getByCarId(carId);
		}
		if (carDto == null && StringUtils.isNotBlank(imei)){
			carDto = carService.getByImei(imei);
		}
		if (carDto == null){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
    	/**权限判断*/
    	authService.checkDeviceAuth(user, carDto.getCarId());
		setUserPerfence(user);
    	/**导出标题 国际化*/
		String lang = user.getLang().toUpperCase();
		List<String[]> result = new ArrayList<>();
		Map<Integer, String> translate = languageTransService.translate(BarCodeExportTableHeaders.TRANS_TYPE, BarCodeExportTableHeaders.TRANS_CODE_LIST, user.getLang());
		String[] titles = {translate.get(BarCodeExportTableHeaders.NUMBER.getTransCode()),
				translate.get(BarCodeExportTableHeaders.DEVICE_NAME.getTransCode()),
				translate.get(BarCodeExportTableHeaders.DEVICE_BELONG_NAME.getTransCode()),
				translate.get(BarCodeExportTableHeaders.CODE_SCAN_TIME.getTransCode()),
				translate.get(BarCodeExportTableHeaders.BARCODE.getTransCode()),
				translate.get(BarCodeExportTableHeaders.LONGITUDE.getTransCode()),
				translate.get(BarCodeExportTableHeaders.LATITUDE.getTransCode()),
				translate.get(BarCodeExportTableHeaders.ADDRESS.getTransCode())};

		result.add(titles);
		List<BarCode> barCodes = new ArrayList<>();
		//总数
		Integer count = barCodeService.queryCount(carDto.getImei(), startTime, endTime,barCode);
		if (count >0) {
			barCodes.addAll(barCodeService.query(carDto.getImei(), startTime, endTime,barCode, count, 1));
		}
		if (CollectionUtils.isNotEmpty(barCodes)) {
			Enterprise enterprise = enterpriseService.getEnterpriseByEntId(carDto.getEntId());
			int i = 1;
			for (BarCode b : barCodes) {
				Coordinate coor = calibrateService.calCoordinate(b.getLat(), b.getLon(), mapType);
				/**获取地址*/
				String address = PlatformConstant.foreignURL + coor.getLatc() + "," + coor.getLonc();
				if (lang.contains("CN")) {
					address = PlatformConstant.interiorURL + PlatformConstant.latStr + coor.getLatc() + "&" + PlatformConstant.lngStr + coor.getLonc();
				}
				String[] paramArray = {i + "", carDto.getCarNO() == null ? "" : carDto.getCarNO(), enterprise.getEntName(),
						DateTimeUtil.convertUtc0ToLocalTime(b.getJoinTime(), user.getTimeZone(), user.getTimeScale()), b.getBarCode(), coor.getLonc() + "", coor.getLatc() + "", address};

				result.add(paramArray);
				i++;
			}
		}
		if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
	@PostMapping("/query")
	public JsonResult<List<RemoteBarCode>> query(@RequestBody RemoteBarCodeQueryDto dto) {
		List<BarCode> list = barCodeService.query(dto.getImei(), dto.getStartTime(), dto.getEndTime(), dto.getBarCode(), dto.getPageSize(), dto.getPageNo());
		return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteBarCode.class));
	}

	@Override
	public JsonResult<Integer> queryCount(@RequestBody RemoteBarCodeQueryDto dto) {
		return JsonResponseUtil.succ(barCodeService.queryCount(dto.getImei(), dto.getStartTime(), dto.getEndTime(), dto.getBarCode()));
	}

}
