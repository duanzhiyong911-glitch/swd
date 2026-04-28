package com.swd.ljdw.general.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.ExportTaskCarLogVO;
import com.swd.ljdw.general.service.ExportTaskCarLogService;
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
 * @Description 历史导出任务关联设备controller
 * @Author ZCone
 * @Since 2023/7/1 18:52
 */
@Api(tags = "历史导出任务关联设备")
@RestController
@RequestMapping("/exportTaskCarLog")
public class ExportTaskCarLogController extends AbstractController {

    @Autowired
    private ExportTaskCarLogService exportTaskCarLogService;

    @ApiOperation("根据历史导出任务id获取历史导出任务关联设备列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskTriggerLogId", value = "历史导出任务id", required = true),
            @ApiImplicitParam(name = "pageIndex", value = "页数", defaultValue = "1"),
            @ApiImplicitParam(name = "pageSize", value = "页数大小", defaultValue = "20")
    })
    @GetMapping("/getExportTaskCarLogList")
    public JsonResult<List<ExportTaskCarLogVO>> getExportTaskCarLogList(@RequestParam Long taskTriggerLogId,
                                                                        @RequestParam(defaultValue = "1") Integer pageIndex,
                                                                        @RequestParam(defaultValue = "20") Integer pageSize) {
        return exportTaskCarLogService.getExportTaskCarLogList(taskTriggerLogId, pageIndex, pageSize);
    }

}
