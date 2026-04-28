package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.ThreeParamFunction;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

import static com.swd.ljdw.protocol.constant.LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING;


/**
 * @author LSY
 * @since 2022/9/14
 */
@Slf4j
public class PositionAttachParser {
    // 附加信息id
    /**
     * 2G基站数据流
     **/
    private static final short BASE_STATION_53_DATA_ATTACH_ID = 0x53;
    /**
     * Wifi数据流
     **/
    private static final short WIFI_54_DATA_ATTACH_ID = 0x54;
    /**
     * 4G基站数据流
     **/
    private static final short BASE_STATION_5D_DATA_ATTACH_ID = 0x5D;
    /** 主电源电压 0.01V */
    private static final short VOLTAGE_ATTACH_ID = 0x61;

    /** G612A主电源电压 0.1V */
    private static final short VOLTAGE_ATTACH = 0x62;

    /**
     * 主电源电压, bit0-15, AD0; bit16-31, AD1 新北斗协义 单位：1/100V
     */
    private static final short VOLTAGE_ATTACH_ID_BEIDOU = 0x2b;
    /** 状态附件信息 */
    private static final short STATUS_ATTACH_INFO = 0x64;
    /** 远程控制状态附件信息 */
    private static final short REMOTE_CONTROL_STATUS_ATTACH_INFO = 0x65;
    /** 轮胎气压监测系统报警信息 */
    private static final short TPMS_ALARM_ATTACH_INFO = 0x66;
    /** 盲点监测系统报警信息 */
    private static final short BSD_ALARM_ATTACH_INFO = 0x67;
    /** 激烈驾驶报警信息 */
    private static final short HD_ALARM_ATTACH_INFO = 0x70;
    /**
     * 基础数据流
     **/
    private static final short BASIC_DATA_ATTACH_ID = 0xEA;
    /**
     * 轿车扩展数据流
     **/
    private static final short CAR_DATA_ATTACH_ID = 0xEB;
    /**
     * 货车扩展数据流
     **/
    private static final short TRUCK_DATA_ATTACH_ID = 0xEC;
    /**
     * 新能源汽车数据流
     **/
    private static final short NEW_ENERGY_VEHICLE_DATA_ATTACH_ID = 0xED;
    /**
     * 扩展外设数据流
     **/
    private static final short EXTENDED_PERIPHERAL_DATA_ATTACH_ID = 0xEE;
    /**
     * 报警命令及描述数据流
     **/
    private static final short ALARM_AND_DESCRIPTION_DATA_ATTACH_ID = 0xFA;
    /**
     * 基站数据流
     **/
    private static final short BASE_STATION_FB_DATA_ATTACH_ID = 0xFB;
    /**
     * Wifi数据流
     **/
    private static final short WIFI_FC_DATA_ATTACH_ID = 0xFC;
    /**
     * 存储器状态描述数据流
     */
    private static final short MEMORY_STATUS_ATTACH_ID = 0xEF;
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

    public static final short ATTACH_ID_ALARM = 0xE7;
    /**
     * 存储器状态--正常
     */
    private static final int MEMORY_STATUS_NORMAL = 0x00;


    /**
     * 存储器状态--未启用
     */
    private static final int MEMORY_STATUS_NOT_ENABLE = 0x01;


    /**
     * 存储器状态--未插入
     */
    private static final int MEMORY_STATUS_NOT_INSERT = 0x02;


    /**
     * 存储器状态--已写满（存储方式为不覆盖）
     */
    private static final int MEMORY_STATUS_FULL = 0x03;


    /**
     * 存储器状态--未格式化unformatted
     */
    private static final int MEMORY_STATUS_UNFORMATTED = 0x04;

    /**
     * 充电状态
     */
    private static final short STATE_OF_CHARGE_ID = 0x04;

    /**
     * Y402设备电量
     */
    private static final short ELECTRIC_QUANTITY = 0xE4;



    /**
     * 存储器状态--写出错且不能恢复
     */
    private static final int MEMORY_STATUS_READ_FAILED = 0x05;

