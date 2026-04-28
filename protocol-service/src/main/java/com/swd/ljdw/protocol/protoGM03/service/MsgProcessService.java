package com.swd.ljdw.protocol.protoGM03.service;

import com.swd.ljdw.protocol.protoGM03.entity.PackageData;
import com.swd.ljdw.protocol.protoGM03.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.TerminalReplyMsg;

public interface MsgProcessService {

	void processPackageData(PackageData pkg);

	void processIccidMsg(PackageData pkg) throws Exception;

	void processSyncTimeMsg(PackageData pkg) throws Exception;

	void processLoginMsg(LoginMsg msg) throws Exception;

	void processLocationMsg(LocationMsg locationMsg) throws Exception;

	void processAlarmMsg(LocationMsg msg) throws Exception;

	void processStatusMsg(LocationMsg msg) throws Exception;

	void processHeartBeatMsg(StatusMsg msg) throws Exception;

	//指令回复
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
	
}
