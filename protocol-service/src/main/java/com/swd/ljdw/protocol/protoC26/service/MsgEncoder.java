package com.swd.ljdw.protocol.protoC26.service;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoC26.common.PacketConstant;
import com.swd.ljdw.protocol.protoC26.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

@Component("msgEncoderC26")
public class MsgEncoder {
    /**
     * 通用应答
     */
    public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
        //消息头
        byte[] msgHeader = generateMsgHeader(2, pkg.getMsgHeader().getMsgId(), pkg.getMsgHeader().getFlowId());
        byte[] headerAndBody = msgHeader;
        return doEncode(PacketConstant.START_CODE, headerAndBody);
    }

    private static byte[] doEncode(byte[] startCode, byte[] headerAndBody) throws Exception {
        byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
                startCode,
                headerAndBody
        ));
        return noEscapedBytes;
    }

    public static byte[] generateMsgHeader(int len, int msgId, Integer flowId) throws Exception {
        ByteArrayOutputStream baos = null;
        try {
            baos = new ByteArrayOutputStream();
            //1.消息id
            baos.write(BitOperator.integerTo1Bytes(msgId));
            //2.包长度
            baos.write(BitOperator.integerTo2Bytes(len));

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

    /**
     * 指令下发
     */
    public byte[] encodeTerControlMsg(TerControl terControl, int flowId) throws Exception {
        byte[] control = terControl.getControlName().getBytes(PacketShare.STRING_ASCII);
        byte[] msgBody = BitOperator.concatAll(Arrays.asList(
                BitOperator.integerTo1Bytes(PacketConstant.INFORMATION_MARK),//Information mark
                BitOperator.integerTo4Bytes(flowId),//服务标志位
                control));//指令文本
        //消息头
        byte[] msgHeader = generateMsgHeader(msgBody.length + 2, PacketConstant.CMD_ORDER, PacketConstant.CMD_FLOW_ID);

        byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);

        return doEncode(PacketConstant.START_CODE, headerAndBody);
    }
}
