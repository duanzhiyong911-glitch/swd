package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteDeviceAttendanceDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Mayn
 */
@FeignClient (name = ServiceName.USER_SERVICE, path = RemoteDeviceAttendanceService.PATH)
public interface RemoteDeviceAttendanceService {

	String PATH = "/attendance";

	/**
	 * 根据设备IMEI获取考勤记录列表
	 *
	 * @param imei 设备唯一标识IMEI号
	 * @return 包含考勤记录列表的JsonResult对象，数据结构为List<RemoteDeviceAttendanceDto>
	 */
	@GetMapping("/listDeviceAttendanceByImei")
	JsonResult<List<RemoteDeviceAttendanceDto>> listDeviceAttendanceByImei (@RequestParam ("imei") String imei, @RequestParam (value = "pageIndex") Integer pageIndex, @RequestParam ("pageSize") Integer pageSize);

	/**
	 * 根据客户名称获取用户设备考勤记录列表
	 *
	 * @param customerName 客户名称
	 * @return 包含用户设备考勤记录列表的JsonResult对象，数据结构为List<RemoteDeviceAttendanceDto>
	 */
	@GetMapping("/listUserDeviceAttendanceByCustomerName")
	JsonResult<List<RemoteDeviceAttendanceDto>> listUserDeviceAttendanceByCustomerName(@RequestParam("customerName") String customerName);
}
