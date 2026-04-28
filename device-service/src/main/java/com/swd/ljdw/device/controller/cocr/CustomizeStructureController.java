package com.swd.ljdw.device.controller.cocr;

import cn.hutool.core.collection.CollectionUtil;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.controller.StructureController;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarGroupDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarGroupVo;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCarsDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorGroupVo;
import com.swd.ljdw.device.feign.CustomizeUserCarBoundService;
import com.swd.ljdw.device.service.StructureService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 定制用户设备树展示
 * 用户类型10（邮箱注册用户）走自定义逻辑，其余类型透传原有结构接口
 *
 * @author 20438
 */
@Api(tags = "定制用户设备树展示")
@RestController
@RequestMapping("/customer/structure")
public class CustomizeStructureController extends AbstractController {

	@Autowired
	private StructureController structureController;
	@Autowired
	private StructureService structureService;
	@Autowired
	private CustomizeUserCarBoundService customizeUserCarBoundService;

	@ApiOperation(value = "定位监控-根据设备分组id查询分组下的设备信息")
	@PostMapping(value = "/v2/getMonitorCars")
	public JsonResult<List<RemoteMonitorGroupVo>> getMonitorCars(@RequestBody RemoteMonitorCarsDto monitorCarsDto, HttpServletRequest request) {
		TokenUser tokenUser = getTokenUser();
		Integer userType = tokenUser.getUserType();
		String clientType = CommonUtil.getHeader(request, CommonUtil.CLIENT_TYPE);
		String appVersion = CommonUtil.getHeader(request, CommonUtil.APP_VERSION);

		if (Objects.equals(userType, UserConstant.USER_TYPE_EMAIL)) {
			// 从绑定表获取设备
			List<Long> carIds = this.getBindCarIdsByUser(tokenUser.getUserId());
			if (CollectionUtil.isEmpty(carIds)) {
				return JsonResponseUtil.succ(Collections.emptyList());
			}

			List<MonitorGroupVo> cusMonitorGroupVoList = structureService.getCustomizeUserMonitorCars(BeanUtil.copyToEntity(monitorCarsDto, MonitorCarsDto.class), carIds, tokenUser);
			return JsonResponseUtil.succ(BeanUtil.copyToList(cusMonitorGroupVoList, RemoteMonitorGroupVo.class));
		} else {
			return structureController.getMonitorCars(monitorCarsDto, clientType, appVersion);
		}
	}

	@ApiOperation(value = "定位监控-查询车辆分组和分组数量")
	@PostMapping(value = "/v2/getMonitorCarGroups")
	public JsonResult<List<RemoteMonitorCarGroupVo>> getMonitorCarGroups(@RequestBody RemoteMonitorCarGroupDto monitorCarGroupDto) {
		TokenUser tokenUser = getTokenUser();
		Integer userType = tokenUser.getUserType();
		if (Objects.equals(userType, UserConstant.USER_TYPE_EMAIL)) {
			// 从绑定表获取设备
			List<Long> carIds = this.getBindCarIdsByUser(tokenUser.getUserId());
			if (CollectionUtil.isEmpty(carIds)) {
				return JsonResponseUtil.succ(Collections.emptyList());
			}

			List<MonitorCarGroupVo> cusMonitorCarGroupVoList = structureService.getCustomizeMonitorCarGroups(BeanUtil.copyToEntity(monitorCarGroupDto, MonitorCarGroupDto.class), carIds, tokenUser);
			return JsonResponseUtil.succ(BeanUtil.copyToList(cusMonitorCarGroupVoList, RemoteMonitorCarGroupVo.class));
		} else {
			return structureController.getMonitorCarGroupsFeign(monitorCarGroupDto);
		}
	}

	@ApiOperation(value = "获取车辆分组结构和最后状态")
	@RequestMapping(value = "/v2/getCarGroupAndStatusV2", produces = "application/json;charset=UTF-8",
			method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatusV2(@RequestBody RemoteGetCarGroupReqDto reqDto) {
		TokenUser tokenUser = getTokenUser();
		Integer userType = tokenUser.getUserType();
		if (Objects.equals(userType, UserConstant.USER_TYPE_EMAIL)) {
			// 从绑定表获取设备
			List<Long> carIds = this.getBindCarIdsByUser(tokenUser.getUserId());
			if (CollectionUtil.isEmpty(carIds)) {
				return JsonResponseUtil.succ(Collections.emptyList());
			}

			List<CarGroupDto> cusCarGroupAndStatus = structureService.getCustomizeCarGroupAndStatus(reqDto, carIds, tokenUser);
			return JsonResponseUtil.succ(BeanUtil.copyToList(cusCarGroupAndStatus, RemoteGetCarGroupResDto.class));
		} else {
			return structureController.getCarGroupAndStatusV2(reqDto);
		}
	}

	/**
	 * 根据当前登录用户获取绑定的车辆id列表
	 */
	private List<Long> getBindCarIdsByUser(Long userId) {
		List<RemoteCustomizeUserCarBoundVo> boundList = customizeUserCarBoundService.selectListByUserId(userId);
		if (CollectionUtil.isEmpty(boundList)) {
			return Collections.emptyList();
		}
		return boundList.stream()
				.map(RemoteCustomizeUserCarBoundVo::getCarId)
				.filter(Objects::nonNull)
				.distinct()
				.collect(Collectors.toList());
	}

}