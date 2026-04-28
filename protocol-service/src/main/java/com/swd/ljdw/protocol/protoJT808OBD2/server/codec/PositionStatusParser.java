package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.BitOperator;

import java.util.Objects;

import static com.swd.ljdw.protocol.constant.LocationEumDef.Ext_PUNCH_IN;
import static com.swd.ljdw.protocol.constant.LocationEumDef.Ext_PUNCH_OUT;

/**
 * @author LSY
 * @since 2022/9/14
 */
public class PositionStatusParser {
    // 状态标识位
    /** 0: ACC关;1:ACC开 **/
    public static final int ACC_STATUS_INDEX = 0;
    /** 0:未定位;1:定位 **/
    public static final int POINTED_STATUS_INDEX = ACC_STATUS_INDEX + 1;
    /** 0:北纬:1:南纬 **/
    public static final int NORTH_STATUS_INDEX = POINTED_STATUS_INDEX + 1;
    /** 0:东经;1:西经 **/
    public static final int WEST_STATUS_INDEX = NORTH_STATUS_INDEX + 1;
    /** 0:运营状态:1:停运状态 **/
    public static final int OPERATION_STATUS_INDEX = WEST_STATUS_INDEX + 1;
    /** 0:经纬度未经保密插件加密;l:经纬度已经保密插件加密 **/
    public static final int LONGITUDE_AND_LATITUDE_ENCRYPTION_STATUS_INDEX = OPERATION_STATUS_INDEX + 1;
    /** 设防 **/
    public static final int LOCK_STATUS_INDEX = LONGITUDE_AND_LATITUDE_ENCRYPTION_STATUS_INDEX + 1;
    /** 保留 **/
    public static final int RESERVE_7_STATUS_INDEX = LOCK_STATUS_INDEX + 1;
    /** 保留 **/
    public static final int RESERVE_8_STATUS_INDEX = RESERVE_7_STATUS_INDEX + 1;
    /** 保留 **/
    public static final int RESERVE_9_STATUS_INDEX = RESERVE_8_STATUS_INDEX + 1;
    /** 0:车辆油路正常:1:车辆油路断开 **/
    public static final int OIL_CIRCUIT_DISCONNECTED_STATUS_INDEX = RESERVE_9_STATUS_INDEX + 1;
    /** 0:车辆电路正常:1:车辆电路断开 **/
    public static final int CIRCUIT_DISCONNECTED_STATUS_INDEX = OIL_CIRCUIT_DISCONNECTED_STATUS_INDEX + 1;
    /** 0:车门解锁；1：车门加锁 **/
    public static final int DOOR_LOCKED_STATUS_INDEX = CIRCUIT_DISCONNECTED_STATUS_INDEX + 1;
    /** 0:正常模式；  1:维修模式 **/
    public static final int SERVICE_MODE_STATUS_INDEX = DOOR_LOCKED_STATUS_INDEX + 1;
    /** 0：WIFI关闭；1:WIFI开启 **/
    public static final int WIFI_STATUS_INDEX = SERVICE_MODE_STATUS_INDEX + 1;
    /** 0：胎压433模块正常；1：胎压433模块异常 **/
    public static final int ABNORMAL_TIRE_PRESSURE_STATUS_INDEX = WIFI_STATUS_INDEX + 1;
    /** 0：蓝牙正常；1：蓝牙异常 **/
    public static final int BLUETOOTH_ERROR_STATUS_INDEX = ABNORMAL_TIRE_PRESSURE_STATUS_INDEX + 1;


    static void parseStatus(byte[] statusFlag, Position position, Terminal typeByImei) {
        parseAcc(statusFlag, position,typeByImei);
        parsePointed(statusFlag, position);
        parseLock(statusFlag, position);
        parseOilCircuitDisconnected(statusFlag, position);
        parseCircuitDisconnected(statusFlag, position);
        parseTheLatAndLonStates(statusFlag, position);
        parseY402ExtInfo(statusFlag, position,typeByImei);
    }

    /**
     * 解析打卡状态
     */
    private static void parseY402ExtInfo(byte[] statusFlag, Position position, Terminal typeByImei) {
        if (!Objects.isNull(typeByImei)){
            Integer machineTypeId = typeByImei.getMachineTypeId();
            if (MachineTypeEnum.Y402.equalByMachineId(machineTypeId)){
                int clockingStatus = BitOperator.getBitAt(statusFlag, 30);
                int clockOutStatus = BitOperator.getBitAt(statusFlag, 31);
                if (clockingStatus==1){
                    // 上班打卡
                    position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, Ext_PUNCH_IN+"");
                    // 打卡时间
                    position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, Objects.toString(position.getLongTime()));
                }
                if (clockOutStatus==1){
                    // 上班打卡
                    position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, Ext_PUNCH_OUT+"");
                    // 打卡时间
                    position.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, Objects.toString(position.getLongTime()));
                }
            }
        }
    }

    private static void parseTheLatAndLonStates(byte[] statusFlag, Position position) {

        position.addStatus(Objects.toString(PositionStatus.STATUS_SWON));
    }

    private static void parseCircuitDisconnected(byte[] statusFlag, Position position) {
        int circuitDisconnected = BitOperator.getBitAt(statusFlag, CIRCUIT_DISCONNECTED_STATUS_INDEX);
        if (isValid(circuitDisconnected)) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_SWON));
        }
    }

    private static void parseOilCircuitDisconnected(byte[] statusFlag, Position position) {
        int oilCircuitDisconnected = BitOperator.getBitAt(statusFlag, OIL_CIRCUIT_DISCONNECTED_STATUS_INDEX);
        if (isValid(oilCircuitDisconnected)) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_OILOFF));
        }
    }

    /**
     * 仅有G510、G610有使用此状态位
     * <p/>
     * 其他型号的过滤查看
     * {@link PositionParser#postHandle(Position, Terminal)}
     * @param statusFlag 状态标识
     * @param position 位置信息
     */
    private static void parseLock(byte[] statusFlag, Position position) {
        int lock = BitOperator.getBitAt(statusFlag, LOCK_STATUS_INDEX);
        if (isValid(lock)) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_LOCK));
        } else {
            position.addStatus(Objects.toString(PositionStatus.STATUS_UNLOCK));
        }
    }

    private static void parsePointed(byte[] statusFlag, Position position) {
        int pointed = BitOperator.getBitAt(statusFlag, POINTED_STATUS_INDEX);
        position.setIsPointed(isValid(pointed));
        if (position.getIsPointed()) {
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        } else {
            position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        }
    }

    private static void parseAcc(byte[] statusFlag, Position position, Terminal typeByImei) {
        if (!Objects.isNull(typeByImei)){
            Integer machineTypeId = typeByImei.getMachineTypeId();
            if (MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G432.equalByMachineId(machineTypeId)){
                position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "-1");
            }
        }
        int acc = BitOperator.getBitAt(statusFlag, ACC_STATUS_INDEX);
        if (isValid(acc)) {
            position.addStatus(Objects.toString(PositionStatus.STATUS_ACCON));
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Acc_On_Stop));
        } else {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Ext_Acc_Off));
        }
    }

    /**
     * 状态位是否有效
     * @param bit 状态位
     * @return 是否有效
     */
    public static boolean isValid(int bit) {
        return bit == 1;
    }
}
