package com.swd.ljdw.device.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteStructureService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.convertor.OpenApiCarGroupConvertor;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.StaticStatisticsDto;
import com.swd.ljdw.device.entity.pojo.StaticStatisticsVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarGroupDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarGroupVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarsDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorGroupVo;
import com.swd.ljdw.device.entity.pojo.structure.CarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.structure.VideoCarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.tree.TreeUser;
import com.swd.ljdw.device.entity.pojo.vo.StaticStatisticsNewVo;
import com.swd.ljdw.device.entity.pojo.vo.UserVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CustomConfigurationFieldDictService;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.StructureService;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.OutputUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 获取结构
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */

@Api(tags = "获取结构")
@Slf4j
@RestController
@RequestMapping(RemoteStructureService.PATH)
public class StructureController extends AbstractController implements RemoteStructureService {
	@Autowired
	private StructureService structureService;
	@Autowired
	private TreeRestructionService treeService;
	@Autowired
	private UserService userService;
	@Autowired
	private ExcelHeaderBuilderService excelHeaderBuilderService;
	@Autowired
	private AuthService authService;
	@Autowired
	private RemoteEmployeeService employeeService;
	@Autowired
	private CustomConfigurationFieldDictService customConfigurationFieldDictService;

	@Value("${spring.profiles.active}")
	private String active;

