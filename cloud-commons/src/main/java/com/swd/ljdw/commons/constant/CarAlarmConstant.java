package com.swd.ljdw.commons.constant;



import com.swd.ljdw.commons.pojo.CarAlarmType;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * 车辆告警开关（硬件）
 * @author Leon
 * 2017年11月22日 下午2:01:32
 */
public class CarAlarmConstant {
	/** 单车告警总开关 */
	public static Integer CAR_ALARM_PUSH_ALL = 0;
	/** 超速告警 */
	public static Integer CAR_ALARM_PUSH_OVERSPEED = 1;
	/** 电子围栏告警 */
	public static Integer CAR_ALARM_PUSH_GEO = 2;
	/** ACC打火告警 */
	public static Integer CAR_ALARM_PUSH_ACC_OPEN = 3;
	/** ACC熄火告警 */
	public static Integer CAR_ALARM_PUSH_ACC_CLOSE = 4;
	/** 温度开关_0 关闭， 1 开启*/
	public static Integer CAR_TEMPERATURE_SWITCH = 5;
	/** 低温告警 */
	public static Integer CAR_ALARM_LOW_TEMPERATURE = 6;
	/** 高温告警 */
	public static Integer CAR_ALARM_HIGH_TEMPERATURE = 7;
	/** 自定义的静止速度阈值 */
	public static Integer CAR_STATIC_SPEED_VALVE = 8;
	/** 离线告警 */
	public static Integer CAR_ALARM_OFFLINE_SWITCH = 9;
	/** 疲劳驾驶告警 */
	public static Integer CAR_FATIGUE_DRIVING = 10;
	/** 路径规划偏离报警 */
	public static final Integer ALARM_SWITCH_OUTSIDE_THE_PATH = 11;
	/** 路径规划超速报警 */
	public static final Integer ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED = 12;
	/** 油量变化告警 */
	public static final Integer ALARM_SWITCH_OIL_CHANGE = 16;
	/** 怠速显示开关 */
	public static Integer CAR_IDLE_SHOW_OPEN = 20;
	/** 低电（低压）报警开关 */
	public static final Integer ALARM_SWITCH_WITHIN_POWER_LACK = 21;

	/** 离线判定*/
	public static Integer CAR_OFFLINE_SWITCH = 22;

	public static String CAR_ALARM_OVERSPEED_VALUE_DEFAULT = "120";

	public static final List<Integer> CHECK_VALUE_CAR_ALARM_TYPE = new ArrayList<>(Arrays.asList(CAR_ALARM_PUSH_OVERSPEED, CAR_ALARM_LOW_TEMPERATURE,
			CAR_ALARM_HIGH_TEMPERATURE, CAR_STATIC_SPEED_VALVE, CAR_FATIGUE_DRIVING, ALARM_SWITCH_OIL_CHANGE,CAR_OFFLINE_SWITCH,CAR_IDLE_SHOW_OPEN));

