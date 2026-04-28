package com.swd.ljdw.general.controller;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.service.RedisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 安卓版本号
 *
 * @author: saiuna
 * @Date: 2021/1/29  17:46
 */
@Api(tags = "安卓版本号")
@RestController
@RequestMapping("/app/version")
public class AppVersionController extends AbstractController {

    @Autowired
    private RedisService redisService;

    @ApiOperation("获取最新版本")
    @GetMapping("/last")
    public JsonResult<String> getLastVersion() {
        return JsonResponseUtil.succ(redisService.get(RedisConstant.APP_VERSION));
    }

    @ApiOperation(value = "更新版本信息")
    @ApiImplicitParam(name = "version", value = "版本号")
    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult updateLastVersion(String version) {
        TokenUser user = getTokenUser();
        if (!user.getRoleId().equals(UserConstant.ADMIN_PARENT_ID)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        redisService.add(RedisConstant.APP_VERSION, version);
        return JsonResponseUtil.succ();
    }
}
