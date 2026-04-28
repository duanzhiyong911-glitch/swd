package com.swd.ljdw.protocol.protoLK.service;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoLK.common.PacketConstant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("msgEncoderLK")
public class MsgEncoder {

    public byte[] encodeServerCommonRespMsg(String pkgMsg) throws Exception {
        return pkgMsg.getBytes(PacketShare.STRING_ASCII);
    }


    public byte[] encodeTerControlMsg(TerControl terControl) throws Exception {
        //*HQ,4209556607,S20,095517,1,0#
        String msg = "*HQ," + PacketConstant.removeImeiPrefix(terControl.getImei()) + "," + terControl.getControlName() + "#";
        log.debug("发送指令内容={}", msg);
        return msg.getBytes(PacketShare.STRING_ASCII);// 指令文本
    }
}
