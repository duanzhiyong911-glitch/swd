package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasSearchReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasUpdateReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeImportRes;
import com.swd.ljdw.device.entity.dto.res.MachineAliasRes;
import com.swd.ljdw.device.service.MachineManageAliasService;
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
@Api(tags = "型号管理")
@RestController
@RequestMapping("/machineManageAlias")
public class MachineManageAliasController extends AbstractController {

	@Autowired
	private MachineManageAliasService machineManageAliasService;

	@Autowired
	private MachineTypeService machineTypeService;

	@ApiOperation("查询型号别名管理信息")
	@GetMapping("/getList")
	public JsonResult<List<MachineAliasRes>> getList(MachineManageAliasSearchReqDto machineManageAliasSearchReqDto) {
		IPage<MachineAliasRes> machineAliasResPageVO = machineManageAliasService.selectMachineAlias(getTokenUser().getEntId(), machineManageAliasSearchReqDto);
		return JsonResponseUtil.succ(machineAliasResPageVO.getRecords(), Math.toIntExact(machineAliasResPageVO.getTotal()));
	}

	@ApiOperation("新增型号别名管理信息")
	@OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
	@PostMapping("/insert")
	public JsonResult<Void> insert(@Valid @RequestBody MachineManageAliasInsertReqDto machineManageAliasInsertReqDto) {
		machineManageAliasService.insertMachineAlias(getTokenUser().getEntId(), machineManageAliasInsertReqDto);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("编辑型号别名管理信息")
	@PostMapping("/update")
	public JsonResult<Void> update(@Valid @RequestBody MachineManageAliasUpdateReqDto machineTypeAlias) {
		machineManageAliasService.updateMachineAlias(getTokenUser().getEntId(), machineTypeAlias);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("删除型号别名管理信息")
	@GetMapping("/delete")
	public JsonResult<Void> delete(@RequestParam("id") Long id) {
		machineManageAliasService.deleteMachineAlias(id);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("根据型号id获取型号别名信息")
	@GetMapping("/selectMachineAliasByMachineTypeId")
	public JsonResult<String> selectMachineAliasByMachineTypeId(@RequestParam("machineTypeId") Integer machineTypeId) {
		String machineTypeName = machineManageAliasService.selectMachineAliasByMachineTypeId(getTokenUser(), machineTypeId);
		return JsonResponseUtil.succ(machineTypeName);
	}

	@ApiOperation("新设备型号导入查询型号接口,包含别名")
	@GetMapping("/getAll")
	public JsonResult<List<MachineTypeImportRes>> getAll() {
		return JsonResponseUtil.succ(machineTypeService.getAllByUser(getTokenUser()));
	}
}