package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2022/1/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ConcoxGPSAlarmMsgDecoder extends ByteToMessageDecoder {
    private static final int LBS_COUNT_LENGTH = 1;
    private static final int GPS_SIGNAL_LENGTH = 1;
    private static final int FENCE_NUM_LENGTH = 1;

    private static final int TER_INFO_ALARM_OFFSET = 3;
    private static final int ALARM_MASK = 0b111;

    private static final Map<Byte, Integer> ALARM_VALUE_TO_TYPE_MAP = new HashMap<>(0xFF);

    static {
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x00, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
        // 设备进围栏告警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x04, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 设备出围栏告警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x05, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
        // 进GPS盲区报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0A, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 出GPS盲区报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0B, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 开机报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0C, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // GPS第一次定位报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0D, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
        // 外电低电保护报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x0F, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 换卡报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x10, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 关机报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x11, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 外电低电保护后飞行模式报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x12, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x13, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x14, AlarmTypeConstant.ALARM_TYPE_DOOR_OPENED);
        // 低电关机报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x15, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 声控报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x16, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x17, AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
        // 开盖报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x18, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x19, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
        // 进入深度休眠报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x20, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 预留1
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x21, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 预留2
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x22, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 跌倒报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x23, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 预留4
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x24, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x25, AlarmTypeConstant.ALARM_TYPE_LIGHT);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x28, AlarmTypeConstant.ALARM_TYPE_OFFLINE);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x29, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x2A, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x2B, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x2C, AlarmTypeConstant.ALARM_TYPE_CRASH);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x30, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
        // 离群报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x31, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 拔除翻转报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x32, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 上锁锁上报，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x33, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 开锁上报，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x34, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 异常开锁报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x35, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        // 开锁失败报警，不支持
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0x36, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
        ALARM_VALUE_TO_TYPE_MAP.put((byte) 0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        Channel channel = ctx.channel();
        String imei = channel.attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[GPS报警],imei={},orgin={}", imei, HexStringUtils.splitHexString(in));
        int bodyStartIndex = channel.attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        Position position = new Position();
        position.setImei(imei);
        bodyStartIndex = GPSParser.parseDateTime(bodyStartIndex, in, position);
        bodyStartIndex = GPSParser.parseGPS(bodyStartIndex, in, position);
        bodyStartIndex += LBS_COUNT_LENGTH;
        bodyStartIndex = LBSParser.parseLBS(bodyStartIndex, in, position);
        bodyStartIndex = parseTerInfo(bodyStartIndex, in, position);
        bodyStartIndex = parsePower(bodyStartIndex, in, position);
        bodyStartIndex += GPS_SIGNAL_LENGTH;
        bodyStartIndex = parseAlarm(bodyStartIndex, in, position);
        bodyStartIndex += FENCE_NUM_LENGTH;
        GPSParser.parseMile(bodyStartIndex, in, position);
        out.add(position);
        in.skipBytes(in.readableBytes());
    }

    private int parseAlarm(int bodyStartIndex, ByteBuf in, Position position) {
        byte alarmValue = in.getByte(bodyStartIndex++);
        Integer alarmType = ALARM_VALUE_TO_TYPE_MAP.get(alarmValue);
        position.getAlarmSet().add(alarmType);

        // skip lang
        bodyStartIndex++;
        return bodyStartIndex;
    }

    private int parsePower(int bodyStartIndex, ByteBuf in, Position position) {
        Map<String,String> exDataMap = position.getExDataMap();
        byte powerLevel = in.getByte(bodyStartIndex++);
        exDataMap.put(LocationEumDef.Ext_Power_Percent, PackageConstant.POWER_LEVEL_MAP[powerLevel]);
        position.setExDataMap(exDataMap);
        return bodyStartIndex;
    }

    private int parseTerInfo(int bodyStartIndex, ByteBuf in, Position position) {
        byte terInfo = in.getByte(bodyStartIndex++);
        int alarmType = (terInfo >> TER_INFO_ALARM_OFFSET) & ALARM_MASK;
        position.getAlarmSet().add(alarmType);
        return bodyStartIndex;
    }
}
