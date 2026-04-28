package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
public class PositionParser {
    private static final int ALARM_FLAG_INDEX = 0;
    private static final int ALARM_FLAG_LENGTH = 4;
    private static final int STATUS_INDEX = ALARM_FLAG_INDEX + ALARM_FLAG_LENGTH;
    private static final int STATUS_LENGTH = 4;
    private static final int LAT_INDEX = STATUS_INDEX + STATUS_LENGTH;
    private static final int LAT_LENGTH = 4;
    private static final int LON_INDEX = LAT_INDEX + LAT_LENGTH;
    private static final int LON_LENGTH = 4;
    private static final int ALTITUDE_INDEX = LON_INDEX + LON_LENGTH;
    private static final int ALTITUDE_LENGTH = 2;
    private static final int SPEED_INDEX = ALTITUDE_INDEX + ALTITUDE_LENGTH;
    private static final int SPEED_LENGTH = 2;
    private static final int DIR_INDEX = SPEED_INDEX + SPEED_LENGTH;
    private static final int DIR_LENGTH = 2;
    private static final int DATE_TIME_INDEX = DIR_INDEX + DIR_LENGTH;
    private static final int DATE_TIME_LENGTH = 6;
    private static final int ATTACH_INDEX = DATE_TIME_INDEX + DATE_TIME_LENGTH;


    private static final int LAT_LON_SCALE = 6;
    private static final BigDecimal LAT_LON_TRANS = BigDecimal.valueOf(Math.pow(10, LAT_LON_SCALE));

    private static final int MIN_ATTACH_LENGTH = 3;

