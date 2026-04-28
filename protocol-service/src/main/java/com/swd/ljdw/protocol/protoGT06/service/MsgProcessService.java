/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.service;

import com.swd.ljdw.protocol.protoGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoGT06.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.VoiceMsg;

/**
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
public interface MsgProcessService {
	/**处理包*/
	void processPackageData(PackageData pkg);
	/**处理登录信息*/
	void  processLoginMsg(LoginMsg msg) throws Exception;
	/**处理登录信息*/
	void processLocationMsg(LocationMsg msg) throws Exception;
	/**处理报警信息*/
	void processAlarmMsg(LocationMsg msg) throws Exception;
	/**处理心跳信息*/
	void processHeartBeatMsg(StatusMsg msg) throws Exception;
	/**
	 * 处理心跳信息，0xA3心跳，回复0x13
	 */
	void processHeartBeatMsg_EX_A3_13(StatusMsg msg) throws Exception;
	/**处理录音信息*/
	void processVoiceMsg(VoiceMsg msg) throws Exception;
	//指令回复
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
	//指令回复 79
	void processCmdReplyMsg_EX(TerminalReplyMsg msg) throws Exception;
	//终端信息0x94 0x0A：ICCID上报, 0x0B：录音包信息, 0xAA：CANBUS数据
	void processTerInfoExtMsg(PackageData pkg) throws Exception;
	//校时回复
	void processSyncTimeMsg(PackageData pkg) throws Exception;
	//处理上下班打卡信息
	void processPunchAlarmMsg(StatusMsg msg)throws Exception;
	/**处理报警信息*/
	void processAlarmMsg(StatusMsg msg) throws Exception;
}
