package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.constant.UserFenceConstant;
import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.entity.dto.res.CarMachineAlarmVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.MachineAlarmService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 风控告警统计
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "风控告警统计")
@RestController
@RequestMapping("/fkAlarm")
public class FKAlarmController extends AbstractController{

	@Autowired
	private DeviceService deviceService;
	@Autowired
	private UserService userService;
	@Autowired
	private MachineAlarmService machineAlarmService;
	@Autowired
	private AuthService authService;
	@Autowired
	private EnterpriseService enterpriseService;

	/* 获取二押点告警 */
//	@ApiOperation(value = "获取二押点告警")
//	@ApiImplicitParams({
//			@ApiImplicitParam(name = "carId", value = "车辆ID"),
//			@ApiImplicitParam(name = "alarmTypes", value = "告警类型"),
//			@ApiImplicitParam(name = "startTime", value = "开始时间"),
//			@ApiImplicitParam(name = "endTime", value = "结束时间"),
//			@ApiImplicitParam(name = "rowCount", value = "每页行数"),
//			@ApiImplicitParam(name = "pageNO", value = "页码")
//	})
//	@RequestMapping(value = "/getUserFenceAlarmPage", method = {RequestMethod.GET, RequestMethod.POST})
//	public JsonResult getByCarIdsAndAlarmTypesPage(Long carId, String alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO) {
//		User userToken = getUser();
//		Assert.hasLength(alarmTypes, DetailedErrorType.PARAM_IS_NULL);
//		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
//		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
//
//		if (rowCount == null) {
//			rowCount = 20;
//		}
//		if (pageNO == null) {
//			pageNO = 1;
//		}
//
//		List<Integer> alarmTypeArray= StringUtil.getIntegerList(alarmTypes);
//
//		List<Long> carIds=new ArrayList<Long>();
//		if(carId!=null){
//			/** 权限判断 */
//			authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
//			carIds.add(carId);
//		}else{
//			/**查询当前用户所有车辆*/
//			List<Long> userIds=userService.getAllChildId(userToken.getUserId());
//			List<RemoteCarResDto> cars= deviceService.getByUserIds(userIds);
//			for(RemoteCarResDto car:cars){
//				carIds.add(car.getCarId());
//			}
//		}
//
//		/** 总数 */
//		Integer count = 0;
//		if(carIds.size()<=0){
//			return JsonResponseUtil.succ(Collections.emptyList(), 0);
//		}
//
//		IPage<MachineAlarm> machineAlarmPage = machineAlarmService.getByCarIdsAndAlarmTypesPage(carIds, alarmTypeArray, startTime, endTime, rowCount, pageNO);
//		List<MachineAlarm> machineAlarms= machineAlarmPage.getRecords();
//		if (CollectionUtils.isEmpty(machineAlarms)) {
//			return JsonResponseUtil.succ(Collections.emptyList(), 0);
//		}
//		/**查询车辆信息*/
//		List<RemoteCarResDto> cars= deviceService.queryByCarIdBatch(carIds);
//		/**组装数据*/
//		Map<Long,RemoteCarResDto> carMap=new HashMap<>();
//		for(RemoteCarResDto car:cars){
//			carMap.put(car.getCarId(), car);
//		}
//		List<CarMachineAlarmVo> carMachineAlarms = new ArrayList<>();
//		for(MachineAlarm ma:machineAlarms){
//			RemoteCarResDto car=carMap.get(ma.getCarId());
//			if(car!=null){
//				CarMachineAlarmVo ca=new CarMachineAlarmVo();
//				ca.setCarId(carId);
//				ca.setCarNO(car.getCarNO());
//				ca.setImei(car.getImei());
//				ca.setMachineName(car.getMachineName());
//				ca.setMachineType(car.getMachineType());
//				ca.setUserId(car.getUserId());
//				ca.setUserName(car.getUserName());
//				ca.setAlarmTime(DateTimeUtil.DateTimeToString(ma.getAlarmTime()));
//				ca.setAlarmType(ma.getAlarmType());
//				ca.setDir(ma.getDir());
//				ca.setLat(ma.getLat());
//				ca.setLon(ma.getLon());
//				ca.setPointTime(DateTimeUtil.DateTimeToString(ma.getPointTime()));
//				ca.setPointType(ma.getPointType());
//				ca.setRemark(ma.getRemark());
//				ca.setSpeed(ma.getSpeed());
//
//				carMachineAlarms.add(ca);
//			}
//		}
//		return JsonResponseUtil.succ(carMachineAlarms, count);
//	}
	
