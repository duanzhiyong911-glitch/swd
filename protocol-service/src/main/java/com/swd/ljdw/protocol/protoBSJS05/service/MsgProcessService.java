package com.swd.ljdw.protocol.protoBSJS05.service;

import com.swd.ljdw.protocol.protoBSJS05.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS05.entity.request.LocationMsg;

public interface MsgProcessService {

	void processPackageData(PackageData pkg);

	void processLocationMsg(LocationMsg locationMsg) throws Exception;
	
	void processSyncTimeMsg(LocationMsg msg) throws Exception;

	//指令回复
	void processCmdReplyMsg(LocationMsg msg) throws Exception;

}
