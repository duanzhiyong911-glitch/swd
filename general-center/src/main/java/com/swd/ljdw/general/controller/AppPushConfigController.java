package com.swd.ljdw.general.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.AppPushConfigDto;
import com.swd.ljdw.general.service.AppPushConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "定制APP推送配置（维护接口）")
@RestController
@RequestMapping("/appPushConfig")
public class AppPushConfigController {

    @Autowired
    private AppPushConfigService appPushConfigService;

    @ApiOperation("此接口用来手动调用设置定制app推送配置信息")
    @PostMapping(value = "/createPushConfigs")
    public JsonResult<Void> createAppPushConfigs(@ModelAttribute AppPushConfigDto config) {
        appPushConfigService.createAppPushConfigs(config);
        return JsonResponseUtil.succ();
    }

}
