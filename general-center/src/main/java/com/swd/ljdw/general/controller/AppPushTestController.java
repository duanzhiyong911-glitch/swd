package com.swd.ljdw.general.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushVO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushVO;
import com.swd.ljdw.general.service.AppPushTestService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @description: app消息终端推送测试接口
 * @author: yanliang
 * @create: 2026-01-09 15:10
 **/
@Api (tags = "app消息终端推送测试接口")
@RestController
@Slf4j
@RequestMapping ("/appPushTest")
public class AppPushTestController {


	@Resource
	private AppPushTestService appPushTestService;

	/**
	 * fcm推送发送接口
	 *
	 * @param fcMPushDTO
	 * @return
	 */
	@PostMapping (value = "/sendFcmMsg")
	public String sendTest(@RequestBody FCMPushDTO fcMPushDTO) {
		if (fcMPushDTO.getPushTypeId().equals(PushTypeEnum.FCM_ANDROID.getId())) {
			FCMPushVO fcmPushVO = appPushTestService.pushAndroidFcmMessage(fcMPushDTO);
			log.info("安卓发送结果：{}", JSON.toJSONString(fcmPushVO));
		}
		return "成功";
	}

	/**
	 * ios推送发送接口
	 *
	 * @param iosPushDTO
	 * @return
	 */
	@PostMapping(value = "/sendIosMsg")
	public String sendTest(@RequestBody IOSPushDTO iosPushDTO) {
		if (iosPushDTO.getPushTypeId().equals(PushTypeEnum.APNS_IOS.getId())) {
			log.info("iosPushDTO:{}", JSON.toJSONString(iosPushDTO));
			IOSPushVO iosPushVO = appPushTestService.pushIosMessage(iosPushDTO);
			log.info("Ios发送结果：{}", JSON.toJSONString(iosPushVO));
		}
		return "成功";
	}




}
