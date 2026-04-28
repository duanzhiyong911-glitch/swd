package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.multimedia.RemoteVoiceService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceDto;
import com.swd.ljdw.device.service.VoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("voiceService")  
public class VoiceServiceImpl implements VoiceService {

	@Autowired
	private RemoteVoiceService remoteVoiceService;

	@Override
	public void delByImei(String imei) {
		RemoteVoiceDto dto = new RemoteVoiceDto();
		dto.setImei(imei);
		remoteVoiceService.delByImei(dto);
	}

	@Override
	public void delByImeis(List<String> imeis) {
		RemoteVoiceDto dto = new RemoteVoiceDto();
		dto.setImeis(imeis);
		remoteVoiceService.delByImei(dto);
	}
}