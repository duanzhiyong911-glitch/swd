package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceDownloadTaskReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.VoiceDownloadTaskResDto;
import com.swd.ljdw.multimedia.service.VoiceDownloadTaskService;
import com.swd.ljdw.multimedia.service.impl.AuthServiceImpl;
import com.swd.ljdw.multimedia.util.AliOSSUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2023/6/28
 */
@Api(tags = "录音下载任务")
@RestController
@RequestMapping("/voiceDownloadTask")
public class VoiceDownloadTaskController extends AbstractController {

    @Autowired
    private VoiceDownloadTaskService voiceDownloadTaskService;

    /** 12小时 */
    public static final int TIME_LIMIT_IN_SECONDS = 12 * 60 * 60;
    @Autowired
    private AuthServiceImpl authService;

    @GetMapping("/getTaskList")
    @ApiOperation("根据车辆id获取录音下载任务列表（下拉加载）")
    public JsonResult<List<VoiceDownloadTaskResDto>> getTaskList(@ApiParam(value = "车辆id", required = true) @RequestParam Long carId,
                                                                 @ApiParam(value = "上次列表最后一个任务id") @RequestParam(required = false) Long taskId) {
        return JsonResponseUtil.succ(voiceDownloadTaskService.getTaskList(carId, taskId));
    }

    @PostMapping("/addTask")
    @ApiOperation("新增录音下载任务")
    public JsonResult<VoiceDownloadTaskResDto> addTask(@ApiParam(value = "录音下载任务", required = true) @RequestBody VoiceDownloadTaskReqDto voiceDownloadTaskDTO) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        Assert.notNull(voiceDownloadTaskDTO.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(voiceDownloadTaskDTO.getTaskName(), DetailedErrorType.PARAM_IS_NULL);
        if (voiceDownloadTaskDTO.getTaskName().contains(AliOSSUtil.SLASH)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        LocalDateTime voiceStartTime = voiceDownloadTaskDTO.getVoiceStartTime();
        LocalDateTime voiceEndTime = voiceDownloadTaskDTO.getVoiceEndTime();
        Assert.notNull(voiceStartTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(voiceEndTime, DetailedErrorType.PARAM_IS_NULL);
        if (!voiceStartTime.isBefore(voiceEndTime) || Duration.between(voiceStartTime, voiceEndTime).getSeconds() > TIME_LIMIT_IN_SECONDS) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 判断用户是否有操作的权限
        authService.checkDeviceAuth(user, voiceDownloadTaskDTO.getCarId());

        return JsonResponseUtil.succ(voiceDownloadTaskService.addTask(voiceDownloadTaskDTO));
    }

    @GetMapping("/getTask")
    @ApiOperation("根据任务id查询指定任务")
    public JsonResult<VoiceDownloadTaskResDto> getTask(@ApiParam(value = "任务id", required = true) @RequestParam Long taskId) {
        return JsonResponseUtil.succ(voiceDownloadTaskService.getTask(taskId));
    }

    @PostMapping("/deleteTask")
    @ApiOperation("根据任务id删除指定任务")
    public JsonResult<Void> deleteTask(@ApiParam(value = "任务id", required = true) @RequestParam Long taskId) {
        voiceDownloadTaskService.deleteTask(getTokenUser(), taskId);
        return JsonResponseUtil.succ();
    }
}
