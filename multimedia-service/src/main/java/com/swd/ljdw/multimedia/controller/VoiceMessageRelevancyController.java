package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.api.feign.multimedia.RemoteVoiceMessageRelevancyService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.service.VoiceMessageRelevancyService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 语音
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "录音消息")
@RestController
@RequestMapping(RemoteVoiceMessageRelevancyService.PATH)
@Slf4j
public class VoiceMessageRelevancyController extends AbstractController implements RemoteVoiceMessageRelevancyService {

	@Autowired
	private VoiceMessageRelevancyService voiceMessageRelevancyService;


	@Override
	@PostMapping(value = "/findByImei")
	public JsonResult<RemoteVoiceMessageRelevancyDto> findByImei(RemoteVoiceMessageRelevancyDto remoteVoiceMessageRelevancyDto) {

		RemoteVoiceMessageRelevancyDto voiceMessageRelevancyDto = voiceMessageRelevancyService.findByImei(remoteVoiceMessageRelevancyDto);
		return JsonResponseUtil.succ(voiceMessageRelevancyDto);
	}

	@Override
	@PostMapping(value = "/insertVoiceMessageRelevancy")
	public JsonResult<RemoteVoiceMessageRelevancyDto> insertVoiceMessageRelevancy(RemoteVoiceMessageRelevancyDto remoteVoiceMessageRelevancyDto) {
		voiceMessageRelevancyService.insertVoiceMessageRelevancy(remoteVoiceMessageRelevancyDto);
		return JsonResponseUtil.succ();
	}
}