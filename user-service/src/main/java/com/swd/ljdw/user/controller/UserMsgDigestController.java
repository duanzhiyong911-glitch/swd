package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgResDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.entity.pojo.query.ProclamatReq;
import com.swd.ljdw.user.entity.pojo.query.UserMsgDigestReq;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**  
* <p>Description: 消息摘要</p>   
* @author xuejun  
* @date 2019年6月27日 上午11:25:10
*/
@Api(tags = "用户信息摘要")
@RestController
@RequestMapping("/userMsgDigest")
public class UserMsgDigestController extends AbstractController{
	
	@Autowired
	private UserMsgDigestService userMsgDigestService;
	@Autowired
	private CarRemindMsgService carRemindMsgService;
	@Autowired
	private CarMaintenanceMsgService carMaintenanceMsgService;
	@Autowired
	private CarRenewService carRenewService;
	@Autowired
	private CarAlarmService carAlarmService;
	@Autowired
	private ActivityRelationService activityRelationService;
	@Autowired
	private ProclamatController proclamatController;

	@ApiOperation("获取所有未读概览数量")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "tempType", value = "tempType", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getAllUnreadCount",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getAllUnreadCount(Integer tempType) {
		TokenUser user = getTokenUser();
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		//获得首页消息数量
		Integer msgCount = userMsgDigestService.getAllUnReadCount(user.getUserId(),fkIdType,false, tempType);
		Integer alarmCount = carAlarmService.pageCount(user.getUserId(), fkIdType, Boolean.TRUE);
		Integer count=msgCount + alarmCount;
		JsonResult result = JsonResponseUtil.succ();
		result.setTotal(count);
		return result;
	}

	@ApiOperation("首页获得消息摘要top5")
	@ApiImplicitParam(name = "tempType", value = "类型", required = false, dataType = "Integer", dataTypeClass = Integer.class)
	@RequestMapping(value = "/getUnreadRecent",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult<List<ActivityUserMsgDigestDto>> getUnreadRecent(Integer tempType) {
		TokenUser user = getTokenUser();
		Integer userType = FkIdType.fromUserType(user.getUserType());
		//获得首页消息总览top 5
		List<ActivityUserMsgDigestDto> userMsgDigestVoList = userMsgDigestService.getUnread(user.getUserId(), userType,tempType);
		List<ActivityUserMsgDigestDto> alarmVoList = carAlarmService.getUnReadAlarm(user.getUserId(), userType);
		List<ActivityUserMsgDigestDto> sumActUserMsgList = new ArrayList<>();
		for (ActivityUserMsgDigestDto actMsg1 : userMsgDigestVoList) {
			sumActUserMsgList.add(actMsg1);
		}
		for (ActivityUserMsgDigestDto alrMsg3:alarmVoList){
			alrMsg3.setPrimaryKind(1);
			alrMsg3.setDetailId(alrMsg3.getAlarmId());
			alrMsg3.setMinorKind(alrMsg3.getAlarmType());
			sumActUserMsgList.add(alrMsg3);
		}
		//比较排序-降序
		sumActUserMsgList.sort(Comparator.comparing(ActivityUserMsgDigestDto::getCreateTime).reversed());
		Integer count=sumActUserMsgList.size();
		List<ActivityUserMsgDigestDto> sumList=new ArrayList<>();
		if(count>0&&count<5){
			sumList = sumActUserMsgList.subList(0, count);
		} else if(count>=5){
			sumList = sumActUserMsgList.subList(0, 5);
		}
		return JsonResponseUtil.succ(sumList);
	}

	@ApiOperation("获取批量续费消息摘要详情")
	@ApiImplicitParam(name = "params", value = "续费记录请求参数", dataType = "RemoteCarRenewMsgReqDto", dataTypeClass = RemoteCarRenewMsgReqDto.class)
	@RequestMapping(value = "/getRenewMsgByDetailId", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<RemoteCarRenewMsgResDto>> getRenewMsgByUuid(RemoteCarRenewMsgReqDto reqDto){
		TokenUser tokenUser = getTokenUser();
		if (StringUtil.isBlank(reqDto.getDetailId())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		return carRenewService.getRenewMsgByDetailId(reqDto);
	}

	@ApiOperation("获取平台通知消息数量")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "readFlag", value = "true已读，false未读，无全部", required = false, dataType = "Boolean", dataTypeClass = Boolean.class),
			@ApiImplicitParam(name = "kindIds", value = "类型id间逗号隔开;0站内消息，1报警消息", required = false, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "tempType", value = "tempType", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/getCountByKind", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getUnreadCount(Boolean readFlag, @RequestParam String kindIds, Integer tempType) {
		List<Integer> kindIdsList = StringUtil.getIntegerList(kindIds);
		if(kindIdsList==null||kindIdsList.size()==0) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		TokenUser user = getTokenUser();
		JSONObject jo = new JSONObject();
		Long userId = user.getUserId();
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		for(Integer kindId:kindIdsList) {
			if(kindId.intValue()==UserMsgDigestKindConstant.ALL) {
				Integer allCount = userMsgDigestService.pageCount(userId, fkIdType, readFlag, tempType);
				jo.put("allCount", allCount);
				continue;
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.REMIND) {
				Integer remindCount = carRemindMsgService.getRemindMsgPageCount(userId, fkIdType, readFlag);
				jo.put("remindCount", remindCount);
				continue;
			}
			if(kindId.intValue()==UserMsgDigestKindConstant.ALARM) {
				Boolean read = null;
				if (Objects.nonNull(readFlag)){
					read = !readFlag;
				}
				jo.put("alarmCount", carAlarmService.pageCount(userId, fkIdType, read));
				continue;
			}
			if(kindId.intValue()==UserMsgDigestKindConstant.ACTIVITY){
				Map<String, Object> param = Maps.newHashMap();
				param.put("fkId", userId);
				param.put("fkIdType", fkIdType);
				param.put("readFlag", readFlag);
				Integer activityCount = activityRelationService.getListCount(param);
				jo.put("activityCount",activityCount);
				continue;
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.SYSTEM_BULLETIN) {
				ProclamatReq proclamatReq = new ProclamatReq();
				proclamatReq.setPlatform(1);
				proclamatReq.setReadFlag(Boolean.FALSE);
				if (Boolean.TRUE.equals(readFlag)) {
					proclamatReq.setReadFlag(Boolean.TRUE);
				}
				Integer proclamationCount = proclamatController.getByUserList(proclamatReq).getTotal();
				jo.put("proclamationCount", proclamationCount < 0 ? 0 : proclamationCount);
				continue;
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.MAINTENANCE) {
				Integer maintainCount = carMaintenanceMsgService.getListCount(userId, fkIdType, readFlag);
				jo.put("maintainCount", maintainCount);
			}

		}
		return JsonResponseUtil.succ(jo);
	}

	@ApiOperation("获取平台是否存在未读通知消息")
	@RequestMapping(value = "/getUnreadCountExist", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Boolean> getUnreadCountExist() {
		TokenUser user = getTokenUser();
		List<Integer> kindIdsList = StringUtil.getIntegerList("7,8,0,1");
		if (CollectionUtils.isEmpty(kindIdsList)) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		Long userId = user.getUserId();
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		for (Integer kindId : kindIdsList) {
			if (kindId.intValue() == UserMsgDigestKindConstant.ACTIVITY) {
				Map<String, Object> param = Maps.newHashMap();
				param.put("fkId", userId);
				param.put("fkIdType", fkIdType);
				param.put("readFlag", Boolean.FALSE);
				Integer activityCount = activityRelationService.getListCount(param);
				if (activityCount > 0) {
					return JsonResponseUtil.succ(true);
				}
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.SYSTEM_BULLETIN) {
				ProclamatReq proclamatReq = new ProclamatReq();
				proclamatReq.setPlatform(1);
				proclamatReq.setReadFlag(Boolean.FALSE);
				Integer proclamationCount = proclamatController.getByUserList(proclamatReq).getTotal();
				if (proclamationCount > 0) {
					return JsonResponseUtil.succ(true);
				}
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.ALL) {
				Integer allCount = userMsgDigestService.pageCount(userId, fkIdType, Boolean.FALSE, 1);
				if (allCount > 0) {
					return JsonResponseUtil.succ(true);
				}
			}
			if (kindId.intValue() == UserMsgDigestKindConstant.ALARM) {
				Integer alarmCount = carAlarmService.pageCountOne(userId, fkIdType, Boolean.TRUE);
				if (alarmCount > 0) {
					return JsonResponseUtil.succ(true);
				}
			}
		}
		return JsonResponseUtil.succ(false);
	}

	@ApiOperation("根据已读状态获取消息概览")
	@ApiImplicitParam(name = "req", value = "消息摘要表", dataType = "UserMsgDigestReq", dataTypeClass = UserMsgDigestReq.class)
	// todo shiro
//	@RequiresPermissions("msg:all:list")
	@RequestMapping(value = "/getAllByPage", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<List<UserMsgDigest>> getAllByReadFlag(@RequestBody UserMsgDigestReq req) {
		TokenUser user = getTokenUser();
		req.setFkId(user.getUserId());
		req.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		if (StringUtils.isBlank(req.getStartTime())) {
			//get the data of the last six months,  default. it's  magic, i know
			req.setStartTime(DateTimeUtil.getMonthsAgo(6));
		}
		req.setEndTime(StringUtils.isBlank(req.getEndTime())?null:req.getEndTime());
		Integer count = userMsgDigestService.pageCount(req);
		List<UserMsgDigest> msgDigestes = new ArrayList<>();
		if (count > 0) {
			msgDigestes = userMsgDigestService.listByPage(req);
		}
		return JsonResponseUtil.succ(msgDigestes, count);
	}

	@ApiOperation("批量已读站内消息（平台通知）")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "digestIds", value = "消息编号, 以逗号隔开", required = true, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "kindAndDetailIds", value = "1:详情id, 以逗号隔开", required = true, dataType = "String", dataTypeClass = String.class)
	})
	// todo shiro
//	@RequiresPermissions("msg:all:read")
	@RequestMapping(value = "/updateReadByIds",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult updateReadByIds(@RequestParam String digestIds,@RequestParam String kindAndDetailIds) {
		Assert.hasLength(digestIds, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(kindAndDetailIds, DetailedErrorType.PARAM_IS_NULL);
		
		Map<Integer, String> kindAndIds = new HashMap<>();
		String[] kindDetailIds = kindAndDetailIds.split(";");
		for(String kindDetailId:kindDetailIds) {
			String[] kindDetails = kindDetailId.split(":");
			kindAndIds.put(Integer.valueOf(kindDetails[0]), kindDetails[1]);
		}

		TokenUser user = getTokenUser();
		userMsgDigestService.updateReadBatch(digestIds, kindAndIds, user.getUserId(),FkIdType.fromUserType(user.getUserType()));
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "更新消息为已读")
	// todo shiro
//	@RequiresPermissions("msg:all:read")
	@RequestMapping(value = "/updateReadAll", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult updateReadAll() {
		List<Integer> primaryKinds = new ArrayList<>();
		primaryKinds.add(UserMsgDigestKindConstant.REMIND);
		primaryKinds.add(UserMsgDigestKindConstant.MAINTENANCE);
		primaryKinds.add(UserMsgDigestKindConstant.FEEDBACK);
		primaryKinds.add(UserMsgDigestKindConstant.CAR_RENEW);
		primaryKinds.add(UserMsgDigestKindConstant.CAR_EXPIRE_REMIND);
		primaryKinds.add(UserMsgDigestKindConstant.ACTIVITY);
		primaryKinds.add(UserMsgDigestKindConstant.BANDWIDTH_TRAFFIC_REMINDER);
		TokenUser user = getTokenUser();
		int result=userMsgDigestService.updateReadAllNew(primaryKinds, user.getUserId(),FkIdType.fromUserType(user.getUserType()),null);
		return JsonResponseUtil.succ(result>=1? ResponseCode.SUCC:ResponseCode.FAIL);
	}

	@ApiOperation("批量删除站内消息（平台通知）")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "digestIds", value = "消息编号, 以逗号隔开", required = true, dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "kindAndDetailIds", value = "1:详情id, 以逗号隔开", required = true, dataType = "String", dataTypeClass = String.class)
	})
	@OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
//	@RequiresPermissions("msg:all:delete")
	@RequestMapping(value = "/deleteByIds",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult deleteByIds(@RequestParam String digestIds,@RequestParam String kindAndDetailIds) {
		TokenUser user = getTokenUser();
		Assert.hasLength(digestIds, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(kindAndDetailIds, DetailedErrorType.PARAM_IS_NULL);
		Map<Integer, String> kindAndIds = new HashMap<>();
		String[] kindDetailIds = kindAndDetailIds.split(";");
		for(String kindDetailId:kindDetailIds) {
			if (StringUtils.isBlank(kindDetailId)||!kindDetailId.contains(":")){
				throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
			}
			String[] kindDetails = kindDetailId.split(":");
			kindAndIds.put(Integer.valueOf(kindDetails[0]), kindDetails[1]);
		}
		userMsgDigestService.deleteBatch(digestIds, kindAndIds, user.getUserId(), FkIdType.fromUserType(user.getUserType()));
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "删除用户消息摘要", notes = "根据消息摘要ID删除用户消息摘要")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "digestIds", value = "消息摘要ID列表，多个以逗号分隔", required = true, dataType = "String", dataTypeClass = String.class, paramType = "query")
	})
	@OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
	@RequestMapping(value = "/delete",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult delete(String digestIds) {
		Assert.hasLength(digestIds, DetailedErrorType.PARAM_IS_NULL);
		userMsgDigestService.delete(digestIds);
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "删除所有消息", notes = "删除所有的消息摘要", produces = "application/json")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "readFlag", value = "标记为已读或未读，true-已读，false-未读", dataType = "Boolean", dataTypeClass = Boolean.class, paramType = "query")
	})
	@OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
//	@RequiresPermissions("msg:all:delete")
	@RequestMapping(value = "/deleteAll",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult deleteAll(Boolean readFlag) {
		List<Integer> primaryKinds = new ArrayList<>();
		primaryKinds.add(UserMsgDigestKindConstant.ALARM);
		primaryKinds.add(UserMsgDigestKindConstant.REMIND);
		primaryKinds.add(UserMsgDigestKindConstant.MAINTENANCE);

		TokenUser user = getTokenUser();
		userMsgDigestService.deleteAll(primaryKinds, user.getUserId(), FkIdType.fromUserType(user.getUserType()), readFlag, null);
		return JsonResponseUtil.succ();
	}


	@ApiOperation("站内消息已读")
	@ApiImplicitParam(name = "detailId", value = "必填", required = true, dataType = "String", dataTypeClass = String.class)
	@RequestMapping(value = "/updateReadByDetailId", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult updateReadByDetailId(@RequestParam String detailId) {
		TokenUser user = getTokenUser();
		Long fkId = user.getUserId();
		Integer fkIdType = FkIdType.fromUserType(user.getUserType());
		userMsgDigestService.updateRead(fkId, fkIdType, detailId);
		return JsonResponseUtil.succ();
	}

}
