package com.swd.ljdw.device.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.swd.ljdw.api.feign.device.RemoteSearchService;
import com.swd.ljdw.api.pojo.device.RemoteInvalidInfoResDto;
import com.swd.ljdw.api.pojo.device.RemoteSearchCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteTreeCar;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.SalePreCheckEnum;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.SearchForAllocationByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForChangeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForRefillByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForUpgradeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.pojo.CarStatusGroup;
import com.swd.ljdw.device.entity.pojo.SalePreCheckReq;
import com.swd.ljdw.device.entity.pojo.query.CarReq;
import com.swd.ljdw.device.entity.pojo.query.CarSearchReq;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.vo.MixInfoVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.SearchService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.ImeiUtil;
import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 搜索
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "搜索")
@RestController
@RequestMapping(RemoteSearchService.PATH)
public class SearchController extends AbstractController implements RemoteSearchService {
	@Autowired
	private SearchService searchService;
	@Autowired
	private CarService carService;
	@Autowired
	private CarStatusService carStatusService;
	@Autowired
	private UserService userService;
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private LanguageTransService languageTransService;

	/* 根据用户id查询子用户 */
	@ApiOperation(value = "根据用户id查询子用户", notes = "根据用户id查询子用户")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户id", dataType = "Long", paramType = "query", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "recursion", value = "是否递归查询",  dataType = "Boolean", paramType = "query", dataTypeClass = Boolean.class),
			@ApiImplicitParam(name = "name", value = "查询条件", dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "ByName",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult searchByName(Long targetUserId, @RequestParam(defaultValue = "false", required = false) Boolean recursion, String name) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
		TreeCarGroup treeCarGroup = searchService.searchByNameOrCarNOOrImei(userToken.getUserId(), targetUserId, recursion, name);
		return JsonResponseUtil.succ(treeCarGroup);
	}

	/* 搜索返回最后状态数据 */
	@ApiOperation("搜索返回最后状态数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户ID",dataType = "Long", paramType = "query", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "recursion", value = "是否递归查询子节点", dataType = "Boolean", paramType = "query", dataTypeClass = Boolean.class),
			@ApiImplicitParam(name = "name", value = "搜索条件", dataType = "String", paramType = "query", dataTypeClass = String.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/searchByNameWithStatus",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<TreeCarGroup> searchByNameWithStatus(Long targetUserId,@RequestParam(defaultValue = "false", required = false) Boolean recursion,
														   String name,@RequestParam(defaultValue = "1", required = false) Integer mapType) {
		TokenUser tokenUser = getTokenUser();
		/* 校验 */
		Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
		TreeCarGroup treeCarGroup = searchService.searchByNameOrCarNOOrImei(tokenUser.getUserId(), targetUserId, recursion, name);
		/** 查询车辆状态 */
		if (treeCarGroup.getCars().size() > 0) {
			treeCarGroup.setCarStatus(new ArrayList<>());
			List<Long> carIds = new ArrayList<Long>();
			for (TreeCar car : treeCarGroup.getCars()) {
				carIds.add(car.getCarId());
			}
			treeCarGroup.getCarStatus().addAll(carStatusService.getCarStatus(tokenUser, carIds, mapType));
		}
		return JsonResponseUtil.succ(treeCarGroup);
	}

	/**
	 * 按状态查询
	 *
	 * @see com.swd.ljdw.device.controller.fleet.FleetSearchController#searchCarWithStatus(RemoteSearchCarReqDto)
	 * @param reqDto
	 * @return
	 */
	@Override
	@ApiOperation(value = "按状态查询")
	@RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<RemoteTreeCar>> searchCarWithStatus(@Validated RemoteSearchCarReqDto reqDto) {
		TokenUser userToken = getTokenUser();
		Boolean recursion = reqDto.getRecursion();
		String name = reqDto.getName();
		Integer mapType = reqDto.getMapType();
		recursion = recursion == null?false:recursion;
		Long entId = reqDto.getEntId();
		mapType = mapType == null?MapConstant.MAP_BAIDU:mapType;
		List<TreeCar> treeCars=searchService.searchCars(userToken, recursion, name, mapType, entId);
		List<RemoteTreeCar> remoteTreeCars = BeanUtil.copyToList(treeCars, RemoteTreeCar.class);
		for (int i = 0; i < remoteTreeCars.size(); i++) {
			RemoteTreeCar remoteTreeCar = remoteTreeCars.get(i);
			TreeCar treeCar = treeCars.get(i);
			com.swd.ljdw.api.pojo.device.CarStatusDto carStatusDto = BeanUtil.copyToEntity(treeCar.getCarStatus(), com.swd.ljdw.api.pojo.device.CarStatusDto.class);
			remoteTreeCar.setCarStatus(carStatusDto);
		}
		return JsonResponseUtil.succ(remoteTreeCars);
	}

