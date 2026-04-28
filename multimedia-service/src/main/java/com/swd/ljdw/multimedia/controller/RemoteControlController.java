package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.feign.multimedia.RemoteVideoRemoteControlService;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlResDto;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoList;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.constant.MachineTypeNameConstant;
import com.swd.ljdw.multimedia.constant.VideoParamNameConstant;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.VoiceStatusVo;
import com.swd.ljdw.multimedia.entity.dto.req.TTSControlReq;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.service.RemoteControlService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.impl.RedisServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.Date;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;


/**
 * 远程控制
 *
 * @author Leon 2017年2月24日 下午5:51:05
 */
@RestController
@RequestMapping(RemoteVideoRemoteControlService.PATH)
@Api(tags = "远程控制")
public class RemoteControlController extends AbstractController implements RemoteVideoRemoteControlService {

	@Autowired
	private RemoteControlService remoteControlService;


	@Autowired
	private CarService carService;
    @Autowired
    private RedisServiceImpl redisService;

	@Autowired
	private RemoteRemoteControlService remoteRemoteControlService;

	/**
	 * 录音指令
	 *
	 * @author: saiuna
	 * @Date: 2020/11/18  16:51
	 */
	@ApiOperation(value = "下发录音指令", notes = "下发录音指令")
	@ApiImplicitParam(name = "remoteControl", value = "remoteControl")
	@OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
	@RequestMapping(value = "/control/voice", method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult<RemoteControlVo> voiceControl(RemoteControl remoteControl) {
		TokenUser tokenUser = getTokenUser();
        Assert.notNull(remoteControl.getVoiceType(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(remoteControl.getCarId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(remoteControl.getParamName(), DetailedErrorType.PARAM_IS_NULL);
		//指令类型 当前分为（0 手动录音， 1: 开启自动录音， 2： 关闭自动录音）
		if (remoteControl.getVoiceType() > 2 || remoteControl.getVoiceType() < 0) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		//07.12特殊处理，特殊的指令名称将更换
		if ("SODALM,ON,0,3,2,%@#".equals(remoteControl.getParamName())) {
			remoteControl.setParamName("SODALM,ON,0,3,2,30#");
		}
		//体验用户判断 todo
		//userService.demoCheck(user);
		//设置发送指令用户信息
		remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
		remoteControl.setFkId(tokenUser.getUserId());
		remoteControl.setLang(tokenUser.getLang());
		//3 录音指令
		remoteControl.setControlType(3);
		return remoteControlService.voiceControl(tokenUser, remoteControl);
	}


	/**
	 * 获取录音状态
	 * @param carId carId
	 */
	@ApiOperation("获取录音状态")
	@ApiImplicitParam(name = "carId", value = "设备id", required = true)
	@GetMapping("/voice/getVoiceStatus")
	public JsonResult<VoiceStatusVo> getVoiceStatus(@ApiParam(value = "设备id", required = true) @RequestParam Long carId) {
		TokenUser user = getTokenUser();
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		VoiceStatusVo voiceStatusVo = remoteControlService.getVoiceStatus(carId, null, 2);
		return JsonResponseUtil.succ(voiceStatusVo);
	}




	@ApiOperation("文本指令控制接口")
	@PostMapping("/controlRes")
	@FunctionVersionCheck(functionId = 1022L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
	public JsonResult<RemoteControlVo> controls(@RequestBody RemoteControl remoteControl) {
		RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
		BeanUtils.copyProperties(remoteControl,remoteRemoteControlReqDto);
		TokenUser user = getTokenUser();
		remoteRemoteControlReqDto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		remoteRemoteControlReqDto.setFkId(user.getUserId());
		timeShapeAdaptive(remoteRemoteControlReqDto);
		RemoteRemoteControlResDto remoteRemoteControlResDto = carService.remoteControl(remoteRemoteControlReqDto);
		if (remoteRemoteControlResDto == null){
			return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		RemoteControlVo remoteControlVo = new RemoteControlVo();
		BeanUtils.copyProperties(remoteRemoteControlResDto,remoteControlVo);
		// 体验账号设备默认在线
		if (UserUtils.isExperienceAccount(user.getRoleId())) {
			CarDto carDto =carService.getCarDtoByCarId(remoteControl.getCarId());
			redisService.add(RedisConstant.REDIS_EXPERIENCE_SERIAL_NUMBER + remoteRemoteControlResDto.getSerNO(), JSONUtil.toJsonStr(carDto), RedisConstant.REDIS_EXPIRE_24_HOURS);
			remoteControlVo.setOnline(true);
		}
		return JsonResponseUtil.succ(remoteControlVo);
	}

	@ApiOperation("获取指令控制结果")
	@PostMapping("/getRes")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token", required = true),
			@ApiImplicitParam(name = "serNO", value = "指令序列号", required = true),
			@ApiImplicitParam(name = "controlType", value = "控制类型", required = true),
	})
	public JsonResult<RemoteControl> getRes(@RequestHeader("token") String token, String serNO, Integer controlType) {
		RemoteRemoteControlReqDto res = carService.getRes(serNO, controlType);
		RemoteControl remoteControl = new RemoteControl();
		BeanUtil.copyProperties(res,remoteControl);
		return JsonResponseUtil.succ(remoteControl);
	}

	@ApiOperation("获取音视频资源列表结果接口")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "serNO", value = "指令序列号", required = true),
			@ApiImplicitParam(name = "startTime", value = "开始时间 格式：yyyy-MM-dd HH:mm:ss", required = true),
			@ApiImplicitParam(name = "endTime", value = "结束时间 格式：yyyy-MM-dd HH:mm:ss", required = true),
	})
	@PostMapping("/getVideoListRes")
	public JsonResult<VideoList> getVideoListRes(@RequestParam("serNO") String serNO,
												 @RequestParam("startTime") String startTime,
												 @RequestParam("endTime") String endTime,
												 Integer timeZoneSecond) {
		TokenUser tokenUser = getTokenUser();
		// 体验账号直接跳过
		if (UserUtils.isExperienceAccount(tokenUser.getRoleId())) {
			return JsonResponseUtil.succ(remoteControlService.createExperienceVideoList(serNO, startTime, endTime));
		}
		Integer userTimeZone = Optional.ofNullable(tokenUser.getTimeZone()).orElse(28800);
		timeZoneSecond = Optional.ofNullable(timeZoneSecond).orElse(userTimeZone);
		return JsonResponseUtil.succ(remoteControlService.getVideoListRes(serNO, startTime, endTime, timeZoneSecond));
	}

	/**
	 * 终端读播
	 */
	@ApiOperation("终端读播")
	@PostMapping("/terminalTextAudio")
	public JsonResult<RemoteControlVo> terminalTextAudio(@RequestBody @NotNull TTSControlReq ttsControlReq) {
		CarDto car = carService.getCarDtoByCarId(ttsControlReq.getCarId());
		if (!MachineTypeNameConstant.TERMINAL_READ_AND_BROADCAST_DEVICES.contains(car.getMachineType())) {
			return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_IS_NOT_SUPPORT_TERMINAL_READ_AND_BROADCAST);
		}
		// 封装指令
		TokenUser user = getTokenUser();
		RemoteRemoteControlReqDto remoteControlReq = new RemoteRemoteControlReqDto();
		remoteControlReq.setCarId(ttsControlReq.getCarId());
		remoteControlReq.setControlType(1);
		remoteControlReq.setParamName(VideoParamNameConstant.INSTRUCTIONS_VIDEO_TTS + ttsControlReq.getContent());
		HashMap<String, String> parameterMap = new HashMap<>();
		parameterMap.put("X", ttsControlReq.getContent());
		remoteControlReq.setParamKv(JSON.toJSONString(parameterMap));
		remoteControlReq.setFkId(user.getUserId());
		remoteControlReq.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		return JsonResponseUtil.succ(remoteRemoteControlService.control(remoteControlReq).getData());
	}

