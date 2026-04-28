package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteMachineTypeService;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 设备类型
 * 
 * @author Leon 2017年2月24日 下午5:51:05
 */
@Api(tags = "设备类型")
@RestController
@RequestMapping(RemoteMachineTypeService.PATH)
public class MachineTypeController extends AbstractController implements RemoteMachineTypeService {

	@Autowired
	private MachineTypeService machineTypeService;

	@ApiOperation(value = "设备类型查询接口")
	@GetMapping("/getAll")
	public JsonResult<List<RemoteMachineTypeResDto>> getAll() {
		List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType(getTokenUser());
		return JsonResponseUtil.succ(BeanUtil.copyToList(machineTypes, RemoteMachineTypeResDto.class));
	}

	@ApiOperation(value = "根据id查询设备类型")
	@RequestMapping(value = "/getById", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<RemoteMachineTypeResDto> getById(@RequestParam("machineTypeId") Integer machineTypeId) {
		TokenUser userToken = getTokenUser();
		//校验
		Assert.notNull(machineTypeId, DetailedErrorType.PARAM_IS_NULL);
		MachineType machineTypeDb = machineTypeService.getByMachineTypeId(machineTypeId);
		Optional.ofNullable(machineTypeDb).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		if (Objects.equals(machineTypeDb.getBuzType(), userToken.getBuzType())) {
			return JsonResponseUtil.succ(BeanUtil.copyToEntity(machineTypeDb, RemoteMachineTypeResDto.class));
		} else {
			return JsonResponseUtil.succ();
		}
	}

	@Override
	public JsonResult<RemoteMachineTypeResDto> getByIdWithoutBuzType(Integer machineTypeId) {
		Assert.notNull(machineTypeId, DetailedErrorType.PARAM_IS_NULL);
		MachineType machineTypeDb = machineTypeService.getByMachineTypeId(machineTypeId);
		return JsonResponseUtil.succ(BeanUtil.copyToEntity(machineTypeDb, RemoteMachineTypeResDto.class));
	}

	@Override
	@GetMapping("/getAllByBuzType")
	public JsonResult<List<RemoteMachineTypeResDto>> getAllByBuzType(Integer buzType) {
		List<MachineType> machineTypes = machineTypeService.getAllByBuzType(buzType);
		return JsonResponseUtil.succ(BeanUtil.copyToList(machineTypes, RemoteMachineTypeResDto.class));
	}

}