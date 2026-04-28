package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VerReportMsg;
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

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VerReportMsgDecoder extends ByteToMessageDecoder {
    private static final int VER_INDEX = 0;
    private static final int VER_LENGTH = 14;
    private static final int VER_DATE_INDEX = VER_INDEX + VER_LENGTH;
    private static final int VER_DATE_LENGTH= 10;
    private static final int CPU_ID_INDEX = VER_DATE_INDEX + VER_DATE_LENGTH;
    private static final int CPU_ID_LENGTH= 12;
    private static final int GSM_TYPE_INDEX = CPU_ID_INDEX + CPU_ID_LENGTH;
    private static final int GSM_TYPE_LENGTH= 15;
    private static final int GSM_IMEI_INDEX = GSM_TYPE_INDEX + GSM_TYPE_LENGTH;
    private static final int GSM_IMEI_LENGTH= 15;
    private static final int SIM_IMSI_INDEX = GSM_IMEI_INDEX + GSM_IMEI_LENGTH;
    private static final int SIM_IMSI_LENGTH= 15;
    private static final int SIM_ICCID_INDEX = SIM_IMSI_INDEX + SIM_IMSI_LENGTH;
    private static final int SIM_ICCID_LENGTH= 20;
    private static final int CAR_TYPE_INDEX = SIM_ICCID_INDEX + SIM_ICCID_LENGTH;
    private static final int CAR_TYPE_LENGTH= 2;
    private static final int VIN_INDEX = CAR_TYPE_INDEX + CAR_TYPE_LENGTH;
    private static final int VIN_LENGTH= 17;
    private static final int ACCUMULATED_TOTAL_MILEAGE_INDEX = VIN_INDEX + VIN_LENGTH;
    private static final int ACCUMULATED_TOTAL_MILEAGE_LENGTH= 4;
    private static final int CUMULATIVE_TOTAL_FUEL_CONSUMPTION_INDEX = ACCUMULATED_TOTAL_MILEAGE_INDEX + ACCUMULATED_TOTAL_MILEAGE_LENGTH;
    private static final int CUMULATIVE_TOTAL_FUEL_CONSUMPTION_LENGTH= 4;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[主动上报版本信息(非部标)],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx, in));
        in.skipBytes(in.readableBytes());
    }

    private VerReportMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        String ver = msgBody.toString(VER_INDEX, VER_LENGTH, StandardCharsets.UTF_8);
        String verDate = msgBody.toString(VER_DATE_INDEX, VER_DATE_LENGTH, StandardCharsets.UTF_8);
        byte[] cpuIdByteArr = ByteBufUtil.getBytes(msgBody, CPU_ID_INDEX, CPU_ID_LENGTH);
        Integer cpuId = BitOperator.byteToInteger(cpuIdByteArr);
        String gsmType = msgBody.toString(GSM_TYPE_INDEX, GSM_TYPE_LENGTH, StandardCharsets.UTF_8);
        String gsmImei = msgBody.toString(GSM_IMEI_INDEX, GSM_IMEI_LENGTH, StandardCharsets.UTF_8);
        String simImsi = msgBody.toString(SIM_IMSI_INDEX, SIM_IMSI_LENGTH, StandardCharsets.UTF_8);
        String simIccid = msgBody.toString(SIM_ICCID_INDEX, SIM_ICCID_LENGTH, StandardCharsets.UTF_8);
        Integer carType = msgBody.getUnsignedShort(CAR_TYPE_INDEX);
        String vin = msgBody.toString(VIN_INDEX, VIN_LENGTH, StandardCharsets.UTF_8);
        Long accumulatedTotalMileage = msgBody.getUnsignedInt(ACCUMULATED_TOTAL_MILEAGE_INDEX);
        Long cumulativeTotalFuelConsumption = msgBody.getUnsignedInt(CUMULATIVE_TOTAL_FUEL_CONSUMPTION_INDEX);
        return new VerReportMsg(imei, ver, verDate,
                cpuId, gsmType, gsmImei,
                simImsi, simIccid, carType,
                vin, accumulatedTotalMileage, cumulativeTotalFuelConsumption);
    }
}
