package com.swd.ljdw.commons.constant;

import com.swd.ljdw.commons.pojo.CarAlarmType;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zcone
 */
public enum AlarmTypeEnum {

    /** 报警类型枚举 */
    UNKNOWN(0, "未知报警", 174),
    ALARM_1(1, "震动报警", 146),
    ALARM_2(2, "断电报警", 123),
    ALARM_3(3, "低电报警", 149),
    ALARM_4(4, "SOS求救", 148),
    ALARM_5(5, "超速报警", 122),
    ALARM_6(6, "出围栏报警", 124),
    ALARM_7(7, "位移报警", 153),
    ALARM_8(8, "外电低电报警", 125),
    ALARM_9(9, "出区域报警", 126),
    ALARM_10(10, "拆机报警", 147),
    ALARM_11(11, "光感报警", 127),
    ALARM_12(12, "磁感报警", 128),
    ALARM_13(13, "防拆报警", 129),
    ALARM_14(14, "蓝牙报警", 130),
    ALARM_15(15, "信号屏蔽报警", 131),
    ALARM_16(16, "伪基站报警", 132),
    ALARM_17(17, "入围栏报警", 133),
    ALARM_18(18, "入围栏报警", 133),
    ALARM_19(19, "出围栏报警", 124),
    ALARM_20(20, "车门打开报警", 134),
    ALARM_21(21, "疲劳驾驶报警", 135),
    ALARM_22(22, "入二押点告警",136),
    ALARM_23(23, "出二押点告警",137),
    ALARM_24(24, "停留超时告警",138),
    ALARM_25(25, "终端离线告警", 139),
    ALARM_26(26, "入围栏告警", 133),
    ALARM_27(27, "出围栏告警", 124),
    ALARM_28(28, "入电子围栏告警", 133),
    ALARM_29(29, "出电子围栏告警", 124),
    ALARM_30(30, "主油箱偷油告警", 401),
    ALARM_31(31, "ACC开启报警", 144),
    ALARM_32(32, "ACC关闭报警", 143),
    ALARM_33(33, "碰撞报警", 140),
    ALARM_34(34, "上班迟到报警", 186),
    ALARM_35(35, "下班早退报警", 175),
    ALARM_37(37, "倾斜报警", 141),
    ALARM_40(40, "高温报警", 142),
    ALARM_45(45, "低温报警", 145),
    ALARM_50(50, "过压报警", 112),
    ALARM_55(55, "欠压报警", 154),
    ALARM_60(60, "停车报警", 119),
    ALARM_70(70, "急加速报警", 150),
    ALARM_71(71, "急减速报警", 151),
    ALARM_72(72, "急转弯报警", 152),
    ALARM_73(73, "路径规划偏离报警", 176),
    ALARM_74(74, "路径规划超速报警", 177),
    ALARM_75(75, "停车超时报警", 187),
    ALARM_76(76, "声控报警", 188),
    ALARM_77(77, "终端拔出报警", 189),
    ALARM_78(78, "终端插入报警", 190),
    ALARM_79(79, "拖车报警", 60061),
    ALARM_80(80, "接打电话报警", 191),
    ALARM_81(81, "抽烟报警", 192),
    ALARM_82(82, "分神驾驶报警", 193),
    ALARM_83(83, "驾驶员异常报警", 194),
    ALARM_85(85, "车道偏移报警", 195),
    ALARM_86(86, "车距过近报警", 196),
    ALARM_87(87, "视频信号丢失", 197),
    ALARM_88(88, "视频画面遮挡", 198),
    ALARM_89(89, "存储单元故障", 199),
    ALARM_90(90, "疲劳驾驶", 204),
    ALARM_91(91, "前向碰撞报警", 205),
    ALARM_92(92, "AC开启报警", 206),
    ALARM_93(93, "AC关闭报警", 207),
    ALARM_94(94, "车门开启报警", 208),
    ALARM_95(95, "车门关闭报警", 209),
    ALARM_96(96, "未系安全带", 359),
    ALARM_97(97, "怠速报警", 351),
    ALARM_98(98, "蓝牙断开报警", 360),
    ALARM_99(99, "紧急求助报警", 361),
    ALARM_100(100, "经过普通围栏报警", 362),
    ALARM_101(101, "受限驾驶报警", 352),
    ALARM_107(107, "后方接近报警",353),
    ALARM_108(108, "左侧后方接近报警",354),
    ALARM_109(109, "右侧后方接近报警",355),
    ALARM_111(111, "防干扰报警",356),
    ALARM_114(114, "围栏超速报警",357),
    ALARM_115(115, "区域超速报警",363),
    ALARM_116(116, "子标签高温报警",364),
    ALARM_117(117, "子标签低温报警",365),
    ALARM_118(118, "侧翻报警", 358),
    LOW_OIL_ALARM(121, "低油报警", 383),
    ALARM_122(122, "轻微碰撞报警", 61073),
    ALARM_123(123, "中等碰撞报警", 61074),
    ALARM_124(124, "严重碰撞报警", 61075),
    ALARM_125(125, "副油箱偷油告警", 402),
    ALARM_127(127, "超载报警", 438),
    ALARM_128(128, "空载报警", 439),
    ALARM_134(134, "跌落报警", 499),
    ALARM_132(132, "停车超时报警", 777),
    ALARM_136(136, "落水报警", 4988),
    ALARM_137(137, "非法开门报警", 1388),
    ALARM_138(138, "开门超时报警", 1389),
    ;

    /** 报警类型 */
    private Integer alarmType;

    /** 报警名称 */
    private String alarmName;

    /** 翻译code */
    private Integer tranCode;

    /**
     * 告警类型所有语言的翻译
     */
    public static final Map<Integer, Integer> ALARM_TYPE_TRANS;

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.ALARM;

    static {
        ALARM_TYPE_TRANS = Arrays.stream(AlarmTypeEnum.values()).collect(Collectors.toMap(AlarmTypeEnum::getAlarmType, AlarmTypeEnum::getTranCode));
    }

    AlarmTypeEnum(Integer alarmType, String alarmName, Integer tranCode) {
        this.alarmType = alarmType;
        this.alarmName = alarmName;
        this.tranCode = tranCode;
    }

    public Integer getAlarmType() {
        return alarmType;
    }

    public void setAlarmType(Integer alarmType) {
        this.alarmType = alarmType;
    }

    public String getAlarmName() {
        return alarmName;
    }

    public void setAlarmName(String alarmName) {
        this.alarmName = alarmName;
    }

    public Integer getTranCode() {
        return tranCode;
    }

    public void setTranCode(Integer tranCode) {
        this.tranCode = tranCode;
    }

    /**
     * 国际化由前台处理
     */
    public static List<CarAlarmType> getAlarmTypes() {
        List<CarAlarmType> alarmTypes = new ArrayList<>();
        for (AlarmTypeEnum alarmEnum : AlarmTypeEnum.values()) {
            alarmTypes.add(CarAlarmType.builder()
                    .type(alarmEnum.getAlarmType())
                    .name(alarmEnum.getAlarmName())
                    .isOpen(Boolean.TRUE)
                    .build());
        }
        return alarmTypes;
    }

    public static AlarmTypeEnum convert(Integer value) {
        return Stream.of(values())
                .filter(bean -> bean.alarmType.equals(value))
                .findAny()
                .orElse(UNKNOWN);
    }

    public static AlarmTypeEnum convert(String description) {
        return Stream.of(values())
                .filter(bean -> String.valueOf(bean.alarmType).equals(description))
                .findAny()
                .orElse(UNKNOWN);
    }

}
