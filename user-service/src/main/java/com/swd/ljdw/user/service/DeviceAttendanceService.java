package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.RemoteDeviceAttendanceDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import java.util.List;

public interface DeviceAttendanceService {

	/**
	 * 根据IMEI获取远程设备考勤信息列表。
	 *
	 * @param imei 设备的唯一标识符IMEI
	 * @return 包含远程设备考勤信息的列表，列表中的每个元素都是RemoteDeviceAttendanceDto类型
	 */
	JsonResult<List<RemoteDeviceAttendanceDto>> listDeviceAttendanceByImei (String imei, Integer pageIndex, Integer pageSize, TokenUser tokenUser);

	/**
	 * 根据客户名称获取用户设备考勤信息列表
	 *
	 * @param customerName 客户名称
	 * @return 包含用户设备考勤信息的列表，列表中的每个元素都是RemoteDeviceAttendanceDto类型
	 */
	List<RemoteDeviceAttendanceDto> listUserDeviceAttendanceByCustomerName (String customerName,TokenUser tokenUser);
}
