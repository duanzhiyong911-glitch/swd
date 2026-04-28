package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.service.posLogWash.PosLogWashService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/posLog")
public class PosLogWashController {

    @Autowired
    private PosLogWashService posLogWashService;
    @Autowired
    @Qualifier("posLogThreadPool")
    private Executor posLogThreadPool;

    @PostMapping("/execWashPosLogData")
    public JsonResult<String> execWashPosLogData(@RequestParam("batchNum") Integer batchNum, @RequestParam("batchSize") Integer batchSize) {
        if (Objects.isNull(batchNum) || Objects.isNull(batchSize)){
            return JsonResponseUtil.fail("参数错误");
        }
        posLogThreadPool.execute(() -> posLogWashService.processPendingPosLogWash(batchNum, batchSize));
        return JsonResponseUtil.succ("Success");
    }
}
