package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.convertor.UserCarAlarmSwitchConvertor;
import com.swd.ljdw.alarm.convertor.UserConvertor;
import com.swd.ljdw.alarm.convertor.UserMsgPushRuleConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.service.UserMsgPushRuleService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushRuleService;
import com.swd.ljdw.api.pojo.alarm.EditUserMsgPushDto;
import com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.UserDto;
import com.swd.ljdw.api.pojo.alarm.UserIdDto;
import com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Api(tags = "用户消息推送规则")
@RestController
@RequestMapping(RemoteUserMsgPushRuleService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class UserMsgPushRuleController extends AbstractController implements RemoteUserMsgPushRuleService {
    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;

    @Override
    @ApiOperation("添加默认用户接收告警推送方式")
    public JsonResult<Void> addDefaultMsgPush(@ApiParam(value = "用户", required = true) @RequestBody UserDto userDto) {
        UserVo userVo = UserConvertor.INSTANCE.dtoToVo(userDto);

        userMsgPushRuleService.addDefaultMsgPush(userVo);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("推送设置（用户接收）")
    public JsonResult<Void> editMsgPush(@ApiParam(value = "推送设置", required = true) @RequestBody EditUserMsgPushDto editUserMsgPushDto) {
        TokenUser user = getTokenUser();
        UserDto userDto = editUserMsgPushDto.getUser();
        Assert.notNull(userDto, DetailedErrorType.PARAM_IS_NULL);
        UserMsgPushRuleDto userMsgPushRuleDto = editUserMsgPushDto.getUserMsgPushRule();
        Assert.notNull(userMsgPushRuleDto, DetailedErrorType.PARAM_IS_NULL);
        UserMsgPushRule userMsgPushRule = UserMsgPushRuleConvertor.INSTANCE.fromDto(userMsgPushRuleDto);
        List<UserCarAlarmSwitchDto> userCarAlarmSwitchDtoList = editUserMsgPushDto.getUserCarAlarmSwitchList();
        Assert.notNull(userCarAlarmSwitchDtoList, DetailedErrorType.PARAM_IS_NULL);
        List<UserCarAlarmSwitch> userCarAlarmSwitchList = UserCarAlarmSwitchConvertor.INSTANCE.fromDtoList(userCarAlarmSwitchDtoList);

        userMsgPushRuleService.editMsgPush(user, null, userMsgPushRule, userCarAlarmSwitchList);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据用户id删除用户接收告警推送方式")
    public JsonResult<Void> deleteMsgPush(@ApiParam(value = "用户", required = true) @RequestBody UserIdDto userIdDto) {
        TokenUser user = getTokenUser();
        Long userId = userIdDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);

        userMsgPushRuleService.deleteMsgPush(userId);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/getByFkId")
    public JsonResult<UserMsgPushRuleDto> getByFkIdAndFkIdType(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType) {
        UserMsgPushRule userMsgPushRule = userMsgPushRuleService.getByFkId(fkId, fkIdType);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(userMsgPushRule, UserMsgPushRuleDto.class));
    }

    @Override
    @PostMapping("/getByEmployeeFkIds")
    public JsonResult<List<UserMsgPushRuleDto>> getByEmployeeFkIds(@RequestBody UserIdDto userIdDto) {
        List<UserMsgPushRule> userMsgPushRules = userMsgPushRuleService.getByEmployeeFkIds(userIdDto.getEmpIds());
        return JsonResponseUtil.succ(BeanUtil.copyToList(userMsgPushRules, UserMsgPushRuleDto.class));
    }


    @Override
    @ApiOperation ("根据用户id查询用户接收告警推送方式")
    @GetMapping ("/getUserMsgPush")
    public JsonResult<UserMsgPushRuleDto> getUserMsgPush (@RequestParam ("fkId") Long fkId, @RequestParam ("fkIdType") Integer fkIdType) {

        UserMsgPushRule userMsgPushRule = userMsgPushRuleService.getByFkId(fkId, fkIdType);
        if (Objects.nonNull(userMsgPushRule)) {
            UserMsgPushRuleDto userMsgPushRuleDto = cn.hutool.core.bean.BeanUtil.copyProperties(userMsgPushRule, UserMsgPushRuleDto.class);
            userMsgPushRuleDto.setUserId(fkId);
            return JsonResponseUtil.succ(userMsgPushRuleDto);
        }
        return JsonResponseUtil.succ(null);
    }
}
