package com.swd.ljdw.user.controller;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.vo.UserSimpleVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.UserConfigDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 地点分组
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */

@Slf4j
@Api(tags = "POI兴趣点分组")
@RestController
@RequestMapping("/placeGroup")
public class PlaceGroupController extends AbstractController{
	@Autowired
	private PlaceGroupService placeGroupService;
	@Autowired
	private PlaceService placeService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private UserConfigDao userConfigDao;
	@Autowired
	private UserService userService;
	@Autowired
	private LanguageTransService languageTransService;

	@ApiOperation(value = "根据对象查询", httpMethod = "GET", response = JsonResult.class)
	@ApiImplicitParams({
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query"),
			@ApiImplicitParam(name = "targetObjectId", value = "目标对象ID", dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "objectType", value = "目标对象类型 1.组织 2.部门 3.个人", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query")
	})
	// todo shiro
	@GetMapping(value = "/getByObject")
	public JsonResult<List<PlaceGroup>> getByObject(Integer mapType, Long targetObjectId, Integer objectType) {
		TokenUser userToken = getTokenUser();
		String lang = userToken.getLang();
		List<PlaceGroup> placeGroups = new ArrayList<>();
		//添加默认分组
		PlaceGroup placeGroupDefault = new PlaceGroup();
		placeGroupDefault.setPlaceGroupId(0L);
		placeGroupDefault.setSequence(100000000);
		if(targetObjectId != null && objectType != null){
			placeGroupDefault.setObjectId(targetObjectId);
			placeGroupDefault.setObjectType(objectType);
		} else {
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			placeGroupDefault.setObjectType(objectDto.getObjectType());
			placeGroupDefault.setObjectId(objectDto.getObjectId());
		}
		String translate = languageTransService.translate(ParameterTranslate.TRANS_TYPE, ParameterTranslate.DEFAULT_GROUP.getTransCode(), lang);
		placeGroupDefault.setName(translate);
		placeGroupDefault.setRemark("");
		placeGroups.add(placeGroupDefault);
		//todo 定制用户
		/*UserSimpleVo poiUser = getPoiUser(userToken, targetDeptId);
		placeGroups.addAll(placeGroupService.getByObject(poiUser.getUserType(), poiUser.getUserId()));*/
		List<PlaceGroup> placeGroupList = placeGroupService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placeGroupList)){
			placeGroups.addAll(placeGroupList);
		}
		//查询用户下面地点
		List<Place> places = placeService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		Map<Long, PlaceGroup> placeGroupMap = new HashMap<>(placeGroups.size());
		for (PlaceGroup placeGroup : placeGroups) {
			placeGroupMap.put(placeGroup.getPlaceGroupId(), placeGroup);
		}
		if (CollectionUtils.isEmpty(places)) {
			return JsonResponseUtil.succ(placeGroups);
		}
		for (Place place : places) {
			//进行坐标转换
			if (mapType != null) {
				Position position = new Position();
				position.setLon(place.getLon());
				position.setLat(place.getLat());
				calibrateService.calPosition(position, mapType);
				place.setLat(position.getLatc());
				place.setLon(position.getLonc());
			}
			if (place.getPlaceGroupId() == null) {
				placeGroupMap.get(0L).getPlaces().add(place);
			} else {
				PlaceGroup placeGroup = placeGroupMap.get(place.getPlaceGroupId());
				if (placeGroup == null) {
					continue;
				}
				List<Place> places1 = placeGroup.getPlaces();
				if (places1 != null) {
					places1.add(place);
				}
			}
		}
		return JsonResponseUtil.succ(placeGroups);
	}
	

	@ApiOperation(value = "查询所有分组", notes = "查询指定对象下的所有地点分组")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetObjectId", value = "目标对象id", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "objectType", value = "目标对象类型 1.组织 2.部门 3.个人", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query")
	})
	@GetMapping(value = "/getAll")
	public JsonResult<List<PlaceGroup>> getAll(Long targetObjectId, Integer objectType) {
		TokenUser userToken = getTokenUser();
		if(targetObjectId == null && objectType == null){
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			targetObjectId = objectDto.getObjectId();
			objectType = objectDto.getObjectType();
		}
		return JsonResponseUtil.succ(placeGroupService.getByObject(targetObjectId, objectType));
	}

	@ApiOperation(value = "根据地点名称搜索地点分组", notes = "根据地点名称搜索地点分组及其下面的地点")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "name", value = "地点名称", required = true, dataType = "String", dataTypeClass = String.class, paramType = "query"),
			@ApiImplicitParam(name = "mapType", value = "地图类型（默认为百度地图）", dataType = "int", dataTypeClass = Integer.class, paramType = "query"),
			@ApiImplicitParam(name = "targetObjectId", value = "目标对象id", dataType = "long", dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "objectType", value = "目标对象类型  1.组织 2.部门 3.个人", dataType = "long", dataTypeClass = Long.class, paramType = "query")
	})
	@GetMapping(value = "/query")
	public JsonResult<List<PlaceGroup>> query(String name,@RequestParam(defaultValue = "1", required = false) Integer mapType, Long targetObjectId, Integer objectType) {
		TokenUser userToken = getTokenUser();
		String lang = userToken.getLang();
		List<PlaceGroup> placeGroups = new ArrayList<>();
		//添加默认分组
		PlaceGroup placeGroupDefault = new PlaceGroup();
		placeGroupDefault.setPlaceGroupId(0L);
		placeGroupDefault.setSequence(100000000);
		if (targetObjectId != null && objectType != null) {
			placeGroupDefault.setObjectId(targetObjectId);
			placeGroupDefault.setObjectType(objectType);
		} else {
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			placeGroupDefault.setObjectType(objectDto.getObjectType());
			placeGroupDefault.setObjectId(objectDto.getObjectId());
		}
		String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
		placeGroupDefault.setName(translate);
		placeGroupDefault.setRemark("");
		placeGroups.add(placeGroupDefault);
		//todo 定制用户
//		UserSimpleVo poiUser = getPoiUser(userToken, targetUserId);
		List<PlaceGroup> placeGroupList = placeGroupService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placeGroupList)){
			placeGroups.addAll(placeGroupList);
		}
		List<Place> places = Lists.newArrayList();
		//查询用户下面地点
		List<Place> placesByObjectType = placeService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placesByObjectType)){
			places.addAll(placesByObjectType);
		}