	/* 根据用户名或者imei查询 */
	@ApiOperation(value = "根据用户名或imei查询设备")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "name", value = "用户名或imei", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/searchByNameOrImei",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult searchByNameOrImei(String name) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(searchService.searchByNameOrImei(userToken, name));
	}

	/* 获取车辆父id列表 */
	@ApiOperation(value = "获取车辆父id列表", notes = "获取车辆父id列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataType = "Long", paramType = "query", dataTypeClass = Long.class)
	})
	@RequestMapping(value = "/getCarParentId",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<String>> getCarParentId(Long carId) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(searchService.getCarParentId(userToken, carId));
	}

	/* 获取用户父id列表 */
	@ApiOperation(value = "获取用户父id列表", notes = "根据目标用户id获取该用户的所有父id列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetEntId", value = "目标用户id", required = true, dataType = "Long", paramType = "query", dataTypeClass = Long.class)
	})
	@RequestMapping(value = "/getUserParentId",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<List<String>> getUserParentId(Long targetEntId) {
		TokenUser userToken = getTokenUser();
		/* 校验 */
		Assert.notNull(targetEntId, DetailedErrorType.PARAM_IS_NULL);
		List<Long> entParentId = searchService.getEntParentId(userToken.getEntId(), targetEntId);
		return JsonResponseUtil.succ(entParentId.stream().map(String::valueOf).collect(Collectors.toList()));
	}

	/* 根据设备名称或者IMEI号查询 */
	@ApiOperation(value = "根据IMEI号后几位搜索车辆", notes = "根据IMEI号后几位搜索车辆")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/queryByMachineNameOrImei",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult queryByMachineNameOrImei(String condition) {
		User userToken = getUser();
		/* 校验 */
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		List<CarDto> cars = searchService.queryByMachineNameOrImei(userToken.getUserId(), condition, userToken.getParentId());

		return JsonResponseUtil.succ(cars);
	}

	/* 根据设备名称或者IMEI号查询分页 */
	@ApiOperation(value = "根据设备名称或者IMEI号查询分页", notes = "根据设备名称或者IMEI号查询设备列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class),
			@ApiImplicitParam(name = "pageSize", value = "每页记录数", required = false, dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageIndex", value = "页码", required = false, dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryByMachineNameOrImeiPage",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<List<CarDto>> queryByMachineNameOrImeiPage(String condition,
												   @RequestParam(required = false,defaultValue = "20") Integer pageSize,
												   @RequestParam(required = false,defaultValue = "1") Integer pageIndex) {
		TokenUser userToken = getTokenUser();
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		return searchService.queryByMachineNameOrImeiPageAndCount(userToken, condition, pageSize, pageIndex);
	}

	/**
	 * 新-获取设备
	 *
	 * @author: saiuna
	 * @Date: 2021/1/25  15:49
	 */
	/* 根据设备名称或者IMEI号查询分页 */
	@ApiOperation("新-获取设备")
	@ApiImplicitParam(name = "params", value = "CarSearchReq", dataType = "CarSearchReq", dataTypeClass = CarSearchReq.class)
	@GetMapping("/car/nameOrImei")
	public JsonResult queryCarNameOrImeiPage(CarSearchReq params) {
		User userToken = getUser();
		params.setParentId(params.getParentId());
		params.setUserId(userToken.getUserId());
		params.setUserType(userToken.getUserType());
		List<CarDto> carList = searchService.queryCarWithPage(params);

		return JsonResponseUtil.succ(carList);
	}

	/**
	 * 根据设备名称或者IMEI号查询在线离线设备
	 * */
	@ApiOperation("根据设备名称或者IMEI号查询在线离线设备")
	@ApiImplicitParam(name = "params", value = "CarSearchReq", dataType = "CarSearchReq", dataTypeClass = CarSearchReq.class)
	@GetMapping("/car/querCarStatus")
	public JsonResult<CarStatusGroup> querCarStatusGroupPage(CarSearchReq params) {
		TokenUser userToken = getTokenUser();
		params.setUserId(userToken.getEntId());
		params.setUserType(userToken.getUserType());
		CarStatusGroup carStatusGroup = searchService.queryCarStatusGroup(params,userToken);
		return JsonResponseUtil.succ(carStatusGroup);
	}

	
	/*根据设备名或者IMEI号 SIM号或者车牌号
	 */
	@ApiOperation(value = "根据设备名或者IMEI号 SIM号或者车牌号查询车辆信息", notes = "根据设备名或者IMEI号 SIM号或者车牌号查询车辆信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "搜索条件", dataType = "String", paramType = "query", dataTypeClass = String.class),
			@ApiImplicitParam(name = "rowCount", value = "每页数据条数，默认20条", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "当前页码，默认第1页", dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryByMNOrImOrCarNOOrSIMPage",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult queryByMNOrImOrCarNOOrSIMPage(String condition,Integer rowCount,Integer pageNO) {
		User userToken = getUser();
		/*校验*/
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		if (rowCount == null) {
			rowCount = 20;
		}
		if (pageNO == null|| pageNO.equals(0)) {
			pageNO = 1;
		}
				
		List<CarDto> cars = new ArrayList<>();
		Map<String, Object> resulltMap = searchService.queryByMNameOrImeiOrSimOrCarNOPageAndCount(userToken.getUserId(), condition, rowCount, pageNO);
		Integer totalCount = (Integer)resulltMap.get("totalCount");
		@SuppressWarnings("unchecked")
		List<CarDto> dataCars = (List<CarDto>)resulltMap.get("data");
		if (totalCount > 0) {
			cars.addAll(dataCars);
		}
		JsonResult result = JsonResponseUtil.succ(cars);
		result.setTotal(totalCount);
		return result;
	}
	
	
	
	/* 根据用户名或者登录名查询 */
	@ApiOperation(value = "根据用户名或者登录名查询", notes = "根据用户名或者登录名查询用户列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/queryByUserNameOrName",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult queryByUserNameOrName(String condition) {
		User userToken = getUser();
		/* 校验 */
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		List<UserDto> users = searchService.queryByUserNameOrName(userToken.getUserId(), condition);

		return JsonResponseUtil.succ(users);
	}
	
	/* 根据客户名或者登录名查询分页 */
	@ApiOperation(value = "根据客户名(组织)或者登录名查询分页", httpMethod = "GET")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "搜索条件", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class),
			@ApiImplicitParam(name = "rowCount", value = "每页显示的记录数", required = false, dataType = "Integer", paramType = "query", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "当前页码", required = false, dataType = "Integer", paramType = "query", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryByEntNameOrNamePage",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<EntResDto>> queryByEntNameOrNamePage(String condition,
												@RequestParam(required = false,defaultValue = "20") Integer pageSize,
												@RequestParam(required = false,defaultValue = "1") Integer pageIndex) {
		TokenUser userToken = getTokenUser();
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		List<EntResDto> users = new ArrayList<>();
		Map<String,Object> resultMap = searchService.queryByEntNameOrNamePageAndCount(userToken, condition, pageSize, pageIndex);
		Integer totalCount = (Integer)resultMap.get("totalCount");
		@SuppressWarnings("unchecked")
		List<EntResDto> dataUsers = (List<EntResDto>)resultMap.get("data");
		if (totalCount > 0) {
			users.addAll(dataUsers);
		}
		return JsonResponseUtil.succ(users, totalCount, pageIndex, pageSize);
	}

	/* 查询用户或者车辆 */
	@ApiOperation(value = "查询用户或车辆", notes = "根据输入的关键字查询用户或车辆信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "查询条件", dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/queryUserOrCar",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult queryUserOrCar(String condition) {
		User userToken = getUser();
		/* 校验 */
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		List<String> nameList = new ArrayList<String>();
		List<UserDto> users = searchService.queryByUserNameOrName(userToken.getUserId(), condition);
		List<CarDto> cars = searchService.queryByMachineNameOrImei(userToken.getUserId(), condition, userToken.getParentId());
		for (UserDto user : users) {
			nameList.add(user.getName());
		}
		for (CarDto car : cars) {
			nameList.add(car.getMachineName());
		}
		return JsonResponseUtil.succ(nameList);
	}
	
	/* 查询用户或者车辆，按查询分类 */

	@ApiOperation(value = "根据类型和条件模糊查询设备或用户信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "type", value = "查询类型，1：设备，2：用户", dataType = "int", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "condition", value = "查询条件，支持模糊查询用户名或imei", dataType = "String", required = true, dataTypeClass = String.class),
			@ApiImplicitParam(name = "size", value = "指定返回结果数量", dataType = "int", required = false, dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryUserOrCarByType",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<MixInfoVo>> queryUserOrCarByType(Integer type, String condition, Integer size) {
		TokenUser userToken = getTokenUser();
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		List<MixInfoVo> result = new ArrayList<>();
		boolean isAdmin = RoleUtils.isAdmin(userToken.getRoleId());
		if (type != null) {
			result.addAll(type == 2?
					searchService.queryByEntName(isAdmin, userToken, condition, size):
					searchService.queryByMachineNameOrImeiType(isAdmin, userToken, condition)
			);
		} else {
			result.addAll(searchService.queryByEntName(isAdmin, userToken, condition, size));
			result.addAll(searchService.queryByMachineNameOrImeiType(isAdmin, userToken, condition));
		}
		return JsonResponseUtil.succ(result);
	}

	@ApiOperation("根据类型和条件精确查询设备或用户信息")
	@GetMapping("/getMixInfo")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", dataType = "String", required = true),
			@ApiImplicitParam(name = "type", value = "查询类型，1：设备，2：用户", dataType = "String", required = true)
	})
	public JsonResult<MixInfoVo> getMixInfo(@RequestParam String condition, @RequestParam Integer type){
		TokenUser userToken = getTokenUser();
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		MixInfoVo result = searchService.getMixInfo(condition, type, userToken);
		return JsonResponseUtil.succ(result);
	}


	/**
	 * 根据imei号后几位搜索
	 *
	 * @param condition 搜索条件（imei后几位）
	 * @return 搜索结果（车辆信息）
	 */
	@ApiOperation(value = "根据imei号后几位搜索车辆信息", notes = "根据imei号后几位搜索车辆信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "condition", value = "搜索条件（imei后几位）", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/queryTop1ByImei", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult queryTop1ByImei(String condition) {
		User user = getUser();
		/* 校验 */
		Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
		condition = condition.trim();
		CarDto car = carService.queryTop1ByImei(BeanUtil.copyToEntity(user, UserDto.class), condition);
		UserDto userDto = userService.getByUserId(user.getUserId());
		car.setUserName(userDto.getName());
		return JsonResponseUtil.succ(car);
	}

	/* 根据imei号批量搜索 */
	@ApiOperation(value = "根据IMEI号搜索车辆信息", notes = "根据IMEI号搜索车辆信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "imeis", value = "imei号，多个是使用逗号隔开", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/queryByImeiBatch", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<CarDto>> queryByImeiBatch(@RequestParam String imeis) {
		List<String> imeiArray = Arrays.asList(imeis.split(","));
		List<CarDto> cars = carService.queryByImeiBatch(imeiArray);
		return JsonResponseUtil.succ(cars);
	}

	/* 根据imei号批量搜索 */
	@ApiOperation("根据imei号批量搜索")
	@ApiImplicitParam(name = "req", value = "CarReq", dataType = "CarReq", dataTypeClass = CarReq.class)
	@RequestMapping(value = "/selectByImeiBatch", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<SelectByImeiBatchResDto> selectByImeiBatch(CarReq req) {
		TokenUser user = getTokenUser();
		String imei=req.getImei();
		/* 校验 */
		Assert.hasLength(imei, DetailedErrorType.PARAM_IS_NULL);
		List<String> tempList = Arrays.asList(imei.split(","));
		tempList = tempList.stream().map(String::trim).collect(Collectors.toList());
		if (CollectionUtils.isEmpty(tempList)) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}

		//错误的imei号
		List<String> errorImeis=new ArrayList<>();
		//不存在的imei号
		List<String> noImeis=new ArrayList<>();
		List<String> imeis=new ArrayList<>();
		for(String i : tempList){
			if (ImeiUtil.isImei(i)) {
				imeis.add(i);
			} else {
				errorImeis.add(i);
			}
		}

		//筛选出重复项的imei号
		List<String> duplicateImeis = filterDuplicateImeiList(imeis);
		List<String> imeiList = imeis.stream().distinct().collect(Collectors.toList());
		//筛选出用户到期时间晚于平台到期时间的imei列表
		List<String> outServiceTime = filterOutServiceTimeImeiList(imeiList,null);

		//筛选出已经存在目标客户下的imei列表
		List<String> includeImeis = filterIncludeImeiList(imeiList, req.getTargetUserId());

		List<CarDto> existCars = new ArrayList<>();
		if (CollectionUtils.isNotEmpty(imeiList)) {
			List<CarDto> cars = carService.selectByImeiBatch(user, imeiList);
			//把成功的Car和错误或没有的imei号返回
			Map<String/* imei */, CarDto> carMap = cars.stream()
					.collect(Collectors.toMap(CarDto::getImei, Function.identity(), (k1, k2) -> k1));
			for (String i : imeiList) {
				if (carMap.containsKey(i)) {
					existCars.add(carMap.get(i));
				} else {
					noImeis.add(i);
				}
			}
		}

		return JsonResponseUtil.succ(new SelectByImeiBatchResDto(errorImeis, noImeis, existCars, outServiceTime, includeImeis, duplicateImeis));
	}

	/**
	 * 筛选出用户到期时间晚于平台到期时间的imei列表
	 * @param imeiList imei号列表
	 * @return 用户到期时间晚于平台到期时间的imei列表
	 */
	private List<String> filterOutServiceTimeImeiList (List<String> imeiList, String customExpireTime) {
		if (CollectionUtils.isEmpty(imeiList) || StringUtils.isBlank(customExpireTime)) {
			return Collections.emptyList();
		}
		List<String> outServiceTimeImeis = new ArrayList<>();
		for (List<String> imeis : CollUtil.split(imeiList, 500)) {
			List<CarDto> cars = carService.getByImeis(imeis);
			if (CollectionUtils.isEmpty(cars)) {
				continue;
			}
			List<String> filterImeiList = cars
					.stream()
					.filter(s ->Objects.nonNull(s.getServiceTimeOrigin()))
					.filter(s->{DateTime expireTime = DateUtil.parseDate(customExpireTime);
						DateTime serviceTime = DateUtil.parseDateTime(s.getServiceTimeOrigin());
						return expireTime.isAfter(serviceTime);})
					.map(CarDto::getImei)
					.distinct()
					.collect(Collectors.toList());
			outServiceTimeImeis.addAll(filterImeiList);
		}
		removeExistImei(imeiList,outServiceTimeImeis);
		return outServiceTimeImeis;
	}

	/**
	 * 筛选出已经存在目标客户下的imei列表
	 * @param imeiList imei号列表
	 * @param targetUserId 目标用户id
	 * @return 已经存在目标客户下的imei列表
	 */
	private List<String> filterIncludeImeiList (List<String> imeiList, Long targetUserId) {

		if (CollectionUtils.isEmpty(imeiList)) {
			return Collections.emptyList();
		}
		List<CarDto> cars  = carService.getCarsByImeiWithEntId(imeiList,targetUserId);
		List<String> imeis = cars.stream().map(CarDto::getImei).distinct().collect(Collectors.toList());
		if (CollectionUtils.isEmpty(imeis)) {
			return Collections.emptyList();
		}
		List<String> includeImeiList = imeiList.stream().filter(imeis::contains).distinct().collect(Collectors.toList());
		//从imei表中剔除已筛选出来imei
		removeExistImei(imeiList, includeImeiList);
		return includeImeiList;
	}

	/**
	 * 筛选出重复项的imei号
	 * @param imeiList imei号列表
	 * @return 重复项imei号列表
	 */
	private static List<String> filterDuplicateImeiList (List<String> imeiList) {

		Map<String, Long> duplicateMap = imeiList
				.stream()
				.filter(i -> Collections.frequency(imeiList, i) > 1)
				.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

		List<String> duplicateImeiList = new ArrayList<>();
		duplicateMap.forEach((imei, count) -> {
			// 重复n次就添加n-1次（保留第一次出现）
			for (int i = 0; i < count - 1; i++) {
				duplicateImeiList.add(imei);
			}
		});
		return duplicateImeiList;
	}

	@Override
	public JsonResult<List<com.swd.ljdw.api.pojo.device.api.CarDto>> selectByImeiBatchForApi(String imeis) {
		List<String> imeiList = Arrays.asList(imeis.split(","));
		List<CarDto> carDtoList = carService.selectByImeiBatch(UserContextHolder.getCurrentUser().get(), imeiList);
		return JsonResponseUtil.succ(CarConvertor.INSTANCE.carDtoListToApiCarDtoList(carDtoList));
	}

	@Override
	public JsonResult<List<com.swd.ljdw.api.pojo.device.api.TreeCar>> searchCars(Long entId, Long targetEntId,
																				  Boolean recursion, String name, Integer mapType) {

		List<TreeCar> treeCars = searchService.searchCars(getTokenUser(), recursion, name, mapType, targetEntId);
		return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(treeCars, com.swd.ljdw.api.pojo.device.api.TreeCar.class));
	}

	@Override
	public JsonResult<List<com.swd.ljdw.api.pojo.device.api.TreeCar>> searchByNameOrImei(Long entId, String name, Integer userType) {
		List<TreeCar> treeCars = searchService.searchByNameOrImei(getTokenUser(), name);
		return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(treeCars, com.swd.ljdw.api.pojo.device.api.TreeCar.class));
	}
	@Override
	public JsonResult<List<Long>> getCarParentId(Long entId, Long carId) {
		List<String> parentIds = searchService.getCarParentId(getTokenUser(), carId);
		return JsonResponseUtil.succ(parentIds.stream().map(Long::valueOf).collect(Collectors.toList()));
	}

	@Override
	public JsonResult<List<Long>> getUserParentId( Long entId, Long  targetEntId) {
		return JsonResponseUtil.succ(searchService.getEntParentId(entId, targetEntId));
	}

	@Override
	public List<User> queryByUserNameOrName(Long entId, String condition) {
		List<UserDto> userDtos = searchService.queryByUserNameOrName(entId, condition);
		return cn.hutool.core.bean.BeanUtil.copyToList(userDtos, User.class);
	}

	@Override
	public List<com.swd.ljdw.api.pojo.device.api.CarDto> queryByMachineNameOrImei(Long entId,String condition) {
		EnterpriseDto baseEntById = enterpriseService.getBaseEntById(entId);
		List<CarDto> carDtos = searchService.queryByMachineNameOrImei(entId, condition, baseEntById.getParentId());
		return cn.hutool.core.bean.BeanUtil.copyToList(carDtos, com.swd.ljdw.api.pojo.device.api.CarDto.class);
	}

	@Override
	public List<String> queryByMachineNameOrImeiType( Boolean isAdmin,Long entId, String condition) {
		List<MixInfoVo> mixInfoVos = searchService.queryByMachineNameOrImeiType(isAdmin, getTokenUser(), condition);
		return mixInfoVos.stream().map(MixInfoVo::getName).collect(Collectors.toList());
	}

	@Override
	public JsonResult<List<com.swd.ljdw.api.pojo.device.api.CarDto>> queryByMachineNameOrImeiPageAndCount(Integer entType,Long entId,String condition,Integer rowCount,Integer pageNO) {
		JsonResult<List<CarDto>> listJsonResult = searchService.queryByMachineNameOrImeiPageAndCount(getTokenUser(), condition, rowCount, pageNO);
		return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(listJsonResult.getData(), com.swd.ljdw.api.pojo.device.api.CarDto.class), listJsonResult.getTotal());
	}

	@Override
	public com.swd.ljdw.api.pojo.device.api.CarDto queryTop1ByImei(TokenUser userToken, String condition) {
		CarDto carDto = carService.queryTop1ByImei(cn.hutool.core.bean.BeanUtil.copyProperties(userToken, UserDto.class), condition);
		return cn.hutool.core.bean.BeanUtil.copyProperties(carDto, com.swd.ljdw.api.pojo.device.api.CarDto.class);
	}

	@ApiOperation("销售-转移设备查询")
	@PostMapping("/searchForChangeByImei")
	public JsonResult<SearchForChangeByImeiResDto> searchForChangeByImei(@RequestBody SearchForChangeByImeiReqDto searchByImeiReqDto) {
		Assert.notEmptyCollect(searchByImeiReqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
		TokenUser tokenUser = getTokenUser();
		return JsonResponseUtil.succ(searchService.searchForChangeByImei(tokenUser, searchByImeiReqDto.getImeiList()));
	}

	@ApiOperation("分配设备查询")
	@PostMapping("/searchForAllocationByImei")
	@Deprecated
	public JsonResult<SearchForAllocationByImeiResDto> searchForAllocationByImei(@RequestBody SearchForAllocationByImeiReqDto searchByImeiReqDto) {
		Assert.notEmptyCollect(searchByImeiReqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
		TokenUser tokenUser = getTokenUser();
		return JsonResponseUtil.succ(searchService.searchForAllocationByImei(tokenUser, searchByImeiReqDto));
	}

	@ApiOperation("续订版本设备查询")
	@PostMapping("/searchForRefillByImei")
	@Deprecated
	public JsonResult<SearchForRefillByImeiResDto> searchForRefillByImei(@RequestBody SearchForRefillByImeiReqDto reqDto) {
		Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(searchService.searchForRefillByImei(getTokenUser(), reqDto));
	}

	@ApiOperation("升级版本设备查询")
	@PostMapping("/searchForUpgradeByImei")
	@Deprecated
	public JsonResult<SearchForUpgradeByImeiResDto> searchForUpgradeByImei(@RequestBody SearchForUpgradeByImeiReqDto reqDto) {
		Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(searchService.searchForUpgradeByImei(getTokenUser(), reqDto));
	}

	@ApiOperation("根据设备名称或imei查询设备")
	@GetMapping("/getDeviceByNameOrImei")
	public JsonResult<List<CarBriefInfoResDto>> getDeviceByNameOrImei(@ApiParam(value = "查询字符串(imei、设备名称模糊查询)", required = true)
																		  @RequestParam(required = false) String queryStr,
																	  @RequestParam(required = false, defaultValue = "20") Integer pageSize,
																	  @RequestParam(required = false, defaultValue = "1") Integer pageIndex){
		return JsonResponseUtil.succ(searchService.getDeviceByNameOrImei(getTokenUser(), queryStr, pageSize, pageIndex, false));
	}

	@ApiOperation("根据设备名称或imei查询视频设备")
	@GetMapping("/getVideoDeviceByNameOrImei")
	public JsonResult<List<CarBriefInfoResDto>> getVideoDeviceByNameOrImei(@ApiParam(value = "查询字符串(imei、设备名称模糊查询)", required = true)
																	  @RequestParam(required = false) String queryStr,
																	  @RequestParam(required = false, defaultValue = "20") Integer pageSize,
																	  @RequestParam(required = false, defaultValue = "1") Integer pageIndex){
		return JsonResponseUtil.succ(searchService.getDeviceByNameOrImei(getTokenUser(), queryStr, pageSize, pageIndex, true));
	}

	@ApiOperation("根据企业id(非政企)/部门id(政企)查询设备")
	@GetMapping("/getDeviceByOwner")
	public JsonResult<List<CarBriefInfoResDto>> getDeviceByOwner(@RequestParam Long id) {
		return JsonResponseUtil.succ(searchService.getDeviceByOwner(getTokenUser(), id));
	}


	@ApiOperation ("web、app端设备销售操作详情(销售前置校验操作)")
	@PostMapping ("/batchSalePreCheck")
	public JsonResult<SalePreCheckRespDto> batchSalePreCheck (@RequestBody SalePreCheckReq checkReq) {
		TokenUser user = getTokenUser();
		Assert.notEmptyCollect(checkReq.getImei(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(checkReq.getTargetUserId(), DetailedErrorType.PARAM_IS_NULL);
		List<String> imeiList = checkReq.getImei().stream().map(String::trim).collect(Collectors.toList());

		//筛选出不合法imei返回
		List<String> invalidImeiList = filterInvalidImeiList(imeiList);

		//筛选出不在操作客户以及下级客户下的IMEI
		List<String> notExistImeiList = filterNotExistImeiList(imeiList, user);

		//筛选重复项imei号
		List<String> duplicateImeis = filterDuplicateImeiList(imeiList);
		//筛选合法的重复imei号
		Set<String> uniqueSet = new LinkedHashSet<>(duplicateImeis);
		imeiList = imeiList.stream().distinct().collect(Collectors.toList());

		//筛选出用户到期时间晚于平台到期时间的imei列表
		List<String> outServiceTimeImeiList = filterOutServiceTimeImeiList(imeiList, checkReq.getCustomExpireTime());

		//筛选出已经存在目标客户下的imei列表
		List<String> includeImeiList = filterIncludeImeiList(imeiList, checkReq.getTargetUserId());

		//构建无效导入设备信息列表
		List<RemoteInvalidInfoResDto> invalidList = buildInvalidList(outServiceTimeImeiList, includeImeiList, notExistImeiList,invalidImeiList,duplicateImeis, user.getLang());

		//筛选出有效的imei列表返回
		List<String> validImeiList = new ArrayList<>();
		for (String imei : imeiList) {
			//如果无效列表中不存在当前imei号，则加入有效列表
			if (invalidList.stream().noneMatch(invalid -> StringUtils.equals(invalid.getImei(), imei))) {
				validImeiList.add(imei);
			}else {
				//imei号在无效列表中，且是一个重复imei项，则加入有效列表，重复项保证有一个imei正常返回
				if(uniqueSet.contains(imei)){
					validImeiList.add(imei);
				}
			}
		}

		return JsonResponseUtil.succ(new SalePreCheckRespDto().setInvalidList(invalidList).setValidList(validImeiList).setDeviceCount(validImeiList.size()));
	}

	/**
	 * 筛选出不合法imei返回
	 * @param imeiList  imei列表
	 * @return 不合法imei列表
	 */
	private List<String> filterInvalidImeiList (List<String> imeiList) {

		List<String> invalidImeiList = imeiList
				.stream()
				.filter(imei -> ! ImeiUtil.isImei(imei))
				.collect(Collectors.toList());
		removeExistImei(imeiList, invalidImeiList);
		return invalidImeiList;
	}


	/**
	 * 构建无效导入设备信息列表
	 * @param outServiceTimeImeiList 到期时间晚于平台到期时间的imei列表
	 * @param includeImeiList 已经存在目标客户下的imei列表
	 * @param notExistImeiList 不在操作客户以及下级客户下的IMEI列表
	 * @param lang 语言
	 * @return 无效导入设备信息列表
	 */
	private List<RemoteInvalidInfoResDto> buildInvalidList (List<String> outServiceTimeImeiList, List<String> includeImeiList, List<String> notExistImeiList, List<String> invalidImeiList, List<String> duplicateImeis, String lang) {

		List<Integer> keys = new ArrayList<>();
		//到期时间晚于平台到期时间
		if(CollectionUtils.isNotEmpty(outServiceTimeImeiList)) {
			keys.add(SalePreCheckEnum.OUT_SERVICE_TIME.getTransCode());
		}
		//已经存在目标客户下的imei列表
		if(CollectionUtils.isNotEmpty(includeImeiList)) {
			keys.add(SalePreCheckEnum.TARGET_EXIST.getTransCode());
		}
		//不在操作客户以及下级客户下的IMEI列表
		if(CollectionUtils.isNotEmpty(notExistImeiList)) {
			keys.add(SalePreCheckEnum.IMEI_NO_EXIST.getTransCode());
		}
		//不合法imei列表
		if(CollectionUtils.isNotEmpty(invalidImeiList)) {
			keys.add(SalePreCheckEnum.INVALID.getTransCode());
		}
		//重复项imei列表
		if(CollectionUtils.isNotEmpty(duplicateImeis)) {
			keys.add(SalePreCheckEnum.REPEAT.getTransCode());
		}

		//异常翻译
		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.ERROR.getType(), keys, lang);
		List<RemoteInvalidInfoResDto> invalidList = new ArrayList<>();

		//用户到期时间晚于平台到期时间
		if (CollectionUtils.isNotEmpty(outServiceTimeImeiList)) {
			outServiceTimeImeiList.forEach(imei -> invalidList.add(new RemoteInvalidInfoResDto()
					.setImei(imei)
					.setCode(-1)
					.setMsg(translate.get(SalePreCheckEnum.OUT_SERVICE_TIME.getTransCode()))));
		}

		//已经存在目标客户下的imei列表
		if (CollectionUtils.isNotEmpty(includeImeiList)) {
			includeImeiList.forEach(imei -> invalidList.add(new RemoteInvalidInfoResDto()
					.setImei(imei)
					.setCode(-1)
					.setMsg(translate.get(SalePreCheckEnum.TARGET_EXIST.getTransCode()))));
		}

		//不在操作客户以及下级客户下的IMEI列表
		if (CollectionUtils.isNotEmpty(notExistImeiList)) {
			notExistImeiList.forEach(imei -> invalidList.add(new RemoteInvalidInfoResDto()
					.setImei(imei)
					.setCode(-1)
					.setMsg(translate.get(SalePreCheckEnum.IMEI_NO_EXIST.getTransCode()))));
		}

		//不合法imei列表
		if (CollectionUtils.isNotEmpty(invalidImeiList)) {
			invalidImeiList.forEach(imei -> invalidList.add(new RemoteInvalidInfoResDto()
					.setImei(imei)
					.setCode(- 1)
					.setMsg(translate.get(SalePreCheckEnum.INVALID.getTransCode()))));
		}
		//重复项imei列表
		if (CollectionUtils.isNotEmpty(duplicateImeis)) {
			duplicateImeis.forEach(imei -> invalidList.add(new RemoteInvalidInfoResDto()
					.setImei(imei)
					.setCode(-1)
					.setMsg(translate.get(SalePreCheckEnum.REPEAT.getTransCode()))));
		}

		return invalidList;
	}

	/**
	 * 筛选出不在操作客户以及下级客户下的IMEI
	 * @param imeiList imei列表
	 * @param user 用户
	 * @return 不在操作客户以及下级客户下的IMEI列表
	 */
	private List<String> filterNotExistImeiList (List<String> imeiList, TokenUser user) {
		List<CarDto> cars = carService.selectByImeiBatch(user, imeiList);
		List<String> notExistImeiList = new ArrayList<>();
		Map<String/* imei */, CarDto> carMap = cars
				.stream()
				.collect(Collectors.toMap(CarDto::getImei, Function.identity(), (k1, k2) -> k1));
		for (String i : imeiList) {
			if (! carMap.containsKey(i)) {
				notExistImeiList.add(i);
			}
		}
		removeExistImei(imeiList, notExistImeiList);
		return notExistImeiList;
	}

	/**
	 * 从imei表中剔除已筛选出来imei
	 */
	public static void removeExistImei (List<String> removeTargetImeiList, List<String> imeiList) {

		removeTargetImeiList.removeIf(imeiList::contains);
	}
}