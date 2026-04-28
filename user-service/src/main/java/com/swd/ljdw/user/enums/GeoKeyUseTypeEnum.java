package com.swd.ljdw.user.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public enum GeoKeyUseTypeEnum {
    /** APP-GeoGey应用场景类型 */
    LOGIN("登录", 1, "PC"),

    MSG_BOX1("监控页-车辆信息框", 12, "PC"),
    MSG_BOX2("消息中心-跳转报警信息框", 13, "PC"),
    MSG_BOX3("轨迹回放-车辆停留点", 14, "PC"),

    //单地址
    SINGLE_ADDRESS1("ACC统计-单条查看地址", 15, "PC"),
    SINGLE_ADDRESS2("监控-报警单条查看地址", 16, "PC"),
    SINGLE_ADDRESS3("区域统计-围栏报警", 17, "PC"),
    SINGLE_ADDRESS4("轨迹回放-详情列表", 18, "PC"),
    SINGLE_ADDRESS5("我的客户-设备-最后位置", 19, "PC"),
    SINGLE_ADDRESS6("报警详单-地址字段", 20, "PC"),
    SINGLE_ADDRESS7("条码统计-地址字段", 21, "PC"),
    SINGLE_ADDRESS8("驾驶行为-详情-地址字段", 22, "PC"),
    SINGLE_ADDRESS9("怠速统计-开始位置", 23, "PC"),
    SINGLE_ADDRESS10("油量统计油量变化-详情", 24, "PC"),
    SINGLE_ADDRESS11("超速详单-地址", 25, "PC"),
    SINGLE_ADDRESS12("停留详单-地址", 26, "PC"),
    SINGLE_ADDRESS13("温度统计-地址", 27, "PC"),
    SINGLE_ADDRESS14("行程统计-开始位置", 28, "PC"),
    SINGLE_ADDRESS15("行程统计-结束位置", 29, "PC"),
    SINGLE_ADDRESS16("电压统计-地址", 30, "PC"),
    SINGLE_ADDRESS17("历史回放-停车信息窗", 31, "PC"),
    SINGLE_ADDRESS18("线路统计", 32, "PC"),
    SINGLE_ADDRESS19("画框查车", 33, "PC"),
    SINGLE_ADDRESS20("获取geokey", 34, "PC"),
    SINGLE_ADDRESS21("充电统计-导出", 35, "PC"),
    SINGLE_ADDRESS22("数据导出-地址", 36, "PC"),
    SINGLE_ADDRESS23("司机打卡-地址", 37, "PC"),
    SINGLE_ADDRESS24("温湿度报警统计-报警详情-超温地址", 38, "PC"),

    EXPORT_0("我的客户-导出", 1000, "PC"),
    EXPORT_1("轨迹回放-国外定制用户导出", 1001, "PC"),
    EXPORT_2("事件中心-导出", 1002, "PC"),
    EXPORT_3("超速详单-导出", 1003, "PC"),
    EXPORT_4("停留详单-导出", 1004, "PC"),
    EXPORT_5("ACC统计-导出", 1005, "PC"),
    EXPORT_6("行程统计-导出", 1006, "PC"),
    EXPORT_7("怠速统计-导出", 1007,"PC"),
    EXPORT_8("静止统计-导出", 1008,"PC"),
    EXPORT_9("报警详单-导出", 1009, "PC"),
    EXPORT_10("温湿度报警-导出", 1010, "PC"),
    EXPORT_11("电压统计-导出", 1011, "PC"),
    EXPORT_12("条码统计-导出", 1012, "PC"),
    EXPORT_13("驾驶分析-导出", 1013, "PC"),
    EXPORT_14("抓拍统计-导出", 1014, "PC"),
    EXPORT_15("充电统计-导出", 1015, "PC"),
    EXPORT_16("围栏报警详单-导出", 1016, "PC"),
    EXPORT_17("线路报警详单-导出", 1017,"PC"),
    EXPORT_18("司机打卡明细-导出", 1018,"PC"),
    EXPORT_19("司机打卡汇总-导出", 1019,"PC"),
    EXPORT_20("人员打卡-导出", 1020,"PC"),
    EXPORT_21("离线统计-导出", 1021,"PC"),
    EXPORT_22("温湿度动态统计-导出", 1022,"PC"),
    EXPORT_23("开关门统计-导出", 1023,"PC"),


    APP0("登录", 100, "APP"),
    APP1("停留详单", 101,"APP"),
    APP2("超速详单", 102,"APP"),
    APP3("条码统计", 103,"APP"),
    APP4("ACC统计", 104,"APP"),
    APP5("围栏管理", 105,"APP"),
    APP6("报警列表", 106,"APP"),
    APP7("报警地图展示", 107,"APP"),
    APP8("回放", 108,"APP"),
    APP9("监控", 109,"APP"),
    APP10("追踪", 110,"APP"),
    APP11("回放停留点", 111,"APP"),
    APP12("油量统计", 112,"APP"),
    APP13("电压统计", 113,"APP"),
    APP14("行程记录", 114,"APP"),
    APP15("车辆详情", 115,"APP"),

    // 视频
    VIDEO_APP1("实时视频", 116, "APP"),
    VIDEO_APP2("视频回放", 117, "APP"),
    VIDEO_APP3("抓拍统计", 118, "APP"),
    VIDEO_APP4("抓拍照片", 119, "APP"),

    // C端
    C_APP1("定位监控", 201, "APP"),
    C_APP2("车辆详情", 202,"APP"),
    C_APP3("轨迹回放", 203,"APP"),
    C_APP4("回放停留点", 204,"APP"),
    C_APP5("行程记录", 205,"APP"),
    C_APP6("围栏列表", 206,"APP"),
    C_APP7("报警列表", 207,"APP"),
    C_APP8("报警地图展示", 208,"APP"),
    C_APP9("停留详单", 209,"APP"),
    C_APP10("超速详单", 210,"APP");




    private String businessName;
    private Integer code;
    private String clientType;

    GeoKeyUseTypeEnum(String businessName, Integer code, String clientType) {
        this.businessName = businessName;
        this.code = code;
        this.clientType = clientType;
    }

    public static boolean contain(Integer code){
        if(code == null){
            return false;
        }
        for (GeoKeyUseTypeEnum value : values()) {
            if(Objects.equals(value.code, code)){
                return true;
            }
        }
        return false;
    }

    /**
     * 获取所有导出类型的集合
     * @return 包含所有EXPORT_开头枚举值的Set集合
     */
    public static List<Integer> getExportTypesAsList() {
        return Arrays.stream(GeoKeyUseTypeEnum.values())
                .filter(type -> type.name().startsWith("EXPORT_"))
                .map(GeoKeyUseTypeEnum::getCode)
                .collect(Collectors.toList());
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }
}
