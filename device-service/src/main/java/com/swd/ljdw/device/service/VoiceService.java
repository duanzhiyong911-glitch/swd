package com.swd.ljdw.device.service;

import java.util.List;

/**
 * 语音service
 * @author Leon
 * 2018年5月23日 上午10:51:52
 */
public interface VoiceService {  

	/**
	 * 根据 imei删除 录音
	 * @param imei
	 */
    void delByImei(String imei);

	void delByImeis(List<String> imeis);

}