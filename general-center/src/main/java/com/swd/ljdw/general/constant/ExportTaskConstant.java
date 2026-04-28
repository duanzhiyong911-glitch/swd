package com.swd.ljdw.general.constant;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.*;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/6 15:44
 */
public class ExportTaskConstant {
    /** 导出类型 */
    public static class ExportType {
        /** 默认值 */
        public static final Integer DEFAULT = 0;
        /** 运行总览 */
        public static final Integer STA_OVERVIEW = 1;
        /** 里程统计 */
        public static final Integer MILEAGE_STA = 2;
        /** 超速详单 */
        public static final Integer OVER_SPEED_DETAIL = 3;
        /** 停留详单 */
        public static final Integer STOP_DETAIL = 4;
        /** ACC统计 */
        public static final Integer ACC_STA = 5;
        /** 行程统计 */
        public static final Integer DISTANCE_STA = 6;
        /** 怠速统计 */
        public static final Integer IDLING_STA = 7;
        /** 离线统计 */
        public static final Integer OFFLINE_STA = 8;
        /** 报警总览 */
        public static final Integer ALARM_OVERVIEW = 9;
        /** 报警统计 */
        public static final Integer ALARM_STA = 10;
        /** 报警详单 */
        public static final Integer ALARM_DETAIL = 11;
        /** 温度统计 */
        public static final Integer TEMPERATURE_STA = 12;
        /** 条码统计 */
        public static final Integer BAR_CODE_STA = 13;
        /** 驾驶行为 */
        public static final Integer DRIVE_STA = 14;
        /** 充电统计 */
        public static final Integer CHARGING_STA = 15;
        /** 出入围栏统计 */
        public static final Integer INOUT_FENCE_STA = 16;
        /** 出入围栏详单 */
        public static final Integer INOUT_FENCE_DETAIL = 17;
        /** 围栏报警详单 */
        public static final Integer ALARM_FENCE_DETAIL = 18;
        /** 线路统计 */
        public static final Integer ALARM_PATH_PLAN_DETAIL = 19;
        /** 人员打卡 */
        public static final Integer PERSON_PUNCH = 20;
        /** 打卡明细 */
        public static final Integer DRIVER_PUNCH_DETAIL = 21;
        /** 打卡汇总 */
        public static final Integer DRIVER_PUNCH_STA = 22;
        /** 驾驶分析 */
        public static final Integer DRIVE_ANALYZE = 23;
        /**
         * 低压报警统计
         */
        public static final Integer ALARM_LOW_VOLTAGE = 24;
        /**
         * 油量总览
         */
        public static final Integer OIL_OVERVIEW = 25;
        /**
         * 温湿度报警统计
         */
        public static final Integer ALARM_TEMP_HUMID_STA = 26;

        /**
         * 围栏超速详单
         */
        public static final Integer ALARM_FENCE_SPEEDING_DETAIL = 27;


        /**
         * 载重分析
         */
        public static final Integer LOAD_ANALYSIS = 28;

        /**
         * 开关门统计
         */
        public static final Integer DOOR_EVENT_STAT = 29;

        /** 需要转置的报表 */
        public static final List<Integer> alarmTypeList = new ArrayList<>(Arrays.asList(ALARM_OVERVIEW, ALARM_STA));
    }

    /** 任务状态 */
    public static class TaskStatus {
        /** 未开始 */
        public static final Integer WAITING_PROCESS = 1;
        /** 执行中 */
        public static final Integer PROCESSING = 2;;
        /** 已完成 */
        public static final Integer FINISH = 3;
        /** 执行失败 */
        public static final Integer FAIL = 4;
        /** 定时任务运行中 */
        public static final Integer TIMED_RUNNING = 5;
    }

    /** 导出方式 */
    public static class ExportMethod {
        /** 手动导出 */
        public static final Integer MANUAL_EXPORT = 1;
        /** 定时任务导出 */
        public static final Integer TIMED_TASK_EXPORT = 2;
    }

    /** 导出格式 */
    public static class ExportFormat {
        /** 手动导出 */
        public static final Integer EXCEL = 1;
        /** 定时任务导出 */
        public static final Integer PDF = 2;
    }

    /** 导出周期 */
    public static class ExportFrequency {
        /** 每日 */
        public static final String DAILY = "1";
        /** 每周 */
        public static final String WEEKLY = "2";
        /** 每月 */
        public static final String MONTHLY = "3";
        /** 按日导出 */
        public static final String DAY = "day";
        /** 按周导出 */
        public static final String WEEK = "week";
    }

    /** 额外参数 */
    public static class ParameterValue {
        /** 停留详单/行程统计/怠速统计/温度统计/出入围栏详单-时间间隔 */
        public static final String TIME_INTERVAL = "timeInterval";
        /** ACC统计-点火/熄火 */
        public static final String ACC = "acc";
        /** 行程统计-行程 */
        public static final String MILEAGE = "mileage";
        /** 行程统计-行驶时长 */
        public static final String DRIVE_TIME = "driveTime";
        /** 行程统计-状态 */
        public static final String STATUS = "status";
        /** 报警总览/报警统计/报警详单-报警类型 */
        public static final String ALARM_TYPE = "alarmType";
        /** 离线统计-开始时间 */
        public static final String OFFLINE_START_TIME = "offlineStartTime";
        /** 离线统计-结束时间 */
        public static final String OFFLINE_END_TIME = "offlineEndTime";
        /** 按日导出 */
        public static final String DAY = "day";
        /** 按周导出 */
        public static final String WEEK = "week";
    }

