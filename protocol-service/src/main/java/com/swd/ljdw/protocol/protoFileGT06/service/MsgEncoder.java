package com.swd.ljdw.protocol.protoFileGT06.service;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoFileGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

@Component("msgEncoderFileGT06")
public class MsgEncoder {

    /**
     * 通用应答
     */
    public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
        //消息头
        byte[] msgHeader = generateMsgHeader(5, pkg.getMsgHeader().getMsgId(), pkg.getMsgHeader().getFlowId());
        byte[] headerAndBody = msgHeader;
        //校验码
        int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
        return doEncode78(headerAndBody, checkSum);
    }

    /**
     * 录音回复
     */
    public byte[] encodeVoiceControlMsg(PackageData pkg) throws Exception {
        byte[] headerAndBody = BitOperator.concatAll(
                BitOperator.integerTo2Bytes(6),
                BitOperator.integerTo1Bytes(PackageConstant.CMD_VOICE_UPLOAD_EX),
                BitOperator.integerTo1Bytes(0),
                BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId())
        );
        int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
        return doEncode79(headerAndBody, checkSum);
    }

    /**录音回复*/
    public byte[] encodeVoiceControlMsg8F(PackageData pkg) throws Exception{
        byte[] headerAndbody = BitOperator.concatAll(
                BitOperator.integerTo2Bytes(5),
                BitOperator.integerTo1Bytes(PackageConstant.CMD_VOICE_UPLOAD_EX),
                BitOperator.integerTo1Bytes(0),
                BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId())
        );
        int checkSum = BitOperator.getChecksumCRC16(headerAndbody, 0, headerAndbody.length-1);
        return doEncode79(headerAndbody, checkSum);
    }
    public static byte[] doEncode79(byte[] headerAndBody, int checkSum) throws Exception {
        return doEncode(PackageConstant.START_CODE_EX, headerAndBody, checkSum);
    }

    public static byte[] doEncode78(byte[] headerAndBody, int checkSum) throws Exception {
        return doEncode(PackageConstant.START_CODE, headerAndBody, checkSum);
    }

    private static byte[] doEncode(byte[] startCode, byte[] headerAndBody, int checkSum) throws Exception {
        byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
                startCode,
                headerAndBody,
                BitOperator.integerTo2Bytes(checkSum),
                PackageConstant.END_CODE
        ));
        return noEscapedBytes;
    }

    public static byte[] generateMsgHeader(int len, int msgId, Integer flowId) throws Exception {
        ByteArrayOutputStream baos = null;
        try {
            baos = new ByteArrayOutputStream();
            //1.包长度
            baos.write(BitOperator.integerTo1Bytes(len));
            //2.消息id
            baos.write(BitOperator.integerTo1Bytes(msgId));
            if (null != flowId) {
                //3.消息流水号
                baos.write(BitOperator.integerTo2Bytes(flowId));
            }
            return baos.toByteArray();
        } finally {
            if (baos != null) {
                baos.close();
            }
        }
    }

    /**指令下发*/
    public byte[] encodeTerControlMsg(TerControl terControl, int flowId) throws Exception{
        byte[] control = terControl.getControlName().getBytes(PacketShare.STRING_ASCII);
        byte[] msgBody = BitOperator.concatAll(Arrays.asList(
                BitOperator.integerTo1Bytes(4+control.length),//指令长度
                BitOperator.integerTo4Bytes(flowId),//服务标志位
                control));//指令文本
        //消息头
        byte[] msgHeader = generateMsgHeader(msgBody.length+5, com.swd.ljdw.protocol.protoGT06.common.PackageConstant.CMD_ORDER,null);
        //流水号默认为0
        int outFlowId = 0;
        byte[] headerAndBody = BitOperator.concatAll(msgHeader,msgBody,BitOperator.integerTo2Bytes(outFlowId));

        int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
        return doEncode78(headerAndBody,checkSum);
    }
}
