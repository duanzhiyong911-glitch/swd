package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.device.RemoteDeviceAttendanceService;
import com.swd.ljdw.api.pojo.device.RemoteDeviceAttendanceDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.service.DeviceAttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.List;

/**
 * @description: 设备考勤
 * @author: yanliang
 * @create: 2025-06-18 15:18
 **/
@RestController
@Slf4j
@RequestMapping ("/attendance")
@Tag (name = "设备考勤",description = "开放接口-提供获取设备考勤相关接口")
public class DeviceAttendanceController extends AbstractController implements RemoteDeviceAttendanceService {

	@Resource
	private DeviceAttendanceService deviceAttendanceService;

	@Operation (summary = "根据imei号获取考勤记录", description = "根据imei号获取设备下所有考勤记录，并返回考勤记录列表",
			parameters = {@Parameter (name = "imei", description = "设备imei号", required = true),
					@Parameter (name = "pageIndex", description = "页码", required = true),
					@Parameter (name = "pageSize", description = "每页条数", required = true)})
	@GetMapping ("/listDeviceAttendanceByImei")
	@Override
	public JsonResult<List<RemoteDeviceAttendanceDto>> listDeviceAttendanceByImei (@RequestParam ("imei") String imei,
			@RequestParam (value = "pageIndex") Integer pageIndex, @RequestParam ("pageSize") Integer pageSize) {
		TokenUser tokenUser = getTokenUser();
		return deviceAttendanceService.listDeviceAttendanceByImei(imei, pageIndex, pageSize,tokenUser);
	}

	@Operation (summary = "根据客户名获取考勤记录", description = "根据用户名获取用户下所有设备考勤记录，并返回考勤记录列表",
			parameters = {@Parameter (name = "customerName", description = "客户名", required = true)})
	@GetMapping ("/listUserDeviceAttendanceByCustomerName")
	@Override
	public JsonResult<List<RemoteDeviceAttendanceDto>> listUserDeviceAttendanceByCustomerName (@RequestParam ("customerName") String customerName){
		TokenUser tokenUser = getTokenUser();
		return JsonResponseUtil.succ(deviceAttendanceService.listUserDeviceAttendanceByCustomerName(customerName,tokenUser));
	}



}
