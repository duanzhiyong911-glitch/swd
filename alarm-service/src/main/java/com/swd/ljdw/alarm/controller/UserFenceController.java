package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.po.UserFence;

import com.swd.ljdw.alarm.service.CalibrateService;
import com.swd.ljdw.alarm.service.UserFenceService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 二押点
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "二押点")
@RestController
@RequestMapping("/userFence")
public class UserFenceController extends AbstractController{
	@Autowired
	private UserFenceService userFenceService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private UserService userService;

	/* 根据用户id查询 */
	@ApiOperation(value = "根据用户id查询二押点列表", notes = "根据用户id查询二押点列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "用户token", required = true, dataType = "String", paramType = "query"),
			@ApiImplicitParam(name = "mapType", value = "地图类型，可选值为1：百度地图；2：高德地图；3：谷歌地图，默认为百度地图", required = false, dataType = "int", paramType = "query")
	})
	@RequestMapping(value = "/getByUserId",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult getByCarId(String token, Integer mapType) {
		User userToken = getUser();

		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}

		List<UserFence> userFences=userFenceService.getByUserId(userToken.getUserId());

		/** 经纬度校准 */
		if (userFences != null) {
			for(UserFence userFence:userFences){
				calibrateService.calUserFence(userFence, MapConstant.MAP_ORI, mapType);
			}
		}

		return JsonResponseUtil.succ(userFences);
	}

	/* 添加 */
	@ApiOperation(value = "添加", notes = "添加")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "用户token", required = true, dataType = "String", paramType = "query"),
			@ApiImplicitParam(name = "userFence", value = "电子围栏信息", required = true, dataType = "UserFence", paramType = "body"),
			@ApiImplicitParam(name = "mapType", value = "地图类型，0：百度地图，1：高德地图", required = false, dataType = "Integer", paramType = "query")
	})
	@RequestMapping(value = "/add",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult add(String token, UserFence userFence, Integer mapType) {
		User userToken = getUser();
		/* 校验 */
		Assert.notNull(userFence.getUserFenceType(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(userFence.getType(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(userFence.getName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(userFence.getPoints(), DetailedErrorType.PARAM_IS_NULL);

		/** 体验用户判断 */
		userService.demoCheck(userToken.getUserId());

		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		if(userFence.getInOutSwitch()==null){
			userFence.setInOutSwitch(true);
		}
		if(userFence.getStopSwitch()==null){
			userFence.setStopSwitch(true);
		}
		if(userFence.getStop()==null){
			userFence.setStop(false);
		}

		if (userFence.getType() == 0) {
			Assert.notNull(userFence.getRadius(), DetailedErrorType.PARAM_IS_NULL);
		} else {
			userFence.setRadius(0);
		}
		
		userFence.setUserId(userToken.getUserId());
		
		/** 经纬度校准 */
		calibrateService.calUserFence(userFence, mapType, MapConstant.MAP_ORI);
		
		userFenceService.insertAndSyn(userFence);

		return JsonResponseUtil.succ();
	}

	/* 修改 */
	@ApiOperation(value = "修改电子围栏信息", notes = "修改电子围栏信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "用户token", required = true, dataTypeClass = String.class, paramType = "query"),
			@ApiImplicitParam(name = "userFence", value = "二押点参数", required = true, dataTypeClass = UserFence.class, paramType = "body"),
			@ApiImplicitParam(name = "mapType", value = "地图类型：1-百度地图，2-高德地图，3-谷歌地图", dataTypeClass = Integer.class, paramType = "query")
	})
	@RequestMapping(value = "/update",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult update(String token, UserFence userFence, Integer mapType) {
		User userToken = getUser();
		/* 校验 */
		Assert.notNull(userFence.getUserFenceId(), DetailedErrorType.PARAM_IS_NULL);

		/** 体验用户判断 */
		userService.demoCheck(userToken.getUserId());

		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		if(userFence.getInOutSwitch()==null){
			userFence.setInOutSwitch(true);
		}
		if(userFence.getStopSwitch()==null){
			userFence.setStopSwitch(true);
		}
		if(userFence.getStop()==null){
			userFence.setStop(false);
		}

		UserFence userFenceDB = userFenceService.getById(userFence.getUserFenceId());
		if(userFenceDB==null){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		if (userFence.getType() != null) {
			if (userFence.getType() == 0) {
				Assert.notNull(userFence.getRadius(), DetailedErrorType.PARAM_IS_NULL);
			} else {
				userFenceDB.setRadius(0);
			}
			userFenceDB.setType(userFence.getType());
		}
		if(userFence.getName()!=null){
			userFenceDB.setName(userFence.getName());
		}
		if(userFence.getUserFenceType()!=null){
			userFenceDB.setUserFenceType(userFence.getUserFenceType());
		}
		if(userFence.getPoints()!=null){
			/** 经纬度校准 */
			calibrateService.calUserFence(userFence, mapType, MapConstant.MAP_ORI);
			userFenceDB.setPoints(userFence.getPoints());
		}
		if(userFence.getInOutSwitch()!=null){
			userFenceDB.setInOutSwitch(userFence.getInOutSwitch());
		}
		if(userFence.getStopSwitch()!=null){
			userFenceDB.setStopSwitch(userFence.getStopSwitch());
		}
		if(userFence.getStop()!=null){
			userFenceDB.setStop(userFence.getStop());
		}

		userFenceService.updateAndSyn(userFenceDB);

		return JsonResponseUtil.succ();
	}

	/* 删除电子围栏 */
	@ApiOperation(value = "删除电子围栏", notes = "删除电子围栏")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "用户token", required = true, dataType = "String", paramType = "query"),
			@ApiImplicitParam(name = "userFenceId", value = "二押点id", required = true, dataType = "int", paramType = "query")
	})
	@RequestMapping(value = "/del",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult del(String token, Integer userFenceId) {
		User userToken = getUser();
		/* 校验 */
		Assert.notNull(userFenceId, DetailedErrorType.PARAM_IS_NULL);
		
		userFenceService.delAndSyn(userFenceId);

		return JsonResponseUtil.succ();
	}
	
	/* 根据车辆id分页查询 */
	@ApiOperation(value = "根据车辆id分页查询二押点列表", notes = "根据车辆id分页查询二押点列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "用户Token", dataType = "String", paramType = "query", required = true),
			@ApiImplicitParam(name = "rowCount", value = "每页记录数，默认20", dataType = "Integer", paramType = "query"),
			@ApiImplicitParam(name = "pageNO", value = "当前页码，默认1", dataType = "Integer", paramType = "query")
	})
	@RequestMapping(value = "/getByUserIdPage",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult getByCarIdPage(String token,Integer rowCount, Integer pageNO) {
		User userToken = getUser();

		if (rowCount == null) {
			rowCount = 20;
		}
		if (pageNO == null) {
			pageNO = 1;
		}

		List<UserFence> userFences = new ArrayList<UserFence>();

		/** 总数 */
		Integer count = userFenceService.queryByUserIdPageCount(userToken.getUserId());

		if (count > 0) {
			userFences.addAll(userFenceService.queryByUserIdPage(userToken.getUserId(), rowCount, pageNO));
		}

		JsonResult result = JsonResponseUtil.succ(userFences);
		result.setTotal(count);

		return result;
	}

}