package com.swd.ljdw.protocol.protoJT794To8687.service;

import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.AuthenticationMsg;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoJT794.entity.request.RegisterMsg;
import com.swd.ljdw.protocol.protoJT794.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoJT794.entity.request.VoiceMsg;
import io.netty.channel.ChannelHandlerContext;

public interface MsgProcessService {

	void processPackageData(ChannelHandlerContext ctx, PackageData pkg);
	void processRegisterMsg(RegisterMsg msg) throws Exception;
	
	void processAuthMsg(AuthenticationMsg msg) throws Exception;
	
	void processHeartBeatMsg(PackageData pkg) throws Exception;
	
	void processLogoutMsg(PackageData pkg) throws Exception;
	
	void processLocationMsg(ChannelHandlerContext ctx, LocationMsg msg) throws Exception;
	
	void processVoiceMsg(VoiceMsg msg) throws Exception;
	
	//指令处理
	void processCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception;
	
	void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;

	void processCmdReplyMsg_01(TerminalReplyMsg msg) throws Exception;

	void processCmdReplyMsg_6006(TerminalReplyMsg msg) throws Exception;
}