    private static final Map<Short, ThreeParamFunction<AttachInfo, Position, Terminal, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final ThreeParamFunction<AttachInfo, Position, Terminal, Position> DEFAULT_FUNCTION = (attachInfo, position,terminal) -> position;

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
        ATTACH_FUNCTION.put(BASE_STATION_53_DATA_ATTACH_ID, PositionAttachParser::parseBaseStationData53);
        ATTACH_FUNCTION.put(WIFI_54_DATA_ATTACH_ID, PositionAttachParser::parseWifiData54);
        ATTACH_FUNCTION.put(BASE_STATION_5D_DATA_ATTACH_ID, PositionAttachParser::parseBaseStationData5D);
        ATTACH_FUNCTION.put(VOLTAGE_ATTACH_ID, PositionAttachParser::parseVoltage);
        ATTACH_FUNCTION.put(VOLTAGE_ATTACH_ID_BEIDOU, PositionAttachParser::parseVoltageBeidou);

        ATTACH_FUNCTION.put(STATUS_ATTACH_INFO, PositionRemoteControlStatusParser::parseStatus);
        ATTACH_FUNCTION.put(REMOTE_CONTROL_STATUS_ATTACH_INFO, PositionRemoteControlStatusParser::parseRemoteControlStatus);

//        ATTACH_FUNCTION.put(ADAS_ALARM_ATTACH_INFO, PositionAttachParser::parseADASAlarm);
//        ATTACH_FUNCTION.put(DSM_ALARM_ATTACH_INFO, PositionAttachParser::parseDSMAlarm);
//        ATTACH_FUNCTION.put(BSD_ALARM_ATTACH_INFO, PositionAttachParser::parseBSDAlarm);
//        ATTACH_FUNCTION.put(HD_ALARM_ATTACH_INFO, PositionAttachParser::parseHDAlarm);

        ATTACH_FUNCTION.put(BASIC_DATA_ATTACH_ID, PositionAttachParser::parseBasicData);
        ATTACH_FUNCTION.put(CAR_DATA_ATTACH_ID, PositionAttachParser::parseCarData);
        ATTACH_FUNCTION.put(TRUCK_DATA_ATTACH_ID, PositionAttachParser::parseTruckData);
        ATTACH_FUNCTION.put(NEW_ENERGY_VEHICLE_DATA_ATTACH_ID, PositionAttachParser::parseNewEnergyVehicleData);
        ATTACH_FUNCTION.put(EXTENDED_PERIPHERAL_DATA_ATTACH_ID, PositionAttachParser::parseExtendedPeripheralData);
        ATTACH_FUNCTION.put(ALARM_AND_DESCRIPTION_DATA_ATTACH_ID, PositionAttachParser::parseAlarmAndDescriptionData);
        ATTACH_FUNCTION.put(BASE_STATION_FB_DATA_ATTACH_ID, PositionAttachParser::parseBaseStationDataFB);
        ATTACH_FUNCTION.put(WIFI_FC_DATA_ATTACH_ID, PositionAttachParser::parseWifiDataFC);
        ATTACH_FUNCTION.put(MEMORY_STATUS_ATTACH_ID, PositionAttachParser::parseMemoryStatusData);

//        ATTACH_FUNCTION.put(VIDEO_ALARM_ID, PositionAttachParser::parseVideoAlarmData);
//        ATTACH_FUNCTION.put(LOSE_VIDEO_SIGNAL_ALARM_STATUE_ID, PositionAttachParser::parseVideoSignalLossData);
//        ATTACH_FUNCTION.put(OBSCURED_VIDEO_SIGNAL_ALARM_STATUE_ID, PositionAttachParser::parseOccludedVideoPictureData);
//        ATTACH_FUNCTION.put(STORAGE_UNIT_FAULT_ALARM_STATUS_ID, PositionAttachParser::parseStorageUnitFailureData);

