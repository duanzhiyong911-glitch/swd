package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.MachineTypeConvertor;
import com.swd.ljdw.device.entity.dto.req.MachineSettingReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeUpdateReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineSettingResDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.service.MachineTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 型号配置相关接口
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "型号配置")
@RestController
@RequestMapping("/machineSetting")
public class MachineSettingController extends AbstractController {

	@Autowired
	private MachineTypeService machineTypeService;

	/* 查询详细 */
	@ApiOperation("查询型号配置列表")
	@GetMapping(value = "/getList")
	public JsonResult<List<MachineSettingResDto>> getList(MachineSettingReqDto machineSettingReqDto) {
		processingDeviceType(machineSettingReqDto);
		IPage<MachineSettingResDto> machineSettingPage = machineTypeService.getMachineSettingPage(machineSettingReqDto);
		return JsonResponseUtil.succ(machineSettingPage.getRecords(), Math.toIntExact(machineSettingPage.getTotal()));
	}

	/* 查询型号别名配置列表 */
	@ApiOperation("查询型号别名配置列表")
	@GetMapping(value = "/getAliasList")
	public JsonResult<List<MachineSettingResDto>> getAliasList(MachineSettingReqDto machineSettingReqDto) {
		TokenUser tokenUser = getTokenUser();
		processingDeviceType(machineSettingReqDto);
		IPage<MachineSettingResDto> machineSettingPage = machineTypeService.getMachineAliasSettingPage(tokenUser, machineSettingReqDto);
		return JsonResponseUtil.succ(machineSettingPage.getRecords(), Math.toIntExact(machineSettingPage.getTotal()));
	}

	private static void processingDeviceType(MachineSettingReqDto machineSettingReqDto) {
		Integer deviceType = machineSettingReqDto.getDeviceType();
		if (deviceType == null) {
			return;
		}
		switch (deviceType) {
			case 1:
				machineSettingReqDto.setWireless(Boolean.FALSE);
				machineSettingReqDto.setBaseType(Boolean.TRUE);
				machineSettingReqDto.setMachineType(YesOrNoConstant.NO);
				break;
			case 2:
				machineSettingReqDto.setWireless(Boolean.TRUE);
				machineSettingReqDto.setBaseType(Boolean.TRUE);
				machineSettingReqDto.setMachineType(YesOrNoConstant.NO);
				break;
			case 3:
				machineSettingReqDto.setMachineType(YesOrNoConstant.YES);
				break;
			default:
				break;
		}
	}

	@ApiOperation("查询型号配置详单")
	@GetMapping(value = "/info")
	public JsonResult<MachineType> info(@RequestParam("machineTypeId") Integer machineTypeId) {
		Assert.notNull(machineTypeId, DetailedErrorType.PARAM_IS_NULL);
		MachineType machineType = machineTypeService.info(machineTypeId);
		return JsonResponseUtil.succ(machineType);
	}

	@ApiOperation("删除型号")
	@OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.DELETE)
	@GetMapping(value = "/deleteByMachineTypeId")
	public JsonResult<Void> deleteByMachineTypeId(@RequestParam(value = "machineTypeId") Integer machineTypeId) {
		machineTypeService.updateDeleteByMachineType(machineTypeId);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("新增型号配置")
	@OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
	@PostMapping(value = "/insert")
	public JsonResult<Void> insert(@Valid @RequestBody MachineTypeInsertReqDto machineTypeReqDto) {
		machineTypeService.insertMachineType(MachineTypeConvertor.INSTANCE.fromMachineTypeInsertReqDto(machineTypeReqDto));
		return JsonResponseUtil.succ();
	}

	@ApiOperation("更新型号配置")
	@PostMapping(value = "/update")
	@OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
	public JsonResult<Void> update(@Valid @RequestBody MachineTypeUpdateReqDto machineTypeReqDto) {
		machineTypeService.updateMachineType(MachineTypeConvertor.INSTANCE.fromMachineTypeUpdateReqDto(machineTypeReqDto));
		return JsonResponseUtil.succ();
	}
}