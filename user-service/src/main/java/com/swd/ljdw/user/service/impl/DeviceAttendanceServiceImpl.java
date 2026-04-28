package com.swd.ljdw.user.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.device.RemoteDeviceAttendanceDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import com.swd.ljdw.user.mapper.core.PunchRecordDao;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.DeviceAttendanceService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.EnterpriseService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 设备考勤服务实现类
 *
 * @description: 提供设备考勤相关服务实现
 * @author: yanliang
 * @create: 2025-06-18 15:20
 */
@Service
public class DeviceAttendanceServiceImpl implements DeviceAttendanceService {

	@Resource
	private PunchRecordDao punchRecordDao;

	@Resource
	private CarService carService;

	@Resource
	private EnterpriseService enterpriseService;

	@Resource
	private EmployeeService employeeService;

	/**
	 * 根据设备IMEI获取考勤信息列表
	 *
	 * @param imei 设备唯一标识IMEI号
	 * @return 设备考勤信息列表，若无数据返回空列表
	 */
	@Override
	public JsonResult<List<RemoteDeviceAttendanceDto>> listDeviceAttendanceByImei (String imei, Integer pageIndex, Integer pageSize, TokenUser tokenUser) {

		List<CarDto> carDtoList = carService.getByImeis(Collections.singletonList(imei));
		if (CollectionUtils.isEmpty(carDtoList)) {
			return JsonResponseUtil.succ(Collections.emptyList(), 0);
		}
		// 如果timeZone为null，默认使用东八区(28800秒)
		int timeZone = Objects.nonNull(tokenUser.getTimeZone()) ? tokenUser.getTimeZone() : 28800;

		Optional<CarDto> carDto = Optional.ofNullable(carDtoList.get(0));
		String machineName = carDto.map(CarDto::getMachineName).orElse("");
		String userName    = getUserName(carDtoList.get(0));

		Map<String, Object> params = buildParams(imei);
		IPage<PunchRecord> punchRecordPage = punchRecordDao.getListByParams(Page.of(pageIndex, pageSize), params);
		if (Objects.nonNull(punchRecordPage)) {
			long totalCount = punchRecordPage.getTotal();
			List<RemoteDeviceAttendanceDto> attendances = punchRecordPage
					.getRecords()
					.stream()
					.map(s -> convertToRemoteDeviceAttendanceDto(s, machineName, userName, timeZone))
					.collect(Collectors.toList());
			return JsonResponseUtil.succ(attendances, Integer.parseInt(String.valueOf(totalCount)));
		}

		return JsonResponseUtil.succ(Collections.emptyList(), 0);
	}

	@NotNull
	private static Map<String, Object> buildParams (String imei) {

		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		return params;
	}

	/**
	 * 将打卡记录实体转换为远程设备考勤数据传输对象
	 *
	 * @param punchRecord 打卡记录实体对象，包含原始考勤数据
	 * @param machineName 设备名称
	 * @param userName 用户姓名
	 * @return 组装完成的远程设备考勤数据传输对象，包含以下字段：
	 *         - machineName: 设备名称
	 *         - imei: 设备IMEI号
	 *         - name: 用户姓名
	 *         - punchDate: 格式化的打卡日期（yyyy-MM-dd）
	 *         - type: 打卡类型
	 *         - punchTime: 原始打卡时间
	 *         - lon/lat: 地理位置坐标
	 *         - state: 考勤状态
	 */
	private RemoteDeviceAttendanceDto convertToRemoteDeviceAttendanceDto (PunchRecord punchRecord, String machineName, String userName, Integer timeZone) {
		String localTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.parseDateTime(punchRecord.getPunchTime()), timeZone);
		String punchDate = DateUtil.formatDate(DateUtil.parseDateTime(localTime));
		return new RemoteDeviceAttendanceDto()
				.setMachineName(machineName)
				.setImei(punchRecord.getImei())
				.setName(userName)
				.setPunchDate(punchDate)
				.setPunchTime(localTime)
				.setType(punchRecord.getType())
				.setLon(punchRecord.getLon())
				.setLat(punchRecord.getLat())
				.setState(punchRecord.getState());
	}

	private String getUserName (CarDto carDto) {

		Long entId = Optional.ofNullable(carDto).map(CarDto::getEntId).orElse(null);
		if (Objects.isNull(entId)) {
			return null;
		}
		List<Employee>   allEmployee    = employeeService.getAllEmployee(entId);
		if (CollectionUtils.isEmpty(allEmployee)) {
			return null;
		}
		return allEmployee.get(0).getUserName();
	}

	/**
	 * 根据客户名称获取用户设备考勤信息列表
	 *
	 * @param customerName 客户名称
	 * @return 用户设备考勤信息列表，若无数据返回空列表
	 */
	@Override
	public List<RemoteDeviceAttendanceDto> listUserDeviceAttendanceByCustomerName (String customerName, TokenUser tokenUser) {
		if(StringUtils.isBlank(customerName)){
			return Collections.emptyList();
		}
		// 如果timeZone为null，默认使用东八区(28800秒)
		int timeZone = Objects.nonNull(tokenUser.getTimeZone()) ? tokenUser.getTimeZone() : 28800;
		customerName = StrUtil.trim(customerName);
		Enterprise enterprise = enterpriseService.getEnterpriseByName(customerName);
		if (Objects.isNull(enterprise)) {
			return Collections.emptyList();
		}
		List<CarDto> carDtoList = carService.getCarListByEntIds(Collections.singletonList(enterprise.getEntId()));
		List<String> imeiList = carDtoList.stream().map(CarDto::getImei).distinct().collect(Collectors.toList());
		Map<String, String> machineNameMap = carDtoList.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getMachineName));
		if(CollectionUtils.isEmpty(imeiList)){
			return Collections.emptyList();
		}
		return punchRecordDao
				.getByImeiList(imeiList)
				.stream()
				.map(p -> convertToDeviceAttendanceDto(p, machineNameMap, enterprise.getEntName(),timeZone))
				.collect(Collectors.toList());
	}

	private RemoteDeviceAttendanceDto convertToDeviceAttendanceDto (PunchRecord punchRecord, Map<String, String> machineNameMap, String entName,Integer timeZone) {
		String localTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.parseDateTime(punchRecord.getPunchTime()), timeZone);
		String punchDate = DateUtil.formatDate(DateUtil.parseDateTime(localTime));
		return new RemoteDeviceAttendanceDto()
				.setMachineName(machineNameMap.getOrDefault(punchRecord.getImei(), ""))
				.setImei(punchRecord.getImei())
				.setName(entName)
				.setPunchDate(punchDate)
				.setPunchTime(localTime)
				.setType(punchRecord.getType())
				.setLon(punchRecord.getLon())
				.setLat(punchRecord.getLat())
				.setState(punchRecord.getState());

	}
}
