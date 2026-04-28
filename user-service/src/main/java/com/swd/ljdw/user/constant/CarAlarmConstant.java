
//package com.swd.ljdw.user.constant;
//
//
//import com.swd.ljdw.user.entity.pojo.CarAlarmType;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//
///**
// * 车辆告警开关（硬件）
// * @author Leon
// * 2017年11月22日 下午2:01:32
// */
//public class CarAlarmConstant {
//	/** 单车告警总开关 */
//	public static Integer CAR_ALARM_PUSH_ALL = 0;
//	/** 超速告警 */
//	public static Integer CAR_ALARM_PUSH_OVERSPEED = 1;
//	/** 电子围栏告警 */
//	public static Integer CAR_ALARM_PUSH_GEO = 2;
//	/** ACC打火告警 */
//	public static Integer CAR_ALARM_PUSH_ACC_OPEN = 3;
//	/** ACC熄火告警 */
//	public static Integer CAR_ALARM_PUSH_ACC_CLOSE = 4;
//	/** 温度开关_0 关闭， 1 开启*/
//	public static Integer CAR_TEMPERATURE_SWITCH = 5;
//	/** 低温告警 */
//	public static Integer CAR_ALARM_LOW_TEMPERATURE = 6;
//	/** 高温告警 */
//	public static Integer CAR_ALARM_HIGH_TEMPERATURE = 7;
//	/** 自定义的静止速度阈值 */
//	public static Integer CAR_STATIC_SPEED_VALVE = 8;
//	/** 离线告警 */
//	public static Integer CAR_ALARM_OFFLINE_SWITCH = 9;
//	/** 疲劳驾驶告警 */
//	public static Integer CAR_FATIGUE_DRIVING = 10;
//	/** 路径规划偏离报警 */
//	public static final Integer ALARM_SWITCH_OUTSIDE_THE_PATH = 11;
//	/** 路径规划超速报警 */
//	public static final Integer ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED = 12;
//	/** 油量变化告警 */
//	public static final Integer ALARM_SWITCH_OIL_CHANGE = 16;
//	/** 怠速显示开关 */
//	public static Integer CAR_IDLE_SHOW_OPEN = 20;
//	/** 低电（低压）报警开关 */
//	public static final Integer ALARM_SWITCH_WITHIN_POWER_LACK = 21;
//
//	/** 离线判定*/
//	public static Integer CAR_OFFLINE_SWITCH = 22;
//
//	public static String CAR_ALARM_OVERSPEED_VALUE_DEFAULT = "120";
//
//	public static final List<Integer> CHECK_VALUE_CAR_ALARM_TYPE = new ArrayList<>(Arrays.asList(CAR_ALARM_PUSH_OVERSPEED, CAR_ALARM_LOW_TEMPERATURE,
//			CAR_ALARM_HIGH_TEMPERATURE, CAR_STATIC_SPEED_VALVE, CAR_FATIGUE_DRIVING, ALARM_SWITCH_OIL_CHANGE,CAR_OFFLINE_SWITCH,CAR_IDLE_SHOW_OPEN));
//
//	public enum AlarmEnum {
//		//报警类型枚举
//		ALARM_1(1, "震动报警"),
//		ALARM_2(2, "断电报警"),
//		ALARM_3(3, "低电报警"),
//		ALARM_4(4, "SOS求救"),
//		ALARM_5(5, "超速报警"),
//		ALARM_7(7, "位移报警"),
//		ALARM_10(10, "拆机报警"),
//		ALARM_21(21, "疲劳驾驶"),
//		ALARM_25(25, "终端离线告警"),
//		ALARM_28(28, "入电子围栏告警"),
//		ALARM_29(29, "出电子围栏告警"),
//		ALARM_30(30, "油量告警"),
//		ALARM_31(31, "ACC开启报警"),
//		ALARM_32(32, "ACC关闭报警"),
//		ALARM_33(33, "碰撞报警"),
//		ALARM_40(40, "高温报警"),
//		ALARM_45(45, "低温报警"),
//		ALARM_50(50, "过压报警"),
//		ALARM_55(55, "欠压报警"),
//		ALARM_60(60, "停车报警"),
//		ALARM_70(70, "急加速报警"),
//		ALARM_71(71, "急减速报警"),
//		ALARM_72(72, "急转弯报警"),
//		ALARM_73(73, "路径规划偏离报警"),
//		ALARM_74(74, "路径规划超速报警"),
//		ALARM_75(75, "停车超时报警"),
//		ALARM_76(76, "声控报警"),
//		ALARM_77(77, "终端拔出报警"),
//		ALARM_78(78, "终端插入报警"),
//		ALARM_79(79, "拖车报警"),
//		ALARM_80(80, "接打电话"),
//		ALARM_81(81, "抽烟报警"),
//		ALARM_82(82, "分神驾驶"),
//		ALARM_83(83, "驾驶员异常"),
//		ALARM_85(85, "车道偏移"),
//		ALARM_86(86, "车距过近"),
//		ALARM_87(87, "视频信号丢失"),
//		ALARM_88(88, "视频画面遮挡"),
//		ALARM_89(89, "存储单元故障"),
//		ALARM_90(90, "疲劳驾驶"),
//		ALARM_91(91, "前向碰撞报警"),
//		ALARM_92(92, "AC开启报警"),
//		ALARM_93(93, "AC关闭报警"),
//		ALARM_94(94, "车门开启报警"),
//		ALARM_95(95, "车门关闭报警"),
//
//		;
//
//		/** 报警类型 */
//		private Integer alarmType;
//
//		/** 报警内容 */
//		private String alarmContent;
//
//		AlarmEnum(Integer alarmType, String alarmContent) {
//			this.alarmType = alarmType;
//			this.alarmContent = alarmContent;
//		}
//
//		public Integer getAlarmType() {
//			return alarmType;
//		}
//
//		public void setAlarmType(Integer alarmType) {
//			this.alarmType = alarmType;
//		}
//
//		public String getAlarmContent() {
//			return alarmContent;
//		}
//
//		public void setAlarmContent(String alarmContent) {
//			this.alarmContent = alarmContent;
//		}
//	}
//
//	/**
//	 * 国际化由前台处理
//	 */
//	public static List<CarAlarmType> getAlarmTypes() {
//		List<CarAlarmType> alarmTypes = new ArrayList<>();
//		for (AlarmEnum alarmEnum : AlarmEnum.values()) {
//			alarmTypes.add(new CarAlarmType(alarmEnum.getAlarmType(), alarmEnum.getAlarmContent(), Boolean.TRUE));
//		}
//		return alarmTypes;
//	}
//
//}