package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VoiceActivatedRecordingNumber;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VoiceActivatedRecordingNumberDecoder extends ByteToMessageDecoder {

    @Autowired
    private TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[声控录音编号（上行）],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        VoiceActivatedRecordingNumber activatedRecordingNumber = new VoiceActivatedRecordingNumber();
        if (MachineTypeEnum.G431.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481X.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481Z.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481D.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G432.equalByMachineId(typeByImei.getMachineTypeId())){
            // 特殊情况，按协议获取取指定位内容
            String recordingNumber = new String(ByteBufUtil.getBytes(in, 13, 4));
            String recordingTime = BCD8421Operater.bcdString(ByteBufUtil.getBytes(in, 17, 6));

            activatedRecordingNumber.setRecordingNumber(recordingNumber);
            activatedRecordingNumber.setRecordingTime(recordingTime);
        } else {
            // 按协议中消息头的消息体长度获取消息体内容
            ByteBuf msgBody = PacketUtil.getMsgBody(in);
            byte[] recordingNumberBytes = ByteBufUtil.getBytes(msgBody, 0, 4);
            String recordingNumber = new String(recordingNumberBytes);
            byte[] recordingTimeBytes = ByteBufUtil.getBytes(msgBody, 4, 6);
            String recordingTime = BCD8421Operater.bcdString(recordingTimeBytes);

            activatedRecordingNumber.setRecordingNumber(recordingNumber);
            activatedRecordingNumber.setRecordingTime(recordingTime);
        }


        out.add(activatedRecordingNumber);
        in.skipBytes(in.readableBytes());
    }
}
