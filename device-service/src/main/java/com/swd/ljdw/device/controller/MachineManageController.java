package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.MachineManageDto;
import com.swd.ljdw.device.entity.po.MachineManage;
import com.swd.ljdw.device.service.MachineManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 设备型号管理
 * @Author ZCone
 * @Since 2022/5/13 11:45
 */

@Api(tags = "设备型号管理")
@RestController
@RequestMapping("/machineManage")
@Deprecated
public class MachineManageController extends AbstractController {

    @Autowired
    private MachineManageService machineManageService;

    /**
     * 新增
     *
     * @param dto  入参
     * @return jsonResult
     */
    @ApiOperation(value = "新增设备管理")
    @ApiImplicitParam(name = "dto", value = "设备管理入参", dataType = "MachineManageDto", dataTypeClass = MachineManageDto.class)
    @PostMapping("/add")
    public JsonResult<Integer> addMachineManage(@RequestBody MachineManageDto dto) {
        dto.checkParam();
        TokenUser user = getTokenUser();
        //权限判断
        if (RoleUtils.isAdmin(user.getRoleId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        machineManageService.addMachineManage(dto);
        return JsonResponseUtil.succ();
    }

    /**
     * 更新
     *
     * @param dto  入参
     * @return jsonResult
     */
    @ApiOperation(value = "更新设备管理信息")
    @ApiImplicitParam(name = "dto", value = "设备管入参", dataType = "MachineManageDto", dataTypeClass = MachineManageDto.class)
    @PutMapping("/update")
    public JsonResult<Integer> updateMachineManage(@RequestBody MachineManageDto dto) {
        dto.checkParam();
        TokenUser user = getTokenUser();
        /** 权限判断 */
        if (RoleUtils.isAdmin(user.getRoleId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        Assert.notNull(dto.getId(), DetailedErrorType.PARAM_IS_NULL);
        machineManageService.updateMachineManage(dto);
        return JsonResponseUtil.succ();
    }

    /**
     * 分页查询所有设备管理信息
     *
     * @return jsonResult
     */
    @ApiOperation(value = "分页查询所有设备管理信息")
    @ApiImplicitParam(name = "dto", value = "设备管理入参", dataType = "MachineManageDto", dataTypeClass = MachineManageDto.class)
    @PostMapping("/getAll")
    public JsonResult<List<MachineManage>> getAll(@RequestBody MachineManageDto dto) {
        Integer count = machineManageService.countAll(dto);
        List<MachineManage> machineManages = new ArrayList<>();
        if (count > 0) {
            machineManages = machineManageService.getAll(dto);
        }
        JsonResult<List<MachineManage>> jsonResult = JsonResponseUtil.succ(machineManages);
        jsonResult.setTotal(count);
        jsonResult.setPageIndex(dto.getPageIndex());
        jsonResult.setPageSize(dto.getPageSize());
        return jsonResult;
    }

    /**
     * 根据id查询
     * @param id 主键id
     * @return jsonResult
     */
    @ApiOperation(value = "根据id查询设备管理信息")
    @ApiImplicitParam(name = "id", value = "主键id", dataType = "Long", dataTypeClass = Long.class)
    @PostMapping("/getById")
    public JsonResult<MachineManage> getById(Long id) {
        MachineManage machineManage = machineManageService.getById(id);
        return JsonResponseUtil.succ(machineManage);
    }

    /**
     * 删除单个设备管理
     *
     * @param id 主键id
     * @return jsonResult
     */
    @ApiOperation(value = "删除单个设备管理")
    @ApiImplicitParam(name = "id", value = "主键id", dataType = "Long", dataTypeClass = Long.class)
    @PostMapping("/delete")
    public JsonResult<Integer> deleteMachineManage(Long id) {
        TokenUser user = getTokenUser();
        //权限判断
        if (RoleUtils.isAdmin(user.getRoleId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);
        machineManageService.deleteMachineManage(id);
        return JsonResponseUtil.succ();
    }


}
