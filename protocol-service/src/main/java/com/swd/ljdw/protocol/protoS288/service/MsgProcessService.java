/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.service;


import com.swd.ljdw.protocol.protoS288.entity.PackageData;
import com.swd.ljdw.protocol.protoS288.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoS288.entity.request.TerminalReplyMsg;

/**
 *  @author gsb
 *
 * @date 2020年4月17日  
 */
public interface MsgProcessService {
	
	void processPackageData(PackageData pkg);
	/* 处理登录信息 */
	void processLocationMsg(LocationMsg msg) throws Exception;
	/* 处理报警信息 */
	void processAlarmMsg(LocationMsg msg) throws Exception;
	/**处理点名信息*/
//	void processDmMsg(LocationMsg msg) throws Exception;
	/* 处理心跳包信息 */
	void processStatusMsg(LocationMsg msg) throws Exception;
	/* 终端设置查询返回-7d */
    void processOrder_RSP(TerminalReplyMsg msg) throws Exception;
  //指令回复
  	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;

	void processFailedReplyMsg(TerminalReplyMsg msg) throws Exception;
	
}
