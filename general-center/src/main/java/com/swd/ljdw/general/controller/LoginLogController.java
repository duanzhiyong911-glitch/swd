package com.swd.ljdw.general.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.general.RemoteLoginLogService;
import com.swd.ljdw.api.pojo.general.LoginLogVo;
import com.swd.ljdw.api.pojo.general.RemoteLoginLogDto;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.convertor.LoginLogConvertor;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.po.LoginLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.general.service.DeviceService;
import com.swd.ljdw.general.service.LoginLogService;
import com.swd.ljdw.general.service.UserService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.ImeiUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 登录日志
 * 
 * @author Leon 2017年2月24日 下午5:51:05
 */
@Api(tags = "登录日志")
@RestController
@RequestMapping(RemoteLoginLogService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class LoginLogController extends AbstractController implements RemoteLoginLogService {
	@Autowired
	private LoginLogService loginLogService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private UserService userService;

	@ApiOperation(value = "分页查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "name", value = "名称"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间"),
			@ApiImplicitParam(name = "rowCount", value = "每页行数"),
			@ApiImplicitParam(name = "pageNO", value = "页码")
	})
	@PostMapping("/queryPage")
	public JsonResult<List<LoginLogVo>> queryPagePost(String name, String startTime, String endTime, Integer rowCount, Integer pageNO) {
		return doQueryPage(name, startTime, endTime, rowCount, pageNO);
	}

	/* 分页查询 */
	@Override
	@ApiOperation(value = "分页查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "name", value = "名称"),
			@ApiImplicitParam(name = "startTime", value = "开始时间"),
			@ApiImplicitParam(name = "endTime", value = "结束时间"),
			@ApiImplicitParam(name = "rowCount", value = "每页行数"),
			@ApiImplicitParam(name = "pageNO", value = "页码")
	})
	public JsonResult<List<LoginLogVo>> queryPage(@RequestParam("name") String name, @RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime,
												  @RequestParam("rowCount") Integer rowCount, @RequestParam("pageNO") Integer pageNO) {
		return doQueryPage(name, startTime, endTime, rowCount, pageNO);
	}

	private JsonResult<List<LoginLogVo>> doQueryPage(String name, String startTime, String endTime, Integer rowCount, Integer pageNO) {
		User userToken = getUser();
		Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);

		if (!UserConstant.ACCOUNT_ADMIN.equals(userToken.getUserType())) {
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}

		if (rowCount == null) {
			rowCount = 20;
		}
		if (pageNO == null) {
			pageNO = 1;
		}

		Integer type = null;
		Long id = null;

		/** 判断是用户还是单车 */
		Boolean isImei = ImeiUtil.isImei(name);
		if (isImei) {
			CarDto car = deviceService.getByImei(name);
			if (car == null) {
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			} else {
				type = UserConstant.ACCOUNT_CAR;
				id = car.getCarId();
			}
		} else {
			User user = userService.getByName(name);
			if (user == null) {
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			} else {
				type = user.getUserType();
				id = user.getUserId();
			}
		}

		IPage<LoginLog> loginLogs = loginLogService.queryPage(type, id, startTime, endTime, rowCount, pageNO);

		return JsonResponseUtil.succ(LoginLogConvertor.INSTANCE.toVoList(loginLogs.getRecords()), Math.toIntExact(loginLogs.getTotal()));
	}

	@Override
	@GetMapping("/queryByLoginTime")
	public JsonResult<List<RemoteLoginLogDto>> queryByLoginTime(@RequestParam("loginTime") @NotBlank String loginTime) {
		return JsonResponseUtil.succ(BeanUtil.copyToList(loginLogService.queryByLoginTime(loginTime), RemoteLoginLogDto.class));
	}
}