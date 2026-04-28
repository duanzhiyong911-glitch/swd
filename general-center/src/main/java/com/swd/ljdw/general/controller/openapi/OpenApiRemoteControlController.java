package com.swd.ljdw.general.controller.openapi;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.pojo.device.RemoteControlPoilVo;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlCustomDto;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.media.RemoteControl;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * @Description CarStatusController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api远程控制")
@RequestMapping("openapi/remoteControl")
public class OpenApiRemoteControlController extends AbstractController {

    @Autowired
    private RemoteRemoteControlService remoteRemoteControlService;

    /**
     * 断开油电指令
     * S105L supplyoil  stopoil
     * @param controlPoilVo
     * */
    @ApiOperation(value = "断开油电指令", notes = "断开油电指令")
    @ApiImplicitParam(name = "ControlPoilVo", value = "控制实体类", required = true, dataTypeClass = RemoteControlPoilVo.class)
    @PostMapping("/controlPoil")
    public JsonResult<RemoteControlVo> controlPoil(@RequestBody RemoteControlPoilVo controlPoilVo){
        return remoteRemoteControlService.openApiControlPoil(controlPoilVo);
    }

    @RequestMapping(value = "/controlRes",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult controls(RemoteControl remoteControl) {
        TokenUser tokenUser = getTokenUser();
        RemoteRemoteControlReqDto remoteRemoteControlReqDto = BeanUtil.copyProperties(remoteControl, RemoteRemoteControlReqDto.class);
        remoteRemoteControlReqDto.setFkId(tokenUser.getUserId());
        remoteRemoteControlReqDto.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        return remoteRemoteControlService.controlResFeign(remoteRemoteControlReqDto);
    }

    @ApiOperation(value = "下发自定义指令", notes = "下发自定义指令")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "password", value = "当前登录用户的密码", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
    })
    @ApiResponse(code = 200, message = "返回数据为指令标识")
    @PostMapping(value = "/control/custom", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JsonResult<String> controlCustom(@ModelAttribute RemoteControl remoteControl, @RequestParam("password") String password) {
        RemoteRemoteControlCustomDto customDto = BeanUtil.copyProperties(remoteControl, RemoteRemoteControlCustomDto.class);
        customDto.setPassword(password);
        return remoteRemoteControlService.openApiControlCustom(customDto);
    }

}