    public static List<String> paramValueList = new ArrayList<>();

    static {
        paramValueList.add(ParameterValue.TIME_INTERVAL);
        paramValueList.add(ParameterValue.ACC);
        paramValueList.add(ParameterValue.MILEAGE);
        paramValueList.add(ParameterValue.DRIVE_TIME);
        paramValueList.add(ParameterValue.ALARM_TYPE);
        paramValueList.add(ParameterValue.OFFLINE_START_TIME);
        paramValueList.add(ParameterValue.OFFLINE_END_TIME);
        paramValueList.add(ExportFrequency.DAY);
        paramValueList.add(ExportFrequency.WEEK);
        paramValueList.add(ParameterValue.STATUS);
    }

    public static Map<String, String> parseParamValue(String parameterValue) {
        JSONArray jsonArray = JSONArray.parseArray(parameterValue);
        if (Objects.isNull(jsonArray)) {
            return Collections.emptyMap();
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            for (String paramValue : paramValueList) {
                if (jsonObject.containsKey(paramValue)) {
                    map.put(paramValue, jsonObject.getString(paramValue));
                }
            }
        }
        return map;
    }

    public enum AlarmTypeTransEnum {
        /** 报警类型翻译枚举 */
        Alarm_1(1, "Vibration Alarm"),
        Alarm_2(2, "Power Cut Off Alarm"),
        Alarm_3(3, "Low Battery Alarm"),
        Alarm_4(4, "SOS Alarm"),
        Alarm_5(5, "Overspeed Alarm"),
        Alarm_6(6, "GEO Fence Out Alarm"),
        Alarm_7(7, "Displacement Alarm"),
        Alarm_8(8, "External Low-power Alarm"),
        Alarm_9(9, "Out Of Area Alarm"),
        Alarm_10(10, "Disassemble Alarm"),
        Alarm_11(11, "Light Sense Alarm"),
        Alarm_12(12, "Magnetic Alarm"),
        Alarm_13(13, "Tamper Alarm"),
        Alarm_14(14, "Bluetooth Alarm"),
        Alarm_15(15, "Signal Shielding Alarm"),
        Alarm_16(16, "Psedudo Base Satation Alarm"),
        Alarm_17(17, "GEO Fence In Alarm"),
        Alarm_18(18, "GEO Fence In alarm"),
        Alarm_19(19, "GEO Fence Out alarm"),
        Alarm_20(20, "Door-open Alarm"),
        Alarm_21(21, "Fatigue Driving Alarm"),
        Alarm_22(22, "Mortgage In Alarm"),
        Alarm_23(23, "Mortgage Out Alarm"),
        Alarm_24(24, "Mortgage Stay Alarm"),
        Alarm_25(25, "Offline Alarm"),
        Alarm_26(26, "GEO Fence In Alarm"),
        Alarm_27(27, "GEO Fence Out Alarm"),
        Alarm_28(28, "GEO Fence In Alarm"),
        Alarm_29(29, "GEO Fence Out Alarm"),
        Alarm_30(30, "Oil Consumption Alarm"),
        Alarm_31(31, "ACC On Alarm"),
        Alarm_32(32, "ACC Off Alarm"),
        Alarm_33(33, "Collision Alarm"),
        Alarm_36(36, "Tilt Alarm"),
        Alarm_40(40, "High temperature alarm"),
        Alarm_45(45, "Low temperature alarm"),
        Alarm_50(50, "Overvoltage alarm"),
        Alarm_55(55, "Undervoltage alarm"),
        Alarm_60(60, "Parking alarm"),
        Alarm_61(61, "hello!"),
        Alarm_62(62, "Your device has an alarm message, please deal with it in time!"),
        Alarm_63(63, "Equipment name"),
        Alarm_64(64, "Alarm"),
        Alarm_65(65, "Alarm time"),
        Alarm_66(66, "speed"),
        Alarm_67(67, "place"),
        Alarm_68(68, "This is an alarm message. Please do not reply to this message."),
        Alarm_69(69, "Video/Photo"),
        Alarm_76(76, "Voice control alarm"),
        Alarm_77(77, "Terminal pull out alarm"),
        Alarm_78(78, "Terminal insertion alarm"),
        Alarm_79(79, "trailer alarm"),
        Alarm_80(80, "Answer and make phone calls"),
        Alarm_81(81, "Smoking alarm"),
        Alarm_82(82, "Distracted driving"),
        Alarm_83(83, "Driver abnormal"),
        Alarm_84(84, "forward collision"),
        Alarm_85(85, "Lane deviation"),
        Alarm_86(86, "Too close for the car distance"),
        Alarm_87(87, "Video signal loss"),
        Alarm_88(88, "Video screen cover"),
        Alarm_89(89, "Storage unit failure"),
        Alarm_90(90, "Fatigue Driving Alarm"),
        Alarm_91(91, "Forward collision"),
        Alarm_70(70, "Rapid acceleration alarm"),
        Alarm_71(71, "Rapid deceleration alarm"),
        Alarm_72(72, "Sharp turn alarm"),
        Alarm_92(92, "AC turn on the alarm"),
        Alarm_93(93, "AC closure alarm"),
        Alarm_94(94, "The door opens the alarm"),
        Alarm_95(95, "The door closed the alarm"),
        Alarm_96(96, "Seat belt alarm"),
        Alarm_97(97, "Idle alarm"),
        Alarm_101(101, "Drive limitation alarm"),
        Alarm_107(107, "The rear is close to the alarm"),
        Alarm_108(108, "The rear on the left is close to the alarm"),
        Alarm_109(109, "The right side is close to the alarm"),
        Alarm_111(111, "Jammer signal alert"),
        Alarm_118(118, "Rollover Alert"),
        Alarm_121(121, "Insufficient Fuel Alert"),
        Alarm_122(122, "Slight collision alarm"),
        Alarm_123(123, "Medium collision alarm"),
        Alarm_124(124, "Serious collision alarm"),
        Alarm_125(125, "Aux Tank Fuel Alert"),

