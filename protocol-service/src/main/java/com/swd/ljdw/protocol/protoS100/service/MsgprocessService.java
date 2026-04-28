/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.service;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;
import com.swd.ljdw.protocol.protoS100.entity.request.AgpsMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.ParamMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.TerminalReplyMsg;

/**
 *  @author gsb
 *
 * @date 2020年5月13日  
 */
public interface MsgprocessService  {
	

	void processPacketData(PackageData pkg);
	
	void processLoginData(LoginMsg msg) throws Exception;
	
	void processLoactionData(LocationMsg msg) throws Exception;
	
	void processAlarmData(LocationMsg msg) throws Exception;
	
	void processHeartBeatData(StatusMsg msg) throws Exception;
	
	void processLoaction_EXData(LocationMsg msg) throws Exception;
	
    void processAhpsMsgData(AgpsMsg msg) throws Exception;
	
    void processConcisePosData(LocationMsg msg) throws Exception;
    
    void processQueryParamData(ParamMsg msg) throws Exception;
    
    void processSetParamData(ParamMsg msg) throws Exception;
    
    void processControlRspData(TerminalReplyMsg msg) throws Exception;
}
