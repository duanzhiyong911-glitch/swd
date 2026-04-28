package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarRenewService;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.po.CarRenew;
import com.swd.ljdw.device.entity.dto.CarRenewReqDto;
import com.swd.ljdw.device.entity.pojo.query.CarRenewReq;
import com.swd.ljdw.device.service.CarRenewService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 续费记录
 * @author: saiuna
 * @Date: 2020/11/12  16:14
 */
@Api(tags = "续费记录")
@RestController
@RequestMapping(RemoteCarRenewService.PATH)
public class CarRenewController extends AbstractController implements RemoteCarRenewService {
	@Autowired
	private CarRenewService carRenewService;

	@ApiOperation(value = "获取车辆续费列表")
	@GetMapping("/list")
	public JsonResult<List<CarRenew>> getRenewList(CarRenewReqDto params) {
		TokenUser user = getTokenUser();
		params.setUserId(user.getUserId());
		params.setUserType(user.getUserType());
		//总数
		Integer count = carRenewService.getRenewListCount(params);
		if (count > 0) {
			List<CarRenew> renewList = carRenewService.getRenewList(params);
			JsonResult<List<CarRenew>> result = JsonResponseUtil.succ(renewList);
			result.setTotal(count);
			return result;
		}
		JsonResult<List<CarRenew>> result = JsonResponseUtil.succ(Collections.emptyList());
		result.setTotal(0);
		return result;
	}


	@ApiOperation(value = "更新车辆续费信息")
	@PostMapping("/update")
	public JsonResult<Integer> updateRenew() {
		TokenUser user = getTokenUser();
		carRenewService.updateRenewRead(user);
		return JsonResponseUtil.succ();
	}

	@Override
	@PostMapping(value = "/getRenewMsgByDetailId")
	public JsonResult<List<RemoteCarRenewMsgResDto>> getRenewMsgByDetailId(@RequestBody RemoteCarRenewMsgReqDto reqDto) {
		CarRenewReq params = new CarRenewReq();
		params.setDetailId(reqDto.getDetailId());
		params.setPageIndex(reqDto.getPageIndex());
		params.setPageSize(reqDto.getPageSize());
		JsonResult<List<RemoteCarRenewMsgResDto>> result = JsonResponseUtil.succ();
		Integer count = carRenewService.getRenewMsgCount(params);
		List<CarRenew> carRenewList = count > 0 ? carRenewService.getRenewMsgByUuid(params) : new ArrayList<>();
		result.setData(BeanUtil.copyToList(carRenewList, RemoteCarRenewMsgResDto.class));
		result.setTotal(count);
		result.setPageIndex(reqDto.getPageIndex());
		result.setPageSize(reqDto.getPageSize());
		return result;
	}


}