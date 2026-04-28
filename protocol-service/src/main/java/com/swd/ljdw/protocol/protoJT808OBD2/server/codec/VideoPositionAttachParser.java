package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.ThreeParamFunction;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT794.enums.VideoGmsSignalLevel;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.*;


/**
 * @author LSY
 * @since 2022/9/14
 */
@Slf4j
public class VideoPositionAttachParser {

    /**
     * 高级驾驶辅助系统报警信息
     */
    private static final short ADAS_ALARM_ATTACH_INFO = 0x64;
    /**
     * 驾驶员状态检测系统报警信息
     */
    private static final short DSM_ALARM_ATTACH_INFO = 0x65;
    /**
     * 盲点监测系统报警信息
     */
    private static final short BSD_ALARM_ATTACH_INFO = 0x67;
    /**
     * 激烈驾驶报警信息
     */
    private static final short HD_ALARM_ATTACH_INFO = 0x70;

    /**
     * 视频相关报警
     */
    private static final short VIDEO_ALARM_ID = 0x14;
    /**
     * 视频信号丢失报警状态
     */
    private static final short LOSE_VIDEO_SIGNAL_ALARM_STATUE_ID = 0x15;
    /**
     * 视频画面遮挡报警状态
     */
    private static final short OBSCURED_VIDEO_SIGNAL_ALARM_STATUE_ID = 0x16;
    /**
     * 存储器故障报警状态
     */
    private static final short STORAGE_UNIT_FAULT_ALARM_STATUS_ID = 0x17;
    /**
     * 油量电阻信息
     */
    private static final short OIL_DATA_ATTACH_ID = 0xFD;
    /**
     * 电压
     */
    private static final short VOLTAGE_DATA_ATTACH_ID = 0xE9;
    /**
     * 自定义电压
     */
    private static final short CUSTOMIZE_VOLTAGE_DATA_ATTACH_ID = 0xE7;
    /**
     * 无线通信网络信号强度
     */
    private static final short WIRELESS_NETWORK_SIGNAL_STRENGTH_ATTACH_ID = 0x30;

    /**
     * 存储器状态描述数据流
     */
    private static final short MEMORY_STATUS_ATTACH_ID = 0xEF;

    private static final Map<Short, ThreeParamFunction<AttachInfo, Position, Terminal, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final ThreeParamFunction<AttachInfo, Position, Terminal, Position> DEFAULT_FUNCTION = (attachInfo, position, terminal) -> position;

    public static final int ATTACH_EXT_ID_INDEX = 0;
    public static final int ATTACH_EXT_ID_LENGTH = 2;
    public static final int ATTACH_EXT_LENGTH_INDEX = ATTACH_EXT_ID_INDEX + ATTACH_EXT_ID_LENGTH;
    public static final int ATTACH_EXT_LENGTH_LENGTH = 1;
    public static final int ATTACH_EXT_INFO_INDEX = ATTACH_EXT_LENGTH_INDEX + ATTACH_EXT_LENGTH_LENGTH;

    private static final int MIN_ATTACH_LENGTH = ATTACH_EXT_ID_LENGTH + ATTACH_EXT_LENGTH_LENGTH;
    //private static final int MIN_ATTACH_LENGTH = 4;
    /**
     * 附加信息长度（32位）
     */
    private static final int ATTACH_INFO_BIT_LENGTH1 = 32;

    /**
     * 附加信息长度（16位）
     */
    private static final int ATTACH_INFO_BIT_LENGTH2 = 16;

