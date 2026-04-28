package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.RestingCharge;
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
public class RestingChargeDecoder extends ByteToMessageDecoder {

    @Autowired
    private TerminalService terminalService;
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        try {
            Terminal ter = terminalService.getTypeByImei(imei);
            if(MachineTypeEnum.Y402.equalByMachineId(ter.getMachineTypeId())){
                log.info(">>>>>>>>>[休眠电量更新],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
                ByteBuf msgBody = PacketUtil.getMsgBody(in);
                // 状态
                byte[] percentageBytes = ByteBufUtil.getBytes(msgBody, 0, 1);
                int percentage = BitOperator.byteToInteger(percentageBytes);
                // 时间
                byte[] timeBytes = ByteBufUtil.getBytes(msgBody, 1, 6);
                String time = BCD8421Operater.bcdString(timeBytes);
                RestingCharge restingCharge = new RestingCharge();
                restingCharge.setPercentageOfBattery(percentage);
                restingCharge.setTime(time);
                out.add(restingCharge);
            }
        } catch (Exception e) {
            log.error(">>>>>>>>>[休眠电量更新异常],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        }
        in.skipBytes(in.readableBytes());
    }
}