	/* 获取告警车辆数据 */
	@ApiOperation(value = "获取告警车辆数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "carId", value = "车辆ID"),
			@ApiImplicitParam(name = "alarmTypes", value = "告警类型"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间")
	})
	@RequestMapping(value = "/getUserFenceAlarmExport", method = {RequestMethod.GET, RequestMethod.POST})
	public void getByCarIdsAndAlarmTypesExport(Long carId,String alarmTypes, String startTime, String endTime,HttpServletResponse response) {
		TokenUser userToken = getTokenUser();
		Assert.hasLength(alarmTypes, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		/*导出标题,国际化*/
		List<String[]> result=new ArrayList<String[]>();
		String lang=userToken.getLang().toUpperCase();
		if(lang.contains("CN")){
			String[] titiles={"车牌号","所属账号","设备名称","IMEI","设备型号","二押点类型","二押点名称","时间","位置"};
			result.add(titiles);
		} else if (lang.contains("HK") || lang.contains("TW")) {
			String[] titiles={"車牌號","所屬帳號","設備名稱","IMEI","設備型號","二押点類型", "二押點名稱","時間","位置"};
			result.add(titiles);
		}else{
			String[] titiles={"Plate No.","Account","Target","IMEI","Model","Mortgage Point type","Mortgage Point name","Time","Position"};
			result.add(titiles);
		}
		List<Integer> alarmTypeArray=StringUtil.getIntegerList(alarmTypes);
		List<Long> carIds=new ArrayList<>();
		if(carId!=null){
			/** 权限判断 */
			authService.checkDeviceAuth(userToken, carId);
			carIds.add(carId);
		}else{
			/** TDDO 优化 查询当前用户所有车辆*/
//			List<Long> entIds=userService.getAllChildId(userToken.getEntId());
			EnterpriseDto enterprise = enterpriseService.getEnterpriseById(userToken.getEntId());
			List<RemoteCarResDto> cars= deviceService.getBySubFlag(userToken.getEntId(), 1, enterprise.getParentLink());
			carIds = cars.stream().map(RemoteCarResDto::getCarId).collect(Collectors.toList());
		}
		if (CollectionUtils.isEmpty(carIds)) {
			ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
			return;
		}
		List<MachineAlarm> machineAlarms = machineAlarmService.getByCarIdsAndAlarmTypes(carIds, alarmTypeArray, startTime, endTime);
		if (CollectionUtils.isEmpty(machineAlarms)) {
			ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
			return;
		}
		/**查询车辆信息*/
		List<RemoteCarResDto> cars = deviceService.queryByCarIdBatch(carIds);
		/**组装数据*/
		Map<Long,RemoteCarResDto> carMap=new HashMap<>();
		for(RemoteCarResDto car:cars){
			carMap.put(car.getCarId(), car);
		}
		List<CarMachineAlarmVo> carMachineAlarms = new LinkedList<>();
		for(MachineAlarm ma:machineAlarms){
			RemoteCarResDto car=carMap.get(ma.getCarId());
			if(car!=null){
				CarMachineAlarmVo ca=new CarMachineAlarmVo();
				ca.setCarId(carId);
				ca.setCarNO(car.getCarNO());
				ca.setImei(car.getImei());
				ca.setMachineName(car.getMachineName());
				ca.setMachineType(car.getMachineType());
				ca.setUserId(car.getUserId());
				ca.setUserName(car.getUserName());
				ca.setAlarmTime(DateTimeUtil.DateTimeToString(ma.getAlarmTime()));
				ca.setAlarmType(ma.getAlarmType());
				ca.setDir(ma.getDir());
				ca.setLat(ma.getLat());
				ca.setLon(ma.getLon());
				ca.setPointTime(DateTimeUtil.DateTimeToString(ma.getPointTime()));
				ca.setPointType(ma.getPointType());
				ca.setRemark(ma.getRemark());
				ca.setSpeed(ma.getSpeed());
				carMachineAlarms.add(ca);
			}
		}
		if (CollectionUtils.isEmpty(carMachineAlarms)) {
			ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
			return;
		}
		/**解析设备类型名称*/
		List<RemoteMachineTypeResDto> machineTypes=deviceService.getAll();
		Map<Integer,RemoteMachineTypeResDto> machineTypeMap=new HashMap<>();
		for(RemoteMachineTypeResDto m:machineTypes){
			machineTypeMap.put(m.getMachineTypeId(), m);
		}
		for(CarMachineAlarmVo cma:carMachineAlarms){
			RemoteMachineTypeResDto machineType=machineTypeMap.get(cma.getMachineType());
			/*时间国际化*/
			String alarmTime= DateTimeUtil.convertUtc0ToLocalTime(cma.getAlarmTime(), userToken.getTimeZone(), userToken.getTimeScale());
			/*二押点数据*/
			String userFenceType="";
			String userFenceName="";
			if(cma.getRemark()!=null){
				String[] userFenceArray=cma.getRemark().split(",");
				if(userFenceArray.length==2){
					String userFenceTypeString= UserFenceConstant.getUserFenceType(userFenceArray[1], lang);
					if(userFenceTypeString!=null){
						userFenceType=userFenceTypeString;
					}
					userFenceName=userFenceArray[0];
				}
			}
			String location = PlatformConstant.foreignURL+cma.getLat()+","+cma.getLon();
			if (lang.contains("CN")) {//国内
				location =  PlatformConstant.interiorURL+PlatformConstant.latStr+cma.getLat()+"&"+PlatformConstant.lngStr+cma.getLon();
			}
			String[] paramArray={cma.getCarNO(),cma.getUserName(),cma.getMachineName(),cma.getImei(),machineType==null?"":machineType.getMachineTypeName(),userFenceType,userFenceName,alarmTime,location};
			result.add(paramArray);
		}
		
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}
}