	/* 根据用户id查询子用户 */
	@ApiOperation(value = "查询用户下级组织架构")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = true, dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "dataType", value = "数据类型（1: 视频设备，2: 车辆，3:组织架构）", required = true, dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "self", value = "是否包含目标用户本身", required = false, dataType = "Boolean", dataTypeClass = Boolean.class, defaultValue = "false")
	})
	@RequestMapping(value = "/getChildStruc", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult getChildStruc(Long targetUserId, Integer dataType, Boolean self) {
		TokenUser userToken = getTokenUser();
		/** 兼容网页监控 */
		if (dataType != null && targetUserId != null && self != null && self) {
			self = true;
		} else {
			self = false;
		}
		if (dataType == null) {
			dataType = 0;
		}
		List<TreeUser> treeUsers = new ArrayList<TreeUser>();
		// 用户类型是车辆用户或者定制化注册用户则构建 treeUser （定制化注册用户兼容 2023年8月31日）
		if (userToken.getUserType().equals(UserConstant.ACCOUNT_CAR) || userToken.getUserType().equals(UserConstant.ACCOUNT_CUSTOMIZED_USER)) {
			TreeUser treeUser = new TreeUser();
			treeUser.setUserId(userToken.getUserId());
			treeUser.setUserType(userToken.getUserType());
			treeUser.setParentId(0L);
			treeUser.setName(userToken.getUserName());
			treeUser.setTotalNum(1);
			treeUser.setUnderNum(1);
			treeUser.setHasChild(false);
			treeUsers.add(treeUser);
		} else {
			treeUsers = structureService.getChildStruc(userToken.getUserId(),targetUserId, dataType, self);
		}

		return JsonResponseUtil.succ(treeUsers);
	}


	/* 根据用户id查询子过期用户 */
	@ApiOperation("根据用户id查询子过期用户")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "不传默认查当前用户", required = false, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "expireMaxDay", value = "0已过期 7即将过期 30即将过期", required = false, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "dataType", value = "0用户过期 1平台过期 2服务过期", required = false, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "self", value = "是否包括目标数据默认是false", required = false, dataType = "Boolean", dataTypeClass = Boolean.class)
	})
	@RequestMapping(value = "/getPastDueChildStruc", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getPastDueChildStruc(Long targetUserId,Integer expireMaxDay, Integer dataType, Boolean self) {
		User userToken = getUser();
		/** 兼容网页监控 */
		if (dataType != null && targetUserId != null && self != null && self) {
			self = true;
		} else {
			self = false;
		}
		if (dataType == null) {
			dataType = 0;
		}
		List<TreeUser> treeUsers = new ArrayList<TreeUser>();
		if (userToken.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
			TreeUser treeUser = new TreeUser();
			treeUser.setUserId(userToken.getUserId());
			treeUser.setUserType(userToken.getUserType());
			treeUser.setParentId(userToken.getParentId());
			treeUser.setName(userToken.getName());
			treeUser.setTotalNum(1);
			treeUser.setUnderNum(1);
			treeUser.setHasChild(false);
			treeUsers.add(treeUser);
		} else {
			treeUsers = structureService.getPastDueChildStruc(userToken.getUserId(), targetUserId,expireMaxDay, dataType, self);
		}
		return JsonResponseUtil.succ(treeUsers);
	}

	/* 根据用户id查询直属车辆 */
	@ApiOperation("获取车辆分组结构")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "展开用户id（默认当前用户）", required = false, dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "format", value = "是否格式化数据", required = false, dataType = "Boolean", dataTypeClass = Boolean.class)
	})
	@RequestMapping(value = "/getCarGroup", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getCarGroup(@RequestParam(required = false) Long targetEntId, @RequestParam(required = false, defaultValue = "false") Boolean format) {
		JsonResult result = null;
		TokenUser userToken = getTokenUser();
		if (targetEntId == null) {
			targetEntId = userToken.getEntId();
		}
		TreeCarGroup treeCarGroup = structureService.getCarGroup(userToken.getUserType(), userToken.getUserId(), targetEntId);
		/** 是否格式化数据 */
		if (format) {
			Map<Long, List<TreeCar>> groupCarMap = new HashMap<>();
			if (!treeCarGroup.getCars().isEmpty()) {
				/** 默认分组 */
				treeCarGroup.getGroups().add(new CarGroupDto(0L, targetEntId, null, null,0));
				if (!treeCarGroup.getGroups().isEmpty()) {
					for (CarGroupDto carGroup : treeCarGroup.getGroups()) {
						groupCarMap.put(carGroup.getCarGroupId(), new ArrayList<TreeCar>());
					}
				}
				for (TreeCar treeCar : treeCarGroup.getCars()) {
					if (treeCar.getCarGroupId() == null) {
						groupCarMap.get(0L).add(treeCar);
					} else {
						groupCarMap.get(treeCar.getCarGroupId()).add(treeCar);
					}
				}
			}
			for (CarGroupDto carGroup : treeCarGroup.getGroups()) {
				carGroup.setCars(groupCarMap.get(carGroup.getCarGroupId()));
			}
			result = JsonResponseUtil.succ(treeCarGroup.getGroups());
		} else {
			result = JsonResponseUtil.succ(treeCarGroup);
		}
		return result;
	}
	
	@Override
	public JsonResult getCarGroupFeign(@RequestParam(required = false) Long targetUserId, @RequestParam(required = false, defaultValue = "false") Boolean format) {
		// 客户传过来的targetUserId是登录时候返回的userId，也就是employeeId，需要转化成entId
		if (targetUserId != null) {
			JsonResult<RemoteEmployeeBriefInfoDto> employee = employeeService.getEmployee(targetUserId);
			Assert.notNull(employee, ErrorTranslateCode.USER_NO_EXIST);
			Assert.notNull(employee.getData(), ErrorTranslateCode.USER_NO_EXIST);
			targetUserId = employee.getData().getEntId();
		}
		JsonResult result = getCarGroup(targetUserId, format);
		JsonResult remoteResult = JsonResponseUtil.succ();
		if (result == null || result.getData() == null) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		Object data = result.getData();
		try {
			if (format && data instanceof List) {
				remoteResult.setData(OpenApiCarGroupConvertor.INSTANCE.carGroupListToRemote((List<CarGroupDto>) data));
			} else if (data instanceof TreeCarGroup) {
				remoteResult.setData(OpenApiCarGroupConvertor.INSTANCE.treeCarGroupToRemote((TreeCarGroup) data));
			}
		} catch (Exception e) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		return remoteResult;
	}

	@Override
	public JsonResult<List<User>> getParentUserTree( Long entId,Long targetEntId) {
		List<UserDto> parentUserTree = structureService.getParentUserTree(entId, targetEntId);
		return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(parentUserTree, User.class));
	}

	@Override
	public JsonResult<List<RemoteMonitorCarGroupVo>> getMonitorCarGroupsFeign(@RequestBody RemoteMonitorCarGroupDto monitorCarGroupDto) {
		TokenUser tokenUser = getTokenUser();
		List<MonitorCarGroupVo> monitorCarGroupVoList =
				structureService.getMonitorCarGroupsV2(BeanUtil.copyToEntity(monitorCarGroupDto, MonitorCarGroupDto.class), tokenUser);
		// 体验账号显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(monitorCarGroupVoList)) {
			monitorCarGroupVoList.forEach(monitorGroupVo -> {
				structureService.fixCarGroupVoListCount(monitorGroupVo);
			});
		}
		return JsonResponseUtil.succ(BeanUtil.copyToList(monitorCarGroupVoList, RemoteMonitorCarGroupVo.class));
	}

	@Override
	@ApiOperation(value = "获取车辆分组结构和最后状态")
	@RequestMapping(value = "/getCarGroupAndStatus",produces = "application/json;charset=UTF-8",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatus(@RequestBody RemoteGetCarGroupReqDto reqDto) {
		TokenUser userToken = getTokenUser();
		ObjectDto objectDto = UserUtils.getObjectDto(userToken);
		if (Objects.isNull(reqDto.getOrderType()) || Objects.isNull(reqDto.getObjectId())){
			reqDto.setObjectType(objectDto.getObjectType());
			reqDto.setObjectId(objectDto.getObjectId());
		}
		Long targetEntId = reqDto.getTargetEntId();
		Integer mapType = reqDto.getMapType();
		Boolean statusFlag = reqDto.getStatusFlag();
		reqDto.setTargetEntId(targetEntId == null?userToken.getEntId():reqDto.getTargetEntId());
		reqDto.setMapType(mapType == null?MapConstant.MAP_BAIDU:reqDto.getMapType());
		reqDto.setStatusFlag(statusFlag == null?true:reqDto.getStatusFlag());
		List<CarGroupDto> carGroupAndStatus = structureService.getCarGroupAndStatus(userToken.getUserType(), userToken.getUserId(), reqDto, userToken.getLang());
		return JsonResponseUtil.succ(BeanUtil.copyToList(carGroupAndStatus, RemoteGetCarGroupResDto.class));
	}


	/**
	 * 根据用户id查询直属车辆 和状态 (多分组模式+展示下级模式)
	 * <br/> 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高
	 * @see CarGroupStructBo
	 * @author saiuna
	 * @Date: 2021/3/8  10:46
	 */
	@ApiOperation("根据用户id查询直属车辆和状态（多分组模式+展示下级模式）")
	@ApiImplicitParam(name = "CarGroupStructBo", value = "车辆查询参数", required = true, dataType = "CarGroupStructBo", dataTypeClass = CarGroupStructBo.class)
	@PostMapping("/queryCarsStatusByUser")
	public JsonResult<List<CarGroupDto>> queryCarsStatusByUser(@RequestBody CarGroupStructBo carGroupStruct) {
		TokenUser tokenUser = getTokenUser();
		if (Objects.isNull(carGroupStruct.getMapType())){
			carGroupStruct.setMapType(MapConstant.MAP_BAIDU);
		}
		if (Objects.isNull(carGroupStruct.getOrderType())){
			carGroupStruct.setObjectType(0);
		}
		if (Objects.isNull(carGroupStruct.getStatusFlag())){
			carGroupStruct.setStatusFlag(true);
		}
		List<CarGroupDto> list = structureService.queryCarGroupAndStatus(carGroupStruct, tokenUser);
		// 体验账号显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(list)) {
			list.forEach(carGroup -> {
				structureService.fixCarGroupVoListData(carGroup.getCars());
				carGroup.setOnlineCount((carGroup.getCars().size() - 1) - (carGroup.getCars().size() - 1) / 7);
				carGroup.setOfflineCount((carGroup.getCars().size() - 1) / 7);
			});
		}
		return JsonResponseUtil.succ(list);
	}

	/**
	 * 根据用户id查询直属车辆 和状态 (多分组模式+展示下级模式)
	 * 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高
	 * 页面监控定时获取，用JSONP方式传输
	 */
	@ApiOperation("根据用户id查询直属车辆 和状态 (多分组模式+展示下级模式)\n" +
			"\t 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高\n" +
			"\t 页面监控定时获取，用JSONP方式传输")
	@ApiImplicitParam(name = "carGroupStruct", value = "CarGroupStructBo", dataType = "CarGroupStructBo", dataTypeClass = CarGroupStructBo.class)
	@GetMapping(value = "/queryCarsStatusByUserJsonp")
	public void queryCarsStatusByUserJsonp(CarGroupStructBo carGroupStruct, HttpServletRequest request, HttpServletResponse response) {
		TokenUser tokenUser = getTokenUser();
		List<Integer> groupIds = new ArrayList<>();
		if(StringUtil.isNotEmpty(carGroupStruct.getCarGroupIds())){
			groupIds.addAll(StringUtil.getIntegerList(carGroupStruct.getCarGroupIds()));
			carGroupStruct.setGroupIds(groupIds);
		}
		List<CarGroupDto> list = structureService.queryCarGroupAndStatus(carGroupStruct, tokenUser);
		// 体验账号显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(list)) {
			list.forEach(carGroup -> {
				structureService.fixCarGroupVoListData(carGroup.getCars());
				carGroup.setOnlineCount((carGroup.getCars().size() - 1) - (carGroup.getCars().size() - 1) / 7);
				carGroup.setOfflineCount((carGroup.getCars().size() - 1) / 7);
			});
		}
		OutputUtil.renderText(request, response, JsonResponseUtil.succ(list));
	}

	/**
	 * 根据用户id查询直属视频设备车辆 和状态 (多分组模式+展示下级模式)
	 * <br/> 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高
	 * @see CarGroupStructBo
	 * @author saiuna
	 * @Date: 2021/3/8  10:46
	 */
	@ApiOperation("根据用户id查询直属视频设备车辆 和状态 (多分组模式+展示下级模式) 已过时")
	@ApiImplicitParam(name = "VideoCarGroupStructBo", value = "视频设备查询参数", required = true, dataType = "VideoCarGroupStructBo", dataTypeClass = VideoCarGroupStructBo.class)
	@PostMapping("/queryVideoCarsStatusByUser")
	public JsonResult<List<CarGroupDto>> queryVideoCarsStatusByUser(@RequestBody VideoCarGroupStructBo req) {
		TokenUser tokenUser = getTokenUser();
		List<CarGroupDto> list = structureService.queryVideoCarGroupAndStatus(req, tokenUser);
		structureService.fillCarGroupDtoUserVideoDataUsage(list);
		// 体验账号视频设备展示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(list)) {
			list.forEach(carGroup -> {
				structureService.fixCarGroupVoListData(carGroup.getCars());
				carGroup.setOnlineCount((carGroup.getCars().size() - 1) - (carGroup.getCars().size() - 1) / 7);
				carGroup.setOfflineCount((carGroup.getCars().size() - 1) / 7);
			});
		}
		return JsonResponseUtil.succ(list);
	}

	/**
	 * 根据用户id查询直属视频设备车辆 和状态 (多分组模式+展示下级模式)
	 * 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高
	 * 页面监控定时获取，用JSONP方式传输
	 */
	@ApiOperation(value = "根据用户id查询直属视频设备车辆和状态 已过时", notes = "获取下级模式：可查询数限制为800，其中subFlag优先级最高")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "videoCarGroupStructBo", value = "请求参数", required = true, dataType = "VideoCarGroupStructBo", dataTypeClass = VideoCarGroupStructBo.class)
	})
	@GetMapping(value = "/queryVideoCarsStatusByUserJsonp")
	public void queryVideoCarsStatusByUserJsonp(VideoCarGroupStructBo req, HttpServletRequest request, HttpServletResponse response) {
		TokenUser tokenUser = getTokenUser();
		List<Long> groupIds = new ArrayList<>();
		if(StringUtil.isNotEmpty(req.getCarGroupIds())){
			groupIds.addAll(StringUtil.getLongList(req.getCarGroupIds()));
			req.setGroupIds(groupIds);
		}
		List<CarGroupDto> list = structureService.queryVideoCarGroupAndStatus(req, tokenUser);
		// 体验账号视频设备展示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(list)) {
			list.forEach(carGroup -> {
				structureService.fixCarGroupVoListData(carGroup.getCars());
				carGroup.setOnlineCount((carGroup.getCars().size() - 1) - (carGroup.getCars().size() - 1) / 7);
				carGroup.setOfflineCount((carGroup.getCars().size() - 1) / 7);
			});
		}
		OutputUtil.renderText(request, response, JsonResponseUtil.succ(list));
	}

	/*根据用户id查询直属车辆和状态新接口*/
	// 后续废弃 20220111
	@ApiOperation("获取车辆的所有消息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户id（默认自身）", dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "groupId", value = "分组id（不传为默认分组）", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "orderType", value = "排序类型", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "statusFlag", value = "状态标记", dataType = "Boolean", dataTypeClass = Boolean.class)
	})
	@RequestMapping(value = "/getCarAllMessage", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult<List<CarGroupDto>> getCarAllMessage(Long targetUserId,
									   @RequestParam(defaultValue = "0", required = false) Integer groupId,
									   @RequestParam(defaultValue = "1", required = false) Integer mapType,
									   @RequestParam(defaultValue = "0", required = false) Integer orderType,
									   @RequestParam(defaultValue = "true", required = false) Boolean statusFlag) {
		TokenUser userToken = getTokenUser();
		CarGroupStructBo carGroupStruct = new CarGroupStructBo();
		carGroupStruct.setGroupIds(Arrays.asList(groupId));
		if (targetUserId == null) {
			targetUserId = userToken.getUserId();
		}
		carGroupStruct.setTargetUserId(targetUserId);
		carGroupStruct.setMapType(mapType);
		carGroupStruct.setOrderType(orderType);
		carGroupStruct.setStatusFlag(statusFlag);
		return JsonResponseUtil.succ(structureService.queryCarGroupAndStatus(carGroupStruct, userToken));
	}

	@ApiOperation(value = "根据用户id和分组id查询直属车辆和状态", produces = "application/json;charset=UTF-8")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户ID", dataType = "Long", paramType = "query", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "groupId", value = "分组ID", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型，默认百度", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getTreeCarByGroupId",produces = "application/json;charset=UTF-8",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<TreeCar>> getTreeCarByGroupId(Long targetUserId,
														 @RequestParam(defaultValue = "0", required = false) Long groupId,
														 @RequestParam(defaultValue = "1", required = false) Integer mapType) {
		TokenUser userToken = getTokenUser();
		if(targetUserId==null){
			targetUserId=userToken.getUserId();
		}
		return JsonResponseUtil.succ(structureService.getTreeCarByGroupId(userToken.getUserType(),targetUserId, groupId, mapType));
	}

	@ApiOperation(value = "查询用户父节点数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户ID", required = true, dataType = "Long", dataTypeClass = Long.class)
	})
	@RequestMapping(value = "/getParentUserTree",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult getParentUserTree(Long targetUserId) {
		User userToken = getUser();
		Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(structureService.getParentUserTree(userToken.getUserId(), targetUserId));
	}

	/**根据用户id查询直属车辆 和状态*/
	@ApiOperation(value = "根据用户id和分组id查询直属车辆和状态", notes = "根据用户id和分组id查询直属车辆和状态")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户id", dataType = "Long", paramType = "query", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "groupId", value = "分组id", dataType = "Integer", paramType = "query", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型，默认百度", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "statusFlag", value = "是否需要车辆及状态信息",dataType = "Boolean", paramType = "query", dataTypeClass = Boolean.class),
			@ApiImplicitParam(name = "status", value = "车辆状态", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "当前页码", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "rowCount", value = "每页显示的记录数", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getCarGroupAndStatusNews",produces = "application/json;charset=UTF-8",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getCarGroupAndStatusNews(Long targetUserId,
											   @RequestParam(required = false, defaultValue = "0") Long groupId,
											   @RequestParam(required = false, defaultValue = "1") Integer mapType,
											   @RequestParam(required = false, defaultValue = "true") Boolean statusFlag, Integer status,
											   @RequestParam(required = false,defaultValue = "1") Integer pageNO,
											   @RequestParam(required = false,defaultValue = "40") Integer rowCount) {
		TokenUser userToken = getTokenUser();
		if (targetUserId == null) {
			targetUserId = userToken.getUserId();
		}
		return JsonResponseUtil.succ(
				structureService.getCarGroupAndStatusNews(
						userToken.getUserType(), userToken.getUserId(),
						targetUserId, groupId, mapType, statusFlag,status,pageNO,rowCount)
		);
	}

	@Deprecated
	@ApiOperation(value = "静止统计-废弃接口")
	@RequestMapping(value = "/getStaticStatistics-Deprecated",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<List<StaticStatisticsVo>> getStaticStatisticsDeprecated(StaticStatisticsDto reqDto) throws Exception {
		//获取用户
		TokenUser user = getTokenUser();
		Assert.notNull(user, DetailedErrorType.PARAM_IS_NULL);
		if(!UserUtils.singleDevice(user) && reqDto.getEntId()==0){
			reqDto.setEntId(user.getEntId());
		}
		if (Objects.nonNull(reqDto.getTimeInterval())){
			reqDto.setTime(reqDto.getTimeInterval());
		}
		Assert.notNull(reqDto.getTime(), DetailedErrorType.PARAM_IS_NULL);
		return structureService.getStaticCarTimeList(reqDto,user.getLang());
	}

	@ApiOperation(value = "静止统计")
	@RequestMapping(value = "/getStaticStatistics",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<List<StaticStatisticsNewVo>> getStaticStatistics(StaticStatisticsDto reqDto) throws Exception {
		//获取用户
		TokenUser user = getTokenUser();
		setUserPerfence(user);
		Assert.notNull(user, DetailedErrorType.PARAM_IS_NULL);
		if(!UserUtils.singleDevice(user)&&reqDto.getEntId()==0){
			reqDto.setEntId(user.getEntId());
		}else if(UserUtils.singleDevice(user)){
			reqDto.setEntId(user.getUserId());
		}
		if (Objects.nonNull(reqDto.getTimeInterval())){
			reqDto.setTime(reqDto.getTimeInterval());
		}
		Assert.notNull(reqDto.getTime(), DetailedErrorType.PARAM_IS_NULL);
		return structureService.getStaticCarTimeListV2(reqDto,user.getLang(),false);
	}
	@Deprecated
	@ApiOperation(value = "静止统计报表导出-废弃接口")
	@RequestMapping(value = "/getStaticStatisticsExport-Deprecated",method = {RequestMethod.POST})
	@CommonRepeatRequestChecker
	public void getStaticStatisticsExportDeprecated(@RequestBody StaticStatisticsDto statisticsDto, HttpServletResponse response) throws Exception {
		//获取用户
		TokenUser user = getTokenUser();
		setUserPerfence(user);
		Assert.notNull(user, DetailedErrorType.PARAM_IS_NULL);
		if(statisticsDto.getEntId()==0){
			statisticsDto.setEntId(user.getEntId());
		}
		statisticsDto.setExportFlag(1);
		JsonResult<List<StaticStatisticsVo>> jsonResult = structureService.getStaticCarTimeList(statisticsDto,user.getLang());
		String mileageStaTableHeaders = excelHeaderBuilderService.getStaticStatisticsHeaders(user);
		List<StaticStatisticsVo> statisticsVoList = jsonResult.getData();
		/*导出标题,国际化*/
		List<List<String>> result = new ArrayList<>();
		int no = 1;
		for (StaticStatisticsVo statisticsVo : statisticsVoList){
			List<String> items = new ArrayList<>();
			items.add(String.valueOf(no++));
			items.add(statisticsVo.getMachineName());
			items.add(statisticsVo.getImei());
			items.add(statisticsVo.getParentName());
			items.add(DateTimeUtil.convertUtc0ToLocalTime(statisticsVo.getStaticStartTime(), user.getTimeZone(), user.getTimeScale()));
			items.add(statisticsVo.getStaticDuration());
			if(user.getLang().contains("CN") || user.getLang().contains("cn")){//国内
				items.add(PlatformConstant.interiorURL+PlatformConstant.latStr+statisticsVo.getLat()+"&"+PlatformConstant.lngStr+statisticsVo.getLon());
			}else{
				items.add(PlatformConstant.foreignURL+statisticsVo.getLat()+","+statisticsVo.getLon());
			}
			result.add(items);
		}
		if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response,mileageStaTableHeaders,DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	@ApiOperation(value = "静止统计报表导出")
	@RequestMapping(value = "/getStaticStatisticsExport",method = {RequestMethod.POST})
	@CommonRepeatRequestChecker
	public void getStaticStatisticsExportV2(@RequestBody StaticStatisticsDto reqDto, HttpServletResponse response) throws Exception {
		//获取用户
		TokenUser user = getTokenUser();
		setUserPerfence(user);
		if(!UserUtils.singleDevice(user)&&reqDto.getEntId()==0){
			reqDto.setEntId(user.getEntId());
		}else if(UserUtils.singleDevice(user)){
			reqDto.setEntId(user.getUserId());
		}
		Assert.notNull(user, DetailedErrorType.PARAM_IS_NULL);
		structureService.getStaticStatisticsExportV2(response,reqDto,user);
	}

	@ApiOperation(value = "定位监控-查询车辆分组和分组数量")
	@PostMapping(value = "/v2/getMonitorCarGroups")
	public JsonResult<List<MonitorCarGroupVo>> getMonitorCarGroups(@RequestBody MonitorCarGroupDto monitorCarGroupDto) {
		TokenUser tokenUser = getTokenUser();
		List<MonitorCarGroupVo> monitorCarGroupVoList = structureService.getMonitorCarGroupsV2(monitorCarGroupDto, tokenUser);
		// 体验账号显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(monitorCarGroupVoList)) {
			monitorCarGroupVoList.forEach(monitorGroupVo -> {
				structureService.fixCarGroupVoListCount(monitorGroupVo);
			});
		}
		return JsonResponseUtil.succ(monitorCarGroupVoList);
	}

	@ApiOperation(value = "定位监控-根据设备分组id查询分组下的设备信息")
	@PostMapping(value = "/v2/getMonitorCars")
	@Override
	public JsonResult<List<RemoteMonitorGroupVo>> getMonitorCars(@RequestBody RemoteMonitorCarsDto monitorCarsDto,
																 @RequestHeader(value = "clientType", required = false) String clientType,
																 @RequestHeader(value = "appVersion", required = false) String appVersion) {
		TokenUser tokenUser = getTokenUser();
		String lang = tokenUser.getLang();
		List<MonitorGroupVo> monitorGroupVoList = structureService.getMonitorCars(BeanUtil.copyToEntity(monitorCarsDto, MonitorCarsDto.class), tokenUser);
		structureService.fillUserVideoDataUsage(monitorGroupVoList);
		if (customConfigurationFieldDictService.checkFillCustomInfoList(clientType, appVersion)) {
			customConfigurationFieldDictService.fillCustomInfoList(monitorGroupVoList, lang, clientType);
		}
		// 体验账号需显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && CollectionUtil.isNotEmpty(monitorGroupVoList)) {
			monitorGroupVoList.forEach(monitorGroupVo -> structureService.fixGroupVoListData(monitorGroupVo.getMonitorCarsVoList()));
		}
		return JsonResponseUtil.succ(BeanUtil.copyToList(monitorGroupVoList, RemoteMonitorGroupVo.class));
	}


	@ApiOperation(value = "定位监控-根据设备分组id查询分组下的设备信息")
	@PostMapping(value = "/v2/getMonitorCarsByObjectType")
	@Override
	public JsonResult<List<RemoteMonitorGroupVo>> getMonitorCarsByObjectType(@RequestBody RemotGetCarsByObjectTypeReq req) {
		TokenUser tokenUser = getTokenUser();
		if (!userService.isAdmin(tokenUser.getUserId())){
			if(!EnterpriseEnum.GOVERNMENT_OR_ENTERPRISE.getEntType().equals(tokenUser.getEntType())){
				return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
			}
		}
		List<MonitorGroupVo> monitorGroupVoList = structureService.getMonitorCarsByObjectType(req, tokenUser);
		return JsonResponseUtil.succ(BeanUtil.copyToList(monitorGroupVoList, RemoteMonitorGroupVo.class));
	}

	/**
	 * 根据组织/部门查询直属车辆 和状态 (多分组模式+展示下级模式)
	 * <br/> 获取下级模式： 可查询数限制为800 ，其中subFlag 优先级最高
	 * @see CarGroupStructBo
	 * @author saiuna
	 * @Date: 2021/3/8  10:46
	 */
	@ApiOperation("根据组织/部门查询直属车辆和状态（多分组模式+展示下级模式）")
	@ApiImplicitParam(name = "CarGroupStructBo", value = "车辆查询参数", required = true, dataType = "CarGroupStructBo", dataTypeClass = CarGroupStructBo.class)
	@PostMapping("/queryCarsStatusByObjectId")
	public JsonResult<List<CarGroupDto>> queryCarsStatusByObjectId(@RequestBody CarGroupStructBo reqBo) {
		TokenUser tokenUser = getTokenUser();
		if (Objects.isNull(reqBo.getObjectId())||Objects.isNull(reqBo.getObjectType())){
			ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
			reqBo.setObjectId(objectDto.getObjectId());
			reqBo.setObjectType(objectDto.getObjectType());
		}
		return JsonResponseUtil.succ(structureService.queryCarsStatusByObjectId(reqBo, tokenUser));
	}

	@Override
	@ApiOperation(value = "获取车辆分组结构和最后状态")
	@RequestMapping(value = "v2/getCarGroupAndStatusV2",produces = "application/json;charset=UTF-8",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatusV2(@RequestBody RemoteGetCarGroupReqDto reqDto) {
		List<CarGroupDto> carGroupAndStatus = structureService.doGetCarGroupAndStatusV2(reqDto);
		return JsonResponseUtil.succ(BeanUtil.copyToList(carGroupAndStatus, RemoteGetCarGroupResDto.class));
	}


	@ApiOperation(value = "定位监控-根据设备ID查询设备信息以及状态")
	@GetMapping(value = "/v2/getMonitorCar")
	public JsonResult<RemoteMonitorCarsVo> getMonitorCar(@RequestParam Long carId, @RequestParam(required = false,defaultValue ="0") Integer isQueryDeviceImage,
			@RequestHeader(value = "clienttype", required = false) String clientType) {
		TokenUser tokenUser = getTokenUser();
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		authService.checkDeviceAuth(tokenUser, carId);
		RemoteMonitorCarsVo monitorCar = structureService.getMonitorCar(carId, tokenUser, isQueryDeviceImage);
		if (StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType)) {
			customConfigurationFieldDictService.fillSingleCarCustomInfo(monitorCar, tokenUser.getLang());
		}
		return JsonResponseUtil.succ(monitorCar);
	}

	@Override
	@ApiOperation(value = "定位监控-根据设备ID查询设备信息以及状态")
	@PostMapping(value = "/getCarStatusCount")
	public JsonResult<RemoteUserVo> getCarStatusCount(@RequestBody RemoteCarStatusCountReqDto reqDto) {
		try {
			UserVo carStatusCount = structureService.getCarStatusCount(reqDto.getUser(), reqDto.getIncludeSubFlag(), reqDto.getTargetUserId());
			return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyProperties(carStatusCount, RemoteUserVo.class));
		} catch (BaseException e){
			log.error("getCarStatusCount error, RemoteCarStatusCountReqDto:{}", JSON.toJSONString(reqDto), e);
			return JsonResponseUtil.fail(e.getErrorCode(), e.getTransCode(), e.getMessage(), null, null);
		} catch (Exception e){
			log.error("getCarStatusCount error, RemoteCarStatusCountReqDto:{}", JSON.toJSONString(reqDto), e);
			return JsonResponseUtil.fail(SourceErrorType.SERVICE);
		}
	}

	@Override
	@PostMapping("/queryCarsStatusByUserFeign")
	public JsonResult<List<com.swd.ljdw.api.pojo.device.api.CarGroupDto>> queryCarsStatusByUserFeign(@RequestBody com.swd.ljdw.api.pojo.general.CarGroupStructBo carGroupStruct) {
		CarGroupStructBo carGroupStructBo = BeanUtil.copyToEntity(carGroupStruct, CarGroupStructBo.class);
		TokenUser tokenUser = getTokenUser();
		List<CarGroupDto> list = structureService.queryCarGroupAndStatus(carGroupStructBo, tokenUser);
		// 体验账号显示固定数据
		if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(list)) {
			list.forEach(carGroup -> {
				structureService.fixCarGroupVoListData(carGroup.getCars());
				carGroup.setOnlineCount((carGroup.getCars().size() - 1) - (carGroup.getCars().size() - 1) / 7);
				carGroup.setOfflineCount((carGroup.getCars().size() - 1) / 7);
			});
		}
		return JsonResponseUtil.succ(BeanUtil.copyToList(list,com.swd.ljdw.api.pojo.device.api.CarGroupDto.class));
	}


}

