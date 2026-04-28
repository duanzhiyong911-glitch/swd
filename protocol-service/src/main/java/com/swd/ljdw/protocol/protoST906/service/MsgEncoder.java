package com.swd.ljdw.protocol.protoST906.service;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoST906.common.PacketConstant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("msgEncoderST906")
public class MsgEncoder {

    public byte[] encodeServerCommonRespMsg(String pkgMsg) throws Exception {
        return pkgMsg.getBytes(PacketShare.STRING_ASCII);
    }


    public byte[] encodeTerControlMsg(TerControl terControl) throws Exception {
        //*HQ,4209556607,S20,095517,1,0#

        //*TH,2020916012,V4,S20,ERROR,130305,050316,A,2212.8745,N,11346.6574,E,14.28,028, 220902,FFFFFBFF#
        // TODO 获取指令白话文，然后进行编码处理
        String msg = "*HQ," + PacketConstant.removeImeiPrefix(terControl.getImei()) + "," + terControl.getControlName() + "#";
        log.debug("发送指令内容={}", msg);
        return msg.getBytes(PacketShare.STRING_ASCII);// 指令文本
    }
}
