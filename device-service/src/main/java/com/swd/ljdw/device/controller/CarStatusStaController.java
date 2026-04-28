package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.pojo.CarStatus;
import com.swd.ljdw.device.entity.pojo.statussta.VolSta;
import com.swd.ljdw.device.service.CarFuntionService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.CarStatusUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 车辆状态统计
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "车辆状态统计")
@RestController
@RequestMapping("/carStatusSta")
public class CarStatusStaController extends AbstractController{
	@Autowired
	private CarStatusService carStatusService;
	@Autowired
	private CarService carService;
	@Autowired
	private CarFuntionService carFuntionService;
	@Autowired
	private RemoteEnterpriseService remoteEnterpriseService;

	
	/* 电压统计 */
	@ApiOperation("电压统计查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "groupId", value = "分组"),
			@ApiImplicitParam(name = "entId", value = "选取目标组织或其下级组织Id"),
			@ApiImplicitParam(name = "mapType", value = "地图类型(默认百度)"),
			@ApiImplicitParam(name = "rowCount", value = "每页显示数量（默认20）"),
			@ApiImplicitParam(name = "pageNO", value = "请求页数（默认第一页）")
	})
//	@RequiresPermissions("device:report:profession:voltage")
	@RequestMapping(value = "/volSta", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<VolSta>> volSta(@RequestParam(value = "entId", required = false) Long entId,
										   @RequestParam(value = "carId", required = false) Long carId,
										   @RequestParam(value = "groupId", required = false, defaultValue = "0") Long groupId,
										   @RequestParam(value = "mapType", required = false, defaultValue = "1") Integer mapType,
										   @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize,
										   @RequestParam(value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex
	) {
		TokenUser user = getTokenUser();
		if (carId != null) {
			// 版本校验
			List<RemoteValidCarVersionRespDto> invalidCars = carFuntionService.validCarVersion(
					new RemoteValidCarVersionReqDto(Collections.singletonList(carId),
							SaasFunctionIdConstant.SAAS_FUNCTION_VOLTAGE_STATISTICS));
			if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(carId)) {
				InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
						user.getEntId(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
				).getData();
				throw new BaseException("10070", "40005", "版本管控", informationCard);
			}
			return JsonResponseUtil.succ(Collections.singletonList(this.volStaBycarId(carId, mapType).getData()));
		}
		if(entId==null||entId==0){
			entId=user.getEntId();
		}
		List<com.swd.ljdw.api.pojo.location.third.CarDto> cars  = new ArrayList<>();
		List<VolSta> volStas = new ArrayList<>();
		Integer count = getGroupCarCount(entId, pageSize, pageIndex, groupId, user, cars);
		if(cars.isEmpty()){
			return JsonResponseUtil.succ(volStas, count);
		}
		List<Long> carIds = cars.stream().map(com.swd.ljdw.api.pojo.location.third.CarDto::getCarId).collect(Collectors.toList());
		List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(carIds, mapType);
		Map<Long,CarStatusDto> carStatusMap=new HashMap<>();
		if(!carStatuses.isEmpty()){
			for(CarStatusDto cs:carStatuses){
				carStatusMap.put(cs.getCarId(), cs);
			}
		}
		for(com.swd.ljdw.api.pojo.location.third.CarDto car:cars){
			VolSta volSta=new VolSta();
			volSta.setCarId(car.getCarId());
			volSta.setMachineName(car.getMachineName());
			CarStatusDto carStatus=carStatusMap.get(car.getCarId());
			if(carStatus!=null){
				volSta.setLon(carStatus.getLon());
				volSta.setLat(carStatus.getLat());
				volSta.setLonC(carStatus.getLonc());
				volSta.setLatC(carStatus.getLatc());
				CarStatus status = BeanUtil.copyToEntity(carStatus,CarStatus.class);
				volSta.setVol(CarStatusUtil.getExt("v", status));//电压
				volSta.setAcc(CarStatusUtil.getStatus(5, status));//ACC状态
			}
			volStas.add(volSta);
		}
		return JsonResponseUtil.succ(volStas, count);
	}
	
	/**
	 * 根据参数获取版本校验后的车辆总数和车辆列表
	 * @param entId
	 * @param pageSize
	 * @param pageIndex
	 * @param groupId
	 * @param user
	 * @param cars
	 * @return
	 */
	private Integer getGroupCarCount(Long entId, Integer pageSize, Integer pageIndex, Long groupId, TokenUser user, List<com.swd.ljdw.api.pojo.location.third.CarDto> cars) {
		int count = 0;
		if (user.getUserType() != UserConstant.USER_TYPE_CAR) {
			if (entId == null || entId ==0) {
				entId = user.getEntId();
			}
			// 版本校验
			List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = carFuntionService.listCarByVersionByMachineTypes(SaasFunctionIdConstant.SAAS_FUNCTION_VOLTAGE_STATISTICS, entId, 0, groupId, null, null, null, null, null);
			if (carDtos.isEmpty()) {
				throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
			}
			count = carDtos.size();
			// 分页
			if (pageSize != null && pageSize > 0) {
				carDtos = carDtos.subList((pageIndex - 1) * pageSize, Math.min(pageIndex * pageSize, count));
			}
			cars.addAll(carDtos);
			
		} else {
			// 版本校验
			List<RemoteValidCarVersionRespDto> invalidCars = carFuntionService.validCarVersion(
					new RemoteValidCarVersionReqDto(Collections.singletonList(user.getUserId()),
							SaasFunctionIdConstant.SAAS_FUNCTION_VOLTAGE_STATISTICS));
			if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(user.getUserId())) {
				InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
						user.getEntId(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
				).getData();
				throw new BaseException("10070", "40005", "版本管控", informationCard);
			}
			com.swd.ljdw.api.pojo.location.third.CarDto car = BeanUtil.copyToEntity(carService.getByCarId(user.getUserId()), com.swd.ljdw.api.pojo.location.third.CarDto.class);
			if (Objects.nonNull(car)) {
				count = 1;
				cars.add(car);
			}
		}
		return count;
	}

	@ApiOperation(value = "根据车辆ID查询电池电量信息")
	@ApiImplicitParams({
//			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "carId", value = "车辆ID"),
			@ApiImplicitParam(name = "mapType", value = "地图类型")
	})
	@RequestMapping(value = "/volStaBycarId", method = {RequestMethod.GET, RequestMethod.POST})
	@FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_VOLTAGE_STATISTICS, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
	public JsonResult<VolSta> volStaBycarId(Long carId,Integer mapType) {
		TokenUser user = getTokenUser();
		
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		
		/**权限判断*/
//		authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
		
		CarDto car = carService.getByCarId(carId);
		if (car == null) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		VolSta volSta = new VolSta();
		List<Long> carIds = new ArrayList<Long>();
		carIds.add(car.getCarId());
		
		/**查询最后状态*/
		if (carIds.size()>0) {
			List<CarStatusDto> carStatuList = carStatusService.getStatusByCarIds(carIds, mapType);
			
			Map<Long, CarStatusDto> carStatusMap = new HashMap<Long, CarStatusDto>();
			if (carStatuList.size() >0) {
				for(CarStatusDto cs: carStatuList) {
					carStatusMap.put(cs.getCarId(), cs);
				}
			}
		
		
		
        volSta.setCarId(car.getCarId());
        volSta.setMachineName(car.getMachineName());

        CarStatusDto carStatus = carStatusMap.get(car.getCarId());
        if (carStatus!=null) {
			volSta.setLon(carStatus.getLon());
			volSta.setLat(carStatus.getLat());
			volSta.setLonC(carStatus.getLonc());
			volSta.setLatC(carStatus.getLonc());
			CarStatus status = BeanUtil.copyToEntity(carStatus,CarStatus.class);
			volSta.setVol(CarStatusUtil.getExt("v", status));//电压
			volSta.setAcc(CarStatusUtil.getStatus(5, status)); //acc状态
		  }
        		
		} 	
		JsonResult result = JsonResponseUtil.succ(volSta);
		result.setTotal(1);
		return result;
	
	}

}