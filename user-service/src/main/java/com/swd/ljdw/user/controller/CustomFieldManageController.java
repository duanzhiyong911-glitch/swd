package com.swd.ljdw.user.controller;

import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.req.SaveUserCustomConfigReq;
import com.swd.ljdw.user.entity.dto.req.UserCustomFieldConfigUpdateReq;
import com.swd.ljdw.user.entity.dto.res.UserCustomAndDefaultConfig;
import com.swd.ljdw.user.entity.dto.res.UserCustomFieldConfigAndDictRes;
import com.swd.ljdw.user.entity.dto.req.CustomFieldDictQueryReq;
import com.swd.ljdw.user.service.CustomFieldManageService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自定义字段管理
 *
 * @author lrk
 * @date 2025/12/10
 */
@Slf4j
@RestController
@RequestMapping("customFieldManage")
public class CustomFieldManageController extends AbstractController {

    @Autowired
    private CustomFieldManageService customFieldManageService;

    @PostMapping("/getUserConfigAndDict")
    public JsonResult<List<UserCustomFieldConfigAndDictRes>> getUserConfigAndDict(@RequestBody @Validated CustomFieldDictQueryReq queryReq,
                                                                                  @GetSassTokenUser TokenUser tokenUser,
                                                                                  @RequestHeader("Accept-Language") String lang) {
        setUserPerfence(tokenUser);
        return JsonResponseUtil.succ(customFieldManageService.getUserConfigAndDict(queryReq, tokenUser, lang));
    }

    @PostMapping("/saveUserConfig")
    public JsonResult<Void> saveUserConfig(@RequestBody @Validated UserCustomFieldConfigUpdateReq updateReq,
                                           @GetSassTokenUser TokenUser tokenUser) {
        customFieldManageService.updateUserConfig(updateReq, tokenUser);
        return JsonResponseUtil.succ();
    }


    @ApiOperation("获取用户自定义以及默认字段配置")
    @GetMapping("/getUserCustomAndDefaultConfig")
    @ApiImplicitParams({
           @ApiImplicitParam (name = "moduleType", value = "模块类型 1：监控列表，2：监控地图,3:工具浮窗", required = true, dataType = "Integer", paramType = "query")
    })
    public JsonResult<UserCustomAndDefaultConfig> getUserCustomAndDefaultConfig (@RequestParam ("moduleType") Integer moduleType, @RequestHeader ("Accept-Language") String lang) {

        return JsonResponseUtil.succ(customFieldManageService.getUserCustomAndDefaultConfig(moduleType, getTokenUser(), lang));
    }


    @ApiOperation("保存或更新用户自定义列表配置")
    @PostMapping("/saveOrUpdateUserCustomConfig")
    public JsonResult<Void> saveOrUpdateUserCustomConfig(@RequestBody @Validated SaveUserCustomConfigReq updateReq) {
        customFieldManageService.saveOrUpdateUserCustomConfig(updateReq, getTokenUser());
        return JsonResponseUtil.succ();
    }


}
