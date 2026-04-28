package com.swd.ljdw.general.controller;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogDTO;
import com.swd.ljdw.general.entity.pojo.ExportTaskTriggerLogVO;
import com.swd.ljdw.general.service.ExportTaskTriggerLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @Description 导出任务触发日志controller
 * @Author ZCone
 * @Since 2023/7/3 9:29
 */
@Api(tags = "导出任务触发日志")
@RestController
@RequestMapping("/exportTaskTriggerLog")
public class ExportTaskTriggerLogController extends AbstractController {

    @Autowired
    private ExportTaskTriggerLogService exportTaskTriggerLogService;

    @ApiOperation("导出任务文件列表查询")
    @GetMapping("/getList")
    public JsonResult<List<ExportTaskTriggerLogVO>> getList(@ApiParam(value = "导出任务DTO") ExportTaskTriggerLogDTO exportTaskTriggerLogDTO) {
        TokenUser user = getTokenUser();
        exportTaskTriggerLogDTO.setEntId(Optional.ofNullable(exportTaskTriggerLogDTO.getEntId()).orElse(user.getEntId()));
        return exportTaskTriggerLogService.getList(exportTaskTriggerLogDTO);
    }

    @ApiOperation("根据主键id删除")
    @PostMapping("/deleteById")
    public JsonResult<Void> deleteById(@ApiParam(value = "主键id", required = true) @RequestParam String id) {
        exportTaskTriggerLogService.removeById(Long.valueOf(id));
        return JsonResponseUtil.succ();
    }

}
