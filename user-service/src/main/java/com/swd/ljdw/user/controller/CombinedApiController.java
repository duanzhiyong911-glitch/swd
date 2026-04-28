package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.device.RemoteMachineTypeService;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.MachineTypeConvertor;
import com.swd.ljdw.user.entity.dto.CombinedMachineTypeAndMenuDto;
import com.swd.ljdw.user.entity.dto.res.MachineTypeResDto;
import com.swd.ljdw.user.entity.vo.MenuVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author huangjd
 * @date 2024/6/27 15:54
 */
@Api(tags = "整合多个接口")
@RestController
@RequestMapping("/combine")
public class CombinedApiController {

    @Autowired
    private RemoteMachineTypeService remoteMachineTypeService;
    @Autowired
    private MenuController menuController;

    @ApiOperation(value = "APP首页预加载数据",notes = "预加载数据")
    @GetMapping("/app/preLoad")
    public JsonResult<CombinedMachineTypeAndMenuDto> getAppPreLoadData() {
        List<RemoteMachineTypeResDto> machineTypeList =remoteMachineTypeService.getAll().getData();
        List<MachineTypeResDto> machineTypeResDtoList = MachineTypeConvertor.INSTANCE.RemoteMachineTypeResDtoListToMachineTypeResDtoList(machineTypeList);
        List<MenuVo> menuList = menuController.navAll().getData();
        return JsonResponseUtil.succ(new CombinedMachineTypeAndMenuDto(machineTypeResDtoList, menuList));
    }
}
