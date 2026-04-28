package com.swd.ljdw.general.controller;

import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskDTO;
import com.swd.ljdw.general.entity.pojo.ExportTaskVO;
import com.swd.ljdw.general.service.ExportTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @Description 导出任务controller
 * @Author ZCone
 * @Since 2023/7/1 15:52
 */
@Api(tags = "导出任务")
@RestController
@RequestMapping("/exportTask")
public class ExportTaskController extends AbstractController {

    @Autowired
    private ExportTaskService exportTaskService;

    @ApiOperation("导出任务列表查询")
    @GetMapping("/getExportTaskList")
    public JsonResult<List<ExportTaskVO>> getExportTaskList(@ApiParam(value = "导出任务DTO") ExportTaskDTO exportTaskDTO) {
        TokenUser user = getTokenUser();
//        exportTaskDTO.setDeptId(Optional.ofNullable(exportTaskDTO.getDeptId()).orElse(user.getDeptId()));
        exportTaskDTO.setEntId(Optional.ofNullable(exportTaskDTO.getEntId()).orElse(user.getEntId()));
        return exportTaskService.getExportTaskList(exportTaskDTO);
    }

    @ApiOperation("新增导出任务")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.INSERT)
    @PostMapping("/addExportTask")
    @CommonRepeatRequestChecker
    public JsonResult<ExportTaskVO> addExportTask(@ApiParam(value = "导出任务DTO", required = true) @RequestBody ExportTaskDTO exportTaskDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(exportTaskDTO.getExportType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(exportTaskDTO.getExportFormat(), DetailedErrorType.PARAM_IS_NULL);
        ExportTask exportTask = exportTaskService.addExportTask(exportTaskDTO, user);
        return JsonResponseUtil.succ(exportTaskService.processVo(exportTaskDTO, exportTask, user));
    }

    @ApiOperation("更新导出任务")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.UPDATE)
    @PostMapping("/updateExportTask")
    public JsonResult<ExportTaskVO> updateExportTask(@ApiParam(value = "导出任务DTO", required = true) @RequestBody ExportTaskDTO exportTaskDTO) {
        return JsonResponseUtil.succ(exportTaskService.updateExportTask(exportTaskDTO));
    }

    @ApiOperation("根据导出任务id查询")
    @GetMapping("/getExportTaskById")
    public JsonResult<ExportTaskVO> getExportTaskById(@ApiParam(value = "导出任务id", required = true) @RequestParam Long taskId) {
        return JsonResponseUtil.succ(exportTaskService.getExportTaskById(taskId));
    }

    @ApiOperation("根据导出任务id删除")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.DELETE)
    @PostMapping("/deleteExportTask")
    public JsonResult<Void> deleteExportTask(@ApiParam(value = "导出任务id", required = true) @RequestParam String taskId) {
        exportTaskService.deleteExportTask(Long.valueOf(taskId));
        return JsonResponseUtil.succ();
    }

}
