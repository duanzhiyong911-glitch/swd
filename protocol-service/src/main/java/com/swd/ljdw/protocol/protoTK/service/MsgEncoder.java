package com.swd.ljdw.protocol.protoTK.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;


@Slf4j
@Component("msgEncoderTK")
public class MsgEncoder {
	
	public byte[] encodeServerCommonRespMsg(String pkgMsg) throws Exception {
		return pkgMsg.getBytes(PacketShare.STRING_UTF8);
	}
	
	
	public byte[] encodeTerControlMsg(TerControl terControl) throws Exception {
		//**,imei:359586018966098,102
		String msg = "**,imei:"+terControl.getImei()+","+terControl.getControlName()+",";
		log.debug("发送指令内容={}", msg);
		return msg.getBytes(PacketShare.STRING_UTF8);// 指令文本
	}
	
}
