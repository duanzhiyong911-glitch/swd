package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.convertor.PushRuleConvertor;
import com.swd.ljdw.alarm.entity.dto.req.PushRuleBatchDto;
import com.swd.ljdw.alarm.entity.dto.req.PushRuleDto;
import com.swd.ljdw.alarm.entity.po.PushRule;
import com.swd.ljdw.alarm.service.PushRuleService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemotePushRuleService;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/4
 */
@Api("推送规则")
@RestController
@RequestMapping(RemotePushRuleService.PATH)
public class PushRuleController extends AbstractController implements RemotePushRuleService {

    @Autowired
    private PushRuleService pushRuleService;

    /**
     * 列表
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation("列表")
    @GetMapping("/getRule")
    public JsonResult<List<PushRuleVo>> list(){
        User user = getUser();
        List<PushRuleVo> list = pushRuleService.getRule(user.getUserId(), user.getUserType());
        return JsonResponseUtil.succ(list);
    }

    /**
     * 查询推送信息
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "查询推送信息")
    @GetMapping("/info")
    public JsonResult<PushRuleVo> info(@ApiParam(value = "推送规则ID", required = true) @RequestParam("pushRuleId") Long pushRuleId){
        PushRuleVo pushRuleVo = pushRuleService.selectById(pushRuleId);
        return JsonResponseUtil.succ(pushRuleVo);
    }

    /**
     * 查询推送信息
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "查询推送信息")
    @GetMapping("/getByPushType")
    public JsonResult<PushRuleVo> getByPushType(@ApiParam(value = "推送类型", required = true) @RequestParam("pushType") Integer pushType){
        User user = getUser();
        PushRuleVo pushRuleVo = pushRuleService.getByPushType(user.getUserId(), user.getUserType(), pushType);
        return JsonResponseUtil.succ(pushRuleVo);
    }
    @Override
    public JsonResult<PushRuleVo> getByPushTypeFeign(@RequestBody GetByPushTypeDto getByPushTypeDto) {
        PushRuleVo pushRuleVo = pushRuleService.getByPushType(getByPushTypeDto.getFkId(), getByPushTypeDto.getFkIdType(), getByPushTypeDto.getPushType());
        return JsonResponseUtil.succ(pushRuleVo);
    }

    /**
     * 批量添加推送规则
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "批量添加推送规则")
    @PostMapping("/addBatch")
    public JsonResult<String> addBatch(@ApiParam(value = "推送规则", required = true) @RequestBody PushRuleBatchDto pushRuleDto){
        User user = getUser();
        String lang = user.getLang();
        if (CollectionUtils.isEmpty(pushRuleDto.getPushRules())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        if (pushRuleDto.getPushRules().size() > 200) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
        }

        List<PushRule> pushRules = PushRuleConvertor.INSTANCE.fromDtoList(pushRuleDto.getPushRules());
        String globalLang = StringUtils.isBlank(pushRuleDto.getLang()) ? LangConstant.getLanCode(lang) :
                LangConstant.getLanCode(pushRuleDto.getLang());
        String globalEmail = pushRuleDto.getEmail();
        Boolean haveGlobalEmail = StringUtils.isBlank(pushRuleDto.getEmail()) ? Boolean.FALSE : Boolean.TRUE;
        if (haveGlobalEmail) {
            globalEmail = globalEmail.trim();
        }

        for (PushRule rule : pushRules) {
            if (rule.getPushType() == null) {
                return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
            }

            if (StringUtils.isBlank(rule.getEmail())) {
                if (haveGlobalEmail) {
                    rule.setEmail(globalEmail);
                } else {
                    return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
                }
            } else if (rule.getEmail().length() > 200) {
                return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
            }
            String[] emails = rule.getEmail().split(";");
            for (String email : emails) {
                if (!ValidatorUtils.isEmail(email)) {
                    return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
                }
            }

            if (rule.getEmailFlag() == null) {
                rule.setEmailFlag(Boolean.TRUE);
            }
            rule.setFkId(user.getUserId());
            rule.setFkIdType(user.getUserType());
            if (StringUtils.isBlank(rule.getLang())) {
                rule.setLang(globalLang);
            }
        }
        pushRuleService.addBatch(pushRules);
        return JsonResponseUtil.succ();
    }


    /**
     * 修改推送规则
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "修改推送规则")
    @ApiImplicitParam(name = "pushRuleDto", value = "邮箱推送规则")
    @PutMapping("/update")
    public JsonResult<String> update(PushRuleDto pushRuleDto){
        if (pushRuleDto.getPushRuleId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        pushRuleService.update(pushRuleDto);
        return JsonResponseUtil.succ();
    }

    /**
     * 批量禁用邮箱
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "批量禁用邮箱")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pushRuleIds", value = "多个推送规则ID"),
            @ApiImplicitParam(name = "emailFlag", value = "邮箱是否禁用")
    })
    @PutMapping("/banEmailBatch")
    public JsonResult<Void> banEmailBatch(String pushRuleIds, Boolean emailFlag){
        if (StringUtils.isBlank(pushRuleIds) || emailFlag == null) {
            return JsonResponseUtil.succ();
        }
        User user = getUser();
        pushRuleService.banEmailBatch(user.getUserId(), user.getUserType(), emailFlag, StringUtil.getLongList(pushRuleIds));
        return JsonResponseUtil.succ();
    }


    /**
     * 批量修改邮箱
     * @author saiuna
     * @since 2021-04-26 15:54:22
     */
    @ApiOperation(value = "批量修改邮箱")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pushRuleIds", value = "多个推送规则ID"),
            @ApiImplicitParam(name = "email", value = "邮箱"),
            @ApiImplicitParam(name = "lang", value = "语言")
    })
    @PutMapping("/updateEmailBatch")
    public JsonResult<String> updateEmailBatch(String pushRuleIds, String email, String lang){
        if (StringUtils.isBlank(pushRuleIds) || StringUtils.isBlank(email)) {
            return JsonResponseUtil.succ();
        }
        if (email.length() >= 200) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
        }

        User user = getUser();
        pushRuleService.updateEmailBatch(user.getUserId(), user.getUserType(), email, lang, StringUtil.getLongList(pushRuleIds));
        return JsonResponseUtil.succ();
    }
}
