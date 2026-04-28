package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.anno.Shared;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.entity.pojo.vo.CarOuterChainVo;
import com.swd.ljdw.device.entity.pojo.vo.ControlPoilVo;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.PositionBusinessUtil;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 车辆
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Slf4j
@Api(tags = "车辆状态")
@RestController
@RequestMapping(RemoteCarStatusService.PATH)
public class CarStatusController extends AbstractController implements RemoteCarStatusService {
	@Autowired
	private CarStatusService carStatusService;
	@Autowired
	private CarService carService;

	@ApiOperation("获取车辆分组结构和最后状态(多分组模式/查看所有下级车辆（100以内）)")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "carIds", value = "车辆id（多个逗号分隔）", required = true, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "mapType", value = "源类型0：原始经纬度； 1：百度经纬度（默认）； 2：谷歌经纬度（高德、腾讯、搜搜）", dataType = "int", dataTypeClass = Integer.class)
	})
	@Shared
	@RequestMapping(value = "/getByCarIds", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult<List<CarStatusDto>> getByCarIds(@RequestParam("carIds") String carIds,
													  @RequestParam(value = "mapType", required = false, defaultValue = "1") Integer mapType) {
		TokenUser tokenUser = getTokenUser();
		Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL);
		List<Long> targetCarIds = StringUtil.getLongList(carIds);
		if(targetCarIds.size()>100) {
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		List<CarStatusDto> carStatus = carStatusService.getCarStatus(tokenUser, targetCarIds, mapType);
		//S13-B需要把GPS定位显示为北斗定位
		pointTypeCustom(carStatus);
		JsonResult<List<CarStatusDto>> result = JsonResponseUtil.succ(carStatus);
//		result.setTime(System.currentTimeMillis());
		return result;
	}

	private void pointTypeCustom(List<CarStatusDto> carStatuses) {
		if (CollectionUtils.isEmpty(carStatuses)) {
			return;
		}
		for (CarStatusDto carStatus : carStatuses) {
			String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(carStatus.getMachineType(), carStatus.getPointType());
			if (StringUtil.isNotBlank(pointTypeDes)) {
				carStatus.setPointTypeDes(pointTypeDes);
			}
		}
	}

	@ApiOperation("根据用户 id 获取车辆状态")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "用户id", required = true, dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getByUserId", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult<List<CarStatusDto>> getByUserId(Long targetUserId,@RequestParam(defaultValue = "1", required = false) Integer mapType) {
		Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
		TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
		RemoteCarReqDto remoteCarReqDto = new RemoteCarReqDto();
		List<Long> objIds = Lists.newArrayList();
		if (UserUtils.singleDevice(tokenUser)){
			objIds.add(tokenUser.getUserId());
			remoteCarReqDto.setObjectType(ObjectTypeEnum.PERSONAL.getType());
		} else {
			ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
			objIds.add(targetUserId);
			remoteCarReqDto.setObjectIdList(objIds);
			remoteCarReqDto.setObjectType(objectDto.getObjectType());
		}
		remoteCarReqDto.setObjectIdList(objIds);
		List<CarDto> carDtoList = carService.getByObjectIds(remoteCarReqDto);
		List<Long> carIds = carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
		List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(carIds, mapType);
//		List<CarStatusDto> carStatus = carStatusService.getByObjectType(userToken.getUserType(), userToken.getUserId(), targetUserId, mapType);
		JsonResult<List<CarStatusDto>> result = JsonResponseUtil.succ(carStatus);
//		result.setTime(System.currentTimeMillis());
		return result;
	}

	@ApiOperation(value = "根据群组id查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "objectId", value = "对象ID", dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "objectType", value = "对象类型", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "groupId", value = "分组ID", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getByGroupId", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<CarStatusDto>> getByGroupId(Long objectId,
													   Integer objectType,
													   @RequestParam(defaultValue = "0", required = false) Long groupId,
													   @RequestParam(defaultValue = "1", required = false) Integer mapType) {
		TokenUser userToken = getTokenUser();
		if (Objects.isNull(objectId)||Objects.isNull(objectType)){
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			objectId = objectDto.getObjectId();
			objectType = objectDto.getObjectType();
		}
		List<CarStatusDto> carStatus = carStatusService.getStatusByObjectTypeAndGroupId(objectId, objectType, groupId, mapType);
		JsonResult<List<CarStatusDto>> result = JsonResponseUtil.succ(carStatus);
//		result.setTime(System.currentTimeMillis());
		return result;
	}

	/**
	 * 外链-根据imei获取车辆状态
	 */
	@ApiOperation(value = "外链-根据imei获取车辆状态")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "imei", value = "imei", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getOuterChainCarStatus", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getOuterChainCarStatus(String imei, Integer mapType) {
		CarStatusDto carStatus = carStatusService.getCarStatusByImei(imei, mapType);
		CarOuterChainVo carOuterChainVo = BeanUtil.copyToEntity(carStatus, CarOuterChainVo.class);
		return JsonResponseUtil.succ(carOuterChainVo);
	}

	@Override
	@PostMapping("/getStatusByCarIds")
	public JsonResult<List<CarStatusResDto>> getStatusByCarIds(@RequestParam List<Long> targetCarIds, @RequestParam Integer mapType) {
		return JsonResponseUtil.succ(BeanUtil.copyToList(carStatusService.getCarStatusByCarIds(targetCarIds, mapType), CarStatusResDto.class));
	}

	@Override
	@GetMapping("/getOpenCarStatusByUserId")
	public JsonResult<List<com.swd.ljdw.api.pojo.device.CarStatusDto>> getOpenCarStatusByUserId(@RequestParam("targerUserId") Long targerUserId,
																								@RequestParam("mapType") Integer mapType) {
		try {
			return JsonResponseUtil.succ(BeanUtil.copyToList(this.getByUserId(targerUserId, mapType).getData(), com.swd.ljdw.api.pojo.device.CarStatusDto.class));
		} catch (BaseException e){
			log.error("getOpenCarStatusByUserId error,, targerUserId:{},mapType:{}", targerUserId, mapType, e);
			return JsonResponseUtil.fail(e.getErrorCode(), e.getTransCode(), e.getMessage(), null, null);
		} catch (Exception e){
			log.error("getOpenCarStatusByUserId error, targerUserId:{},mapType:{}", targerUserId, mapType, e);
			return JsonResponseUtil.fail(SourceErrorType.SERVICE);
		}
	}

	@Override
	public JsonResult<List<com.swd.ljdw.api.pojo.device.CarStatusDto>> getStatusByGroupId(Long targetEntId, Long groupId, Integer mapType) {
		return JsonResponseUtil.succ(carStatusService.getStatusByGroupId(targetEntId, groupId, mapType));
	}

}