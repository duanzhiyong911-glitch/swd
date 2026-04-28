package com.swd.ljdw.protocol.protoBSJS15.service;

import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.VoiceMsg;

public interface MsgProcessService {

	void processPackageData(PackageData pkg);
	
	void processLoginMsg(LoginMsg msg) throws Exception;

	void processLocationMsg(LocationMsg msg) throws Exception;
	
	void processAlarmMsg(LocationMsg msg) throws Exception;

	void processHeartBeatMsg(StatusMsg msg) throws Exception;

	void processCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception;
	//指令回复
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;

	void processVoiceMsg(VoiceMsg msg) throws Exception;
	
}
