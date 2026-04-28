package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.UserConfig;
import com.swd.ljdw.user.entity.pojo.dto.SpeedColorUpdateDto;
import com.swd.ljdw.user.entity.pojo.vo.UserConfigVo;
import com.swd.ljdw.user.service.UserConfigService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "用户配置")
@RequestMapping("/user")
@RestController
public class UserConfigController extends AbstractController{

    @Autowired
    private UserConfigService userConfigService;

    @PostMapping("/userConfig")
    public JsonResult saveOrUpdate(@RequestBody UserConfig userConfig){
        userConfigService.saveOrUpdate(getTokenUser(), userConfig);
        return JsonResponseUtil.succ();
    }

    @DeleteMapping("/userConfig")
    public JsonResult delete(Long userId){
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        userConfigService.deleteByUserId(userId);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("获取用户配置信息")
    @GetMapping("/userConfig")
    public JsonResult getById(){
        TokenUser tokenUser = getTokenUser();
        UserConfigVo userConfig = userConfigService.getByUser(tokenUser);
        return JsonResponseUtil.succ(userConfig);
    }

    @ApiOperation("获取车辆弹窗居中状态")
    @GetMapping("/popWindowCenter")
    // todo 分享注解
//    @Shared
    public JsonResult<Map<String, Integer>> popWindowCenter(){
        Integer popKeepStill = userConfigService.getPopKeepStill(getTokenUser());
        Map<String, Integer> data = new HashMap<>(1);
        popKeepStill = popKeepStill == null ? 0 : popKeepStill;
        data.put("popKeepStill", popKeepStill);
        return JsonResponseUtil.succ(data);
    }

    @ApiOperation("更新速度颜色配置")
    @PostMapping("/updateSpeedColor")
    public JsonResult updateSpeedColor(@RequestBody SpeedColorUpdateDto speedColorUpdateDto){
        TokenUser tokenUser = getTokenUser();
        userConfigService.updateSpeedColor(speedColorUpdateDto, tokenUser);
        return JsonResponseUtil.succ();
    }
}
