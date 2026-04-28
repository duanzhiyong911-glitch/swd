package com.swd.ljdw.protocol.protoTeltonika.constant;

import com.swd.ljdw.protocol.protoTeltonika.common.UnitsConverter;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPosition;
import io.netty.buffer.ByteBuf;
import io.netty.util.AttributeKey;

import java.util.*;
import java.util.function.BiConsumer;

public class TeltonikaConstant {

    public static final int LOGIN_REPLY= 0x01;
    public static final int ALV_DATA_LENGTH = 4;
    public static final int CODEC_ID = 8;
    public static final int AVL_DATA_NUNMBER = 9;
    public static final int DATA_LENGTH = 12;
    public static final int DEVICE_REPLY = 0x0E;
    public static final AttributeKey<String> TELTONIKA_IMEI_ATTR_KEY = AttributeKey.valueOf("IMEI");
    public static final String KEY_ORIGINAL = "raw";
    public static final String KEY_INDEX = "index";
    public static final String KEY_HDOP = "hdop";
    public static final String KEY_VDOP = "vdop";
    public static final String KEY_PDOP = "pdop";
    public static final String KEY_SATELLITES = "sat"; // in use
    public static final String KEY_SATELLITES_VISIBLE = "satVisible";
    public static final String KEY_RSSI = "rssi";
    public static final String KEY_GPS = "gps";
    public static final String KEY_ROAMING = "roaming";
    public static final String KEY_EVENT = "event";
    public static final String KEY_ALARM = "alarm";
    public static final String KEY_STATUS = "status";
    public static final String KEY_ODOMETER = "odometer"; // meters
    public static final String KEY_ODOMETER_SERVICE = "serviceOdometer"; // meters
    public static final String KEY_ODOMETER_TRIP = "tripOdometer"; // meters
    public static final String KEY_HOURS = "hours";
    public static final String KEY_STEPS = "steps";
    public static final String KEY_HEART_RATE = "heartRate";
    public static final String KEY_INPUT = "input";
    public static final String KEY_OUTPUT = "output";
    public static final String KEY_IMAGE = "image";
    public static final String KEY_VIDEO = "video";
    public static final String KEY_AUDIO = "audio";

    // The units for the below four KEYs currently vary.
    // The preferred units of measure are specified in the comment for each.
    public static final String KEY_POWER = "power"; // volts
    public static final String KEY_BATTERY = "battery"; // volts
    public static final String KEY_BATTERY_LEVEL = "batteryLevel"; // percentage
    public static final String KEY_FUEL_LEVEL = "fuel"; // liters
    public static final String KEY_FUEL_USED = "fuelUsed"; // liters
    public static final String KEY_FUEL_CONSUMPTION = "fuelConsumption"; // liters/hour

    public static final String KEY_VERSION_FW = "versionFw";
    public static final String KEY_VERSION_HW = "versionHw";
    public static final String KEY_TYPE = "type";
    //点火报警
    public static final String KEY_IGNITION = "ignition";
    public static final String KEY_FLAGS = "flags";
    public static final String KEY_ANTENNA = "antenna";
    public static final String KEY_CHARGE = "charge";
    public static final String KEY_IP = "ip";
    public static final String KEY_ARCHIVE = "archive";
    public static final String KEY_DISTANCE = "distance"; // meters
    public static final String KEY_TOTAL_DISTANCE = "totalDistance"; // meters
    public static final String KEY_RPM = "rpm";
    public static final String KEY_VIN = "vin";
    public static final String KEY_APPROXIMATE = "approximate";
    public static final String KEY_THROTTLE = "throttle";
    public static final String KEY_MOTION = "motion";
    public static final String KEY_ARMED = "armed";
    public static final String KEY_GEOFENCE = "geofence";
    public static final String KEY_ACCELERATION = "acceleration";
    public static final String KEY_DEVICE_TEMP = "deviceTemp"; // celsius
    public static final String KEY_COOLANT_TEMP = "coolantTemp"; // celsius
    public static final String KEY_ENGINE_LOAD = "engineLoad";
    public static final String KEY_OPERATOR = "operator";
    public static final String KEY_COMMAND = "command";
    public static final String KEY_BLOCKED = "blocked";
    public static final String KEY_LOCK = "lock";
    public static final String KEY_DOOR = "door";
    public static final String KEY_AXLE_WEIGHT = "axleWeight";
    public static final String KEY_G_SENSOR = "gSensor";
    public static final String KEY_ICCID = "iccid";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_SPEED_LIMIT = "speedLimit";
    public static final String KEY_DRIVING_TIME = "drivingTime";