    static {
        ATTACH_FUNCTION.put(ADAS_ALARM_ATTACH_INFO, VideoPositionAttachParser::parseADASAlarm);
        ATTACH_FUNCTION.put(DSM_ALARM_ATTACH_INFO, VideoPositionAttachParser::parseDSMAlarm);
        ATTACH_FUNCTION.put(BSD_ALARM_ATTACH_INFO, VideoPositionAttachParser::parseBSDAlarm);
        ATTACH_FUNCTION.put(HD_ALARM_ATTACH_INFO, VideoPositionAttachParser::parseHDAlarm);
        ATTACH_FUNCTION.put(VIDEO_ALARM_ID, VideoPositionAttachParser::parseVideoAlarmData);
        ATTACH_FUNCTION.put(LOSE_VIDEO_SIGNAL_ALARM_STATUE_ID, VideoPositionAttachParser::parseVideoSignalLossData);
        ATTACH_FUNCTION.put(OBSCURED_VIDEO_SIGNAL_ALARM_STATUE_ID, VideoPositionAttachParser::parseOccludedVideoPictureData);
        ATTACH_FUNCTION.put(STORAGE_UNIT_FAULT_ALARM_STATUS_ID, VideoPositionAttachParser::parseStorageUnitFailureData);
        ATTACH_FUNCTION.put(OIL_DATA_ATTACH_ID, VideoPositionAttachParser::oilAttachParser);
        ATTACH_FUNCTION.put(VOLTAGE_DATA_ATTACH_ID, VideoPositionAttachParser::voltageParser);
        ATTACH_FUNCTION.put(CUSTOMIZE_VOLTAGE_DATA_ATTACH_ID, VideoPositionAttachParser::voltageParser);
        ATTACH_FUNCTION.put(WIRELESS_NETWORK_SIGNAL_STRENGTH_ATTACH_ID, VideoPositionAttachParser::parseWirelessNetworkSignalStrength);
        ATTACH_FUNCTION.put(MEMORY_STATUS_ATTACH_ID, VideoPositionAttachParser::parseMemoryStatusData);
    }

