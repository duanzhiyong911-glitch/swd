package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.device.RemoteOrderLogService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.RemoteControlMsg;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.OrderLogReq;
import com.swd.ljdw.device.entity.dto.mid.AttachmentDto;
import com.swd.ljdw.device.entity.pojo.Point;
import com.swd.ljdw.device.entity.pojo.business.VoiceControlDto;
import com.swd.ljdw.device.feign.AttachmentService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 指令日志
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "指令日志")
@RestController
@RequestMapping(RemoteOrderLogService.PATH)
public class OrderLogController extends AbstractController implements RemoteOrderLogService {

	@Autowired
	private OrderLogService orderLogService;
	@Autowired
	private RemoteControlMsg remoteControlMsg;
	@Autowired
	private AuthService authService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private AttachmentService attachmentService;

	/* 根据车辆id分页查询 */
	@ApiOperation(value = "根据车辆id和指令名称查询最新一条", notes = "根据车辆id和指令名称查询最新一条指令记录")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true),
			@ApiImplicitParam(name = "rowCount", value = "页数大小", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "页数", dataType = "Integer", dataTypeClass = Integer.class),
	})
	@RequestMapping(value = "/getByCarIdPage",method = {RequestMethod.GET, RequestMethod.POST})
	@FunctionVersionCheck(functionId = 1069, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
	public JsonResult<List<OrderLogDto>> getByCarIdPage(
			                         @RequestParam("carId") Long carId,
									 @RequestParam(required = false,defaultValue = "20") Integer rowCount,
									 @RequestParam(required = false,defaultValue = "1") Integer pageNO) {
		TokenUser tokenUser = getTokenUser();
		/** 权限判断 */
		authService.checkDeviceAuth(tokenUser, carId);
		List<OrderLogDto> orderLogs = new ArrayList<>();
		/** 总数 */
		Integer count = orderLogService.queryByCarIdPageCount(carId);
		if (count > 0) {
			orderLogs.addAll(orderLogService.queryByCarIdPage(carId, rowCount, pageNO));
			/** 翻译常用指令内容 */
			if (orderLogs.size() > 0) {
				remoteControlMsg.getRemoteMsg(tokenUser.getLang(), orderLogs);
				/** 有附件的额外添加附件信息 */
				for (OrderLogDto orderLog : orderLogs) {
					if(StringUtil.isNotEmpty(orderLog.getAttachmentBatchId())){
						List<AttachmentDto> byAttachBatchId = attachmentService.getByAttachBatchId(orderLog.getAttachmentBatchId());
						if(byAttachBatchId.size() == 0){
							//如果附件为空则设置附件状态为已删除
							orderLog.setAttachmentStatus(1);
							orderLog.setResponse(String.valueOf(JacksonUtils.getJson(orderLog.getResponse()).get("pictureName")));
						}
						orderLog.setAttachments(byAttachBatchId);
						if(byAttachBatchId.size() > 0){
							//如果附件不为空则取第一条附件名称
							orderLog.setResponse(byAttachBatchId.get(0).getPictureName());
						}
					}
				}
			}
		}
		return JsonResponseUtil.succ(orderLogs, count);
	}

	/**
	 * 新 获取指令记录
	 * @author: saiuna
	 * @Date: 2020/10/15  11:10
	 */
	@ApiOperation("新  获取指令记录")
	@PostMapping("/getList")
	public JsonResult<List<OrderLogDto>> getList(@RequestBody OrderLogReq params) {
		TokenUser userToken = getTokenUser();
		if (StringUtil.isBlank(params.getSearch())) {
			params.setSearch(null);
		}
//		Integer total = orderLogService.countList(userToken, params);
//		if (Objects.isNull(total) || total == 0){
//			return JsonResponseUtil.succ(Collections.emptyList(), total,params.getPageIndex(), params.getPageSize());
//		}
		List<OrderLogDto> orderLogs = new ArrayList<>(orderLogService.getList(userToken, params));
		/** 翻译常用指令内容 */
		if (CollectionUtils.isNotEmpty(orderLogs)){
			remoteControlMsg.getRemoteMsg(userToken.getLang(), orderLogs);
			/** 有附件的额外添加附件信息 */
			for (OrderLogDto orderLog : orderLogs) {
				if(StringUtil.isNotEmpty(orderLog.getAttachmentBatchId())){
					List<AttachmentDto> byAttachBatchId = attachmentService.getByAttachBatchId(orderLog.getAttachmentBatchId());
					Integer mapType = params.getMapType();
					DecimalFormat df = new DecimalFormat( "#.######");
					for (AttachmentDto attachment : byAttachBatchId) {
						mapType = mapType == null ? MapConstant.MAP_BAIDU : mapType;
						Point p = calibrateService.calibrateOffSet(attachment.getLon(), attachment.getLat(), mapType);
						attachment.setLonc(Double.parseDouble(df.format(p.getX())));
						attachment.setLatc(Double.parseDouble(df.format(p.getY())));
					}
					orderLog.setAttachments(byAttachBatchId);
					if(byAttachBatchId.isEmpty()){
						//如果附件为空则设置附件状态为已删除
						orderLog.setAttachmentStatus(1);
						orderLog.setResponse(String.valueOf(JacksonUtils.getJson(orderLog.getResponse()).get("pictureName")));
					}
					if(!byAttachBatchId.isEmpty()){
						orderLog.setResponse(byAttachBatchId.get(0).getPictureName());
					}
				}
			}
		}
		return JsonResponseUtil.succ(orderLogs, 1,params.getPageIndex(), params.getPageSize());
	}

	@ApiOperation(value = "模糊查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "queryStr", value = "查询字符串(imei、设备名称、车牌号模糊查询)", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "pageIndex", value = "页码", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageSize", value = "每页数量", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@GetMapping("/queryPage")
	public JsonResult<List<OrderLogDto>> queryPage(@RequestParam(value = "queryStr", required = false) String queryStr,
												   @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
												   @RequestParam(value = "pageSize", required = false) Integer pageSize) {
		TokenUser tokenUser = getTokenUser();

		if (pageIndex == null) {
			pageIndex = 1;
		}
		if (pageSize == null) {
			pageSize = 20;
		}

		IPage<OrderLogDto> resPage = orderLogService.queryPage(tokenUser, queryStr, pageSize, pageIndex);
		return JsonResponseUtil.succ(resPage.getRecords(), Math.toIntExact(resPage.getTotal()));
	}
	/**根据车辆id和指令名称查询最新一条*/
	@ApiOperation(value = "根据车辆id和指令名称查询最新一条记录", notes = "根据车辆id和指令名称查询最新一条记录")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "orderValue", value = "指令名称", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class),
			@ApiImplicitParam(name = "carId", value = "车辆id", required = true, dataType = "Long", paramType = "query", dataTypeClass = Long.class)
	})
	@RequestMapping(value = "/getLastLog", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<OrderLogDto> getLastLog(String orderValue,Long carId) {
		TokenUser user = getTokenUser();

		Assert.hasLength(orderValue, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

		List<String> orderValueList = JSONObject.parseArray(orderValue, String.class);
		for (String value : orderValueList) {
			Assert.hasLength(value, DetailedErrorType.PARAM_IS_NULL);
		}

		OrderLogDto log = orderLogService.getLastLog(carId, orderValueList);
		return JsonResponseUtil.succ(log);
	}

	@ApiOperation("更新删除转台")
	@ApiImplicitParam(name = "serNO", value = "流水号", dataType = "String", dataTypeClass = String.class)
	@OperationLog( module = BusinessType.REMOTE_CONTROL, action = OperationType.DELETE)
	@DeleteMapping("/delete")
	public JsonResult updateDeleteFlag(@RequestParam String serNO) {
		orderLogService.updateDeleteFlag(serNO);
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "更新日志")
	@RequestMapping(value = "/updateLog", method = {RequestMethod.GET,RequestMethod.POST})
	public JsonResult updateLog(){
		orderLogService.updateState("serNo321",1);
		return JsonResponseUtil.succ();
	}


	@Override
	@PostMapping("/queryByUserPage")
	public JsonResult<List<RemoteOrderLogResDto>> queryByUserPage(@RequestBody RemoteOrderLogReqDto reqDto) {
		TokenUser user = getTokenUser();
		Integer count = orderLogService.queryByUserPageCount(reqDto.getUserType(), reqDto.getUserId(), reqDto.getOrderTypes());
		List<RemoteOrderLogResDto> orderLogResDtoList = new ArrayList<>();
		if (count > 0) {
			List<OrderLogDto> orderLogDtoList = orderLogService.queryByUserPage(reqDto.getUserType(), reqDto.getUserId(), reqDto.getOrderTypes(), reqDto.getRowCount(), reqDto.getPageNO());
			// 翻译常用指令内容
			if (orderLogDtoList.size() > 0) {
				remoteControlMsg.getRemoteMsg(user.getLang(), orderLogDtoList);
				orderLogResDtoList = BeanUtil.copyToList(orderLogDtoList, RemoteOrderLogResDto.class);
			}
		}
		JsonResult<List<RemoteOrderLogResDto>> result = JsonResponseUtil.succ(orderLogResDtoList);
		result.setTotal(count);
		result.setPageIndex(reqDto.getPageNO());
		result.setPageSize(reqDto.getRowCount());
		return result;
	}

	@Override
	@PostMapping("/getTop1ByType")
	public JsonResult<RemoteOrderLogResDto> getTop1ByType(@RequestBody RemoteOrderLogReqDto reqDto) {
		OrderLogDto top1ByType = orderLogService.getTop1ByType(reqDto.getUserType(), reqDto.getUserId(), reqDto.getOrderTypes());
		return JsonResponseUtil.succ(BeanUtil.copyToEntity(top1ByType, RemoteOrderLogResDto.class));
	}

	@Override
	@GetMapping("/getBySerNO")
	public JsonResult<RemoteOrderLogResDto> getBySerNO(String serNo) {
		return JsonResponseUtil.succ(BeanUtil.copyToEntity(orderLogService.getBySerNO(serNo), RemoteOrderLogResDto.class));
	}

	@Override
	@PostMapping("/insertOnlineByRemote")
	public JsonResult<Void> insertOnlineByRemote(@RequestBody RemoteVoiceControlReqDto remoteVoiceControlReqDto) {
		orderLogService.insertOnlineByRemote(BeanUtil.copyToEntity(remoteVoiceControlReqDto, VoiceControlDto.class));
		return JsonResponseUtil.succ();
	}

	@Override
	@PostMapping(value = "/getVoiceLastLog")
	public JsonResult<RemoteOrderLogResDto> getVoiceLastLog(@RequestParam("carId") Long carId, @RequestParam("state") Integer state) {
		OrderLogDto voiceLastLog = orderLogService.getVoiceLastLog(carId, state);
		return JsonResponseUtil.succ(BeanUtil.copyToEntity(voiceLastLog, RemoteOrderLogResDto.class));
	}

	@Override
	@PostMapping("/updateAttachmentBatchId")
	public JsonResult<Void> updateAttachmentBatchId(@RequestBody RemoteAttachmentReqDto remoteAttachmentReqDto) {
		orderLogService.updateAttachmentBatchId(remoteAttachmentReqDto);
		return JsonResponseUtil.succ();
	}

	@Override
	@PostMapping("/getOpenApiList")
	public JsonResult<List<RemoteOrderLogDto>> getOpenApiList(@RequestBody RemoteOrderLogReq params) {
		JsonResult<List<OrderLogDto>> list = this.getList(cn.hutool.core.bean.BeanUtil.copyProperties(params, OrderLogReq.class));
		return JsonResponseUtil.succ(BeanUtil.copyToList(list.getData(), RemoteOrderLogDto.class), list.getTotal(), list.getPageIndex(), list.getPageSize());
	}

}