	@Getter
	public enum AlarmEnum {
		//报警类型枚举
		ALARM_1(1, "震动报警", false),
		ALARM_2(2, "断电报警", false),
		ALARM_3(3, "低电报警", false),
		ALARM_4(4, "SOS求救", false),
		ALARM_5(5, "超速报警", false),
		ALARM_7(7, "位移报警", false),
		ALARM_10(10, "拆机报警", false),
		ALARM_21(21, "疲劳驾驶", false),
		ALARM_25(25, "离线报警", false),
		ALARM_28(28, "入围栏报警", false),
		ALARM_29(29, "出围栏报警", false),
		ALARM_30(30, "主油箱偷油告警", false),
		ALARM_31(31, "ACC开启报警", false),
		ALARM_32(32, "ACC关闭报警", false),
		ALARM_33(33, "碰撞报警", false),
		ALARM_40(40, "高温报警", false),
		ALARM_45(45, "低温报警", false),
		ALARM_50(50, "过压报警", false),
		ALARM_55(55, "低压报警", false),
		ALARM_60(60, "停车报警", false),
		ALARM_70(70, "急加速报警", false),
		ALARM_71(71, "急减速报警", false),
		ALARM_72(72, "急转弯报警", false),
		ALARM_73(73, "线路偏离报警", false),
		ALARM_74(74, "线路超速报警", false),
//		ALARM_75(75, "停车超时报警", false),
		ALARM_76(76, "声控报警", false),
		ALARM_77(77, "终端拔出报警", false),
		ALARM_78(78, "终端插入报警", false),
		ALARM_79(79, "拖车报警", false),
		ALARM_80(80, "接打电话", false),
		ALARM_81(81, "抽烟报警", false),
		ALARM_82(82, "分神驾驶", false),
		ALARM_83(83, "驾驶员异常", false),
		ALARM_91(91, "前向碰撞报警", false),
		ALARM_85(85, "车道偏移", false),
		ALARM_86(86, "车距过近", false),
		ALARM_87(87, "视频信号丢失", false),
		ALARM_88(88, "视频画面遮挡", false),
		ALARM_89(89, "存储单元故障", false),
		ALARM_90(90, "疲劳驾驶", false),
		ALARM_92(92, "AC开启报警", false),
		ALARM_93(93, "AC关闭报警", false),
		ALARM_94(94, "车门开启报警", false),
		ALARM_95(95, "车门关闭报警", false),
		ALARM_96(96, "未系安全带报警", false),
		ALARM_97(97, "怠速报警", false),
//		ALARM_98(98, "蓝牙断开报警", true),
//		ALARM_99(99, "紧急求助", true),
		ALARM_101(101, "受限驾驶报警", false),
//		ALARM_102(102, "经过普通围栏通知", true),
		ALARM_107(107, "后方接近报警", false),
		ALARM_108(108, "左侧后方接近报警", false),
		ALARM_109(109, "右侧后方接近报警", false),
		ALARM_110(110, "P1电量警告", false),
		ALARM_111(111, "防干扰报警", false),
		ALARM_114(114, "围栏超速报警", false),
		ALARM_116(116, "子标签高温报警", false),
		ALARM_117(117, "子标签低温报警", false),
		ALARM_118(118, "侧翻报警", false),
//		ALARM_119(119, "进入通知", true),
//		ALARM_120(120, "离开通知", true),
		ALARM_121(121, "低油报警", false),
		ALARM_122(122, "轻微碰撞报警", false),
		ALARM_123(123, "中等碰撞报警", false),
		ALARM_124(124, "严重碰撞报警", false),
		ALARM_125(125, "副油箱偷油告警", false),
		ALARM_127(127, "超载报警", false),
		ALARM_128(128, "空载报警", false),
		ALARM_132(132, "停车超时报警", false),
		ALARM_134(134, "跌落报警", true),
		ALARM_136(136, "落水报警", true),
		ALARM_137(137, "非法开门报警", false),
		ALARM_138(138, "开门超时报警", false)
		;

		/** 报警类型 */
		private final Integer alarmType;
		/** 报警内容 */
		private final String alarmContent;
		/**
		 * 默认是否开启
		 */
		private final Boolean defaultOpen;

		AlarmEnum(Integer alarmType, String alarmContent, Boolean defaultOpen) {
			this.alarmType = alarmType;
			this.alarmContent = alarmContent;
			this.defaultOpen = defaultOpen;
		}
	}

	/**
	 * 国际化由前台处理
	 */
	public static List<CarAlarmType> getAlarmTypes() {
		List<CarAlarmType> alarmTypes = new ArrayList<>();
		for (AlarmEnum alarmEnum : AlarmEnum.values()) {
			alarmTypes.add(new CarAlarmType(alarmEnum.getAlarmType(), alarmEnum.getAlarmContent(), Boolean.TRUE, alarmEnum.defaultOpen));
		}
		return alarmTypes;
	}

	public static boolean isDoorEventAlarm(Integer alarmType) {
		return AlarmEnum.ALARM_137.getAlarmType().equals(alarmType) || AlarmEnum.ALARM_138.getAlarmType().equals(alarmType);
	}

}
