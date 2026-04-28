package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogDto;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogVo;
import com.swd.ljdw.multimedia.service.ClientVoiceLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description 录音日志
 * @Author ZCone
 * @Since 2023/6/13 9:52
 */
@Slf4j
@Api(tags = "C端APP-录音日志")
@RestController
@RequestMapping("/voiceLog")
public class ClientVoiceLogController extends AbstractController {

    @Autowired
    private ClientVoiceLogService clientVoiceLogService;

    @ApiOperation("获取录音日志列表")
    @ApiImplicitParam(name = "ClientVoiceLogDto", value = "ClientVoiceLogDto")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientVoiceLogVo>> getList(@RequestBody ClientVoiceLogDto voiceLogDto) {
        Assert.notNull(voiceLogDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        return clientVoiceLogService.getList(getTokenUser(), voiceLogDto);
    }

}
