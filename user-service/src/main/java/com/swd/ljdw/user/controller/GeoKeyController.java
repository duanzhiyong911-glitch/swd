package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteGeoKeyService;
import com.swd.ljdw.api.pojo.user.userdto.GeoKeyDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.GeoKeyClientTypeConstant;
import com.swd.ljdw.user.convertor.GeoKeyConvertor;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.entity.pojo.GeoKeyAddReq;
import com.swd.ljdw.user.entity.pojo.GeoKeyClientLog;
import com.swd.ljdw.user.entity.pojo.GeoKeyUser;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeySpecificDto;
import com.swd.ljdw.user.entity.pojo.query.GeokeyReq;
import com.swd.ljdw.user.enums.GeoKeyUseTypeEnum;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.HttpClientUtil;
import com.swd.ljdw.user.util.LogUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;

/**
 * 地图key
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Slf4j
@Api(tags = "地图 Key")
@RestController
@RequestMapping("/geoKey")
public class GeoKeyController extends AbstractController implements RemoteGeoKeyService {
	@Autowired
	private GeoKeyService geoKeyService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private GeoKeyUserService geoKeyUserService;
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private GeoKeyFunctionsService geokeyFunctionsService;


	/* 添加 */
	@ApiOperation(value = "添加")
	@PostMapping(value = "/add")
	public JsonResult<GeoKey> add(@RequestBody GeoKey geoKey) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.hasLength(geoKey.getName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(geoKey.getGeoKey(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKey.getAmount(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKey.getResetAmount(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKey.getPeriodType(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKey.getAddressParsePlatform(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKey.getCustom(), DetailedErrorType.PARAM_IS_NULL);

		Boolean existKey = geoKeyService.isExistKey(geoKey.getGeoKey());
		if (existKey) {
			return JsonResponseUtil.fail(ErrorTranslateCode.DUPLICATE_KEY);
		}
		//校验geoKey是否有效
		if(!checkKey(geoKey.getGeoKey(),geoKey.getAddressParsePlatform())){
			return JsonResponseUtil.fail(ErrorTranslateCode.INVALID_KEY);
		}

		if (CharSequenceUtil.isBlank(geoKey.getName())) {
			geoKey.setName(userToken.getNickName());
		}
		geoKey.setEntId(userToken.getEntId());
		if (geoKey.getPlatformCode() == null) {
			geoKey.setPlatformCode(2);
		}
		if (geoKey.getClientType() == null) {
			geoKey.setClientType(GeoKeyClientTypeConstant.CLIENT_PC);
		}
		if (geoKey.getStop() == null) {
			geoKey.setStop(false);
		}
		if (geoKey.getRemark() == null) {
			geoKey.setRemark("");
		}
		geoKey.setAddTime(DateTimeUtil.getUTCNowTime());
		geoKeyService.insert(geoKey);
		Integer amount = geoKey.getAmount();
		//更新redis中的剩余次数
		redisService.add(RedisConstant.GEG_KEY + geoKey.getGeoKeyId(), amount.toString());

		//绑定配置项
		geoKey.setFunctions(GeoKeyUseTypeEnum.getExportTypesAsList());
		geokeyFunctionsService.insertGeoKeyFunctions(geoKey);
		return JsonResponseUtil.succ(geoKey);
	}

	@ApiOperation(value = "Mapskey新增")
	@PostMapping(value = "/goolgeCustomizeAdd")
	public JsonResult<GeoKey> goolgeCustomizeAdd(@RequestBody GeoKeyAddReq req) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.hasLength(req.getGeoKey(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(req.getResetAmount(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(req.getPeriodType(), DetailedErrorType.PARAM_IS_NULL);
		Boolean existKey = geoKeyService.isExistKey(req.getGeoKey());
		if (existKey) {
			return JsonResponseUtil.fail(ErrorTranslateCode.DUPLICATE_KEY);
		}
		//校验geoKey是否有效
		if(!checkKey(req.getGeoKey(),req.getAddressParsePlatform())){
			return JsonResponseUtil.fail(ErrorTranslateCode.INVALID_KEY);
		}

		String nowTime = DateTimeUtil.getUTCNowTime();
		GeoKey geoKey = new GeoKey();
		geoKey.setGeoKey(req.getGeoKey());
		geoKey.setAmount(req.getResetAmount());
		geoKey.setPeriodType(req.getPeriodType());
		geoKey.setRemark(req.getRemark() != null ? req.getRemark() : "");
		geoKey.setAddressParsePlatform(req.getAddressParsePlatform());
		geoKey.setCustom(true);
		geoKey.setEntId(userToken.getEntId());
		geoKey.setName(userToken.getNickName());
		geoKey.setPlatformCode(2);
		geoKey.setResetAmount(req.getResetAmount());
		geoKey.setClientType(GeoKeyClientTypeConstant.CLIENT_PC);
		geoKey.setStop(false);
		geoKey.setAddTime(nowTime);
		geoKey.setFunctions(req.getFunctions());
		geoKeyService.insert(geoKey);
		Integer amount = geoKey.getAmount();
		//更新redis中的剩余次数
		redisService.add(RedisConstant.GEG_KEY + geoKey.getGeoKeyId(), amount.toString());

		//绑定配置项
		geoKey.setFunctions(GeoKeyUseTypeEnum.getExportTypesAsList());
		geokeyFunctionsService.insertGeoKeyFunctions(geoKey);
		//绑定用户
		insertGeoKeyUser(req, geoKey, nowTime);
		return JsonResponseUtil.succ(geoKey);
	}

	private void insertGeoKeyUser(GeoKeyAddReq req, GeoKey geoKey, String nowTime) {
		Long targetEntId = req.getTargetEntId();
		Enterprise enterprise = enterpriseService.getEnterpriseByEntId(targetEntId);
		GeoKeyUser geoKeyUser = new GeoKeyUser();
		geoKeyUser.setFkId(targetEntId);
		geoKeyUser.setEntName(enterprise.getEntName());
		geoKeyUser.setFkIdType(FkIdType.ENT);
		geoKeyUser.setGeoKeyId(geoKey.getGeoKeyId());
		geoKeyUser.setBoundTime(nowTime);
		geoKeyUser.setUpdateTime(nowTime);
		geoKeyUser.setRemark(geoKey.getRemark());
		geoKeyUser.setSubordinate(req.getSubFlag().equals(YesOrNoConstant.YES));
		geoKeyUserService.insert(geoKeyUser);
	}

	/* 修改*/
	@ApiOperation(value = "修改")
	@PostMapping(value = "/update")
	public JsonResult<Void> update(@RequestBody GeoKey geoKey) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.notNull(geoKey.getGeoKeyId(), DetailedErrorType.PARAM_IS_NULL);
		GeoKey geoKeyDB = geoKeyService.getByGeoKeyId(geoKey.getGeoKeyId());
		if (geoKey.getName() != null) {
			geoKeyDB.setName(geoKey.getName());
		}
		if (geoKey.getClientType() != null) {
			geoKeyDB.setClientType(geoKey.getClientType());
		}
		if (geoKey.getPlatformCode() != null) {
			geoKeyDB.setPlatformCode(geoKey.getPlatformCode());
		}
		if (geoKey.getStop() != null) {
			geoKeyDB.setStop(geoKey.getStop());
		}
		if (geoKey.getRemark() != null) {
			geoKeyDB.setRemark(geoKey.getRemark());
		}
		//管理员才能修改剩余次数
		if (geoKey.getAmount() != null && UserConstant.SUPER_ADMIN_NUM.equals(userToken.getUserId())) {
			geoKeyDB.setAmount(geoKey.getAmount());
			//更新redis中的剩余次数
			redisService.add(RedisConstant.GEG_KEY + geoKey.getGeoKeyId(), geoKey.getAmount().toString());
		}
		if (geoKey.getResetAmount() != null) {
			geoKeyDB.setResetAmount(geoKey.getResetAmount());
		}
		if (geoKey.getPeriodType() != null) {
			geoKeyDB.setPeriodType(geoKey.getPeriodType());
		}
		if (geoKey.getAddressParsePlatform() != null) {
			geoKeyDB.setAddressParsePlatform(geoKey.getAddressParsePlatform());
		}
		if (geoKey.getCustom() != null) {
			geoKeyDB.setCustom(geoKey.getCustom());
		}
		geoKeyService.update(geoKeyDB);

		//重新绑定配置项
		if(geoKey.getFunctions()!=null){
			geokeyFunctionsService.updateGeoKeyFunctions(geoKey);
		}
		return JsonResponseUtil.succ();
	}

	/* 删除 */
	@ApiOperation(value = "删除")
	@DeleteMapping(value = "/del")
	public JsonResult<Void> del(String token, Integer geoKeyId) {
		Assert.notNull(geoKeyId, DetailedErrorType.PARAM_IS_NULL);
		geoKeyService.del(geoKeyId);
		return JsonResponseUtil.succ();
	}

	/* 根据用户id分页查询车辆 */

	@ApiOperation(value = "根据用户id分页查询车辆")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "clientType", value = "客户端代码 0:网页 1：安卓 2：苹果 9: 服务器"),
			@ApiImplicitParam(name = "platformCode", value = "平台代码"),
			@ApiImplicitParam(name = "stop", value = "是否停用"),
			@ApiImplicitParam(name = "rowCount", value = "每页显示的记录数"),
			@ApiImplicitParam(name = "pageNO", value = "页码")
	})
	@GetMapping(value = "/queryPage")
	public JsonResult<List<GeoKey>> getByUserIdPage(String token, Integer clientType, Integer platformCode, Integer stop,
									  @RequestParam(required = false, defaultValue = "20") Integer rowCount,
									  @RequestParam(required = false, defaultValue = "1") Integer pageNO) {
		TokenUser user = getTokenUser();
		Long entId = user.getEntId();
		// 区分管理员和其他用户
		if (UserConstant.ADMIN_PARENT_ID.equals(user.getUserId())) {
			entId = null;
		}
		List<GeoKey> geoKeys = new ArrayList<>();
		/** 总数 */
		Integer count = geoKeyService.queryByPageCount(clientType, platformCode, stop, entId);
		if (count > 0) {
			geoKeys.addAll(geoKeyService.queryByPage(clientType, platformCode, stop, rowCount, pageNO, entId));
		}
		return JsonResponseUtil.succ(geoKeys, count);
	}

	/**
	 * 分页获取获取key
	 *
	 * @author: saiuna
	 * @Date: 2021/1/12  13:45
	 */
	@ApiOperation(value = "分页获取key列表")
	@ApiImplicitParam(name = "params", value = "key 查询参数")
	@PostMapping(value = "/list")
	public JsonResult<List<GeoKey>> getList(@RequestBody GeokeyReq params) {
		TokenUser user = getTokenUser();
		return geoKeyService.getList(params,user);
	}

	/**
	 * 分页获取获取key
	 *
	 * @author: saiuna
	 * @Date: 2021/1/12  13:45
	 */
	@ApiOperation(value = "导出列表")
	@RequestMapping(value = "/exportList", method = {RequestMethod.GET, RequestMethod.POST})
	public void exportList(HttpServletResponse response, @RequestBody GeokeyReq params) {
		TokenUser user = getTokenUser();
		List<GeoKey> exportList = geoKeyService.getExportList(params,user);
		/*导出标题,国际化*/
		List<String[]> result = new ArrayList<>();
		String lang = user.getLang().toUpperCase();
		if (lang.contains("CN")) {
			String[] titiles = {"序号", "key名", "key值", "类型", "限额周期", "额度剩余", "定制", "创建时间", "配置用户", "状态", "备注"};
			result.add(titiles);
		} else if (lang.contains("HK") || lang.contains("TW")) {
			String[] titiles = {"序號","key名","key值","類型","限額週期","額度剩餘","定制","創建時間","配寘用戶","狀態","備註"};
			result.add(titiles);
		} else {
			String[] titiles = {"Sequence Number","Key Name","Key Value","Type","Quota Period","Quota Remaining","Customization","Creation Time","Configuration User","Status","Remarks"};
			result.add(titiles);
		}
		// todo 导出
		if (CollUtil.isNotEmpty(exportList)) {
			int i = 1;
			for (GeoKey geoKey : exportList) {
				String[] item = {String.valueOf(i), geoKey.getName(), geoKey.getGeoKey(), getMapTypeStr(geoKey.getAddressParsePlatform()),
						getPeriodTypeStr(geoKey.getPeriodType()),String.valueOf(geoKey.getAmount()),
						getCustomStr(geoKey.getCustom()),geoKey.getAddTime(),geoKey.getEntName(),getStopStr(geoKey.getStop()),geoKey.getRemark()};
				// 添加到表
				result.add(item);
				i++;
			}

		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	private String getMapTypeStr(Integer type){
		//地址解析平台：1：腾讯；2：谷歌；3：百度；4：其他；5：PickPoint；8：谷歌街景
		String msg = "";
		if(type==1){
			msg = "腾讯";
		}
		if(type==2){
			msg = "谷歌";
		}
		if(type==3){
			msg = "百度";
		}
		if(type==4){
			msg = "其他";
		}
		if(type==5){
			msg = "PickPoint";
		}
		if(type==8){
			msg = "谷歌街景";
		}

		return msg;
	}
	private String getPeriodTypeStr(Integer periodType){
		//周期类型：1按天，2按月
		String msg = "";
		if(periodType==1){
			msg = "按天";
		}
		if(periodType==2){
			msg = "按月";
		}
		return msg;
	}
	private String getCustomStr(Boolean custom){
		//周期类型：1按天，2按月
		String msg = "";
		if(Boolean.TRUE.equals(custom)){
			msg = "是";
		}
		if(Boolean.FALSE.equals(custom)){
			msg = "否";
		}
		return msg;
	}

	private String getStopStr(Boolean stop){
		//周期类型：1按天，2按月
		String msg = "";
		if(Boolean.TRUE.equals(stop)){
			msg = "开";
		}
		if(Boolean.FALSE.equals(stop)){
			msg = "关";
		}
		return msg;
	}

	@ApiOperation("同步导出权限校验")
	@GetMapping("/authCheck")
	public JsonResult<Integer> authCheck(@RequestParam("functionId") Integer functionId, @RequestParam("exportAmount") Integer exportAmount) {
		TokenUser tokenUser = getTokenUser();
		boolean contain = GeoKeyUseTypeEnum.contain(functionId);
		if (!contain) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		GeoKey geoKey = geoKeyService.authCheck(tokenUser, functionId, exportAmount);
		if (Objects.nonNull(geoKey)) {
			return JsonResponseUtil.succ(geoKey.getAmount());
		}
		return JsonResponseUtil.fail();
	}


	/**
	 * @author: saiuna
	 * @Date: 2020/11/3  9:35
	 */
	@ApiOperation(value = "获取可用的Geo Key", notes = "获取可用的Geo Key")
	@ApiImplicitParam(name = "geoKeyRequestDto", value = "请求参数", dataType = "GeoKeyRequestDto")
	@RequestMapping(value = "/getAvailableGeoKey", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<GeoKey>> getAvailableGeoKey(GeoKeyRequestDto geoKeyRequestDto) {
		TokenUser user = getTokenUser();
		geoKeyRequestDto.setUser(user);
		//clientType unuse
		GeoKey geoKey = geoKeyService.getForClient(geoKeyRequestDto);
		List<GeoKey> geoKeys = new ArrayList<>();
		geoKeys.add(geoKey);
		return JsonResponseUtil.succ(geoKeys);
	}

	private boolean checkKey(String key, int addressParsePlatform) {
		double lat = 23.172127;
		double lon = 113.446790;
		if (AddrParsePlatformConstant.MAP_TENCENT == addressParsePlatform) {
			String url = "https://apis.map.qq.com/ws/geocoder/v1/?location=" + lat + "," + lon + "&key=" + key + "&output=json";
			String s = HttpUtil.get(url);
			JSONObject jsonObject = JSONObject.parseObject(s);
			if (jsonObject.getIntValue("status") == 0) {
				return true;
			}
		}
		if (AddrParsePlatformConstant.MAP_GOOGLE == addressParsePlatform) {
			String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + lon + "&key=" + key;
			try {
				String s = HttpUtil.get(url);
				JSONObject jsonObject = JSONObject.parseObject(s);
				if ("OK".equals(jsonObject.getString("status"))) {
					return true;
				}
			} catch (Exception e) {
				return false;
			}
		}
		if (AddrParsePlatformConstant.MAP_BAIDU == addressParsePlatform) {
			String url = "https://api.map.baidu.com/reverse_geocoding/v3/?ak=" + key + "&output=json&coordtype=bd09ll&ret_coordtype=bd09ll&extensions_poi=1&location=" + lat + "," + lon;
			String s = HttpUtil.get(url);
			JSONObject jsonObject = JSONObject.parseObject(s);
			if (jsonObject.getIntValue("status") == 0) {
				return true;
			}
		}
		if (AddrParsePlatformConstant.MAP_OTHERS == addressParsePlatform) {
			//不做校验，返回true
			return true;
		}
		if (AddrParsePlatformConstant.MAP_POICKPOINT == addressParsePlatform) {
			String url = "https://api.pickpoint.io/v1/reverse/?key="+key+"&lat=" + lat + "&lon=" + lon ;
			String s = HttpUtil.get(url);
			JSONObject jsonObject = JSONObject.parseObject(s);
			if ("OK".equals(jsonObject.getString("status"))) {
				return true;
			}
		}
		if (AddrParsePlatformConstant.MAP_MAPBOX == addressParsePlatform) {
			//不做校验，返回true
			return true;
		}
		if (AddrParsePlatformConstant.MAP_GAODE == addressParsePlatform) {
			String url = "https://restapi.amap.com/v3/geocode/regeo?key=" + key + "&location=" + lat + "," + lon;
			String s = HttpUtil.get(url);
			JSONObject jsonObject = JSONObject.parseObject(s);
			if ("1".equals(jsonObject.getString("status"))) {
				return true;
			}
		}
		if (AddrParsePlatformConstant.GOOGLE_STREET_VIEW == addressParsePlatform) {
			//不做校验，返回true
			return true;
		}
		return false;
	}

	/**
	 * 获取某个特定GeoKey
	 *
	 * @return
	 */
	@ApiOperation(value = "获取某个特定GeoKey", notes = "根据客户端类型、地址解析平台获取某个特定GeoKey")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "geoKeySpecificDto", value = "获取特定GeoKey的请求参数", required = true, dataType = "GeoKeySpecificDto")
	})
	@PostMapping(value = "/getSpecificGeoKey")
	public JsonResult<List<GeoKey>> getSpecificGeoKey(@RequestBody GeoKeySpecificDto geoKeySpecificDto) {
		TokenUser user = getTokenUser();
		Assert.notNull(geoKeySpecificDto.getClientType(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKeySpecificDto.getParsePlatform(), DetailedErrorType.PARAM_IS_NULL);
		GeoKey geoKey = geoKeyService.getSpecificGeoKey(geoKeySpecificDto,user);
		List<GeoKey> geoKeys = new ArrayList<>();
		geoKeys.add(geoKey);
		return JsonResponseUtil.succ(geoKeys);
	}


	@ApiOperation(value = "上传地理围栏埋点日志", notes = "上传地理围栏埋点日志")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "data", value = "data数据", required = true, dataType = "String"),
	})
	@RequestMapping(value = "/uploadGeoKeyClientLog", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Void> uploadGeoKeyClientLog(String data, HttpServletRequest request) {
		List<GeoKeyClientLog> geoKeyClientLogs = new ArrayList<>();
		try {
			data = URLDecoder.decode(data, "UTF-8");
			geoKeyClientLogs = JSONObject.parseArray(data, GeoKeyClientLog.class);
			if (geoKeyClientLogs == null || geoKeyClientLogs.size() == 0) {
				LogUtil.warn("埋点日志为空，上传客户端为" + HttpClientUtil.getClientName(request));
				return JsonResponseUtil.succ();
			}
		} catch (UnsupportedEncodingException | JSONException e) {
			throw new BaseException(AbbreviatedErrorType.PARAM_ERROR);
		}
        //校验时间格式
		for (GeoKeyClientLog log : geoKeyClientLogs) {
			try {
				String clientTime = DateTimeUtil.DateTimeToString(DateTimeUtil.stringToDateTime(log.getClientTime()));
				log.setClientTime(clientTime);
			} catch (Exception e) {
				throw new BaseException(AbbreviatedErrorType.PARAM_ERROR);
			}
		}
		Integer logSize = geoKeyClientLogs.size();
		Integer section = 20;
		if (logSize > section) {
			Integer sectionCount = logSize / section;
			if (sectionCount * section < logSize) {
				sectionCount++;
			}
			int startIndex = 0;
			int endIndex = 0;
			List<GeoKeyClientLog> subLogs = new ArrayList<GeoKeyClientLog>(section);
			for (int i = 0; i < sectionCount; i++) {
				startIndex = i * section;
				endIndex = (i + 1) * section - 1;
				if (endIndex > (logSize - 1)) {
					endIndex = logSize - 1;
				}
				subLogs = geoKeyClientLogs.subList(startIndex, endIndex + 1);
				geoKeyService.insertGeoKeyClientLogs(subLogs);
			}
			return JsonResponseUtil.succ();
		}
		geoKeyService.insertGeoKeyClientLogs(geoKeyClientLogs);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("获取业务类型字典")
	@GetMapping("/getBusinessTypeDictionary")
	public JsonResult<List<Map<Integer, String>>> getBusinessTypeDictionary() {
		List<Map<Integer, String>> result = new ArrayList<>();
		for (GeoKeyUseTypeEnum value : GeoKeyUseTypeEnum.values()) {
			Map<Integer, String> map = new HashMap<>();
			map.put(value.getCode(), value.getBusinessName());
			result.add(map);
		}
		return JsonResponseUtil.succ(result);
	}


	/**
	 * Redis库存GeoKey同步数据库
	 *
	 * @return
	 */
	@ApiOperation("Redis库存GeoKey同步数据库")
	@GetMapping("/geoKeyLoading")
	public JsonResult<Void> geoKeyLoading() {
		TokenUser user = getTokenUser();
		/**管理员*/
		if (!RoleUtils.isSwdSuperAdmin(user.getRoleId())) {
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
		try {
			List<GeoKey> all = geoKeyService.getAll();
			for (GeoKey geoKey : all) {
				redisService.add(RedisConstant.GEG_KEY + geoKey.getGeoKeyId(), geoKey.getAmount().toString());
			}
			LogUtil.warn("---------加载GeoKey完毕，数量=" + all.size());
		} catch (Exception e) {
			LogUtil.warn("加载GeoKey失败");
		}
		return JsonResponseUtil.succ();
	}

	/**
	 * 定时任务手动触发接口
	 *
	 * @return
	 */
	@ApiOperation("Redis库存GeoKey同步数据库")
	@GetMapping("/resetGeoKeyByPeriodMaintain")
	public JsonResult<Void> resetGeoKeyByPeriodMaintain(@RequestParam Integer periodType) {
		geoKeyService.resetGeoKeyByPeriodMaintain(periodType);
		return JsonResponseUtil.succ();
	}


	@Override
	@ApiOperation("获取自定义GeoKey")
	@GetMapping("/getCustomGeoKey")
	public JsonResult<GeoKeyDto> getCustomGeoKey(@RequestParam("entId") Long entId,
												 @RequestParam("platformCode") Integer platformCode,
												 @RequestParam("addressParsePlatform") Integer addressParsePlatform) {
		GeoKey geoKey = geoKeyService.getCustomGeoKey(entId, platformCode, addressParsePlatform);
		return JsonResponseUtil.succ(GeoKeyConvertor.INSTANCE.toDto(geoKey));
	}
}