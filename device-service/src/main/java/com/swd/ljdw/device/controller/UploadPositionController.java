package com.swd.ljdw.device.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.po.PhonePosition;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.service.UploadPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *@author yanzu
 *@version 1.4.0
 *@since 2023-06-26 17:09:18
 **/
@Api(tags = "C端APP-手机设备功能")
@RestController
@RequestMapping("/phone/position")
public class UploadPositionController extends AbstractController {

    @Autowired
    private UploadPositionService uploadPositionService;

    @ApiOperation("上传位置信息")
    @PostMapping("/uploadPosition")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "position", value = "定位包", dataType = "PhonePosition")
    })
    public JsonResult uploadPosition(@RequestBody PhonePosition position) {
        ToClientUser toClientUser = getToClientUser();
        uploadPositionService.uploadPosition(position,toClientUser);
        return JsonResponseUtil.succ();
    }

}
