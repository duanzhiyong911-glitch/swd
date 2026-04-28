package com.swd.ljdw.alarm.controller;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.service.UserMsgPushRuleService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.EmployeeVo;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Api(tags = "用户消息推送")
@RestController
@RequestMapping("/saas/userMsgPush")
public class MsgPushController extends AbstractController {

	@Autowired
	private UserMsgPushRuleService userMsgPushRuleService;
	@Autowired
	private UserCarAlarmSwitchService userCarAlarmSwitchService;
	@Autowired
	private RemoteEnterpriseService remoteEnterpriseService;
	@Autowired
	private RemoteDepartmentService remoteDepartmentService;
	@Autowired
	private RemoteEmployeeService remoteEmployeeService;
	@Autowired
	private UserService userService;
	
	//查询
	@ApiOperation("查询getUserMsgPush")
	@RequestMapping(value = "/getUserMsgPushEnt", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getUserMsgPushEnt(Long entId) {
		TokenUser tokenUser = getTokenUser();
		RemoteFkIdResDto configFkId = userService.getConfigFkId(tokenUser);
		JSONObject jsonResult = new JSONObject();
		JsonResult<RemoteEnterprise> remoteEntJsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
		RemoteEnterprise remoteEnterpriseByEntId = Optional.ofNullable(remoteEntJsonResult)
				.map(JsonResult::getData)
				.orElse(null);
		if (Objects.isNull(remoteEnterpriseByEntId)){
			throw new NullPointerException();
		}
		if (!remoteEnterpriseByEntId.getParentLink().contains(tokenUser.getEntId().toString())){
			throw new NullPointerException();
		}
		UserMsgPushRule pushRule = userMsgPushRuleService.getByFkId(configFkId.getFkId(), configFkId.getFkIdType());
		List<UserCarAlarmSwitch> pushSwitches = userCarAlarmSwitchService.getPushSwitchByUser(configFkId.getFkIdType(), configFkId.getFkId());
		if(pushRule!=null) {
			jsonResult = JSONObject.parseObject(JSONObject.toJSONString(pushRule));
		}
//		User userDB = userService.getByUserId(userToken.getUserId());
		jsonResult.put("pushSwitch", JSONObject.toJSON(pushSwitches));
		Boolean b ;
		remoteEntJsonResult = remoteEnterpriseService.getEnterpriseByEntId(remoteEnterpriseByEntId.getEntId());
		RemoteEnterprise byEntId = Optional.ofNullable(remoteEntJsonResult)
				.map(JsonResult::getData)
				.orElse(null);
		if (byEntId != null){
			b = byEntId.getSubAlarm();
		}else {
			RemoteDepartmentDto deptBrief = remoteDepartmentService.getDeptBrief(remoteEnterpriseByEntId.getEntId());
			b = deptBrief.getSubAlarm();
		}
		jsonResult.put("subAlarm", b);
		
		return JsonResponseUtil.succ(jsonResult);
	}

	/**新增，修改
	 *
	 * @param subAlarm
	 * @param pushRule
	 * @param pushSwitch
	 * @return
	 */
	@ApiOperation("推送设置（用户接收）")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "userId", value = "用户id", required = false, dataType = "Long"),
			@ApiImplicitParam(name = "subAlarm", value = "是否接收下级推送", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "pushRule", value = "推送规则", required = true, dataType = "string（jsonObject）"),
			@ApiImplicitParam(name = "pushSwitch", value = "报警类型开关", required = true, dataType = "string（jsonArray）"),
			@ApiImplicitParam(name = "ruleId", value = "推送规则id", required = true, dataType = "Long"),
			@ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "Long"),
			@ApiImplicitParam(name = "mobileNumber", value = "联系电话", required = true, dataType = "String"),
			@ApiImplicitParam(name = "emailAddress", value = "邮箱地址", required = true, dataType = "String"),
			@ApiImplicitParam(name = "generatePush", value = "是否自动推送", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "pushUTCTimePeriod", value = "推送的UTC时段", required = true, dataType = "String"),
			@ApiImplicitParam(name = "lang", value = "语言", required = true, dataType = "String"),
			@ApiImplicitParam(name = "clientPushFlag", value = "是否在网页端显示", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "Long"),
			@ApiImplicitParam(name = "userType", value = "用户类型", required = true, dataType = "Integer"),
			@ApiImplicitParam(name = "isOpen", value = "告警类型开关", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "emailOpen", value = "邮件开关", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "financeOpen", value = "汽车金融开关", required = true, dataType = "Boolean"),
			@ApiImplicitParam(name = "type", value = "告警类型", required = true, dataType = "Integer"),
			@ApiImplicitParam(name = "name", value = "国际化名称", required = true, dataType = "string")
	})
	@RequestMapping(value = "/editUserMsgPushEnt", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult editUserMsgPushEnt(Long employeeId, Long entId, Boolean subAlarm, String pushRule, String pushSwitch) {
		TokenUser tokenUser = getTokenUser();
		JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
		RemoteEnterprise entIdVo = Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
		if (Objects.isNull(entIdVo)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		if (!entIdVo.getParentLink().contains(tokenUser.getEntId().toString())){
			throw new NullPointerException();
		}
		EmployeeVo employeeVo = remoteEmployeeService.selectByEmployeeId(employeeId);
		if (employeeVo == null){
			throw new NullPointerException();
		}
		if(subAlarm==null){
			subAlarm=Boolean.FALSE;
		}
		Long pushEntId = entId == null ? entIdVo.getEntId() : entId;
		UserMsgPushRule pushRuleView = new UserMsgPushRule();
		List<UserCarAlarmSwitch> pushSwitches = new ArrayList<>();
		try {
			pushRuleView = JSONObject.parseObject(pushRule, UserMsgPushRule.class);
			pushSwitches = JSONObject.parseArray(pushSwitch, UserCarAlarmSwitch.class);
		} catch (JSONException jse) {
			throw new NullPointerException();
		}
		String emailAddress = pushRuleView.getEmailAddress();
		if (StringUtil.isNotBlank(emailAddress)) {
			for (String everyEmailAddress : emailAddress.split(";")) {
				if (!ValidatorUtils.isEmail(everyEmailAddress)) {
					return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
				}
			}
		}
		User subAlarmUser = new User();
		Boolean subAlarmFlag = Boolean.FALSE;
		jsonResult = remoteEnterpriseService.getEnterpriseByEntId(pushEntId);
		RemoteEnterprise remoteEnterpriseByEntId = Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
		if (remoteEnterpriseByEntId == null){
			RemoteDepartmentDto deptBrief = remoteDepartmentService.getDeptBrief(pushEntId);
			if (deptBrief != null){
				subAlarmFlag = deptBrief.getSubAlarm();
			}else {
				throw new NullPointerException();
			}
		}else {
			subAlarmFlag = remoteEnterpriseByEntId.getSubAlarm();
		}

		if(subAlarm.equals(subAlarmFlag)) {
			subAlarmUser = null;
		}else {
//			subAlarmUser.setEmployeeId(employeeId);
			subAlarmUser.setSubAlarm(Objects.equals(subAlarm, YesOrNoConstant.YES));
			subAlarmUser.setEntId(entIdVo.getEntId());
		}
		
//		pushRuleView.setEmployeeId(employeeId);
		pushRuleView.setLang(employeeVo.getLang());
		pushRuleView.setFkId(entIdVo.getEntId());
		
		for(UserCarAlarmSwitch pSwitch:pushSwitches) {
//			pSwitch.setEmployeeId(employeeId);
			//TODO SAAS 固定一个值先
			pSwitch.setFkIdType(FkIdType.ENT);
			pSwitch.setFkId(entIdVo.getEntId());
		}
		
		userMsgPushRuleService.editMsgPushEnt(subAlarmUser, pushRuleView, pushSwitches);
		return JsonResponseUtil.succ();
	}
	
}