	@Override
	public JsonResult<RemoteVideoList> getVideoListResApi(@RequestParam("serNO") String serNO,
														  @RequestParam("startTime") String startTime,
														  @RequestParam("endTime") String endTime,
														  Integer timeZoneSecond) {
		TokenUser tokenUser = getTokenUser();
		Integer userTimeZone = Optional.ofNullable(tokenUser.getTimeZone()).orElse(28800);
		timeZoneSecond = Optional.ofNullable(timeZoneSecond).orElse(userTimeZone);
		VideoList videoListRes = remoteControlService.getVideoListRes(serNO, startTime, endTime, timeZoneSecond);
		return JsonResponseUtil.succ(BeanUtil.copyProperties(videoListRes, RemoteVideoList.class));
	}

	private void timeShapeAdaptive(RemoteRemoteControlReqDto remoteRemoteControlReqDto) {
		CarDto carDto = carService.getCarDtoByCarId(remoteRemoteControlReqDto.getCarId());
		if (Objects.isNull(carDto)) {
			return;
		}
		if (!MachineTypeID.adaptiveDevices.contains(carDto.getMachineType())) {
			return;
		}
		// 前端传UTC0，后端接收会+8，当设备时区是当地时区时，需要先-8得到utc0，再根据设备时区将utc0转成设备当地的一天
		String timeZone = redisService.get(RedisConstant.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_TIMEZONE);
		if (StringUtils.isBlank(timeZone)) {
			return;
		}
		int timeZoneSecond = getTimeZoneSecond(timeZone);
		remoteRemoteControlReqDto.setStartTime(convertDate(timeZoneSecond, remoteRemoteControlReqDto.getStartTime()));
		remoteRemoteControlReqDto.setEndTime(convertDate(timeZoneSecond, remoteRemoteControlReqDto.getEndTime()));
	}

	private Date convertDate(int timeZoneSecond, Date date) {
		String utc0 = DateTimeUtil.convertLocalTimeToUTC0(DateTimeUtil.dateTimeToString(date), DateTimeUtil.UTC8_TIME_ZONE_SECOND);
		String localTime = DateTimeUtil.convertUtc0ToLocalTime(utc0, timeZoneSecond);
		return DateTimeUtil.parseDate(localTime, DateTimeUtil.GENERAL_FORMAT);
	}

	private int getTimeZoneSecond(String timeZone) {
		ZoneId of = ZoneId.of(timeZone);
		ZoneRules rules = of.getRules();
		ZoneOffset offset = rules.getOffset(Instant.now());
		return offset.getTotalSeconds();
	}

}