    public static final String KEY_DTCS = "dtcs";
    public static final String KEY_OBD_SPEED = "obdSpeed"; // knots
    public static final String KEY_OBD_ODOMETER = "obdOdometer"; // meters

    public static final String KEY_RESULT = "result";

    public static final String KEY_DRIVER_UNIQUE_ID = "driverUniqueId";
    public static final String KEY_CARD = "card";

    // Start with 1 not 0
    public static final String PREFIX_TEMP = "temp";
    public static final String PREFIX_ADC = "adc";
    public static final String PREFIX_IO = "io";
    public static final String PREFIX_COUNT = "count";
    public static final String PREFIX_IN = "in";
    public static final String PREFIX_OUT = "out";

    public static final String ALARM_GENERAL = "general";
    public static final String ALARM_SOS = "sos";
    public static final String ALARM_VIBRATION = "vibration";
    public static final String ALARM_MOVEMENT = "movement";
    public static final String ALARM_LOW_SPEED = "lowspeed";
    public static final String ALARM_OVERSPEED = "overspeed";
    public static final String ALARM_FALL_DOWN = "fallDown";
    public static final String ALARM_LOW_POWER = "lowPower";
    public static final String ALARM_LOW_BATTERY = "lowBattery";
    public static final String ALARM_FAULT = "fault";
    public static final String ALARM_POWER_OFF = "powerOff";
    public static final String ALARM_POWER_ON = "powerOn";
    public static final String ALARM_DOOR = "door";
    public static final String ALARM_LOCK = "lock";
    public static final String ALARM_UNLOCK = "unlock";
    public static final String ALARM_GEOFENCE = "geofence";
    public static final String ALARM_GEOFENCE_ENTER = "geofenceEnter";
    public static final String ALARM_GEOFENCE_EXIT = "geofenceExit";
    public static final String ALARM_GPS_ANTENNA_CUT = "gpsAntennaCut";
    //碰撞检测 1 – 检测到真实碰撞（设备已校准） 2 – 有限碰撞轨迹（设备未校准） 3 - 有限碰撞轨迹（设备已校准） 4 - 完整碰撞轨迹（设备未校准） 5 - 完整碰撞轨迹（设备已校准） 6 - 检测到真实碰撞（设备未校准）
    public static final String ALARM_ACCIDENT = "accident";
    public static final String ALARM_TOW = "tow";
    // 怠速 	 0 – 移动 1 – 空转
    public static final String ALARM_IDLE = "idle";
    public static final String ALARM_HIGH_RPM = "highRpm";
    //1 – 急加速
    public static final String ALARM_ACCELERATION = "hardAcceleration";
    //2 – 急刹车
    public static final String ALARM_BRAKING = "hardBraking";
    //3 – 急转弯
    public static final String ALARM_CORNERING = "hardCornering";
    public static final String ALARM_LANE_CHANGE = "laneChange";
    public static final String ALARM_FATIGUE_DRIVING = "fatigueDriving";
    // 断电 0 – 电池存在，1 – 电池未插入
    public static final String ALARM_POWER_CUT = "powerCut";
    public static final String ALARM_POWER_RESTORED = "powerRestored";
    public static final String ALARM_JAMMING = "jamming";
    public static final String ALARM_TEMPERATURE = "temperature";
    public static final String ALARM_PARKING = "parking";
    public static final String ALARM_BONNET = "bonnet";
    public static final String ALARM_FOOT_BRAKE = "footBrake";
    public static final String ALARM_FUEL_LEAK = "fuelLeak";
    public static final String ALARM_TAMPERING = "tampering";
    public static final String ALARM_REMOVING = "removing";