        ATTACH_FUNCTION.put(STATE_OF_CHARGE_ID,PositionAttachParser::parseElectricQuantity);
        ATTACH_FUNCTION.put(OIL_DATA_ATTACH_ID, PositionAttachParser::oilAttachParser);
        ATTACH_FUNCTION.put(VOLTAGE_ATTACH,PositionAttachParser::parseVoltageG612A);
        ATTACH_FUNCTION.put(ELECTRIC_QUANTITY,PositionAttachParser::parseElectricQuantity);
        // CZ01/CZ02 状态扩展附加信息（0xE7）
        ATTACH_FUNCTION.put(ATTACH_ID_ALARM, PositionAttachParser::parseStatusExtension);

    }

    private static Position parseElectricQuantity(AttachInfo attachInfo, Position position, Terminal terminal) {
        byte[] infoData = attachInfo.getInfoData();
        if (Objects.nonNull(terminal)){
            Integer machineTypeId = terminal.getMachineTypeId();

            if (MachineTypeEnum.S18L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S18LX.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S18LZ.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S18LQ.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S18LP.equalByMachineId(machineTypeId)){
                // 充电状态
                byte[] stateOfCharge = BitOperator.getByteRange(infoData, 0, 1);
                position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,String.valueOf(BitOperator.byteToInteger(stateOfCharge)));
                if (BitOperator.byteToInteger(stateOfCharge) == 0) {
                    position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
                } else {
                    position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
                }
                // 电池百分比
                byte[] percentageOfBattery = BitOperator.getByteRange(infoData, 1,1);
                position.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(BitOperator.byteToInteger(percentageOfBattery)));
            }

            if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G432.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G430.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G440.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G710.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.PD11.equalByMachineId(machineTypeId)
            ){

                // 充电状态
                byte[] stateOfCharge = BitOperator.getByteRange(infoData, 0, 1);
                position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,String.valueOf(BitOperator.byteToInteger(stateOfCharge)));
                // 电池百分比
                byte[] percentageOfBattery = BitOperator.getByteRange(infoData, 1,1);
                position.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(BitOperator.byteToInteger(percentageOfBattery)));
            }

            if (MachineTypeEnum.Y402.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CZ01.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CZ02.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iZ02.equalByMachineId(machineTypeId)
            ){
                // 状态
                byte[] stateByte = BitOperator.getByteRange(infoData, 0, 1);
                int state = BitOperator.byteToInteger(stateByte);
                if (state==0){
                    position.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,EXT_TERMINAL_CHARGING_STATUS_CHARGING);
                }
                // 电量
                byte[] electricQuantityByte = BitOperator.getByteRange(infoData, 1, 1);
                int electricQuantity = BitOperator.byteToInteger(electricQuantityByte);
                position.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(electricQuantity));
            }
        }
        return position;
    }

    public static ThreeParamFunction<AttachInfo, Position, Terminal, Position> getFunction(Short attachId, Terminal terminal) {
        if (!MachineTypeEnum.VEDIA_DEVICE.contains(terminal.getMachineTypeId())) {
            return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
        }
        return DEFAULT_FUNCTION;
    }

    private static Position oilAttachParser(AttachInfo attachInfo, Position position, Terminal terminal) {
        byte[] infoData = attachInfo.getInfoData();
        byte[] stateOfCharge = BitOperator.getByteRange(infoData, 0, 2);
        position.getExDataMap().put(LocationEumDef.Ext_Resistance,String.valueOf(BitOperator.byteToInteger(stateOfCharge)));
        return position;
    }

    private static Position parseVoltageG612A(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        int voltage = BitOperator.byteToInteger(infoData) * 100;
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(voltage));
        return position;
    }

    private static Position parseVoltage(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        // G612 扩展报警定义解析
        if (Objects.nonNull(typeByImei)){
            Integer machineTypeId = typeByImei.getMachineTypeId();
            if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G432.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)){
                int alarmIdentifier = BitOperator.getBitAt(infoData, 0);
                if (alarmIdentifier == 1){
                    position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
                }
                return position;
            }
        }

        int voltage = BitOperator.byteToInteger(infoData) * 10;
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(voltage));
        return position;
    }

    private static Position parseVoltageBeidou(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        Integer machineTypeId = typeByImei.getMachineTypeId();
        if (MachineTypeEnum.S18L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LX.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LZ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LQ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LP.equalByMachineId(machineTypeId)){
            return position;
        }
        byte[] infoData = attachInfo.getInfoData();
        byte[] byteRange = BitOperator.getByteRange(infoData, 0, 2);
        //平台单位是1/1000 v
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, String.valueOf(BitOperator.byteToInteger(byteRange) * 10));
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

    private static Position parseBaseStationData5D(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionBaseStationDataParser.Ext5D.parse(attachInfo, position);
    }

    private static Position parseWifiData54(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionWifiDataParser.Ext54.parse(attachInfo, position);
    }

    private static Position parseBaseStationData53(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionBaseStationDataParser.Ext53.parse(attachInfo, position);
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
     * 解析存储器状态描述数据流
     *
     * @param attachInfo
     * @param position
     * @return
     */
    private static Position parseMemoryStatusData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();
        String byteBit1 = BitOperator.byteToBit(infoData[10]);
        String memoryStatusBit = byteBit1.substring(4);
        int byteToDecimal = BitOperator.ByteToDecimal(memoryStatusBit);
        position.getExDataMap().put(LocationEumDef.MEMORY_STATUS_KEY, Objects.toString(byteToDecimal));
        return position;

    }


    private static Position parseBasicData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        getAttachExtList(attachInfo)
                .forEach(attachInfoExt -> PositionBasicDataAttachParser.getFunction(attachInfoExt.getInfoId())
                        .apply(attachInfoExt, position));

        return position;
    }

    private static Position parseCarData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        try {
            if (MachineTypeEnum.V5.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V6.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V6S.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V7.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V8.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V7PRO.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V6PRO.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V8PRO.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.WEV5.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId())
                    || MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId())
            ){
                return position;
            }
            getAttachExtList(attachInfo)
                    .forEach(attachInfoExt -> PositionVehiclesDataAttachParser.getFunction(attachInfoExt.getInfoId())
                            .apply(attachInfoExt, position));
        }catch (Exception e){
            log.error("OBD parseCarData Error{}",e);
        }
        return position;
    }

    private static Position parseTruckData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        try {
            getAttachExtList(attachInfo)
                    .forEach(attachInfoExt -> PositionVehiclesDataAttachParser.getFunction(attachInfoExt.getInfoId())
                            .apply(attachInfoExt, position));
        }catch (Exception e){
            log.error("OBD parseTruckData Error{}",e);
        }
        return position;
    }

    private static Position parseNewEnergyVehicleData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        getAttachExtList(attachInfo)
                .forEach(attachInfoExt -> PositionEnergyVehicleDataAttachParser.getFunction(attachInfoExt.getInfoId())
                        .apply(attachInfoExt, position));
        return position;
    }

    private static Position parseExtendedPeripheralData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        // TODO
        return position;
    }

    private static Position parseAlarmAndDescriptionData(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        getAttachExtList(attachInfo)
                .forEach(attachInfoExt -> PositionAlarmAndDescriptionDataAttachParser.getFunction(attachInfoExt.getInfoId())
                        .apply(attachInfoExt, position));
        return position;
    }

    private static Position parseBaseStationDataFB(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionBaseStationDataParser.ExtFB.parse(attachInfo, position);
    }

    private static Position parseWifiDataFC(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        return PositionWifiDataParser.ExtFC.parse(attachInfo, position);
    }

    /**
     * 视频相关报警
     * @param attachInfo 位置附加信息
     * @param position 位置信息
     * @return 位置信息
     */
    private static Position parseVideoAlarmData(AttachInfo attachInfo, Position position, Terminal typeByImei){
        if(MachineTypeEnum.VEDIA_DEVICE_CONTAIN.contains(typeByImei.getMachineTypeId())){
            //视频设备解析报警
            return PositionVideoAlarmParser.parse(attachInfo, position);
        }
        //非视频设备返回原数据
        return position;
    }

    /**
     * 视频信号丢失报警状态解析
     * @param attachInfo 位置附加信息
     * @param position 位置信息
     * @return 位置信息
     */
    private static Position parseVideoSignalLossData(AttachInfo attachInfo, Position position, Terminal typeByImei){
        if(MachineTypeEnum.VEDIA_DEVICE.contains(typeByImei.getMachineTypeId())){
            //视频设备解析报警
            byte[] infoData = attachInfo.getInfoData();
            StringBuilder channel = new StringBuilder();
            for(int i = 0; i < ATTACH_INFO_BIT_LENGTH1; i++){
                if(BitOperator.getBitAt(infoData, i) == 1){
                    channel.append(i).append(",");
                }
            }
            if(StringUtil.isNotEmpty(String.valueOf(channel))){
                position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_LOSS_SIGNAL,String.valueOf(channel));
            }
        }
        return position;
    }

    /**
     * 视频画面遮挡报警状态解析
     * @param attachInfo 位置附加信息
     * @param position 位置信息
     * @return 位置信息
     */
    private static Position parseOccludedVideoPictureData(AttachInfo attachInfo, Position position, Terminal typeByImei){
        if(MachineTypeEnum.VEDIA_DEVICE.contains(typeByImei.getMachineTypeId())){
            byte[] infoData = attachInfo.getInfoData();
            StringBuilder channel = new StringBuilder();
            for(int i = 0; i < ATTACH_INFO_BIT_LENGTH1; i++){
                if(BitOperator.getBitAt(infoData, i) == 1){
                    channel.append(i).append(",");
                }
            }
            if(StringUtil.isNotEmpty(String.valueOf(channel))){
                position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_OCCLUDED_VIDEO,String.valueOf(channel));
            }
        }
        return position;
    }

    /**
     * 存储器故障报警状态解析
     * @param attachInfo 位置附加信息
     * @param position 位置信息
     * @return 位置信息
     */
    private static Position parseStorageUnitFailureData(AttachInfo attachInfo, Position position, Terminal typeByImei){
        Integer machineTypeId = typeByImei.getMachineTypeId();
        if(MachineTypeEnum.VEDIA_DEVICE.contains(machineTypeId)){
            byte[] infoData = attachInfo.getInfoData();
            StringBuilder location = new StringBuilder();
            if (MachineTypeEnum.V7PRO.equalByMachineId(machineTypeId)) {
                // V7PRO的储存器在bit2位置
                if(BitOperator.getBitAt(infoData, 2) == 1){
                    location.append(0).append(",");
                }
            } else {
                for(int i = 0; i < ATTACH_INFO_BIT_LENGTH2; i++){
                    if(BitOperator.getBitAt(infoData, i) == 1){
                        location.append(i).append(",");
                    }
                }
            }
            if(StringUtil.isNotEmpty(String.valueOf(location))){
                position.getExDataMap().put(LocationEumDef.EXT_VIDEO_ALARM_STORAGE_FAILURE,String.valueOf(location));
            }
        }
        return position;
    }

    /**
     * CZ01/CZ02 状态扩展附加信息解析（0xE7）
     * 8字节：1-2字节为报警状态，3-4字节为开关状态，5-8字节备用
     *
     * @param attachInfo 位置附加信息
     * @param position 位置信息
     * @param terminal 终端信息
     * @return 位置信息
     */
    private static Position parseStatusExtension(AttachInfo attachInfo, Position position, Terminal terminal) {
        if (terminal == null) {
            return position;
        }

        // 仅处理 CZ01 和 CZ02 型号
        if (!MachineTypeEnum.CZ01.equalByMachineId(terminal.getMachineTypeId())
                && !MachineTypeEnum.CZ02.equalByMachineId(terminal.getMachineTypeId())) {
            log.error("非 CZ01/CZ02 型号，不处理状态扩展附加信息");
            return position;
        }

        byte[] infoData = attachInfo.getInfoData();
        if (infoData.length < 8) {
            log.warn("状态扩展附加信息长度不足，期望8字节，实际{}字节", infoData.length);
            return position;
        }

        // 解析报警状态（1-2字节，WORD，小端序）
        byte[] alarmStatusBytes = BitOperator.getByteRange(infoData, 0, 2);
        int alarmStatus = BitOperator.byteToInteger(alarmStatusBytes);

        // 解析开关状态（3-4字节，WORD，小端序）
        byte[] switchStatusBytes = BitOperator.getByteRange(infoData, 2, 2);
        int switchStatus = BitOperator.byteToInteger(switchStatusBytes);

        // 解析报警状态位（bit0-7，从低位到高位）
        // bit0: 震动报警
        if (BitOperator.getBitAt(alarmStatus, 0) == 1) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }

        // bit1: 呼叫SOS1报警
        if (BitOperator.getBitAt(alarmStatus, 1) == 1) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }

        // bit2: 呼叫SOS2报警
        if (BitOperator.getBitAt(alarmStatus, 2) == 1) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }

        // bit3: 呼叫SOS3报警
        if (BitOperator.getBitAt(alarmStatus, 3) == 1) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
        return position;
    }

}
