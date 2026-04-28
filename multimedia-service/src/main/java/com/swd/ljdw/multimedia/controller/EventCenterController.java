package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.EventCenterResDto;
import com.swd.ljdw.multimedia.service.EventCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author LJY
 */
@RestController
@RequestMapping("/eventCenter")
@Api(tags = "事件中心")
@Slf4j
public class EventCenterController extends AbstractController{

    @Autowired
    private EventCenterService eventCenterService;

    @ApiOperation("事件中心列表")
    @PostMapping("/list")
    public JsonResult<EventCenterResDto> list(@RequestBody EventCenterReqDto reqDto) {
        TokenUser user = getTokenUser();
        reqDto.setTargetUserId(reqDto.getTargetUserId() == null ? user.getEntId() : reqDto.getTargetUserId());
        return eventCenterService.doEventList(reqDto, user);
    }

    @ApiOperation("事件中心导出")
    @PostMapping("/list/exportExcel")
    @CommonRepeatRequestChecker
    public void exportExcel(HttpServletResponse response, @RequestBody EventCenterReqDto reqVo) throws IOException {
        TokenUser user = getTokenUser();
        reqVo.setTargetUserId(reqVo.getTargetUserId() == null ? user.getEntId() : reqVo.getTargetUserId());
        eventCenterService.doExportExcel(response, reqVo, user);
    }

}


