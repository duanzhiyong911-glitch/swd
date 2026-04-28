package com.swd.ljdw.general.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.po.LoginLog;
import com.swd.ljdw.general.entity.po.SysLog;
import com.swd.ljdw.general.mapper.sharding.LoginLogMapper;
import com.swd.ljdw.general.service.*;
import com.swd.ljdw.general.util.ImeiUtil;
import com.swd.ljdw.general.util.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LoginLogServiceImpl implements LoginLogService {
	@Autowired(required = false)
    private LoginLogMapper loginLogMapper;
	@Autowired
	private UserService userService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private AuthService authService;
	@Autowired
	private LanguageTransService languageTransService;

	private static final int BATCH_SIZE = 1000;

	private static final int CLEAR_INVALID_LIMIT = 5000;
	private static final int CLEAR_INVALID_MONTHS = 6;

	@Override
	public void insert(LoginLog loginLog) {
		if(StringUtils.isBlank(loginLog.getLoginTime())){
			loginLog.setLoginTime(DateTimeUtil.getUTCNowTime());
		}
		loginLogMapper.insert(loginLog);
	}

	@Override
	public IPage<LoginLog> queryPage(Integer type, Long id, String startTime, String endTime, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("type", type);
		params.put("id", id);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("date", DateTimeUtil.getYYMM(startTime));

		return loginLogMapper.queryPage(Page.of(pageNO, rowCount), params);
	}

	@Override
	public IPage<SysLog> queryPage(Page<LoginLog> page, SysLogReqDto logReq, TokenUser user) {

		String userName = logReq.getUserName();
        if (StringUtils.isNotBlank(userName) && ImeiUtil.isImei(userName)) {
			CarDto carDto = deviceService.getByImei(userName);
			if (Objects.isNull(carDto)) {
				return PageUtils.getEmptyPage(page);
			}
			if (!authService.checkDeviceAuth(user, carDto.getCarId())) {
				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
			}
			logReq.setFkIdType(FkIdType.DEVICE);
			logReq.setFkId(carDto.getCarId());
		} else if (StringUtils.isNotBlank(userName)){
			RemoteEmployeeBriefInfoDto remoteEmployeeBriefInfoDto = userService.getEmployeeByUserName(userName);
			if (Objects.isNull(remoteEmployeeBriefInfoDto)) {
				return PageUtils.getEmptyPage(page);
			}
			if (!authService.checkEntAuth(user, remoteEmployeeBriefInfoDto.getEntId())) {
				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
			}
			logReq.setFkIdType(FkIdType.EMPLOYEE);
			logReq.setFkId(remoteEmployeeBriefInfoDto.getEmployeeId());
		}

		if (Objects.nonNull(logReq.getEntId())) {
			if (!authService.checkEntAuth(user, logReq.getEntId())) {
				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
			}
		}else {
			logReq.setEntId(user.getEntId());
		}

		List<List<Long>> partition;
		if (Objects.equals(logReq.getSubUser(), Boolean.TRUE)) {
			List<Long> allChildId = userService.queryEntChildrenIdList(logReq.getEntId());
			partition = Lists.partition(allChildId, BATCH_SIZE);
		} else {
			partition = Collections.singletonList(Collections.singletonList(logReq.getEntId()));
		}

		IPage<LoginLog> loginLogPage = loginLogMapper.queryCrossPage(page, logReq, partition);

		int count = Math.toIntExact(loginLogPage.getTotal());
		if(count == 0) {
			return PageUtils.getEmptyPage(loginLogPage);
		}

		List<LoginLog> data = loginLogPage.getRecords();
		if(CollectionUtils.isEmpty(data)){
			return PageUtils.getEmptyPage(loginLogPage);
		}

		List<Long> employeeIdList = new ArrayList<>(data.size());
		List<Long> carIdList = new ArrayList<>(data.size());
		List<Long> enterpriseIdList = new ArrayList<>(data.size());
		for (LoginLog loginLog : data) {
			Integer fkIdType = loginLog.getFkIdType();
			Long fkId = loginLog.getFkId();
			if (Objects.equals(fkIdType, FkIdType.EMPLOYEE)) {
				employeeIdList.add(fkId);
			} else if (Objects.equals(fkIdType, FkIdType.DEVICE)) {
				carIdList.add(fkId);
			}
			enterpriseIdList.add(loginLog.getEntId());
		}

		List<RemoteEmployeeBriefInfoDto> employeeList = userService.getAllEmployeeByIds(employeeIdList);
		Map<Long, RemoteEmployeeBriefInfoDto> employeeMap = employeeList.stream()
				.collect(Collectors.toMap(RemoteEmployeeBriefInfoDto::getEmployeeId, Function.identity(), (oldVal, newVal) -> oldVal));

		List<CarDto> carList = deviceService.getByCarIds(carIdList);
		Map<Long, CarDto> carMap = carList.stream()
				.collect(Collectors.toMap(CarDto::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));

		List<RemoteEnterpriseBriefInfoDto> enterpriseList = userService.getEnterpriseByEntIdList(enterpriseIdList);
		Map<Long, RemoteEnterpriseBriefInfoDto> enterpriseMap = enterpriseList.stream()
				.collect(Collectors.toMap(RemoteEnterpriseBriefInfoDto::getEntId, Function.identity(), (oldVal, newVal) -> oldVal));

		return loginLogPage.convert(loginLog -> {
			SysLog sysLog = new SysLog();
			sysLog.setFkId(loginLog.getFkId());
			sysLog.setFkIdType(loginLog.getFkIdType());
			sysLog.setActionName(OperationType.LOGIN);
			sysLog.setCreateDate(loginLog.getLoginTime());
			sysLog.setIp(loginLog.getIp());
			sysLog.setModuleTitle(BusinessType.LOGIN);
			sysLog.setMethod("com.swd.ljdw.user.controller.UserController.login");
			sysLog.setSuccess(Boolean.TRUE);

			Integer fkIdType = loginLog.getFkIdType();
			Long fkId = loginLog.getFkId();
			if (Objects.equals(fkIdType, FkIdType.EMPLOYEE)) {
				RemoteEmployeeBriefInfoDto remoteEmployeeBriefInfoDto = employeeMap.get(fkId);
				if (Objects.nonNull(remoteEmployeeBriefInfoDto)) {
					sysLog.setUserName(remoteEmployeeBriefInfoDto.getUserName());
				}
			} else if (Objects.equals(fkIdType, FkIdType.DEVICE)) {
				CarDto carDto = carMap.get(fkId);
				if (Objects.nonNull(carDto)) {
					sysLog.setUserName(carDto.getImei());
				}
			}

			RemoteEnterpriseBriefInfoDto remoteEnterpriseBriefInfoDto = enterpriseMap.get(loginLog.getEntId());
			if (Objects.nonNull(remoteEnterpriseBriefInfoDto)) {
				sysLog.setEntName(remoteEnterpriseBriefInfoDto.getEntName());
				sysLog.setEntType(userService.isSwdAdmin(sysLog.getEntId()) ? 5 : remoteEnterpriseBriefInfoDto.getEntType());
			} else if (Objects.equals(FkIdType.DEVICE, sysLog.getFkIdType())) {
				sysLog.setEntType(4);
			}
			return sysLog;
		});
	}

	@Override
	public void clearInvalid() {
		LocalDateTime invalidDateTime = LocalDateTime.now().minusMonths(CLEAR_INVALID_MONTHS);
		String invalidDateTimeStr = invalidDateTime.format(DateTimeUtil.GENERAL_FORMATTER);
		int count;
		do {
			count = loginLogMapper.clearInvalidLimit(invalidDateTimeStr, CLEAR_INVALID_LIMIT);
			log.info("清除无效loginLog {}条", count);
		} while (count > 0);
	}

	@Override
	public List<LoginLog> queryByLoginTime(String loginTime) {
		if (StringUtils.isBlank(loginTime)) {
			return Collections.emptyList();
		}
		return loginLogMapper.queryByLoginTime(loginTime);
	}
}

