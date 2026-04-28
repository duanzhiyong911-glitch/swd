package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.TerminalConfigReqDto;
import com.swd.ljdw.device.entity.dto.res.TerminalConfigResDto;
import com.swd.ljdw.device.service.TerminalConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author LSY
 * @since 2024/11/4
 */
@Api("终端配置")
@RestController
@RequestMapping("/terminalConfig")
public class TerminalConfigController {

    @Autowired
    private TerminalConfigService terminalConfigService;

    @ApiOperation("根据车辆id获取终端配置")
    @GetMapping("/getTerminalConfig")
    public JsonResult<TerminalConfigResDto> getTerminalConfig(@ApiParam(value = "车辆id", required = true) @RequestParam Long carId) {
        return JsonResponseUtil.succ(terminalConfigService.getTerminalConfig(carId));
    }

    @ApiOperation("设置终端配置")
    @PostMapping("/updateTerminalConfig")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @FunctionVersionCheck(functionId = 1070, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Void> updateTerminalConfig(@Valid @RequestBody TerminalConfigReqDto terminalConfig) {
        terminalConfigService.updateTerminalConfig(terminalConfig);
        return JsonResponseUtil.succ();
    }

}
