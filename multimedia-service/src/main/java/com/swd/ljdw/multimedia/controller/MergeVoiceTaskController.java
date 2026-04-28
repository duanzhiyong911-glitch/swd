package com.swd.ljdw.multimedia.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskCreateDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskDelDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskListDto;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;
import com.swd.ljdw.multimedia.enums.MergeVoiceTaskStateEnum;
import com.swd.ljdw.multimedia.service.MergeVoiceTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ch
 * @since 2024-09-02
 */
@Api(tags = "录音导出任务")
@RestController
@RequestMapping("/mergeVoiceTask")
@RequiredArgsConstructor
public class MergeVoiceTaskController extends AbstractController {

    private final MergeVoiceTaskService mergeVoiceTaskService;

    @ApiOperation("创建任务")
    @PostMapping("/createTask")
    public JsonResult<Integer> createTask(@RequestBody MergeVoiceTaskCreateDto params) {
        User user = getUser();
        String taskName = params.getTaskName();
        Assert.isNotBank(taskName, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        Assert.isNotBank(params.getImei(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        if (params.getVoiceIds().size() > 15){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR, user.getLang());
        }
        boolean res = mergeVoiceTaskService.createTask(params, user);
        if (res) {
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail("创建任务失败！");
    }

    @ApiOperation("任务列表")
    @PostMapping("/list")
    public JsonResult<List<MergeVoiceTaskEntity>> list(@RequestBody MergeVoiceTaskListDto params) {
        PageDTO<MergeVoiceTaskEntity> page = mergeVoiceTaskService.listByPage(params, getUser());
        List<MergeVoiceTaskEntity> records = page.getRecords();
        records.stream().forEach(item -> {
            if (item.getState().equals(MergeVoiceTaskStateEnum.CANCELED.getState())) {
                item.setUrl("");
            }
        });
        Integer total = Integer.valueOf(String.valueOf(page.getTotal()));
        return JsonResponseUtil.succ(records, total);
    }

    @ApiOperation("删除")
    @PostMapping("/del")
    public JsonResult<Integer> del(@RequestBody MergeVoiceTaskDelDto params) {
        boolean res = mergeVoiceTaskService.del(params, getUser());
        if (res) {
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail("删除失败！");
    }

    @ApiOperation("取消并删除")
    @PostMapping("/cancelAndDel")
    public JsonResult<Integer> cancelAndDel(@RequestBody MergeVoiceTaskDelDto params) {
        boolean res = mergeVoiceTaskService.cancelAndDel(params, getUser());
        if (res) {
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail("删除并取消失败！");
    }
}
