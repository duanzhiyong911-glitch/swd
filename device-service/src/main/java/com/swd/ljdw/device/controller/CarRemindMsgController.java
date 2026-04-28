package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarRemindMsgService;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgDeleteReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgUpdateReqDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.service.CarRemindMsgService;
import com.swd.ljdw.device.service.CarRemindService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "车辆提醒信息")
@RestController
@RequestMapping(RemoteCarRemindMsgService.PATH)
public class CarRemindMsgController extends AbstractController implements RemoteCarRemindMsgService {
	@Autowired
	CarRemindService carRemindService;
	@Autowired
	CarRemindMsgService carRemindMsgService;
//	@Autowired
//	TokenService tokenService;

	//全部消息 标记已读 单个
//	@RequiresPermissions("msg:remind:read")
	@ApiOperation(value = "全部消息 标记已读 单个")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "消息ID", required = true, dataType = "String", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/updateReadByIds", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult updateReadByIds(String ids) {
		Assert.hasLength(ids, DetailedErrorType.PARAM_IS_NULL);
		TokenUser user = getTokenUser();
		carRemindMsgService.updateReadBatch(ids, user.getUserId(),FkIdType.fromUserType(user.getUserType()));
		return JsonResponseUtil.succ();
	}

//	@RequiresPermissions("msg:remind:read")
	@ApiOperation(value = "全部标记为已读")
	@RequestMapping(value = "/updateReadAll", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult updateReadAll() {
		TokenUser user = getTokenUser();
		carRemindMsgService.updateReadAll(user.getUserId(),FkIdType.fromUserType(user.getUserType()),null);
		return JsonResponseUtil.succ();
	}

	@OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
	@ApiOperation(value = "根据ID批量删除提醒消息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "消息ID列表，用逗号分隔", dataType = "String", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/deleteByIds", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult deleteByIds(String ids) {
		Assert.hasLength(ids, DetailedErrorType.PARAM_IS_NULL);
		TokenUser user = getTokenUser();
		carRemindMsgService.deleteBatch(ids, user.getUserId(), FkIdType.fromUserType(user.getUserType()));
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "删除所有到期提醒消息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "readFlag", value = "是否已读：1已读，0未读", dataType = "Boolean", dataTypeClass = Boolean.class)
	})
	@OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
	@RequestMapping(value = "/deleteAll", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult deleteAll(Boolean readFlag) {
		TokenUser user = getTokenUser();
		carRemindMsgService.deleteAll(user.getUserId(), FkIdType.fromUserType(user.getUserType()),readFlag);
		return JsonResponseUtil.succ();
	}

	/**
	 * 自定义提醒详情
	 */
	@ApiOperation(value = "自定义提醒详情")
	@ApiImplicitParam(name = "detailId", value = "提醒详情ID", dataType = "String", dataTypeClass = String.class, required = true)
	@RequestMapping(value = "/info", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<CarRemindMsg> carRemindInfo(@RequestParam("detailId") String detailId){
		CarRemindMsg carRemindMsg=carRemindMsgService.carRemindInfo(detailId);
		return JsonResponseUtil.succ(carRemindMsg);
	}

	@Override
	@PostMapping(value = "/getRemindMsgPageCount")
	public JsonResult<RemoteCarRemindMsgResDto> getRemindMsgPageCount(@RequestBody RemoteCarRemindMsgReqDto reqDto) {
		Integer carRemindMsgCount = carRemindMsgService.getRemindMsgPageCount(reqDto.getUserId(), reqDto.getUserType(), reqDto.getReadFlag());
		return JsonResponseUtil.succ(new RemoteCarRemindMsgResDto(carRemindMsgCount));
	}

	@Override
	@PostMapping(value = "/deleteAllByUser")
	public JsonResult<Integer> deleteAllByUser(@RequestBody RemoteCarRemindMsgReqDto reqDto) {
		return JsonResponseUtil.succ(carRemindMsgService.deleteAllByUser(reqDto.getUserId(), reqDto.getUserType(), reqDto.getReadFlag()));
	}

	@Override
	@PostMapping(value = "deleteByIdsBatch")
	public JsonResult<Integer> deleteByIdsBatch(@RequestBody RemoteCarRemindMsgDeleteReqDto reqDto){
		return JsonResponseUtil.succ(carRemindMsgService.deleteByIdsBatch(reqDto.getIds(), reqDto.getUserId(), reqDto.getUserType()));
	}

	@Override
	@GetMapping(value = "/updateAllReadByUser")
	public JsonResult<Integer> updateAllReadByUser(Long userId, Integer userType){
		return JsonResponseUtil.succ(carRemindMsgService.updateAllReadByUser(userId, userType));
	}

	@Override
	@PostMapping("/updateReadByIdsBatch")
	public JsonResult<Integer> updateReadByIdsBatch(@RequestBody RemoteCarRemindMsgUpdateReqDto reqDto){
		return JsonResponseUtil.succ(carRemindMsgService.updateReadByIdsBatch(reqDto.getIds(), reqDto.getUserId(), reqDto.getUserType()));
	}
	
}
