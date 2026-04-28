package com.swd.ljdw.location.controller;

import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.service.GenPositionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lrk
 * @date 2025/10/28
 */
@Slf4j
@RestController
@RequestMapping("genPosition")
public class GenPositionController {

    @Autowired
    private GenPositionService genPositionService;

    @GetMapping("/insertJCWLGenPosition")
    public JsonResult<Void> insertJcwlGenPosition(@RequestParam("imeis") String imes) {
        if (StringUtils.isBlank(imes)) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
        }
        log.info("开始插入t_jcwl_gen_position");
        genPositionService.insertJcwlGenPosition(imes);
        log.info("完成插入t_jcwl_gen_position");
        return JsonResponseUtil.succ();
    }

    @GetMapping("/active")
    public JsonResult<Void> activeJcwlGenPosition(@RequestParam("startOffset") int startOffset, @RequestParam("endOffset") int endOffset) {
        log.info("开始发送激活MQ消息，区间为：[{}] -- [{}]", startOffset, endOffset);
        genPositionService.active(startOffset, endOffset);
        log.info("发送激活MQ消息成功");
        return JsonResponseUtil.succ();
    }

}