        ALARM_TYPE_127(127, "Overload Alert"),
        ALARM_TYPE_128(128, "Underload Alert"),
        ALARM_TYPE_500(500, "Load"),
        ;

        private Integer alarmType;

        private String alarmTypeTrans;

        AlarmTypeTransEnum(Integer alarmType, String alarmTypeTrans) {
            this.alarmType = alarmType;
            this.alarmTypeTrans = alarmTypeTrans;
        }

        public Integer getAlarmType() {
            return alarmType;
        }

        public void setAlarmType(Integer alarmType) {
            this.alarmType = alarmType;
        }

        public String getAlarmTypeTrans() {
            return alarmTypeTrans;
        }

        public void setAlarmTypeTrans(String alarmTypeTrans) {
            this.alarmTypeTrans = alarmTypeTrans;
        }
    }

    public static String getAlarmTypeTrans(Integer alarmType) {
        String alarmTypeTrans = null;
        for (AlarmTypeTransEnum alarmTypeTransEnum : AlarmTypeTransEnum.values()) {
            if (alarmTypeTransEnum.getAlarmType().equals(alarmType)) {
                alarmTypeTrans = alarmTypeTransEnum.getAlarmTypeTrans();
            }
        }
        return alarmTypeTrans;
    }

    public enum ExportTypeTrans {
        /** 导出类型 */
        STA_OVERVIEW(1, 254),
        MILEAGE_STA(2, 255),
        OVER_SPEED_DETAIL(3, 256),
        STOP_DETAIL(4, 257),
        ACC_STA(5, 60),
        DISTANCE_STA(6, 258),
        IDLING_STA(7, 259),
        OFFLINE_STA(8, 260),
        ALARM_OVERVIEW(9, 261),
        ALARM_STA(10, 262),
        ALARM_DETAIL(11, 263),
        TEMPERATURE_STA(12, 264),
        BAR_CODE_STA(13, 265),
        DRIVE_STA(14, 266),
        CHARGING_STA(15, 267),
        INOUT_FENCE_STA(16, 268),
        INOUT_FENCE_DETAIL(17, 269),
        ALARM_FENCE_DETAIL(18, 270),
        ALARM_PATH_PLAN_DETAIL(19, 271),
        PERSON_PUNCH(20, 272),
        DRIVER_PUNCH_DETAIL(21, 273),
        DRIVER_PUNCH_STA(22, 274),
        DRIVE_ANALYZE(23, 533),
        ALARM_LOW_VOLTAGE_STA(24, 534),
        OIL_OVERVIEW(25, 535),
        ALARM_TEMP_HUMID_STA(26, 536),
        ALARM_FENCE_SPEEDING_DETAIL(27, 537),
        LOAD_ANALYSIS(28, 538),
        ;
        /** 导出类型 */
        private Integer exportType;
        /** 翻译编码 */
        private Integer tranCode;

        ExportTypeTrans(Integer exportType, Integer tranCode) {
            this.exportType = exportType;
            this.tranCode = tranCode;
        }

        public Integer getExportType() {
            return exportType;
        }

        public void setExportType(Integer exportType) {
            this.exportType = exportType;
        }

        public Integer getTranCode() {
            return tranCode;
        }

        public void setTranCode(Integer tranCode) {
            this.tranCode = tranCode;
        }
    }

    public static Integer getExportTypeTran(Integer exportType) {
        Integer exportTypeTran = null;
        for (ExportTypeTrans exportTypeTrans : ExportTypeTrans.values()) {
            if (Objects.equals(exportTypeTrans.getExportType(), exportType)) {
                exportTypeTran =  exportTypeTrans.getTranCode();
            }
        }
        return exportTypeTran;
    }

}
