package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.user.RemoteDriverPunchService;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xJh
 * @date 2025/11/20
 * 司机打卡相关接口
 **/
@RestController
@Slf4j
@Api(value = "开放api司机打卡接口")
@RequestMapping("openapi/driverPunch")
public class OpenApiDriverPunchController {

    @Autowired
    private RemoteDriverPunchService remoteDriverPunchService;

    @ApiOperation("打卡明细")
    @GetMapping("/punchDetail")
    public JsonResult<List<DriverPunchVO>> punchDetail(@ApiParam(value = "司机打卡DTO") DriverPunchDTO driverPunchDTO) {

        return remoteDriverPunchService.punchDetail(driverPunchDTO);

    }
}
