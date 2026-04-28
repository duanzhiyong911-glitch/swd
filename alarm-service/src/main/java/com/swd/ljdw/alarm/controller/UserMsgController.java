package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.UserMsg;
import com.swd.ljdw.alarm.service.CarAlarmService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.UserMsgService;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgService;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;
import com.swd.ljdw.api.pojo.device.RemoteOrderLogResDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息中心
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "消息中心")
@RestController
@RequestMapping(RemoteUserMsgService.PATH)
public class UserMsgController extends AbstractController implements RemoteUserMsgService {
	@Autowired
	private UserMsgService userMsgService;
	@Autowired
	private CarAlarmService carAlarmService;
	@Autowired
	private DeviceService deviceService;

	/* 根据用户查询 */
	@ApiOperation(value = "根据用户查询未读消息列表", notes = "根据用户查询未读消息列表")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "msgType", value = "消息类型", dataType = "Integer", paramType = "query"),
			@ApiImplicitParam(name = "rowCount", value = "每页显示数量", dataType = "Integer", paramType = "query"),
			@ApiImplicitParam(name = "pageNO", value = "当前页码", dataType = "Integer", paramType = "query")
	})
	@RequestMapping(value = "/getNotReadByUserPage",method = {RequestMethod.POST,RequestMethod.GET})
	public Map<String,Object> getNotReadByUserPage(Integer msgType, Integer rowCount, Integer pageNO) {
		TokenUser user = getTokenUser();
		
		Map<String,Object> result=new HashMap<String,Object>();
		
		if (rowCount == null) {
			rowCount = 20;
		}
		if (pageNO == null) {
			pageNO = 1;
		}
		
		List<UserMsg> userMsgs=new ArrayList<UserMsg>();
		
		/** 总数 */
		Integer count = userMsgService.getNotReadByUserPageCount(user.getUserType(), user.getUserId(),msgType);

		if (count > 0) {
			userMsgs.addAll(userMsgService.getNotReadByUserPage(user.getUserType(), user.getUserId(),msgType, rowCount, pageNO));
			
			/**获取指令状态*/
			for(UserMsg userMsg:userMsgs){
				String[] fields=userMsg.getExtData().split("=");
				if(fields.length ==2){
					RemoteOrderLogResDto orderLog= deviceService.getBySerNo(fields[1]);
					if(orderLog!=null){
						userMsg.setRemark("state="+orderLog.getState());
					}
				}
			}
		}
		
		/**如果没有数据，加载指令日志历史数据*/
		if(userMsgs.size()==0){
			/**指令历史表查询最新一条*/
			List<Integer> orderTypes=null;
			if(msgType!=null&&msgType==1){
				orderTypes=new ArrayList<Integer>();
				orderTypes.add(0);
				orderTypes.add(1);
				orderTypes.add(2);
			}else if(msgType!=null&&msgType==2){
				//msgType = 2 为录音
				orderTypes=new ArrayList<Integer>();
				orderTypes.add(3);
			}
			
			List<RemoteOrderLogResDto> orderLogs=deviceService.queryByUserPage(user.getUserType(), user.getUserId(), orderTypes, rowCount, pageNO);
			Map<String,Boolean> carControlTypeMap=new HashMap<String,Boolean>();
			for(RemoteOrderLogResDto orderLog:orderLogs){
				/**每辆车每种指令类型只记录一条*/
				String key=orderLog.getCarId()+"#"+orderLog.getOrderType();
				if(carControlTypeMap.containsKey(key)){
					continue;
				}
				carControlTypeMap.put(key, true);

				UserMsg userMsg=new UserMsg();
				userMsg.setMsgId(orderLog.getSerNO());
				userMsg.setFkIdType(user.getUserType());
				userMsg.setFkId(user.getUserId());
				userMsg.setCarId(orderLog.getCarId());
				userMsg.setMachineName(orderLog.getMachineName()==null?orderLog.getImei():orderLog.getMachineName());
				if("3".equals(orderLog.getOrderType())){
					userMsg.setMsgType(2);
				}else{
					userMsg.setMsgType(1);
				}
				userMsg.setTitle(String.valueOf(orderLog.getOrderType()));
				userMsg.setContent(orderLog.getResponse()==null?"":orderLog.getResponse());
				userMsg.setMsgTime(orderLog.getSendTime());
				userMsg.setExtData("serNO="+orderLog.getSerNO());
				userMsg.setRemark("state="+orderLog.getState());
				userMsg.setIsRead(true);

				userMsgs.add(userMsg);
			}
		}

		result.put("ret", ResponseCode.SUCC);
		result.put("count", count);
		result.put("data", userMsgs);
		
		return result;
	}
	
	/* 获取最新消息 */
	@ApiOperation(value = "获取最新消息")
	@RequestMapping(value = "/getNew",method = {RequestMethod.GET, RequestMethod.POST})
	@Deprecated
	public Map<String,Object> getNew() {
		TokenUser user = getTokenUser();
		Integer userType = FkIdType.fromUserType(user.getUserType());

		Map<String,Object> result=new HashMap<String,Object>();
		
		List<UserMsg> userMsgs=new ArrayList<UserMsg>();
		
		/**指令消息*/
		UserMsg userMsgOrder=userMsgService.getNew(userType, user.getUserId(), 1);
		if(userMsgOrder!=null){
			userMsgs.add(userMsgOrder);
		}else{
			/**指令历史表查询最新一条*/
			List<Integer> orderTypes=new ArrayList<Integer>();
			orderTypes.add(0);
			orderTypes.add(1);
			orderTypes.add(2);

			RemoteOrderLogResDto orderLog= deviceService.getTop1ByType(userType, user.getUserId(), orderTypes);
			if(orderLog!=null){
				UserMsg userMsg=new UserMsg();
	    		userMsg.setMsgId(orderLog.getSerNO());
	    		userMsg.setFkIdType(userType);
	    		userMsg.setFkId(user.getUserId());
	    		userMsg.setCarId(orderLog.getCarId());
	    		userMsg.setMachineName(orderLog.getMachineName()==null?orderLog.getImei():orderLog.getMachineName());
	    		userMsg.setTitle(String.valueOf(orderLog.getOrderType()));
	    		userMsg.setContent(orderLog.getResponse()==null?"":orderLog.getResponse());
	    		userMsg.setMsgTime(orderLog.getSendTime());
	    		userMsg.setMsgType(1);
	    		userMsg.setExtData("serNO="+orderLog.getSerNO());
	    		userMsg.setRemark("state="+orderLog.getState());
	    		userMsg.setIsRead(true);
	    		
	    		userMsgs.add(userMsg);
			}
		}
		
		/**录音消息*/
		UserMsg userMsgVoice=userMsgService.getNew(userType, user.getUserId(), 2);
		if(userMsgVoice!=null){
			userMsgs.add(userMsgVoice);
		}else{
			/**指令历史表查询最新一条*/
			List<Integer> orderTypes=new ArrayList<Integer>();
			orderTypes.add(3);

			RemoteOrderLogResDto orderLog= deviceService.getTop1ByType(userType, user.getUserId(), orderTypes);
			if(orderLog!=null){
				UserMsg userMsg=new UserMsg();
	    		userMsg.setMsgId(orderLog.getSerNO());
	    		userMsg.setFkIdType(userType);
	    		userMsg.setFkId(user.getUserId());
	    		userMsg.setCarId(orderLog.getCarId());
	    		userMsg.setMachineName(orderLog.getMachineName()==null?orderLog.getImei():orderLog.getMachineName());
	    		userMsg.setTitle("3");
	    		userMsg.setContent(orderLog.getResponse()==null?"":orderLog.getResponse());
	    		userMsg.setMsgTime(orderLog.getSendTime());
	    		userMsg.setMsgType(2);
	    		userMsg.setExtData("serNO="+orderLog.getSerNO());
	    		userMsg.setRemark("state="+orderLog.getState());
	    		userMsg.setIsRead(true);
	    		
	    		userMsgs.add(userMsg);
			}
		}
		
		/**获取指令状态*/
		if(userMsgs.size()>0){
			for(UserMsg userMsg:userMsgs){
				String[] fields=userMsg.getExtData().split("=");
				if(fields.length ==2){
					RemoteOrderLogResDto orderLog= deviceService.getBySerNo(fields[1]);
					if(orderLog!=null){
						userMsg.setRemark("state="+orderLog.getState());
					}
				}
			}
		}
		
		result.put("ret", ResponseCode.SUCC);
		result.put("data", userMsgs);
		
		/**查询最新一条的告警*/
		IPage<CarAlarm> carAlarmsPage=carAlarmService.getNotReadByUserPage(user.getUserType(), user.getUserId(), MapConstant.MAP_BAIDU, null, 1, 1);
		List<CarAlarm> carAlarms = carAlarmsPage.getRecords();
		if(carAlarms.size()==1){
			result.put("alarm", carAlarms.get(0));
		}
		
		return result;
	}


	/**
	*
	 * 获取各类型 的消息状态，APP专用，简化版
	* @Author  saiuna
	* @Date   2020/10/28 14:41
	*
	*/
	@ApiOperation("获取各类型 的消息状态，APP专用，简化版")
	@RequestMapping(value = "/getMsgStatus", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<Map<String, Boolean>> getMsgStatus() {
		TokenUser user = getTokenUser();
		Map<String, Boolean> result = new HashMap<>();
		Map<String, Object> map = new HashMap<>();
		map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
		map.put("fkId", user.getUserId());
		map.put("msgType", 1);
		//1： 指令消息
		UserMsg userMsgOrder = userMsgService.getTop1UnRead(map);
		result.put("orderMsg", userMsgOrder == null ? Boolean.FALSE : Boolean.TRUE);
		/**录音消息*/
		Map<String, Object> map2 = new HashMap<>();
		map2.putAll(map);
		map2.put("msgType", 2);
		UserMsg userMsgVoice = userMsgService.getTop1UnRead(map2);
		result.put("voiceMsg", userMsgVoice == null ? Boolean.FALSE : Boolean.TRUE);
		/**查询最新一条的告警*/
		CarAlarm carAlarm = carAlarmService.getTop1UnRead(map);
		result.put("alarmMsg", carAlarm == null ? Boolean.FALSE : Boolean.TRUE);
		return JsonResponseUtil.succ(result);
	}

	/* 更新为已经读 */
	@ApiOperation(value = "更新为已读", notes = "根据消息id更新为已读")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "msgId", value = "消息id", required = true, dataType = "String", paramType = "query")
	})
	@RequestMapping(value = "/updateRead",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult updateRead( String msgId) {
		TokenUser user = getTokenUser();
		/* 校验 */
		Assert.notNull(msgId, DetailedErrorType.PARAM_IS_NULL);
		if ("-1".equals(msgId)) {
			userMsgService.updateAllRead(FkIdType.fromUserType(user.getUserType()), user.getUserId());
		} else {
			userMsgService.updateRead(msgId);
		}
		return JsonResponseUtil.succ();
	}

	@Override
	@ApiOperation("添加用户消息")
	public JsonResult<Void> addUserMsg(AddUserMsgDto addUserMsgDto) {
		userMsgService.addUserMsg(addUserMsgDto);
		return JsonResponseUtil.succ();
	}
}