package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.device.RemoteOrderLogService;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.pojo.device.RemoteControlPoilVo;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.api.pojo.device.RemoteOrderLogDto;
import com.swd.ljdw.api.pojo.device.RemoteOrderLogReq;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description CarStatusController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api指令日志")
@RequestMapping("openapi/orderLog")
public class OpenApiOrderLogController extends AbstractController {

    @Autowired
    private RemoteOrderLogService remoteOrderLogService;

    /**
     * 新 获取指令记录
     * @author: saiuna
     * @Date: 2020/10/15  11:10
     */
    @ApiOperation("新  获取指令记录")
    @PostMapping("/getList")
    public JsonResult<List<RemoteOrderLogDto>> getList(@RequestBody RemoteOrderLogReq params){
        return JsonResponseUtil.succ(remoteOrderLogService.getOpenApiList(params).getData());
    }

}
