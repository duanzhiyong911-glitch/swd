package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceLogDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMergeLog;
import com.swd.ljdw.multimedia.service.VoiceMergeLogService;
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
 * @since 2024-10-12
 */
@RestController
@Api(tags = "录音合并日志")
@RequestMapping("/voiceMergeLog")
@RequiredArgsConstructor
public class VoiceMergeLogController extends AbstractController {


    private final VoiceMergeLogService voiceMergeLogService;

    @ApiOperation("列表")
    @PostMapping("/list")
    public JsonResult<List<VoiceMergeLog>> list(@RequestBody MergeVoiceLogDto params) {
        User user = getUser();
        Assert.isNotBank(params.getSessionId(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        Assert.isNotBank(params.getVoiceId(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        List<VoiceMergeLog> list = voiceMergeLogService.list(params);
        return JsonResponseUtil.succ(list);
    }
}
