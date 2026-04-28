package com.swd.ljdw.general.controller;

import com.swd.ljdw.api.feign.multimedia.RemoteAttachmentService;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarVO;
import com.swd.ljdw.general.service.ExportTaskCarService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description 导出任务关联设备controller
 * @Author ZCone
 * @Since 2023/7/1 18:52
 */
@Api(tags = "导出任务关联设备")
@RestController
@RequestMapping("/exportTaskCar")
public class ExportTaskCarController extends AbstractController {

    @Autowired
    private ExportTaskCarService exportTaskCarService;
    @Autowired
    private RemoteAttachmentService remoteAttachmentService;

    @ApiOperation("根据导出任务id获取导出任务关联设备列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskId", value = "导出任务id", required = true),
            @ApiImplicitParam(name = "pageIndex", value = "页数", defaultValue = "1"),
            @ApiImplicitParam(name = "pageSize", value = "页数大小", defaultValue = "20")
    })
    @GetMapping("/getExportTaskCarList")
    public JsonResult<List<ExportTaskCarVO>> getExportTaskCarList(@RequestParam Long taskId,
                                                                  @RequestParam(defaultValue = "1") Integer pageIndex,
                                                                  @RequestParam(defaultValue = "20") Integer pageSize) {
        return exportTaskCarService.getExportTaskCarList(taskId, pageIndex, pageSize);
    }

    @ApiOperation("测试负载均衡")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskId", value = "导出任务id", required = true),
            @ApiImplicitParam(name = "pageIndex", value = "页数", defaultValue = "1"),
            @ApiImplicitParam(name = "pageSize", value = "页数大小", defaultValue = "20")
    })
    @GetMapping("/lobalance")
    public JsonResult<Void> lobalance() {
        System.err.println("general lobalance进来了");
        RemoteAttachmentReqDto remoteAttachmentReqDto = new RemoteAttachmentReqDto();
        remoteAttachmentReqDto.setAttachmentBatchId("3598972841034206be4c9982e1d432dc");
        JsonResult<RemoteAttachmentResDto> byAttachBatchId = remoteAttachmentService.getByAttachBatchId(remoteAttachmentReqDto);
        return JsonResponseUtil.succ();
    }

}
