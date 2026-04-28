package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.ManualRecordingResponseData;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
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
public class ManualRecordingResponseDataDecoder extends ByteToMessageDecoder {
    @Autowired
    private TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        try {
            String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
            log.info(">>>>>>>>>[手动录音数据],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
            ManualRecordingResponseData data = new ManualRecordingResponseData();

            Terminal typeByImei = terminalService.getTypeByImei(imei);
            // 特殊情况，获取消息体内容不根据消息体长度获取
            if (MachineTypeEnum.G431.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G612A.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G481X.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G481Z.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G481D.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G432.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G430.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G440.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G710.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G611.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G511.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.S18L.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.S18LX.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.S18LZ.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.S18LP.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.S18LQ.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.CD71.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.PD11.equalByMachineId(typeByImei.getMachineTypeId())
            ){
                // 特殊情况，按协议获取取指定位内容
                int packNum = BitOperator.byteToInteger(ByteBufUtil.getBytes(in, 13, 1));
                int serialNumber = BitOperator.byteToInteger(ByteBufUtil.getBytes(in, 14, 1));
                long sessionId = BitOperator.byteToLong(ByteBufUtil.getBytes(in, 15, 8));
                String voiceTime = BCD8421Operater.bcdString(ByteBufUtil.getBytes(in, 23, 6));

                int voiceFileByteSize = in.readableBytes();
                byte[] voiceFileBytes = ByteBufUtil.getBytes(in, 29, voiceFileByteSize - 29 - 2);

                data.setVoiceTime(voiceTime);
                data.setPackNum(packNum);
                data.setSerialNumber(serialNumber);
                data.setSessionId(sessionId);
                data.setVoiceContent(voiceFileBytes);
                data.setImei(imei);
            } else {
                // 按协议中消息头的消息体长度获取消息体内容
                ByteBuf msgBody = PacketUtil.getMsgBody(in);
                int packNum = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 0, 1));
                int serialNumber = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 1, 1));
                long sessionId = BitOperator.byteToLong(ByteBufUtil.getBytes(msgBody, 2, 8));
                String voiceTime = BCD8421Operater.bcdString(ByteBufUtil.getBytes(msgBody, 10, 6));

                int voiceFileByteSize = msgBody.readableBytes();
                byte[] voiceFileBytes = ByteBufUtil.getBytes(msgBody, 16, voiceFileByteSize - 16);

                data.setVoiceTime(voiceTime);
                data.setPackNum(packNum);
                data.setSerialNumber(serialNumber);
                data.setSessionId(sessionId);
                data.setVoiceContent(voiceFileBytes);
                data.setImei(imei);
            }


            out.add(data);
            in.skipBytes(in.readableBytes());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
