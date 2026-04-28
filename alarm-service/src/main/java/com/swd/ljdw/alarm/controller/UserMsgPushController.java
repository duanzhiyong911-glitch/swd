package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.convertor.AisimApiConvertor;
import com.swd.ljdw.alarm.convertor.UserMsgPushRuleConvertor;
import com.swd.ljdw.alarm.entity.dto.req.EditUserMsgPushReqDto;
import com.swd.ljdw.alarm.entity.dto.res.UserMsgPushRuleVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.AisimApiService;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.service.UserMsgPushRuleService;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushService;
import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/8/14
 */
@Api(tags = "用户消息推送")
@RestController
@RequestMapping(RemoteUserMsgPushService.PATH)
public class UserMsgPushController extends AbstractController implements RemoteUserMsgPushService {
    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;
    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private UserService userService;
    @Autowired
    private AisimApiService aisimApiService;

    /**
     * 仅支持saas用户
     * @return
     */
    @ApiOperation("查询用户消息推送规则")
    @RequestMapping(value = "/getUserMsgPush", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<UserMsgPushRuleVo> getUserMsgPush() {
        TokenUser userToken = getTokenUser();
//        RemoteFkIdResDto fkIdResDto = userService.getConfigFkId(userToken);
        Long fkId = userToken.getUserId();
        Integer fkIdType = FkIdType.fromUserType(userToken.getUserType());
        UserMsgPushRule pushRule = userMsgPushRuleService.getByFkId(fkId, fkIdType);
        List<UserCarAlarmSwitch> pushSwitches = userCarAlarmSwitchService.getPushSwitchByUser(fkIdType, fkId);
        UserMsgPushRuleVo userMsgPushRuleVo;
        if(Objects.nonNull(pushRule)) {
            userMsgPushRuleVo = UserMsgPushRuleConvertor.INSTANCE.toVo(pushRule);
        } else {
            userMsgPushRuleVo = new UserMsgPushRuleVo();
        }
        userMsgPushRuleVo.setPushSwitch(pushSwitches);
        RemoteEmployeeBriefInfoDto employee = userService.getEmployee(userToken.getUserId());
//        DepartmentDto departmentDto = userService.getByDeptId(fkIdResDto.getFkId());
        Integer openSubAlarm = 1;
        userMsgPushRuleVo.setSubAlarm(openSubAlarm.equals(employee.getSubAlarm()));
        return JsonResponseUtil.succ(userMsgPushRuleVo);
    }

    /**
     * 仅支持saas用户
     * @param reqDto
     * @return
     */
    @ApiOperation("推送设置（用户接收）新增或者更新")
    @OperationLog(module = BusinessType.MESSAGE, action = OperationType.UPDATE)
    @PostMapping("/editUserMsgPush")
    public JsonResult<Void> editUserMsgPush(@RequestBody EditUserMsgPushReqDto reqDto) {
        TokenUser user = getTokenUser();
        if(Objects.isNull(reqDto.getSubAlarm())){
            reqDto.setSubAlarm(false);
        }
        UserMsgPushRule pushRuleView = UserMsgPushRuleConvertor.INSTANCE.fromEditUserMsgPushReqDto(reqDto);
        List<UserCarAlarmSwitch> pushSwitches = reqDto.getPushSwitch();
        if (Objects.isNull(pushSwitches)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        String emailAddress = pushRuleView.getEmailAddress();
        if (StringUtils.isNotBlank(emailAddress)) {
            for (String everyEmailAddress : emailAddress.split(";")) {
                if (!ValidatorUtils.isEmail(everyEmailAddress)) {
                    return JsonResponseUtil.fail(ErrorTranslateCode.EMAIL_INCORRECT);
                }
            }
        }
//        RemoteFkIdResDto fkIdResDto = userService.getConfigFkId(user);
        pushRuleView.setFkId(user.getUserId());
        pushRuleView.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        pushRuleView.setLang(user.getLang());
        for(UserCarAlarmSwitch pSwitch:pushSwitches) {
            pSwitch.setFkId(user.getUserId());
            pSwitch.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        }
        userMsgPushRuleService.editMsgPush(user, reqDto.getSubAlarm(), pushRuleView, pushSwitches);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("艾信推送（定制开发）")
    @PostMapping("/aisimApiFile")
    public JsonResult<String> aisimApi(@RequestParam("file") MultipartFile file) throws IOException {
        TokenUser tokenUser = getTokenUser();
        String lang = tokenUser.getLang();
        // 校验文件是否为空
        if (file.isEmpty()) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
        // 校验文件大小（5MB = 5 * 1024 * 1024）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
        // 获取文件名，并转换为小写，以便于比较
        String fileName = file.getOriginalFilename().toLowerCase();
        // 校验文件格式
        if (!fileName.endsWith(".xls") && !fileName.endsWith(".xlsx") && !fileName.endsWith(".csv")) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }

        return JsonResponseUtil.succ(aisimApiService.addOrUpdate(file, lang));
    }

    @Override
    public JsonResult<List<Long>> getAisimApiEntIdList() {
        return JsonResponseUtil.succ(aisimApiService.getAisimApiEntIdList());
    }

    @Override
    public JsonResult<List<RemoteAisimApiResDto>> getByEntId(Long entId) {
        return JsonResponseUtil.succ(AisimApiConvertor.INSTANCE.toRemoteAisimApiResDtoList(aisimApiService.getByEntId(entId)));
    }
}
