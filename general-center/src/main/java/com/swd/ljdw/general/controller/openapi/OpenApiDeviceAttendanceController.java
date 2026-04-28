package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.device.RemoteDeviceAttendanceService;
import com.swd.ljdw.api.pojo.device.RemoteDeviceAttendanceDto;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @description: 开放api-设备考勤
 * @author: yanliang
 * @create: 2025-06-18 09:51
 **/
@RestController
@Slf4j
@RequestMapping ("/openapi/attendance")
@Api (tags = "开放api设备考勤",description = "开放接口-提供获取设备考勤相关接口")
public class OpenApiDeviceAttendanceController {

	@Resource
	private RemoteDeviceAttendanceService remoteDeviceAttendanceService;


	@ApiOperation(value = "根据imei号获取考勤记录",notes = "根据imei号分页获取考勤记录")
	@ApiImplicitParams ({@ApiImplicitParam (name = "imei", value = "设备imei号", required = true, example = "123", paramType = "query", dataType = "String"),
			@ApiImplicitParam (name = "pageIndex", value = "页码", required = true, example = "1", paramType = "query", dataType = "Integer"),
			@ApiImplicitParam (name = "pageSize", value = "每页条数", required = true,example = "20", paramType = "query", dataType = "Integer"),
			@ApiImplicitParam (name = "token", value = "token", required = false, example = "123", paramType = "query", dataType = "String")
	})
	@GetMapping ("/listDeviceAttendanceByImei")
	public JsonResult<List<RemoteDeviceAttendanceDto>> listDeviceAttendanceByImei (@RequestParam ("imei") @NotBlank (message = "imei号不允许为空") String imei,
			@RequestParam (value = "pageIndex")@NotBlank(message = "页码不允许为空") Integer pageIndex, @RequestParam ("pageSize")@NotBlank(message = "每条页数不允许为空") Integer pageSize,
			@RequestParam (value = "token", required = false) String token) {

		return remoteDeviceAttendanceService.listDeviceAttendanceByImei(imei, pageIndex, pageSize);
	}

	@ApiOperation (value = "根据客户名获取考勤记录",notes = "根据客户名获取考勤记录")
	@ApiImplicitParams ({@ApiImplicitParam (name = "customerName", value = "客户名", required = true, example = "张三", paramType = "query", dataType = "String"),
			@ApiImplicitParam (name = "token", value = "token", required = false, example = "123", paramType = "query", dataType = "String")})
	@GetMapping ("/listUserDeviceAttendanceByCustomerName")
	public JsonResult<List<RemoteDeviceAttendanceDto>> listUserDeviceAttendanceByCustomerName (@RequestParam ("customerName") @NotBlank (message = "客户名不允许为空") String customerName,
			@RequestParam (value = "token", required = false) String token) {

		return remoteDeviceAttendanceService.listUserDeviceAttendanceByCustomerName(customerName);
	}

}
