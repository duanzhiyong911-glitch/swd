package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.multimedia.RemoteVideoUploadService;
import com.swd.ljdw.api.pojo.general.RemoteVideoFormatCallBackDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author 20438
 */
@RestController
@Slf4j
@Api(value = "开放api用户接口")
@RequestMapping("openapi/download")
public class OpenApiDownloadController extends AbstractController {

    @Autowired
    private RemoteVideoUploadService remoteVideoUploadService;
    @ApiOperation("流媒体服务回调接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "任务id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "deviceid", value = "设备id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "channelNumber", value = "通道号", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "视频开始时间", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "视频结束时间", required = true, dataType = "String"),
            @ApiImplicitParam(name = "downloadUrl", value = "文件下载地址", required = true, dataType = "String"),
            @ApiImplicitParam(name = "formatResult", value = "格式转换结果：0, 失败；1, 成功", required = true, dataType = "String"),
            @ApiImplicitParam(name = "fileSize", value = "文件大小, 单位byte", required = true, dataType = "Long")
    })
    @PutMapping("/liveStream/callback")
    public JsonResult<Void> callback(@RequestBody RemoteVideoFormatCallBackDto videoFormatCallBackDto) {
        log.info("流媒体回调进入general-service: {}", videoFormatCallBackDto);
        remoteVideoUploadService.callback(videoFormatCallBackDto);
        return JsonResponseUtil.succ();
    }
}
