package com.swd.ljdw.protocol.protoTK.service;

import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoTK.entity.PackageData;
import com.swd.ljdw.protocol.protoTK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.TerminalReplyMsg;

public interface MsgProcessService {

	void processPackageData(PackageData pkg);
	
	void processLoginMsg(LoginMsg msg) throws Exception;

	void processLocationMsg(LocationMsg msg) throws Exception;
	
	void processHeartBeatMsg(PackageData pkg) throws Exception;

	void processCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception;
	//指令回复
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;

}
