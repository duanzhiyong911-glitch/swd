package com.swd.ljdw.commons.enums;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 自定义配置字段字典
 *
 * @author lrk
 * @date 2025/12/5
 */
@Getter
@AllArgsConstructor
public enum CustomConfigurationFieldDictEnum {

    NOTHING(1,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "无", 1473,
            " 选择无时将不显示", 1474,
            null, null,
            null,
            false,
            false),
    DEVICE_NAME(2,
            Lists.newArrayList(DisplayLocationTypeEnum.TITLE, DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "设备名称", TabelHeadersTranscodeConstant.DEVICE_NAME,
            "设备详情填写的名称", 1410,
            "car-362514", null,
            null,
            null,
            null),
    IMEI(3,
            Lists.newArrayList(DisplayLocationTypeEnum.TITLE, DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "IMEI", null,
            "设备唯一识别码", 1412,
            "123456789012345", null,
            null,
            null,
            null),
    CAR_NO(4,
            Lists.newArrayList(DisplayLocationTypeEnum.TITLE, DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "车牌号", TabelHeadersTranscodeConstant.PLATE_NO,
            "设备详情填写的车牌号码", 1413,
            "BJ6666", null,
            null,
            null,
            null),
    MACHINE_MODEL(5,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "设备型号", TabelHeadersTranscodeConstant.MACHINE_TYPE,
            "设备所属的型号", 1414,
            "R12L", null,
            null,
            null,
            null),
    MACHINE_TYPE(6,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "设备类型", 40000,
            "设备所属的类型", 1415,
            "有线", 40005,
            null,
            null,
            null),
    SIM(7,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "SIM号码", TabelHeadersTranscodeConstant.SIM_CARD,
            "设备详情填写的SIM号码", 1416,
            "1440407448001", null,
            null,
            null,
            null),
    ICCID(8,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "ICCID", TabelHeadersTranscodeConstant.ICCID,
            "设备详情获取的ICCID", 1417,
            "89592002000021711411", null,
            null,
            null,
            null),
    ADDRESS(9,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "地址", TabelHeadersTranscodeConstant.ADDRESS,
            "设备上传的实时经纬度解析后的地址信息", 1418,
            "Bolivar Drive, Mc Kean, Pennsylvania, United States", null,
            null,
            null,
            null),
    LONGITUDE_AND_LATITUDE(10,
            Lists.newArrayList(DisplayLocationTypeEnum.SUB_TITLE, DisplayLocationTypeEnum.BOTTOM_CONTENT),
            "经纬度", 246,
            "设备上传的实时经纬度", 1471,
            "2.359617,48.816117", null,
            null,
            null,
            null),
    TODAY_MILEAGE(11,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "今日里程", TabelHeadersTranscodeConstant.MILEAGE_TODAY,
            "设备今天在平台的行驶里程", 1419,
            "412.56", null,
            "今日里程@3x.png",
            true,
            true),
    TOTAL_MILEAGE(12,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "总里程", 1485,
            "设备在平台的总行驶里程", 1420,
            "11425.23", null,
            "总里程@3x.png",
            false,
            true),
    POINT_TIME(13,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "定位时间", 20,
            "设备最近一次卫星定位时间", 1486,
            "2025-11-10 17:52:15", null,
            "定位时间@3x.png",
            true,
            true),
    HEART_TIME(14,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "信号时间", 1421,
            "设备最近一次和平台通信时间", 1422,
            "2025-11-10 17:52:15", null,
            "时间信号@3x.png",
            false,
            true),
    POINT_TYPE(15,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "定位方式", TabelHeadersTranscodeConstant.POSITIONING_MODE,
            "设备上传最新点位的定位方式", 1423,
            "卫星定位", 611,
            "定位方式@3x.png",
            true,
            true),
    COMMUNICATION_MODE(16,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "通讯方式", 1424,
            "设备上传最新点位的通讯方式", 1425,
            "蜂窝网络", 1426,
            "通讯方式@3x.png",
            false,
            true),
    ACC(17,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "ACC", null,
            "车辆ACC的实时状态及持续时间", 1427,
            "开（1时23分）", 1428,
            "ACC@3x.png",
            true,
            true),
    BATTERY_POWER(18,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "电池电量", 1429,
            "设备最新的电量信息及充电状态，仅对带电池设备生效", 1430,
            "98%", null,
            "电池电量@3x.png",
            false,
            true),
    CHARGING_MODE(19,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "充电方式", 1431,
            "设备上传的充电方式，仅对支持的设备生效", 1432,
            "太阳能充电", 1482,
            "充电方式@3x.png",
            false,
            true),
    OIL_ELECTRICITY_STATUS(20,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "油电状态", 1434,
            "设备回传的最后一次心跳包中告知的油电状态", 1435,
            "断油电", 60903,
            "油电状态@3x.png",
            false,
            true),
    DOOR_STATUS(21,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "车门状态", 1436,
            "车门开关最新信息，仅对支持的设备生效", 1487,
            "关", 400,
            "车门状态@3x.png",
            false,
            true),
    AC_STATUS(22,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "AC状态", 1438,
            "空调开关最新信息，仅对支持的设备生效", 1439,
            "关", 400,
            "AC状态@3x.png",
            false,
            true),
    SIGNAL_STATIS(23,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "信号状态", 1440,
            "设备当前GSM信号强度及值，取值范围【0，31】", 1441,
            "强", 1479,
            "信号状态@3x.png",
            false,
            true),
    MAIN_FUEL_TANK(24,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "油量（主）", 1443,
            "平台记录车辆主油箱实际的剩余油量和百分比", 1444,
            "384L(96%)", null,
            "主油箱@3x.png",
            false,
            true),
    AUXILIARY_FUEL_TANK(25,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "油量（副）", 1445,
            "平台记录车辆副油箱实际的剩余油量和百分比", 1446,
            "98L(24%)", null,
            "副油箱@3x.png",
            false,
            true),
    TEMPERATURE(26,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "温度", TabelHeadersTranscodeConstant.TEMPERATURE,
            "设备上传的实时温度，仅对支持的设备生效", 1447,
            "26°C", null,
            "温度@3x.png",
            false,
            true),
    SUB_TEMPERATURE(27,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "子温度", 1448,
            "子标签设备上传的实时温度，包含多个子标签信息，仅对支持的设备生效", 1449,
            "28°C 20°C", null,
            "子温度@3x.png",
            false,
            true),
    HUMIDITY(28,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "湿度", TabelHeadersTranscodeConstant.HUMIDITY,
            "设备上传的实时湿度，仅对支持的设备生效", 1450,
            "41%", null,
            "湿度@3x.png",
            false,
            true),
    SUB_HUMIDITY(29,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "子湿度", 1451,
            "子标签设备上传的实时湿度，包含多个子标签信息，仅对支持的设备生效", 1452,
            "36% 32% 36%", null,
            "子湿度@3x.png",
            false,
            true),
    LOAD(30,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "载重", TabelHeadersTranscodeConstant.LOAD,
            "设备上传的载重信息，仅对支持的设备生效", 1453,
            "3.01t", null,
            "载重@3x.png",
            false,
            true),
    VOLTAGE(31,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "电压", TabelHeadersTranscodeConstant.VOLTAGE,
            "设备外接的电压，仅对支持的设备生效", 1454,
            "12.42V", null,
            "电压@3x.png",
            false,
            true),
    RESISTANCE(32,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "电阻", 1455,
            "设备上传的电阻信息，仅对支持的设备生效", 1456,
            "160Ω", null,
            "电阻@3x.png",
            false,
            true),
    TF1(33,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "TF1", null,
            "设备插入内存卡状态，仅对支持的设备生效", 1457,
            "正常", MemoryStatusEnum.NORMAL.getTransCode(),
            "TF卡1@3x.png",
            false,
            true),
    TF2(34,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "TF2", null,
            "设备插入内存卡状态，仅对支持的设备生效", 1457,
            "未接入",  MemoryStatusEnum.NOT_CONNECTED.getTransCode(),
            "TF卡2@3x.png",
            false,
            true),
    DOOR_CONTACT_1(35,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "门磁1", 1458,
            "状态包含开和关，仅对支持的设备生效", 1459,
            "开", 321,
            "门磁@3x.png",
            false,
            true),
    DOOR_CONTACT_2(36,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "门磁2", 1460,
            "状态包含开和关，仅对支持的设备生效", 1459,
            "关", 400,
            "门磁@3x.png",
            false,
            true),
    SATELLITE_COUNT(37,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "卫星数量", 1461,
            "设备当前 GNSS 定位锁定卫星颗数（仅 GPS 卫星），仅对支持的设备生效", 1462,
            "4", null,
            "卫星数量@3x.png",
            false,
            true),
    GPS_SATELLITE_SIGNAL(38,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "GPS卫星信号", 1463,
            "设备上传的GPS卫星信号，仅对支持的设备生效", 1464,
            "10dBm", null,
            "GPS@3x.png",
            false,
            true),
    BDS_SATELLITE_SIGNAL(39,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "BDS卫星信号", 1465,
            "设备上传的北斗（BDS）卫星信号，仅对支持的设备生效", 1466,
            "10dBm", null,
            "BDS@3x.png",
            false,
            true),
    GLO_SATELLITE_SIGNAL(40,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "GLO卫星信号", 1467,
            "设备上传的（Glonass）GLO卫星信号，仅对支持的设备生效", 1468,
            "0dBm", null,
            "GLO@3x.png",
            false,
            true),
    GLS_SATELLITE_SIGNAL(41,
            Lists.newArrayList(DisplayLocationTypeEnum.SENSOR),
            "GLS卫星信号", 1469,
            "设备上传的（Galileo）GLS卫星信号，仅对支持的设备生效", 1470,
            "0dBm", null,
            "GLS@3x.png",
            false,
            true),
    ;

    /**
     * 监控列表
     */
    public static final Integer MODULE_LIST = 1;

    /**
     * 监控地图
     */
    public static final Integer MODULE_MAP = 2;

    /**
     * 工具浮窗
     */
    public static final Integer MODULE_TOOL_FLOAT = 3;

    public static List<Integer> getAllTransCodes() {
        return Arrays.stream(CustomConfigurationFieldDictEnum.values())
                .flatMap(v ->
                        Lists.newArrayList(v.getFieldNameTransCode(), v.getFieldDescTransCode(), v.getValueExampleTransCode()).stream())
                .collect(Collectors.toList());
    }

    public static List<Integer> getAllSensor() {
        return Arrays.stream(CustomConfigurationFieldDictEnum.values())
                .map(v -> {
                    if (v.getDisplayLocationTypes().contains(DisplayLocationTypeEnum.SENSOR)) {
                        return v.getId();
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public static List<Integer> getOpenSensor(Integer moduleType) {
        return Arrays.stream(CustomConfigurationFieldDictEnum.values())
                .map(v -> {
                    if (v.getDisplayLocationTypes().contains(DisplayLocationTypeEnum.SENSOR)) {
                        Boolean isOpen = isModuleList(moduleType) ? v.getIsListOpenSensor() : v.getIsMapOpenSensor();
                        if (isOpen) {
                            return v.getId();
                        }
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public static Boolean isModuleList(Integer moduleType) {
        return Objects.equals(moduleType, MODULE_LIST);
    }

    /**
     * 唯一标识
     */
    private final Integer id;

    /**
     * APP展示位置类型
     */
    private final List<DisplayLocationTypeEnum> displayLocationTypes;

    /**
     * 字段名称
     */
    private final String fieldName;

    /**
     * 字段名称翻译码
     */
    private final Integer fieldNameTransCode;

    /**
     * 字段说明
     */
    private final String fieldDesc;

    /**
     * 字段说明翻译码
     */
    private final Integer fieldDescTransCode;

    /**
     * 字段值示例
     */
    private final String valueExample;

    /**
     * 字段值示例翻译码
     */
    private final Integer valueExampleTransCode;

    /**
     * 图标url
     */
    private final String iconUrl;

    /**
     * 【监控列表】是否默认开启该传感器
     */
    private final Boolean isListOpenSensor;

    /**
     * 【监控地图】是否默认开启该传感器
     */
    private final Boolean isMapOpenSensor;

    @Getter
    @AllArgsConstructor
    public enum DisplayLocationTypeEnum {
        /**
         * 标题
         */
        TITLE(1),
        /**
         * 副标题
         */
        SUB_TITLE(2),

        /**
         * 底部内容
         */
        BOTTOM_CONTENT(3),

        /**
         * 传感器
         */
        SENSOR(4),

        /**
         * 基础信息
         */
        BASE(5),

        /**
         * 工具浮窗
         */
        TOOL_FLOAT(6);

        private final Integer type;
    }


    @Getter
    @AllArgsConstructor
    public enum ConfigTypeEnum {
        /**
         * app端用户自定义配置
         */
        APP(0),

        /**
         * pc端用户自定义配置
         */
        PC(1);

        private final Integer type;
    }

}