    public static Position parse(ChannelHandlerContext ctx, ByteBuf in, Terminal typeByImei) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        return parseMsgBody(ctx, msgBody, typeByImei);
    }

    public static Position parseFromMultimedia(ChannelHandlerContext ctx, ByteBuf in) {
        return parseMsgBody(ctx, in,null);
    }

    public static Position parseMsgBody(ChannelHandlerContext ctx, ByteBuf msgBody, Terminal typeByImei) {
        Position position = new Position();
        position.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        byte[] alarmFlag = ByteBufUtil.getBytes(msgBody, ALARM_FLAG_INDEX, ALARM_FLAG_LENGTH);
        PositionAlarmParser.parseAlarm(alarmFlag, position,typeByImei);

        byte[] statusFlag = ByteBufUtil.getBytes(msgBody, STATUS_INDEX, STATUS_LENGTH);
        PositionStatusParser.parseStatus(statusFlag, position, typeByImei);

        parseGPS(msgBody, position, typeByImei);
        parseAttach(msgBody, position, typeByImei);
        return position;
    }

    private static void parseAttach(ByteBuf msgBody, Position position, Terminal typeByImei) {
        int startIndex = ATTACH_INDEX;
        int msgBodyLength = msgBody.readableBytes();

        while (msgBodyLength - startIndex >= MIN_ATTACH_LENGTH) {
            // TODO rollback
            try {
                short attachId = msgBody.getUnsignedByte(startIndex++);
                short attachLength = msgBody.getUnsignedByte(startIndex++);
                byte[] attachInfoByteArr = ByteBufUtil.getBytes(msgBody, startIndex, attachLength);
                startIndex += attachLength;
                AttachInfo attachInfo = new AttachInfo(attachId, attachLength, attachInfoByteArr);
                PositionAttachParser.getFunction(attachId, typeByImei).apply(attachInfo, position, typeByImei);
                // 视频设备附加信息解析
                VideoPositionAttachParser.getFunction(attachId, typeByImei).apply(attachInfo, position, typeByImei);
            } catch (Exception e) {
                log.error("附加信息解析错误",e);
            }
        }
    }

    private static void parseGPS(ByteBuf msgBody, Position position,Terminal typeByImei) {
        byte[] statusFlag = ByteBufUtil.getBytes(msgBody, STATUS_INDEX, STATUS_LENGTH);

        // 纬度
        long latLong = msgBody.getUnsignedInt(LAT_INDEX);
        int northFlag = BitOperator.getBitAt(statusFlag, PositionStatusParser.NORTH_STATUS_INDEX);
        double lat = BigDecimal.valueOf(latLong).divide(LAT_LON_TRANS, LAT_LON_SCALE, RoundingMode.HALF_UP).doubleValue();
        if (PositionStatusParser.isValid(northFlag)) {
            position.setLat(-lat);
        } else {
            position.setLat(lat);
        }

        // 经度
        long lonLong = msgBody.getUnsignedInt(LON_INDEX);
        int westFlag = BitOperator.getBitAt(statusFlag, PositionStatusParser.WEST_STATUS_INDEX);
        double lon = BigDecimal.valueOf(lonLong).divide(LAT_LON_TRANS, LAT_LON_SCALE, RoundingMode.HALF_UP).doubleValue();
        if (PositionStatusParser.isValid(westFlag)) {
            position.setLon(-lon);
        } else {
            position.setLon(lon);
        }

        // 海拔高程
        int altitude = msgBody.getUnsignedShort(ALTITUDE_INDEX);
        position.setAltitude(altitude);

        // 速度
        int speed = msgBody.getUnsignedShort(SPEED_INDEX)/10;
        position.setSpeed(speed);

        // 方向
        int dir = msgBody.getUnsignedShort(DIR_INDEX);
        position.setDir(dir);

        // 时间解析
        try {
            byte[] dateTimeByteArr = ByteBufUtil.getBytes(msgBody, DATE_TIME_INDEX, DATE_TIME_LENGTH);
            String dateTimeUtc8 = BCD8421Operater.bcdString(dateTimeByteArr);
            LocalDateTime localDateTimeUtc8 = LocalDateTime.parse(dateTimeUtc8, PacketShare.DATE_TIME_FORMATTER);
            position.setPointDt(localDateTimeUtc8.minusHours(8L).format(PacketShare.FULL_DATE_TIME_FORMATTER));
            position.setLongTime(localDateTimeUtc8.toInstant(PacketShare.UTC8).toEpochMilli());
            // 自适应时区处理
            if (MachineTypeEnum.ADAPTIVE_DEVICES.contains(typeByImei.getMachineTypeId())) {
                // 保存原始时间，用于后续根据位置自动识别时区并转换
                String originalTime = localDateTimeUtc8.format(PacketShare.FULL_DATE_TIME_FORMATTER);
                position.setOriginalTime(originalTime);
            }
            log.debug(">>>>>>>>>[时间解析],dateTimeByteArr={},dateTimeUtc8={},originalTime={}", HexStringUtils.splitHexString(dateTimeByteArr), dateTimeUtc8,position.getOriginalTime());
        }catch (Exception e){
            log.warn("时间转换异常，imei={}", position.getImei());
        }
    }

    public static void postHandle(Position position, Terminal typeByImei) {
        if (Objects.isNull(typeByImei)) {
            return;
        }
        Integer machineTypeId = typeByImei.getMachineTypeId();

        transVoltageAndPercent(position, machineTypeId);

        filterLockAndUnlock(position, machineTypeId);

        transMemoryStatus(position, machineTypeId);
    }

    private static void transMemoryStatus(Position position, Integer machineTypeId) {
        boolean isV6 = MachineTypeEnum.V6.equalByMachineId(machineTypeId) || MachineTypeEnum.V8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8PRO.equalByMachineId(machineTypeId);
        boolean isV6s = MachineTypeEnum.V6S.equalByMachineId(machineTypeId) || MachineTypeEnum.V7PRO.equalByMachineId(machineTypeId);
        if ( isV6|| isV6s){
            Map<String, String> exDataMap = position.getExDataMap();
            //V6才有双通道存储卡
            if(isV6){
                exDataMap.put(LocationEumDef.MEMORY_STATUS1_KEY,String.valueOf(0));
                exDataMap.put(LocationEumDef.MEMORY_STATUS2_KEY,String.valueOf(0));
                //剔除V5设备存储器信息
                exDataMap.remove(LocationEumDef.MEMORY_STATUS_KEY);
            }else {
                //默认存储器正常(状态：0)
                exDataMap.put(LocationEumDef.MEMORY_STATUS_KEY,String.valueOf(0));
            }
            //转换存储器故障
            String storageUnitFailure = exDataMap.get(LocationEumDef.EXT_VIDEO_ALARM_STORAGE_FAILURE);
            if(StringUtil.isNotEmpty(storageUnitFailure)){
                String[] storageFailureChannel = storageUnitFailure.split(",");
                for (String s : storageFailureChannel) {
                    //将该存储器置为异常(状态：2)
                    int channelId = Integer.parseInt(s);
                    if(channelId == 0){
                        if(isV6){
                            exDataMap.put(LocationEumDef.MEMORY_STATUS1_KEY, String.valueOf(2));
                        }else{
                            exDataMap.put(LocationEumDef.MEMORY_STATUS_KEY, String.valueOf(2));
                        }

                    } else if (channelId == 1){
                        exDataMap.put(LocationEumDef.MEMORY_STATUS2_KEY, String.valueOf(2));
                    } else {
                        log.warn("V6设备默认只有两个存储器通道，不存在通道号为："+channelId+"的存储器通道，请确认！");
                    }
                }
            }
        }
    }

    private static void filterLockAndUnlock(Position position, Integer machineTypeId) {
        // G510、G610才有设防状态
        if (MachineTypeEnum.G510.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G610.equalByMachineId(machineTypeId)) {
            return;
        }
        Stream<String> statusStream = Optional.ofNullable(position)
                .map(Position::getStatus)
                .filter(StringUtil::isNotBlank)
                .map(s -> s.split(PacketShare.COLON))
                .map(Arrays::stream)
                .orElse(null);
        if (Objects.isNull(statusStream)) {
            return;
        }
        position.setStatus(null);
        statusStream.map(Integer::valueOf)
                .filter(status -> !Objects.equals(status, PositionStatus.STATUS_LOCK)
                                    && !Objects.equals(status, PositionStatus.STATUS_UNLOCK))
                .map(Objects::toString)
                .forEach(position::addStatus);
    }

    private static void transVoltageAndPercent(Position position, Integer machineTypeId) {
        if (!MachineTypeEnum.S722L.equalByMachineId(machineTypeId)) {
            return;
        }
        // S722L特殊处理内置电池电压并转电量
        String voltage = Optional.ofNullable(position)
                .map(Position::getExDataMap)
                .map(map -> map.get(LocationEumDef.Ext_Back_Up_Voltage))
                .orElse(null);

        if (Objects.isNull(voltage)) {
            return;
        }
        /*
         * 相当于
         * int uploadValue = Integer.parseInt(voltage) / 100;  // 重新转换为上传值
         * double v = (uploadValue + 200) / 100.00;  // 电压值，单位V （此处运算为协议规定解析逻辑）
         * int mv = (int) (v * 1000);  // 电压值，单位mV
         */
        int mv = Integer.parseInt(voltage) / 10 + 2000;
        voltage = Objects.toString(mv);
        position.getExDataMap().put(LocationEumDef.Ext_Back_Up_Voltage, voltage);
        position.getExDataMap().put(LocationEumDef.Ext_Power_Percent, VoltageAndPercent.getPercent(Integer.valueOf(voltage)));
    }

    private enum VoltageAndPercent{
        /** 大于等于voltage则达到对应百分比 */
        P100(4060, "100"),
        P95(4030, "95"),
        P90(4000, "90"),
        P85(3970, "85"),
        P80(3940, "80"),
        P75(3910, "75"),
        P70(3880, "70"),
        P65(3850, "65"),
        P60(3820, "60"),
        P55(3790, "55"),
        P50(3760, "50"),
        P45(3730, "45"),
        P40(3710, "40"),
        P35(3690, "35"),
        P30(3670, "30"),
        P25(3650, "25"),
        P20(3630, "20"),
        P15(3610, "15"),
        P10(3590, "10"),
        P5(3570, "5"),
        P0(3550, "0");

        private final Integer voltage;
        private final String percent;

        VoltageAndPercent(Integer voltage, String percent) {
            this.voltage = voltage;
            this.percent = percent;
        }

        private static String getPercent(Integer voltage) {
            for (VoltageAndPercent value : VoltageAndPercent.values()) {
                if (voltage >= value.voltage) {
                    return value.percent;
                }
            }
            return VoltageAndPercent.P0.percent;
        }
    }
}
