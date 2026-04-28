package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/10
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGHeartBeatMsgDecoder extends ByteToMessageDecoder {
    /** 电量百分比 */
    private static final int POWER_PERCENT_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int POWER_PERCENT_LENGTH = 1;
    private static final int POWER_PERCENT_END_INDEX = POWER_PERCENT_START_INDEX + POWER_PERCENT_LENGTH;

    /** 卫星数量 */
    private static final int GPS_COUNT_START_INDEX = POWER_PERCENT_END_INDEX;
    private static final int GPS_COUNT_LENGTH = 1;
    private static final int GPS_COUNT_END_INDEX = GPS_COUNT_START_INDEX + GPS_COUNT_LENGTH;

    /** SIM卡信号 */
    private static final int SIM_SIGNAL_START_INDEX = GPS_COUNT_END_INDEX;
    private static final int SIM_SIGNAL_LENGTH = 1;
    private static final int SIM_SIGNAL_END_INDEX = SIM_SIGNAL_START_INDEX + SIM_SIGNAL_LENGTH;

    /** 终端状态 */
    private static final int TER_STATUS_START_INDEX = SIM_SIGNAL_END_INDEX;
    private static final int TER_STATUS_LENGTH = 1;
    private static final int TER_STATUS_END_INDEX = TER_STATUS_START_INDEX + TER_STATUS_LENGTH;

    /** 保留字段一掩码 */
    private static final int FIRST_RESERVED_MASK = 1;
    /** 保留字段二掩码 */
    private static final int SECOND_RESERVED_MASK = FIRST_RESERVED_MASK << 1;
    /** 保留字段三掩码 */
    private static final int THIRD_RESERVED_MASK = SECOND_RESERVED_MASK << 1;
    /** 震动检测开关掩码 */
    private static final int SHOCK_SWITCH_MASK = THIRD_RESERVED_MASK << 1;
    /** ACC点火状态掩码 */
    private static final int ACC_MASK = SHOCK_SWITCH_MASK << 1;
    /** 电源充电状态掩码 */
    private static final int CHARGE_MASK = ACC_MASK << 1;
    /** GPS定位状态掩码 */
    private static final int GPS_POINTED_MASK = CHARGE_MASK << 1;
    /** 油电状态掩码 */
    private static final int OIL_ELE_MASK = GPS_POINTED_MASK << 1;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[心跳信息],orgin={}", HexStringUtils.splitHexString(in));
        out.add(parseStatus(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    /**
     * 解析状态
     * @param ctx 上下文
     * @param in 信息
     * @return  terminalStatus 终端状态
     */
    private TerminalStatus parseStatus(ChannelHandlerContext ctx,ByteBuf in) {
        TerminalStatus terminalStatus = new TerminalStatus();
        terminalStatus.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        Map<String, String> exDataMap = new HashMap<>(1);
        parsePowerPercent(in, exDataMap);
        parseTerStatus(in, exDataMap);
        terminalStatus.setExDataMap(exDataMap);
        return terminalStatus;
    }

    /**
     * 解析电量百分比
     * @param in 信息
     * @param exDataMap 拓展信息
     */
    private void parsePowerPercent(ByteBuf in, Map<String, String> exDataMap) {
        byte powerPercent = in.getByte(POWER_PERCENT_START_INDEX);
        exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(Integer.valueOf(powerPercent)));
    }

    /**
     * 解析终端状态
     * @param in 信息
     * @param exDataMap 拓展信息
     */
    private void parseTerStatus(ByteBuf in, Map<String, String> exDataMap) {
        byte terStatus = in.getByte(TER_STATUS_START_INDEX);
        // acc状态
        Integer accStatus = (terStatus & ACC_MASK) == 0 ? LocationEumDef.Ext_Acc_Off : LocationEumDef.Acc_On_Stop;
        exDataMap.put(LocationEumDef.Ext_Acc_Status, Objects.toString(accStatus));
        // 充电状态
        String chargeStatus = (terStatus & CHARGE_MASK) == 0 ? LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING : LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING;
        exDataMap.put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, chargeStatus);
    }
}
