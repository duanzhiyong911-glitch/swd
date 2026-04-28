package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11VoiceMsg;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11VoiceDecoder extends MessageToMessageDecoder<PackageData> {
    @Override
    protected void decode(ChannelHandlerContext ctx, PackageData msg, List<Object> out) throws Exception {
        String imei = PacketUtil.deviceIdToImei(msg.getMsgHeader().getDeviceId());
        log.info(">>>>>>>[录音包],imei={}", imei);
        // 获取消息体内容
        byte[] originalBytes = msg.getMsgBodyBytes();
        // 文件总长度
        byte[] totalFileLengthBytes = BitOperator.getByteRange(originalBytes, 0, 4);
        int totalFileLength = BitOperator.byteToInteger(totalFileLengthBytes);
        // 总包数
        byte[] totalPacketBytes = BitOperator.getByteRange(originalBytes, 4, 1);
        int totalPackets = Integer.parseInt(HexStringUtils.toHexString(totalPacketBytes), 10);
        // 包序列
        byte[] packetSequenceBytes = BitOperator.getByteRange(originalBytes, 5, 1);
        int packetSequence = Integer.parseInt(HexStringUtils.toHexString(packetSequenceBytes), 10);
        // 当前录音长度
        byte[] curContentLengthBytes = BitOperator.getByteRange(originalBytes, 6, 2);
        int type = getLastBit(curContentLengthBytes);
        // 最高位 bit15=0表示普通录音 1表示声控录音
        int curContentLength = BitOperator.byteToInteger(curContentLengthBytes);
        byte[] voiceContentBytes = BitOperator.getByteRange(originalBytes, 8, curContentLength);
        // 转义
        byte[] voiceContent = PacketUtil.transcode(voiceContentBytes);

        Hc11VoiceMsg voice = Hc11VoiceMsg.builder()
                .imei(imei)
                .voiceContent(voiceContent)
                .totalFileLength(totalFileLength)
                .totalPackages(totalPackets)
                .curContentLength(curContentLength)
                .packetSequence(packetSequence)
                .build();
        if (type == 1) {
            log.info("声控录音:{}", JSON.toJSONString(msg));
        } else {
            log.info("普通录音:{}", JSON.toJSONString(msg));
        }
        out.add(voice);
    }

    /**
     * 获取字节数组中最后一位的位（bit）值
     *
     * @param byteArray 字节数组
     * @return 最后一位的位值，0或1
     */
    public int getLastBit(byte[] byteArray) {
        if (byteArray == null || byteArray.length == 0) {
            throw new IllegalArgumentException("字节数组不能为空");
        }
        // 获取最后一个字节
        byte lastByte = byteArray[byteArray.length - 1];
        // 获取最后一位的位值
        return (lastByte >> 7) & 0x01;
    }
}