//		Map<Integer, PlaceGroup> placeGroupMap = placeGroups.stream()
//				.collect(Collectors.toMap(PlaceGroup::getPlaceGroupId, a -> a, (k1, k2) -> k1));
		Map<Long, PlaceGroup> placeGroupMap = new HashMap<>();
		for (PlaceGroup placeGroup : placeGroups) {
			placeGroupMap.put(placeGroup.getPlaceGroupId(), placeGroup);
		}
		if (places.isEmpty()) {
			return JsonResponseUtil.succ(placeGroups);
		}
		for (Place place : places) {
			if (StringUtils.isNotBlank(name) && !place.getName().contains(name)) {
				continue;
			}
			Point point = new Point(place.getLon(), place.getLat());
			Point pointC = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
			place.setLon(pointC.getX());
			place.setLat(pointC.getY());
			if (place.getPlaceGroupId() == null) {
				placeGroupMap.get(0L).getPlaces().add(place);
			} else {
				if (Objects.isNull(placeGroupMap.get(place.getPlaceGroupId()))){
					continue;
				}
				placeGroupMap.get(place.getPlaceGroupId()).getPlaces().add(place);
			}
		}
		return JsonResponseUtil.succ(placeGroups);
	}

	@ApiOperation("添加分组")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "placeGroup", value = "分组信息", dataType = "PlaceGroup", dataTypeClass = PlaceGroup.class, paramType = "body")
	})
	// todo log、shiro
	@PostMapping(value = "/add")
	@Transactional(rollbackFor = Exception.class)
	public JsonResult<Long> add(@RequestBody PlaceGroup placeGroup) {
		TokenUser userToken = getTokenUser();
		if (StringUtil.isBlank(placeGroup.getName())) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		if (placeGroup.getName().length() > BatchLimitConstant.MAX_COUNT_100) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		placeGroup.setSequence(placeGroup.getSequence() == null?1:placeGroup.getSequence());
		if (StringUtils.isNotBlank(placeGroup.getRemark())){
			if (placeGroup.getRemark().length() > BatchLimitConstant.MAX_COUNT_100){
				throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
			}
		} else {
			placeGroup.setRemark("");
		}
		ObjectDto objectDto = UserUtils.getObjectDto(userToken);
		placeGroup.setObjectId(objectDto.getObjectId());
		placeGroup.setObjectType(objectDto.getObjectType());
		List<PlaceGroup> placeGroups = placeGroupService.getByObjectTypeAndName(userToken.getUserType(), userToken.getUserId(), placeGroup.getName());
		if (!placeGroups.isEmpty()) {
			return JsonResponseUtil.fail(DetailedErrorType.DATA_ALREADY_EXISTS);
		}
		return JsonResponseUtil.succ(placeGroupService.insert(placeGroup));
	}

	@ApiOperation("修改地点分组信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "placeGroup", value = "地点分组", required = true, dataType = "PlaceGroup", dataTypeClass = PlaceGroup.class, paramType = "body")
	})
	// todo log、shiro
	@PostMapping(value = "/update")
	public JsonResult<Void> update(@RequestBody PlaceGroup placeGroup) {
		TokenUser tokenUser = getTokenUser();
		Optional.ofNullable(placeGroup.getPlaceGroupId()).orElseThrow(()->new BaseException(DetailedErrorType.PARAM_IS_NULL));
		PlaceGroup placeGroupDB = placeGroupService.getById(placeGroup.getPlaceGroupId());
		Optional.ofNullable(placeGroupDB).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		if (placeGroup.getName() != null) {
			placeGroupDB.setName(placeGroup.getName());
		}
		if (placeGroup.getSequence() != null) {
			placeGroupDB.setSequence(placeGroup.getSequence());
		}
		if (placeGroup.getRemark() != null) {
			if (placeGroup.getRemark().length() > BatchLimitConstant.MAX_COUNT_100){
				throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
			}
			placeGroupDB.setRemark(placeGroup.getRemark());
		}
		placeGroupService.update(placeGroupDB);
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "删除场所分组")
	// todo log、shiro
	@ApiImplicitParams({
			@ApiImplicitParam(name = "placeGroupId", value = "场所分组ID", dataType = "Integer", dataTypeClass = Integer.class, required = true)
	})
	@PostMapping(value = "/del")
	public JsonResult<Void> del(@RequestParam Integer placeGroupId) {
		placeGroupService.delete(placeGroupId);
		return JsonResponseUtil.succ();
	}

	/**
	 * 定制用户可以查看子级的POI, todo
	 * 非定制用户只能查看自己的且非定制用户查看其他的返回本身
	 * */
	private UserSimpleVo getPoiUser(User userToken, Long targetUserId){
		UserConfig userConfig = userConfigDao.getByFkId(userToken.getUserType(), userToken.getUserId());
		boolean subPoi;
		if(userConfig == null){
			subPoi = false;
		}else {
			subPoi = Objects.equals(userConfig.getPoiSub(), 1);
		}
		// 定制用户可以查看子级的POI, 非定制用户只能查看自己的
		Long userId = userToken.getUserId();
		Integer userType = userToken.getUserType();
		if(subPoi && targetUserId != null){
			User user = userService.getByUserId(targetUserId);
			Assert.notNull(user, DetailedErrorType.DATA_NOT_EXISTS);
			//判断targetUserId是否为用户的子级
			if(user.getParentLink().contains("."+userToken.getUserId()+".")){
				userId = user.getUserId();
				userType = user.getUserType();
			}
		}
		return new UserSimpleVo(userId, userType);
	}
}