    public static final int CODEC_GH3000 = 0x07;
    public static final int CODEC_8 = 0x08;
    public static final int CODEC_8_EXT = 0x8E;
    public static final int CODEC_12 = 0x0C;
    public static final int CODEC_13 = 0x0D;
    public static final int CODEC_16 = 0x10;

    public static final Map<Integer, Map<Set<String>, BiConsumer<TeltonikaPosition, ByteBuf>>> PARAMETERS = new HashMap<>();

    private static void register(int id, Set<String> models, BiConsumer<TeltonikaPosition, ByteBuf> handler) {
        PARAMETERS.computeIfAbsent(id, key -> new HashMap<>()).put(models, handler);
    }

    static {
        Set<String> fmbXXX = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("FMB920", "FMB120")));

        register(1, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_IN + 1, b.readUnsignedByte() > 0));
        register(2, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_IN + 2, b.readUnsignedByte() > 0));
        register(3, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_IN + 3, b.readUnsignedByte() > 0));
        register(4, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_IN + 4, b.readUnsignedByte() > 0));
        register(9, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_ADC + 1, b.readUnsignedShort() * 0.001));
        register(10, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_ADC + 2, b.readUnsignedShort() * 0.001));
        register(11, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_ICCID, String.valueOf(b.readLong())));
        register(12, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_FUEL_USED, b.readUnsignedInt() * 0.001));
        register(13, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_FUEL_CONSUMPTION, b.readUnsignedShort() * 0.01));
        register(16, null, (p, b) -> p.set(TeltonikaConstant.KEY_ODOMETER, b.readUnsignedInt()));
        register(17, null, (p, b) -> p.set("axisX", b.readShort()));
        register(18, null, (p, b) -> p.set("axisY", b.readShort()));
        register(19, null, (p, b) -> p.set("axisZ", b.readShort()));
        register(21, null, (p, b) -> p.set(TeltonikaConstant.KEY_RSSI, b.readUnsignedByte()));
        register(24, fmbXXX, (p, b) -> p.setSpeed(UnitsConverter.knotsFromKph(b.readUnsignedShort()).intValue()));
        register(25, null, (p, b) -> p.set("bleTemp1", b.readShort() * 0.01));
        register(26, null, (p, b) -> p.set("bleTemp2", b.readShort() * 0.01));
        register(27, null, (p, b) -> p.set("bleTemp3", b.readShort() * 0.01));
        register(28, null, (p, b) -> p.set("bleTemp4", b.readShort() * 0.01));
        register(30, fmbXXX, (p, b) -> p.set("faultCount", b.readUnsignedByte()));
        register(32, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_COOLANT_TEMP, b.readByte()));
        register(66, null, (p, b) -> p.set(TeltonikaConstant.KEY_POWER, b.readUnsignedShort() * 0.001));
        register(67, null, (p, b) -> p.set(TeltonikaConstant.KEY_BATTERY, b.readUnsignedShort() * 0.001));
        register(68, fmbXXX, (p, b) -> p.set("batteryCurrent", b.readUnsignedShort() * 0.001));
        register(72, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_TEMP + 1, b.readInt() * 0.1));
        register(73, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_TEMP + 2, b.readInt() * 0.1));
        register(74, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_TEMP + 3, b.readInt() * 0.1));
        register(75, fmbXXX, (p, b) -> p.set(TeltonikaConstant.PREFIX_TEMP + 4, b.readInt() * 0.1));
        register(78, null, (p, b) -> {
            long driverUniqueId = b.readLong();
            if (driverUniqueId > 0) {
                p.set(TeltonikaConstant.KEY_DRIVER_UNIQUE_ID, String.format("%016X", driverUniqueId));
            }
        });
        register(80, fmbXXX, (p, b) -> p.set("dataMode", b.readUnsignedByte()));
        register(81, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_OBD_SPEED, b.readUnsignedByte()));
        register(82, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_THROTTLE, b.readUnsignedByte()));
        register(83, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_FUEL_USED, b.readUnsignedInt() * 0.1));
        register(84, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_FUEL_LEVEL, b.readUnsignedShort() * 0.1));
        register(85, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_RPM, b.readUnsignedShort()));
        register(87, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_OBD_ODOMETER, b.readUnsignedInt() * 0.001));
        register(89, fmbXXX, (p, b) -> p.set("fuelLevelPercentage", b.readUnsignedByte()));
        register(90, null, (p, b) -> p.set(TeltonikaConstant.KEY_DOOR, b.readUnsignedShort()));
        register(110, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_FUEL_CONSUMPTION, b.readUnsignedShort() * 0.1));
        register(113, fmbXXX, (p, b) -> p.set(TeltonikaConstant.KEY_BATTERY_LEVEL, b.readUnsignedByte()));
        register(179, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_OUT + 1, b.readUnsignedByte() > 0));
        register(180, null, (p, b) -> p.set(TeltonikaConstant.PREFIX_OUT + 2, b.readUnsignedByte() > 0));
        register(181, null, (p, b) -> p.set(TeltonikaConstant.KEY_PDOP, b.readUnsignedShort() * 0.1));
        register(182, null, (p, b) -> p.set(TeltonikaConstant.KEY_HDOP, b.readUnsignedShort() * 0.1));
        register(199, null, (p, b) -> p.set(TeltonikaConstant.KEY_ODOMETER_TRIP, b.readUnsignedInt()));
        register(200, fmbXXX, (p, b) -> p.set("sleepMode", b.readUnsignedByte()));
        register(205, fmbXXX, (p, b) -> p.set("cid2g", b.readUnsignedShort()));
        register(206, fmbXXX, (p, b) -> p.set("lac", b.readUnsignedShort()));
        register(232, fmbXXX, (p, b) -> p.set("cngStatus", b.readUnsignedByte() > 0));
        register(233, fmbXXX, (p, b) -> p.set("cngUsed", b.readUnsignedInt() * 0.1));
        register(234, fmbXXX, (p, b) -> p.set("cngLevel", b.readUnsignedShort()));
        register(235, fmbXXX, (p, b) -> p.set("oilLevel", b.readUnsignedByte()));
        register(236, null, (p, b) -> {
            p.set(TeltonikaConstant.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaConstant.ALARM_GENERAL : null);
        });
        register(239, null, (p, b) -> p.set(TeltonikaConstant.KEY_IGNITION, b.readUnsignedByte() > 0));
        register(240, null, (p, b) -> p.set(TeltonikaConstant.KEY_MOTION, b.readUnsignedByte() > 0));
        register(241, null, (p, b) -> p.set(TeltonikaConstant.KEY_OPERATOR, b.readUnsignedInt()));
        register(246, fmbXXX, (p, b) -> {
            p.set(TeltonikaConstant.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaConstant.ALARM_TOW : null);
        });
        register(247, fmbXXX, (p, b) -> {
            p.set(TeltonikaConstant.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaConstant.ALARM_ACCIDENT : null);
        });
        register(249, fmbXXX, (p, b) -> {
            p.set(TeltonikaConstant.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaConstant.ALARM_JAMMING : null);
        });
        register(252, fmbXXX, (p, b) -> {
            p.set(TeltonikaConstant.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaConstant.ALARM_POWER_CUT : null);
        });
        register(253, null, (p, b) -> {
            switch (b.readUnsignedByte()) {
                case 1:
                    p.set(TeltonikaConstant.KEY_ALARM, TeltonikaConstant.ALARM_ACCELERATION);
                    break;
                case 2:
                    p.set(TeltonikaConstant.KEY_ALARM, TeltonikaConstant.ALARM_BRAKING);
                    break;
                case 3:
                    p.set(TeltonikaConstant.KEY_ALARM, TeltonikaConstant.ALARM_CORNERING);
                    break;
                default:
                    break;
            }
        });
        register(636, fmbXXX, (p, b) -> p.set("cid4g", b.readUnsignedInt()));
    }

}
