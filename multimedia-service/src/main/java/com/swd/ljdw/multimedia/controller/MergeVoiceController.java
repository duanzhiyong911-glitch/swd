package com.swd.ljdw.multimedia.controller;


import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceAddConfigDTO;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceDelDTO;
import com.swd.ljdw.multimedia.service.MergeVoiceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

@Api("录音合并控制层")
@RestController
@RequestMapping("/voiceMerge")
public class MergeVoiceController extends AbstractController {

    @Autowired
    private MergeVoiceService mergeVoiceService;

    @ApiOperation("新增配置分包时长接口")
    @PostMapping("/addSubVoiceConfig")
    public JsonResult addSubVoiceConfig(@RequestBody MergeVoiceAddConfigDTO mergeVoiceConfig) {
        User user = getUser();
        Assert.notNull(mergeVoiceConfig.getCarId(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        Assert.notNull(mergeVoiceConfig.getMergeVoiceTimeConfig(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        mergeVoiceService.addSubVoiceConfig(mergeVoiceConfig);
        return JsonResponseUtil.succ();
    }


    @ApiOperation("配置分包查询时长接口")
    @GetMapping("/getSubVoiceConfig")
    public JsonResult getSubVoiceConfig(@RequestParam Long carId) {
        User user = getUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        return JsonResponseUtil.succ(mergeVoiceService.getSubVoiceConfig(carId));
    }

    @ApiOperation("录音记录批量删除")
    @PostMapping("/delMergeVoice")
    public JsonResult delMergeVoice(@RequestBody MergeVoiceDelDTO mergeVoiceDelDTO) {
        User user = getUser();
        Assert.notNull(mergeVoiceDelDTO.getCarId(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        mergeVoiceService.delMergeVoice(mergeVoiceDelDTO);
        return JsonResponseUtil.succ();
    }


    @ApiOperation("录音记录批量下载")
    @PostMapping("/downloadBatch")
    public void downloadBatch(@RequestBody MergeVoiceDelDTO mergeVoiceDelDTO, HttpServletResponse response) {
        mergeVoiceService.downloadBatch(mergeVoiceDelDTO, response);
    }
}
