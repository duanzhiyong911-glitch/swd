package com.swd.ljdw.device.controller;

import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.ToClientInstructionDto;
import com.swd.ljdw.device.entity.dto.ToClientOrderLogReqDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.vo.*;
import com.swd.ljdw.device.service.ToClientInstructionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description C端APP-指令
 * @Author ZCone
 * @Since 2022/11/15 16:21
 */

@Api(tags = "C端APP-指令")
@RestController
@RequestMapping("/toClient/instruction")
public class ToClientInstructionController extends AbstractController {

    @Autowired
    private ToClientInstructionService toClientInstructionService;

    @ApiOperation("获取设备开关机状态")
    @ApiImplicitParam(name = "imei", value = "imei号", required = true)
    @GetMapping(value = "/getCarOnlineState", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientOnlineStateVo> getCarOnlineState(@RequestParam String imei) {
        ToClientOnlineStateVo onlineStateVo = toClientInstructionService.getCarOnlineState(imei);
        return JsonResponseUtil.succ(onlineStateVo);
    }

    @ApiOperation("下发指令")
    @PostMapping(value = "/sendInstruction", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientSerNoVo> sendInstruction(@RequestBody ToClientInstructionDto instructionDto) {
        ToClientUser userToken = getToClientUser();

        /**判断C端用户是否有操作的权限*/
        authToClientUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_CAR, instructionDto.getCarId());

        /**设置发送指令用户信息*/
        instructionDto.setUserType(userToken.getUserType());
        instructionDto.setUserId(userToken.getUserId());
        instructionDto.setLang(userToken.getLang());

        ToClientSerNoVo serNoVo = toClientInstructionService.sendInstruction(instructionDto);
        return JsonResponseUtil.succ(serNoVo);
    }

    @ApiOperation("轮循指令结果")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "serNO", value = "序列号", required = true),
            @ApiImplicitParam(name = "controlType", value = "指令类型")
    })
    @GetMapping(value = "/pollInstructionResult", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientInstructionVo> pollInstructionResult(@RequestParam String serNO, Integer controlType) {
        ToClientInstructionVo instructionVo = toClientInstructionService.pollInstructionResult(serNO, controlType);
        return JsonResponseUtil.succ(instructionVo);
    }

    @ApiOperation("获取最新一条指令记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", required = true),
            @ApiImplicitParam(name = "orderValue", value = "指令名称", required = true)
    })
    @GetMapping(value = "/getLastInstruction", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientInstructionLogVo> getLastInstruction(@RequestParam Long carId, @RequestParam String orderValue) {
        ToClientInstructionLogVo instructionLogVo = toClientInstructionService.getInstructionList(carId, orderValue);
        return JsonResponseUtil.succ(instructionLogVo);
    }

    @ApiOperation("获取上传间隔可设置范围")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
    })
    @GetMapping(value = "/getPointDuration", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientPointDurationVo> getPointDuration(@RequestParam Long carId) {
        ToClientPointDurationVo pointDurationVo = toClientInstructionService.getPointDuration(carId);
        return JsonResponseUtil.succ(pointDurationVo);
    }

    @ApiOperation("获取断油电状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "imei号", required = true)
    })
    @GetMapping(value = "/getPoilStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientPoilStatusVo> getPoilStatus(@RequestParam String imei) {
        ToClientPoilStatusVo poilStatusVo = toClientInstructionService.getPoilStatus(imei);
        return JsonResponseUtil.succ(poilStatusVo);
    }



    @ApiOperation("搜索和查询指令记录")
    @PostMapping(value = "/getInstructionList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientInstructionOrderLogVo>> getList(@RequestBody ToClientOrderLogReqDto params) {
        TokenUser userToken = getTokenUser();
        params.setUserId(userToken.getUserId());
        params.setUserType(userToken.getUserType());
        params.setLang(userToken.getLang());

        PageVO<ToClientInstructionOrderLogVo> pageVO= toClientInstructionService.getList(userToken, params);
        JsonResult result = JsonResponseUtil.succ(pageVO.getData());
        result.setTotal((int)pageVO.getTotal());
        result.setPageSize(params.getPageSize());
        result.setPageIndex(params.getPageIndex());
        return result;
    }

    @ApiOperation("获取设防/撤防状态")
    @ApiImplicitParam(name = "imei", value = "imei号", required = true)
    @GetMapping(value = "/getDefenceStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientDefenceStatusVo> getDefenceStatus(@RequestParam String imei) {
        ClientDefenceStatusVo defenceStatusVo = toClientInstructionService.getDefenceStatus(imei);
        return JsonResponseUtil.succ(defenceStatusVo);
    }

}
