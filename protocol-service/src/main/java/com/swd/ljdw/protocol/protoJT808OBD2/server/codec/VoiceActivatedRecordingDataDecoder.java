package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoJT794.entity.request.VoiceMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VoiceActivatedRecordingData;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VoiceActivatedRecordingDataDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[声控录音数据（上行）],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        ByteBuf msgBody = PacketUtil.getMsgBody(in);

        byte[] packageTotalBytes = ByteBufUtil.getBytes(msgBody, 0, 1);
        byte[] packageSerialNumBytes = ByteBufUtil.getBytes(msgBody, 1, 1);
        byte[] voiceIdBytes = ByteBufUtil.getBytes(msgBody, 2, 4);

        //总包数
        int packageTotal = BitOperator.byteToInteger(packageTotalBytes);
        //包序号
        int packageSerialNum = BitOperator.byteToInteger(packageSerialNumBytes);
        //录音编号
        int voiceId = BitOperator.byteToInteger(voiceIdBytes);
        //录音文件数据
        byte[] byteRangeBytes = ByteBufUtil.getBytes(in, 19, in.readableBytes() - 21);

        VoiceActivatedRecordingData voiceActivatedRecordingData = new VoiceActivatedRecordingData();
        voiceActivatedRecordingData.setPackNum(packageTotal);
        voiceActivatedRecordingData.setSerialNumber(packageSerialNum);
        voiceActivatedRecordingData.setRecordingNumber(voiceId);
        voiceActivatedRecordingData.setRecordingData(byteRangeBytes);
        voiceActivatedRecordingData.setImei(imei);

        out.add(voiceActivatedRecordingData);
        in.skipBytes(in.readableBytes());
    }
}
