/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.service;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;
import com.swd.ljdw.protocol.protoKKS.entity.request.IpMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.TerminalReplyMsg;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
public interface MsgProcessService {
	
	/**处理包*/
	void processPackageData(PackageData pkg);
	/* 处理状态数据包 */
	void processHeartBeatMsg(StatusMsg msg) throws Exception;
	/**处理指令回复*/
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
	//定位数据
	void processLocationMgs(LocationMsg msg) throws Exception;

	/**
	 * 处理ip请求
	 * @param ipMsg ip信息
	 */
	void processIpMsg(IpMsg ipMsg) throws Exception;

}
