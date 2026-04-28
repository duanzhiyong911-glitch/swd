/**
 * 
 */
package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.user.convertor.UserPreferenceConvertor;
import com.swd.ljdw.user.entity.dto.FeedBackConfigDto;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddBatchReqDto;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.UserPerfenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
@Api(tags = "用户偏好")
@RestController
@RequestMapping("/perfence")
public class UserPerfenceController extends AbstractController implements RemoteUserPerfenceService {
	
	@Autowired
	UserPerfenceService userPerfenceService;
	@Autowired
	private RedisService redisService;

	@ApiOperation("添加偏好设置")
	@PostMapping("/add")
	public JsonResult<Void> add(@RequestBody Userperfence userperfence) {
		TokenUser user = getTokenUser();
		Assert.notNull(userperfence.getPerfenceId(),DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(userperfence.getPerfenceString(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(userperfence.getUserName(), DetailedErrorType.PARAM_IS_NULL);
		if (Objects.isNull(userperfence.getFkId())) {
			userperfence.setFkId(user.getUserId());
		}
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		userperfence.setFkIdType(fkIdType);
		Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(userperfence.getFkId(), fkIdType, userperfence.getPerfenceId());
		if (p != null) {
			userPerfenceService.update(userperfence.getFkId(), fkIdType, userperfence.getPerfenceId(), userperfence.getPerfenceString());
		}else {
			userPerfenceService.add(userperfence);
		}
		if (UserPerfenceConstant.MILEAGE_PREFENCE_ID.equals(userperfence.getPerfenceId())) {
			redisService.set(RedisUtil.getUserPreference(userperfence.getFkId(), userperfence.getFkIdType()),
					String.valueOf(UserPerfenceConstant.MILEAGE_PREFENCE_ID),
					userperfence.getPerfenceString());
		}
		return JsonResponseUtil.succ();
	}

	@ApiOperation("批量添加偏好设置")
	@OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
	@PostMapping("/addBatch")
	public JsonResult<Void> addBatch(@Valid @RequestBody UserPreferenceAddBatchReqDto userPreferenceAddBatchReqDto) {
		TokenUser user = getTokenUser();
		userPerfenceService.addOrUpdateBatch(user, userPreferenceAddBatchReqDto);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("更新")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "userperfence", value = "用户偏好设置", dataType = "Userperfence", dataTypeClass = Userperfence.class)
	})
	@RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Void> update(Userperfence userperfence) {
		TokenUser user = getTokenUser();
		Assert.notNull(userperfence.getPerfenceId(),DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(userperfence.getFkId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(userperfence.getPerfenceString(), DetailedErrorType.PARAM_IS_NULL);
		if (userperfence.getUserName()==null) {
			userperfence.setUserName(user.getUserName());
		}
		userPerfenceService.update(userperfence.getFkId(), FkIdType.fromUserType(user.getUserType()), userperfence.getPerfenceId(), userperfence.getPerfenceString());
		return JsonResponseUtil.succ();
	}

	@ApiOperation("删除")
	@RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
	@ApiImplicitParams({
			@ApiImplicitParam(name = "fkId", value = "归属ID", dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "perfenceId", value = "自定义偏好设置", dataType = "Long", dataTypeClass = Long.class)
	})
	public JsonResult del(Long fkId,Long perfenceId) {
		TokenUser user = getTokenUser();
		Assert.notNull(perfenceId,DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(fkId, DetailedErrorType.PARAM_IS_NULL);
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(fkId, fkIdType, perfenceId);
		Optional.ofNullable(p).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
		userPerfenceService.del(fkId, fkIdType, perfenceId);
		return JsonResponseUtil.succ();
	}

	@ApiOperation("用户自定义偏好查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "fkId", value = "归属id", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "perfenceId", value = "偏好设置id", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query")
	})
	@PostMapping("/queryByUserIdAndPId")
	public JsonResult<Userperfence> queryByUserIdAndPId(Long fkId,Long perfenceId) {
		TokenUser tokenUser = getTokenUser();
		Assert.notNull(perfenceId, DetailedErrorType.PARAM_IS_NULL);
		fkId = Objects.isNull(fkId)?tokenUser.getUserId():fkId;
		Integer fkIdType = FkIdType.fromUserType(tokenUser.getUserType());
		Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(fkId, fkIdType, perfenceId);
		return JsonResponseUtil.succ(p);
	}
	
	@ApiOperation("用户自定义偏好查询（包含系统设置）")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "fkId", value = "用户id", required = true, dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "fkIdType", value = "id类型", required = false, dataTypeClass = Integer.class, paramType = "query"),
	})
	@GetMapping("/getByUserId")
	public JsonResult<List<Userperfence>> getByUserId(Long fkId, @RequestParam(value = "fkIdType", required = false) Integer fkIdType) {
		TokenUser user = getTokenUser();
		fkId = Objects.isNull(fkId) ? user.getUserId() : fkId;
		fkIdType = Objects.isNull(fkIdType) ? FkIdType.fromUserType(user.getUserType()) : fkIdType;
		return JsonResponseUtil.succ(userPerfenceService.getByUserId(fkId, fkIdType));
	}
	

	@Override
	@GetMapping("/getByUserIdFeign")
	public JsonResult<List<RemoteUserperfenceDto>> getByUserIdFeign(Long fkId, Integer fkIdType) {
		TokenUser user = getTokenUser();
		fkId = Objects.isNull(fkId) ? user.getUserId() : fkId;
		fkIdType = Objects.isNull(fkIdType) ? FkIdType.fromUserType(user.getUserType()) : fkIdType;
		List<Userperfence> list = userPerfenceService.getByUserId(fkId, fkIdType);
		return JsonResponseUtil.succ(Optional.ofNullable(list).map(UserPreferenceConvertor.INSTANCE::dto2Feign).orElse(new ArrayList<>()));
	}

	@Override
	@GetMapping("/getUserMileagePerfence")
	public JsonResult<String> getUserMileagePerfence(Long fkId, Integer fkIdType) {
		return JsonResponseUtil.succ(userPerfenceService.getUserMileagePerfence(fkId, fkIdType));
	}

	@Override
	@GetMapping("/getUserSpeedUnit")
	public JsonResult<String> getUserSpeedUnit(Long fkId, Integer fkIdType) {
		// 默认速度为km/h
		String speedUnit = MileageConstant.KILOMETER_PER_HOUR;
		// 获取用户里程设置
		String mileagePerfence = userPerfenceService.getUserMileagePerfence(fkId, fkIdType);
		// 如果里程是英里则设置速度为mph
		if (Objects.equals(MileageConstant.MILE, mileagePerfence)) {
			speedUnit = MileageConstant.MILE_PER_HOUR;
		}
		return JsonResponseUtil.succ(speedUnit);
	}

	@Override
	@GetMapping("queryByUserIdAndPerfenceId")
	public JsonResult<RemoteUserperfenceDto> queryByUserIdAndPerfenceId(@RequestParam("fkId") Long fkId,
																		@RequestParam("perfenceId")  Long perfenceId) {
		TokenUser user = getTokenUser();
		RemoteUserperfenceDto dto = new RemoteUserperfenceDto();
		Integer fkIdType = user == null ? Integer.valueOf(FkIdType.EMPLOYEE) : FkIdType.fromUserType(user.getUserType());
		Userperfence userperfence = userPerfenceService.queryByUserIdAndPerfenceId(fkId, fkIdType, perfenceId);
		if(userperfence!=null){
			BeanUtil.copyProperties(userperfence,dto);
		}
		return JsonResponseUtil.succ(dto);
	}

	@PostMapping("/getFeedbackConfig")
	@ApiOperation("获取反馈设置")
	public JsonResult getFeedbackConfig() {
		TokenUser user= getTokenUser();
		Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), FkIdType.fromUserType(user.getUserType()),UserPerfenceConstant.FEEDBACK_EMAIL);
		FeedBackConfigDto feedBackConfigDto = new FeedBackConfigDto();
		if (p != null && CharSequenceUtil.isNotEmpty(p.getPerfenceString())) {
			feedBackConfigDto = JSON.parseObject(p.getPerfenceString(), FeedBackConfigDto.class);
		}else {
			feedBackConfigDto.setOpen(false);
			feedBackConfigDto.setEmails("");
		}
		return JsonResponseUtil.succ(feedBackConfigDto);
	}

	@PostMapping("/addFeedbackConfig")
	@ApiOperation("反馈设置")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "open", value = "是否打开", required = true, dataTypeClass = Boolean.class, paramType = "query"),
			@ApiImplicitParam(name = "emails", value = "邮箱列表，多个分号分隔", required = true, dataTypeClass = String.class, paramType = "query"),
	})
	public JsonResult addFeedbackConfig(Boolean open,String emails) {
		userPerfenceService.addFeedbackConfig(open, emails);
		return JsonResponseUtil.succ();
	}

}
