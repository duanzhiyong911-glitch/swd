package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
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
import java.util.Objects;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class TerminalAttributeMessageDecoder extends ByteToMessageDecoder {

    @Autowired
    private TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端属性报文（上行）],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        ByteBuf msgBody = null;
        try {
            msgBody = PacketUtil.getMsgBody(in);
        } catch (Exception e) {
            log.warn("终端属性报文（上行）解析异常：{}", e.getMessage());
        }
        // 特殊情况，获取消息体内容不根据消息体长度获取
        if (!Objects.isNull(msgBody)) {
            // 终端 SIM 卡 ICCID
            byte[] simBytes = ByteBufUtil.getBytes(msgBody, 34, 10);
            String simNum = BCD8421Operater.byteArrayToBcdHexString(simBytes);
            out.add(simNum);
        } else {
            if (MachineTypeEnum.G710.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G440.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.G430.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.PD11.equalByMachineId(typeByImei.getMachineTypeId())) {
                // 终端 SIM 卡 ICCID
                byte[] simBytes = ByteBufUtil.getBytes(in, 47, 10);
                String simNum = BCD8421Operater.byteArrayToBcdHexString(simBytes);
                out.add(simNum);
            }
        }
        in.skipBytes(in.readableBytes());

    }
}
