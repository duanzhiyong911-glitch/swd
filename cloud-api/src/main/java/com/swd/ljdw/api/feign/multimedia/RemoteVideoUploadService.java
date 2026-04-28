package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.RemoteVideoFormatCallBackDto;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description RemoteVideoUploadState
 * @Author wangyi
 * @Date 2024-11-04
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteVideoUploadService.PATH)
public interface RemoteVideoUploadService {
    String PATH = "/download";
    
    @ApiOperation("流媒体服务回调接口")
    @PutMapping("/liveStream/callback")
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
    JsonResult<Void> callback(@RequestBody RemoteVideoFormatCallBackDto videoFormatCallBackDto);
    
    @PostMapping("/updateVideoUploadState")
    JsonResult<Void> updateVideoUploadState(@RequestParam("imei") String imei,
                                                                      @RequestParam("serNo")  String serNo,
                                                                      @RequestParam("controlRet")  Integer controlRet,
                                                                      @RequestParam("downFlowId")  Integer downFlowId);
}
