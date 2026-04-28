package com.swd.ljdw.general.controller;

import com.swd.ljdw.api.feign.general.RemoteSmsService;
import com.swd.ljdw.api.pojo.general.SmsReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.service.SmsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "短信推送")
@RestController
@RequestMapping(RemoteSmsService.PATH)
public class SmsController extends AbstractController implements RemoteSmsService {

    @Autowired
    private SmsService smsService;

    @Override
    @ApiOperation("发送短信")
    @ApiImplicitParam(name = "smsReqDto", value = "短信推送入参")
    @PostMapping("/sendSmsMsg")
    public JsonResult<Void> save(@RequestBody SmsReqDto smsReqDto) {
        String lang = getLang();
        return smsService.sendSmsMsg(smsReqDto, lang);
    }

}