    /**
     * 解析存储器状态描述数据流
     */
    private static Position parseMemoryStatusData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        String byteBit1 = BitOperator.byteToBit(infoData[10]);
        String memoryStatusBit = byteBit1.substring(4);
        int byteToDecimal = BitOperator.ByteToDecimal(memoryStatusBit);
        position.getExDataMap().put(LocationEumDef.MEMORY_STATUS_KEY, Objects.toString(byteToDecimal));
        return position;
    }

    private static Position voltageParser(AttachInfo attachInfo, Position position, Terminal terminal) {
        byte[] infoData = attachInfo.getInfoData();
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, String.valueOf(BitOperator.byteToInteger(infoData)));
        return position;
    }

    public static ThreeParamFunction<AttachInfo, Position, Terminal, Position> getFunction(Short attachId, Terminal terminal) {
        if (MachineTypeEnum.VEDIA_DEVICE.contains(terminal.getMachineTypeId())) {
            return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
        }
        return DEFAULT_FUNCTION;
    }

    private static Position oilAttachParser(AttachInfo attachInfo, Position position, Terminal terminal) {
        byte[] infoData = attachInfo.getInfoData();
        byte[] stateOfCharge = BitOperator.getByteRange(infoData, 0, 2);
        position.getExDataMap().put(LocationEumDef.Ext_Resistance, String.valueOf(BitOperator.byteToInteger(stateOfCharge)));
        return position;
    }


    private static List<AttachInfo> getAttachExtList(AttachInfo attachInfo) {
        byte[] infoData = attachInfo.getInfoData();
        int startIndex = 0;

        List<AttachInfo> attachInfoExtList = new LinkedList<>();
        ByteBuf info = null;
        try {
            info = Unpooled.copiedBuffer(infoData);
            int msgBodyLength = info.readableBytes();
            while (msgBodyLength - startIndex >= MIN_ATTACH_LENGTH) {
                int attachId = info.getUnsignedShort(startIndex);
                startIndex += ATTACH_EXT_ID_LENGTH;
                short attachLength = info.getUnsignedByte(startIndex++);
                byte[] attachInfoByteArr = ByteBufUtil.getBytes(info, startIndex, attachLength);
                startIndex += attachLength;
                AttachInfo attachInfoExt = new AttachInfo(attachId, attachLength, attachInfoByteArr);
                attachInfoExtList.add(attachInfoExt);
            }
        } finally {
            ReferenceCountUtil.release(info);
        }
        return attachInfoExtList;
    }


    private static Position parseADASAlarm(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionADASAlarmParser.parse(attachInfo, position, typeByImei);
    }

    private static Position parseDSMAlarm(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionDSMAlarmParser.parse(attachInfo, position, typeByImei);
    }

    private static Position parseBSDAlarm(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionBSDAlarmParser.parse(attachInfo, position, typeByImei);
    }

    private static Position parseHDAlarm(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionHDAlarmParser.parse(attachInfo, position, typeByImei);
    }

    /**
     * 视频相关报警
     *
     * @param attachInfo 位置附加信息
     * @param position   位置信息
     * @return 位置信息
     */
    private static Position parseVideoAlarmData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        //视频设备返回原数据
        return PositionVideoAlarmParser.parse(attachInfo, position);
    }

    /**
     * 视频信号丢失报警状态解析
     *
     * @param attachInfo 位置附加信息
     * @param position   位置信息
     * @return 位置信息
     */
    private static Position parseVideoSignalLossData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        //视频设备解析报警
        byte[] infoData = attachInfo.getInfoData();
        StringBuilder channel = new StringBuilder();
        for (int i = 0; i < ATTACH_INFO_BIT_LENGTH1; i++) {
            if (BitOperator.getBitAt(infoData, i) == 1) {
                channel.append(i).append(",");
            }
        }
        if (StringUtil.isNotEmpty(String.valueOf(channel))) {
            position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_LOSS_SIGNAL, String.valueOf(channel));
        }
        return position;
    }

    /**
     * 视频画面遮挡报警状态解析
     *
     * @param attachInfo 位置附加信息
     * @param position   位置信息
     * @return 位置信息
     */
    private static Position parseOccludedVideoPictureData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        StringBuilder channel = new StringBuilder();
        for (int i = 0; i < ATTACH_INFO_BIT_LENGTH1; i++) {
            if (BitOperator.getBitAt(infoData, i) == 1) {
                channel.append(i).append(",");
            }
        }
        if (StringUtil.isNotEmpty(String.valueOf(channel))) {
            position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_OCCLUDED_VIDEO, String.valueOf(channel));
        }
        return position;
    }

    /**
     * 存储器故障报警状态解析
     *
     * @param attachInfo 位置附加信息
     * @param position   位置信息
     * @return 位置信息
     */
    private static Position parseStorageUnitFailureData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        Integer machineTypeId = typeByImei.getMachineTypeId();
        byte[] infoData = attachInfo.getInfoData();
        StringBuilder location = new StringBuilder();
        if (MachineTypeEnum.V7PRO.equalByMachineId(machineTypeId)) {
            // V7PRO的储存器在bit2位置
            if (BitOperator.getBitAt(infoData, 2) == 1) {
                location.append(0).append(",");
            }
        } else {
            for (int i = 0; i < ATTACH_INFO_BIT_LENGTH2; i++) {
                if (BitOperator.getBitAt(infoData, i) == 1) {
                    location.append(i).append(",");
                }
            }
        }
        if (StringUtil.isNotEmpty(String.valueOf(location))) {
            position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_STORAGE_FAILURE, String.valueOf(location));
        }
        return position;
    }

    private static Position parseWirelessNetworkSignalStrength(AttachInfo attachInfo, Position position, Terminal terminal) {
        byte[] infoData = attachInfo.getInfoData();
        int wirelessStrength = BitOperator.byteToInteger(infoData);
        String signalLevel = VideoGmsSignalLevel.getLevelByValue(wirelessStrength);
        position.getExDataMap().put(LocationEumDef.GMS_SIGNAL_LEVEL, signalLevel);
        return position;
    }

}
