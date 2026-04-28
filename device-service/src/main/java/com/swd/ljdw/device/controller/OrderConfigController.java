package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.service.RemoteControlService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/23
 */
@Api(tags = "指令配置")
@RestController()
@RequestMapping("/orderConfig")
public class OrderConfigController extends AbstractController {
    @Autowired
    private RemoteControlService remoteControlService;

    @ApiOperation("指令配置页面查询接口")
    @GetMapping("/getOrderConfigPage")
    public JsonResult<List<OrderConfigResDto>> getOrderConfigPage(GetOrderConfigReqDto dto) {
        // TODO 暂时去掉权限
//        isAdmin();
        // @RequestHeader(value = "Accept-Language", defaultValue = "en") String lang
        TokenUser user = getTokenUser();
        String langCode = LangConstant.getTransLanCode(user.getLang());
        PageVO<OrderConfigResDto> orderConfigPage = remoteControlService.getOrderConfigPage(langCode, dto);
        return JsonResponseUtil.succ(orderConfigPage.getData(), Math.toIntExact(orderConfigPage.getTotal()));
    }

    @ApiOperation("指令批量复制接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/copyOrderConfig")
    public JsonResult<Void> copyOrderConfig(@RequestBody CopyOrderConfigReqDto dto) {
        // TODO 暂时去掉权限
//        isAdmin();
        remoteControlService.copyOrderConfig(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("单条指令查询接口")
    @ApiImplicitParam(name = "orderId", value = "指令id")
    @GetMapping("/get")
    public JsonResult<GetOrderConfigResDto> get(Long orderId) {
        String langCode = LangConstant.getTransLanCode(getTokenUser().getLang());
        return JsonResponseUtil.succ(remoteControlService.get(langCode, orderId));
    }

    @ApiOperation("单条指令编辑接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/updateOrderConfig")
    public JsonResult<Void> updateOrderConfig(@RequestBody UpdateOrderConfigReqDto dto) {
        // TODO 暂时去掉权限
//        isAdmin();
        remoteControlService.updateOrderConfig(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("单条指令删除接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.DELETE)
    @PostMapping("/deleteOrderConfig")
    public JsonResult<Void> deleteOrderConfig(@RequestBody DeleteOrderConfigReqDto dto) {
        // TODO 暂时去掉权限
//        isAdmin();
        remoteControlService.deleteOrderConfig(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("指令批量新增接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/insertOrderConfig")
    public JsonResult<Void> insertOrderConfig(@RequestBody InsertOrderConfigReqDto dto) {
        // TODO 暂时去掉权限
//        isAdmin();
        remoteControlService.insertOrderConfig(dto);
        return JsonResponseUtil.succ();
    }
}
