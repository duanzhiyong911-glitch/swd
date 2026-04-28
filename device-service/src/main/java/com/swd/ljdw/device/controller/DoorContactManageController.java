package com.swd.ljdw.device.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.DoorContactConfigReq;
import com.swd.ljdw.device.entity.dto.res.DoorContactConfigRes;
import com.swd.ljdw.device.service.DoorContactManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lrk
 * @date 2025/11/25
 */
@Slf4j
@RestController
@RequestMapping("doorContactManage")
public class DoorContactManageController {

    @Autowired
    private DoorContactManageService doorContactManageService;

    @PostMapping("/getConfig")
    public JsonResult<DoorContactConfigRes> getConfig(@RequestBody @Validated DoorContactConfigReq doorContactConfigReq) {
        return JsonResponseUtil.succ(doorContactManageService.getDoorContactConfig(doorContactConfigReq));
    }

}
