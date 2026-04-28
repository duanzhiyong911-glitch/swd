/**
 *
 */
package com.swd.ljdw.protocol.protoGT06.common;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 *  @author gsb
 *
 * @date 2020年3月16日
 */
public class PacketAlarm {
	/**
	 *011：光感报警        010：ACC OFF报警
	 *001：ACC ON报警   
	 */
	public static Map<Integer, Integer> alarmTypeMap=new HashMap<Integer, Integer>();
	static{
		alarmTypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmTypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
		alarmTypeMap.put(4, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmTypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmTypeMap.put(5, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmTypeMap.put(7, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
	}
	/**
	 * 111:超速报警   101:位移报警
	 * 100：sos报警  011：低压报警
	 * 010：断电报警  001：震动报警 
	 */
	public static Map<Integer, Integer> bitAlarmMap= new HashMap<Integer, Integer>();
	static{
		bitAlarmMap.put(1,  AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitAlarmMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitAlarmMap.put(3, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarmMap.put(4, AlarmTypeConstant.ALARM_TYPE_SOS);
		bitAlarmMap.put(5, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		bitAlarmMap.put(7, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
	}
	/**
	 *  数据扩展：告警   0x00 正常
	 0x01 SOS 求救    0x02 断电报警
	 0x03 震动报警     0x04 进围栏报警
	 0x05 出围栏报警  0x06 超速报警
	 0x09 位移报警     0x0A 伪基站报警
	 0x0C 非法拆除报警
	 */
	public static Map<Integer, Integer> alarmGT800TypeMap = new HashMap<Integer, Integer>();
	static{
		alarmGT800TypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmGT800TypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmGT800TypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmGT800TypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
	}

	// R12L-E告警位
	public static Map<Integer, Integer> alarmR12LETypeMap = new HashMap<>();
	static{
		alarmR12LETypeMap.put(0x01,  AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmR12LETypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmR12LETypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmR12LETypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		alarmR12LETypeMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
		alarmR12LETypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmR12LETypeMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		alarmR12LETypeMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
		alarmR12LETypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmR12LETypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmR12LETypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmR12LETypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmR12LETypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmR12LETypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
		alarmR12LETypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmR12LETypeMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		alarmR12LETypeMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
		alarmR12LETypeMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_OFF);
		alarmR12LETypeMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_ON);
		alarmR12LETypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmR12LETypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}

	// G11L、G21L告警位
	public static Map<Integer, Integer> alarmG11LTypeMap = new HashMap<>();
	static{
		alarmG11LTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmG11LTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmG11LTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmG11LTypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		alarmG11LTypeMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_MACHINE_OUT);
		alarmG11LTypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmG11LTypeMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		alarmG11LTypeMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
		alarmG11LTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmG11LTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmG11LTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmG11LTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmG11LTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmG11LTypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
		alarmG11LTypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmG11LTypeMap.put(0xEF, AlarmTypeConstant.ALARM_TYPE_JAMMER_SIGNAL_ALERT);
		alarmG11LTypeMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		alarmG11LTypeMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
		alarmG11LTypeMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_OFF);
		alarmG11LTypeMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_ON);
		alarmG11LTypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmG11LTypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}

	/**
	 *  数据扩展：告警   0x00 正常
	 0x01 SOS 求救    0x02 断电报警
	 0x03 震动报警     0x04 进围栏报警
	 0x05 出围栏报警  0x06 超速报警
	 0x09 位移报警     0x0A 伪基站报警
	 0x0C 非法拆除报警  0x0E 低电报警
	 */
	public static Map<Integer, Integer> alarmOtherTypeMap = new HashMap<Integer, Integer>();
	static{
		alarmOtherTypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmOtherTypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmOtherTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmOtherTypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmOtherTypeMap.put(10, AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
		alarmOtherTypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmOtherTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmOtherTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmOtherTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmOtherTypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
	}
	/// 第3-5位 000:正常 001：振动告警 010：断电报警 011：低电告警 100：SOS 101：超时报警（疲劳驾驶） 110：超速告警
	public static Map<Integer, Integer>bitAlarmOtherMap = new HashMap<Integer, Integer>();
	static{
		bitAlarmOtherMap.put(1,  AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitAlarmOtherMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitAlarmOtherMap.put(3, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarmOtherMap.put(4, AlarmTypeConstant.ALARM_TYPE_SOS);
		bitAlarmOtherMap.put(5, AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT);
		bitAlarmOtherMap.put(7, AlarmTypeConstant.ALARM_TYPE_LIGHT);
	}

	// R12L-E终端信息告警位
	public static Map<Integer, Integer>bitAlarmR12LEMap = new HashMap<>();
	static{
		bitAlarmR12LEMap.put(0b001,  AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitAlarmR12LEMap.put(0b010, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitAlarmR12LEMap.put(0b011, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarmR12LEMap.put(0b100, AlarmTypeConstant.ALARM_TYPE_SOS);
		// 实际是车门/AC状态
		bitAlarmR12LEMap.put(0b110, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		// 实际是车门/AC状态
		bitAlarmR12LEMap.put(0b111, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
	}

	public static Map<Integer, Integer>bitAlarmXyrMap = new HashMap<>();
	static{
		bitAlarmXyrMap.put(0x01,  AlarmTypeConstant.ALARM_TYPE_SOS);
		bitAlarmXyrMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitAlarmXyrMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitAlarmXyrMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		bitAlarmXyrMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
		bitAlarmXyrMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		bitAlarmXyrMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		bitAlarmXyrMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
		bitAlarmXyrMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);

		bitAlarmXyrMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);

		bitAlarmXyrMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);

		bitAlarmXyrMap.put(0x15, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarmXyrMap.put(0x2C, AlarmTypeConstant.ALARM_TYPE_CRASH);
		bitAlarmXyrMap.put(0x2D, AlarmTypeConstant.ALARM_TYPE_ROLLOVER_ALERT);
		bitAlarmXyrMap.put(0x2E, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		bitAlarmXyrMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		bitAlarmXyrMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
	}
	
	//第 3、4、5 位 000：正常 001：震动报警 010：断电报警 011：低电报警 100：SOS 求救 111：拆机报警
	public static Map<Integer, Integer>bitAlarmEXMap = new HashMap<Integer, Integer>();
	static{
		bitAlarmEXMap.put(1, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitAlarmEXMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitAlarmEXMap.put(3, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarmEXMap.put(4, AlarmTypeConstant.ALARM_TYPE_SOS);
		bitAlarmEXMap.put(7, AlarmTypeConstant.ALARM_TYPE_LIGHT);
	}

	public static Map<Integer, Integer>bitAlarm79EXMap = new HashMap<Integer, Integer>();
	static {
		bitAlarm79EXMap.put(5, AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT);
		bitAlarm79EXMap.put(3, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitAlarm79EXMap.put(7, AlarmTypeConstant.ALARM_TYPE_LIGHT);
	}

	public static Map<Integer, Integer> alarm79EXMap = new HashMap<Integer, Integer>();
	static {
		alarm79EXMap.put(1, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarm79EXMap.put(2, AlarmTypeConstant.ALARM_TYPE_CRASH);
//		alarm79EXMap.put(4, AlarmTypeConstant.ALARM_SHAKING);   新加的报警类型暂不兼容
//		alarm79EXMap.put(6,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(7,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(9,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(10,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(11,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(12,AlarmTypeConstant.ALARM_CAR_MOVED);
//		alarm79EXMap.put(13,AlarmTypeConstant.ALARM_CAR_MOVED);
	}
	public static Map<Integer, Integer> alarm7901EXMap= new HashMap<Integer, Integer>();
	static {
		alarm7901EXMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarm7901EXMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarm7901EXMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarm7901EXMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
	}

	//0x02 ACC OFF报警    0x03 油量报警    0x04ACC ON报警    0x06 光感报警    0x07高温报警   0x08 低温报警
	public static Map<Integer, Integer>alarmS5ELTypeMap = new HashMap<Integer, Integer>();
	static{
		alarmS5ELTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
		alarmS5ELTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
		alarmS5ELTypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmS5ELTypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmS5ELTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmS5ELTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmS5ELTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmS5ELTypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
	}
	/**S102A*/
	public static Map<Integer, Integer> alarmS102ATypeMap = new HashMap<Integer, Integer>();
	static {
		alarmS102ATypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmS102ATypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmS102ATypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmS102ATypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmS102ATypeMap.put(19, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
		alarmS102ATypeMap.put(254, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmS102ATypeMap.put(255, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}

	/**
	 * W15L-E  >>
	 * 0x01：S0S报警, 0x02：断电报警, 0x03：震动报警
	 * 0x09：位移报警, 0x19：拆机报警, 0x26：急加速报警
	 * 0x27：急减速, 0x28：急转弯, 0x29：碰撞报警
	 * 0xFE：ACC点火报警, 0xFF：ACC熄火报警
	 */
	public static Map<Integer, Integer> alarmW15LETypeMap = new HashMap<>();
	static {
		alarmW15LETypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmW15LETypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmW15LETypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmW15LETypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmW15LETypeMap.put(19, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
		alarmW15LETypeMap.put(38, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmW15LETypeMap.put(39, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmW15LETypeMap.put(40, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmW15LETypeMap.put(41, AlarmTypeConstant.ALARM_TYPE_CRASH);
		alarmW15LETypeMap.put(254, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmW15LETypeMap.put(255, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}

	/**S116M  >> 0x02：断电报警, 0x03：震动报警,  0x26 急加速报警， 0x27 急减速， 0x28急转弯*/
	public static Map<Integer, Integer>alarmS116MTypeMap = new HashMap<>();
	/**R16  >> 0x02：断电报警, 0x03：震动报警,  0x26 急加速报警， 0x27 急减速， 0x28急转弯*/
	public static Map<Integer, Integer>alarmR16TypeMap = new HashMap<>();

	/**NT20  >> 0x02：断电报警, 0x03：震动报警,  0x26 急加速报警， 0x27 急减速， 0x28急转弯*/
	public static Map<Integer, Integer>alarmNT20TypeMap = new HashMap<>();

	static {
		alarmOtherTypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmOtherTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmS116MTypeMap.put(38, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmS116MTypeMap.put(39, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmS116MTypeMap.put(40, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmR16TypeMap.put(38, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmR16TypeMap.put(39, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmR16TypeMap.put(40, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmNT20TypeMap.put(38, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmNT20TypeMap.put(39, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmNT20TypeMap.put(40, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
	}

	/**ET300*/
	public static Map<Integer, Integer>alarmET300TypeMap = new HashMap<Integer, Integer>();
	static {
		alarmET300TypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmET300TypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmET300TypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmET300TypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
		alarmET300TypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmET300TypeMap.put(10, AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
		alarmET300TypeMap.put(16, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmET300TypeMap.put(32, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmET300TypeMap.put(33, AlarmTypeConstant.ALARM_TYPE_OFFLINE);
	}

	/** S309 */
	public static Map<Integer, Integer> alarmS309TypeMap = new HashMap<>();
	/** S309L */
	public static Map<Integer, Integer> alarmS309LTypeMap = new HashMap<>();

	static {
		alarmS309TypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmS309TypeMap.put(8, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmS309LTypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmS309LTypeMap.put(8, AlarmTypeConstant.ALARM_TYPE_SOS);
	}

	/**
	 * S16L报警
	 */
	public static Map<Integer, Integer> alarmS16LTypeMap = new HashMap<Integer, Integer>();

	static {
		alarmS16LTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmS16LTypeMap.put(19, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmS16LTypeMap.put(22, AlarmTypeConstant.ALARM_TYPE_VOICE_OPERATED);
		alarmS16LTypeMap.put(25, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}

	/**
	 * S16LA/S16LB报警
	 */
	public static Map<Integer, Integer> alarmS16LATypeMap = new HashMap<Integer, Integer>();

	static {
		alarmS16LATypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmS16LATypeMap.put(22, AlarmTypeConstant.ALARM_TYPE_VOICE_OPERATED);
		alarmS16LATypeMap.put(25, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}

	/** 4G17H报警 */
	public static Map<Integer, Integer> alarm4G17HTypeMap = new HashMap<>();
	static {
		alarm4G17HTypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarm4G17HTypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarm4G17HTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarm4G17HTypeMap.put(4, AlarmTypeConstant.ALARM_TYPE_FENCE_IN);
		alarm4G17HTypeMap.put(5, AlarmTypeConstant.ALARM_TYPE_FENCE_OUT);
		alarm4G17HTypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarm4G17HTypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarm4G17HTypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		alarm4G17HTypeMap.put(254, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarm4G17HTypeMap.put(255, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}
	/** 4G17H报警 */
	public static Map<Integer, Integer> alarmG05ATypeMap = new HashMap<>();
	static {
		alarmG05ATypeMap.put(0, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		alarmG05ATypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmG05ATypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmG05ATypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmG05ATypeMap.put(4, AlarmTypeConstant.ALARM_TYPE_FENCE_IN);
		alarmG05ATypeMap.put(5, AlarmTypeConstant.ALARM_TYPE_FENCE_OUT);
		alarmG05ATypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmG05ATypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmG05ATypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		alarmG05ATypeMap.put(19, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
		alarmG05ATypeMap.put(33, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmG05ATypeMap.put(34, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}



	/** TR11报警 */
	public static Map<Integer, Integer> alarmTR11TypeMap = new HashMap<>();
	static {
		alarmTR11TypeMap.put(0, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		alarmTR11TypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmTR11TypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmTR11TypeMap.put(6, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmTR11TypeMap.put(9, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmTR11TypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		alarmTR11TypeMap.put(38, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmTR11TypeMap.put(39, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmTR11TypeMap.put(40, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmTR11TypeMap.put(41, AlarmTypeConstant.ALARM_TYPE_CRASH);
		alarmTR11TypeMap.put(42, AlarmTypeConstant.ALARM_TYPE_ROLLOVER_ALERT);
		alarmTR11TypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmTR11TypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}

	public static Map<Integer, Integer> alarmW18LTypeMap = new HashMap<Integer, Integer>();

	static {
		alarmW18LTypeMap.put(0x00, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		alarmW18LTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmW18LTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmW18LTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmW18LTypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_FENCE_IN);
		alarmW18LTypeMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_FENCE_OUT);
		alarmW18LTypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);

		// 高温报警
		alarmW18LTypeMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		// 低温报警
		alarmW18LTypeMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);

		alarmW18LTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmW18LTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmW18LTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmW18LTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmW18LTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmW18LTypeMap.put(41, AlarmTypeConstant.ALARM_TYPE_CRASH);

		alarmW18LTypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmW18LTypeMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		alarmW18LTypeMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
		alarmW18LTypeMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_ON);
		alarmW18LTypeMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_OFF);
		alarmW18LTypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmW18LTypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);

	}

	public static Map<Integer, Integer> alarmW18LE4GTypeMap = new HashMap<Integer, Integer>();

	static {
		alarmW18LE4GTypeMap.put(0x00, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		//SOS
		alarmW18LE4GTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		//断电报警
		alarmW18LE4GTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		//震动报警
		alarmW18LE4GTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		//位移报警
		alarmW18LE4GTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		//防拆报警（光感报警）
		alarmW18LE4GTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		//急加速报警
		alarmW18LE4GTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		//急减速报警
		alarmW18LE4GTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		//急转弯报警
		alarmW18LE4GTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		//内电低电报警
		alarmW18LE4GTypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}


	//第 3、4、5 位 000：正常 001：震动报警 010：断电报警 011：低电报警 100：SOS 求救
	public static Map<Integer, Integer> bitW18LAlarmEXMap = new HashMap<Integer, Integer>();
	static{
		bitW18LAlarmEXMap.put(0b001,  AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitW18LAlarmEXMap.put(0b010, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitW18LAlarmEXMap.put(0b011, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitW18LAlarmEXMap.put(0b100, AlarmTypeConstant.ALARM_TYPE_SOS);
		// 实际是车门/AC状态
		bitW18LAlarmEXMap.put(0b110, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		// 实际是车门/AC状态
		bitW18LAlarmEXMap.put(0b111, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
	}


	public static Map<Integer, Integer> alarmW18LCTypeMap = new HashMap<Integer, Integer>();

	static {
		alarmW18LCTypeMap.put(0x00, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		alarmW18LCTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmW18LCTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmW18LCTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmW18LCTypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_FENCE_IN);
		alarmW18LCTypeMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_FENCE_OUT);
		alarmW18LCTypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);

		// 高温报警
		alarmW18LCTypeMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		// 低温报警
		alarmW18LCTypeMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);

		alarmW18LCTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmW18LCTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmW18LCTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmW18LCTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmW18LCTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmW18LCTypeMap.put(41, AlarmTypeConstant.ALARM_TYPE_CRASH);

		alarmW18LCTypeMap.put(14, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmW18LCTypeMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		alarmW18LCTypeMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
		alarmW18LCTypeMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_ON);
		alarmW18LCTypeMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_OFF);
		alarmW18LCTypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmW18LCTypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);

	}


	//第 3、4、5 位 000：正常 001：震动报警 010：断电报警 011：低电报警 100：SOS 求救
	public static Map<Integer, Integer> bitW18LCAlarmEXMap = new HashMap<Integer, Integer>();
	static{
		bitW18LCAlarmEXMap.put(0b001,  AlarmTypeConstant.ALARM_TYPE_SHAKING);
		bitW18LCAlarmEXMap.put(0b010, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		bitW18LCAlarmEXMap.put(0b011, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		bitW18LCAlarmEXMap.put(0b100, AlarmTypeConstant.ALARM_TYPE_SOS);
		// 实际是车门/AC状态
		bitW18LCAlarmEXMap.put(0b110, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		// 实际是车门/AC状态
		bitW18LCAlarmEXMap.put(0b111, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
	}

	public static Map<Integer, Integer> s106AlarmEXMap = new HashMap<Integer, Integer>();
	static{
		s106AlarmEXMap.put(0x01,  AlarmTypeConstant.ALARM_TYPE_SOS);
		s106AlarmEXMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		s106AlarmEXMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		s106AlarmEXMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		s106AlarmEXMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
		s106AlarmEXMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		s106AlarmEXMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		s106AlarmEXMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
		s106AlarmEXMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		s106AlarmEXMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		s106AlarmEXMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		s106AlarmEXMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		s106AlarmEXMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		s106AlarmEXMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
		s106AlarmEXMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		s106AlarmEXMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
		s106AlarmEXMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
		s106AlarmEXMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_OFF);
		s106AlarmEXMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_ON);
		s106AlarmEXMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		s106AlarmEXMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
	}


	public static Map<Integer, Integer> xyrAlarmEXMap = new HashMap<Integer, Integer>();
	static{
		xyrAlarmEXMap.put(0x01,  AlarmTypeConstant.ALARM_TYPE_SOS);
		xyrAlarmEXMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		xyrAlarmEXMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		xyrAlarmEXMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		xyrAlarmEXMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
		xyrAlarmEXMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		xyrAlarmEXMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		xyrAlarmEXMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		xyrAlarmEXMap.put(0x2C, AlarmTypeConstant.ALARM_TYPE_CRASH);

		xyrAlarmEXMap.put(0x2D, AlarmTypeConstant.ALARM_TYPE_ROLLOVER_ALERT);

		xyrAlarmEXMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		xyrAlarmEXMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		xyrAlarmEXMap.put(0x2E, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
	}



	public static Map<Integer, Integer> alarmR31L6XTypeMap = new HashMap<>();
	static{
		alarmR31L6XTypeMap.put(0x01,  AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
		alarmR31L6XTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmR31L6XTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmR31L6XTypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmR31L6XTypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmR31L6XTypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmR31L6XTypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_SLIGHT_COLLISION);
		alarmR31L6XTypeMap.put(0x2B, AlarmTypeConstant.ALARM_TYPE_MEDIUM_COLLISION);
		alarmR31L6XTypeMap.put(0x2C, AlarmTypeConstant.ALARM_TYPE_SERIOUS_COLLISION);
	}

	// R31报警扩展位映射（支持AC/开门报警）
	public static Map<Integer, Integer> alarmR31TypeMap = new HashMap<>();
	static{
		alarmR31TypeMap.put(0x00, AlarmTypeConstant.ALARM_TYPE_UN_KNOW);
		alarmR31TypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmR31TypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmR31TypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmR31TypeMap.put(0x04, AlarmTypeConstant.ALARM_TYPE_GEO_IN);
		alarmR31TypeMap.put(0x05, AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
		alarmR31TypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmR31TypeMap.put(0x07, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
		alarmR31TypeMap.put(0x08, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
		alarmR31TypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmR31TypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);  // 防拆报警（光感报警）
		alarmR31TypeMap.put(0x26, AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
		alarmR31TypeMap.put(0x27, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
		alarmR31TypeMap.put(0x28, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		alarmR31TypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
		alarmR31TypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmR31TypeMap.put(0xFA, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);  // 门关闭报警
		alarmR31TypeMap.put(0xFB, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);   // 门打开报警
		alarmR31TypeMap.put(0xFC, AlarmTypeConstant.ALARM_TYPE_AC_OFF);      // AC关闭报警
		alarmR31TypeMap.put(0xFD, AlarmTypeConstant.ALARM_TYPE_AC_ON);       // AC打开报警
		alarmR31TypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);    // ACC点火报警
		alarmR31TypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);   // ACC熄火报警
	}

	// W21L告警位
	public static Map<Integer, Integer> alarmW21LTypeMap = new HashMap<>();
	static{

		alarmW21LTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmW21LTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmW21LTypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}

	// W20L告警位 (AC/车门报警使用 接线判断）
	public static Map<Integer, Integer> alarmW20LTypeMap = new HashMap<>();
	static{
		//sos报警
		alarmW20LTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		// 断电报警
		alarmW20LTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		//震动报警
		alarmW20LTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		//位移报警
		alarmW20LTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		//拆机报警
		alarmW20LTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		//侧翻报警
		alarmW20LTypeMap.put(0x16, AlarmTypeConstant.ALARM_TYPE_ROLLOVER_ALERT);
		//内电低电报警
		alarmW20LTypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		//ACC开启报警
		alarmW20LTypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		//ACC关闭报警
		alarmW20LTypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
		//碰撞报警
		alarmW20LTypeMap.put(0x29, AlarmTypeConstant.ALARM_TYPE_CRASH);
		//落水报警
		alarmW20LTypeMap.put(0x15, AlarmTypeConstant.ALARM_TYPE_FALL_INTO_WATER);


	}

	// 以下设备为UTC+0
	public static Set<Integer> machineTypeSet = new HashSet<Integer>();
	static{
		machineTypeSet.add(MachineTypeEnum.S01.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S01T.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S08V.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GT800.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS03A.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S06A.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.DWS02.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S106.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS03B.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS05A.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS05B.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S112U.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S112B.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R11.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R11S.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S709L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S716L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R56L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R56LF.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.AT6.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S102A.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.EV02.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S102.getMachineTypeId());//add 20200602
		machineTypeSet.add(MachineTypeEnum.S102T.getMachineTypeId());//add 20200602
		machineTypeSet.add(MachineTypeEnum.S5E.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S5L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.DWS04AD.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.DWS04SPY.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS03C.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS03D.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS05C.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GS05D.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S708.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.VT03D.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S102M.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.X3.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S102AD.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S710.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LA.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G416.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G417.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LB.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LD.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LX.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LZ.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S116L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.CD11.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.CD12.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.CD15.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.CD17.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.CD18.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.DWS04M.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R12LE.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.DWS4GM.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S109L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S710L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S309L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R31.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R31L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R31L6X.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W15LE.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R16.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S420L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LP.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S16LQ.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.WE16.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.WE31.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R12LFB.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W18L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W18LC.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W18LE.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.C2.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D10.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D11L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R12LF.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R12LS.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D11.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D21.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D21L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D20.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.S11L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G10L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G20L.getMachineTypeId());

		machineTypeSet.add(MachineTypeEnum.F16L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LA.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LB.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LD.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LX.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LZ.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LP.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.F16LQ.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.R12LD.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G11L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G11LSE.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G21L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.D13L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.TR11.getMachineTypeId());

		machineTypeSet.add(MachineTypeEnum.C7.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.ST901.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.ST901M.getMachineTypeId());

		machineTypeSet.add(MachineTypeEnum._4G28.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.GX02.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum._4G107.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G05A.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.G02H.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W21L.getMachineTypeId());
		machineTypeSet.add(MachineTypeEnum.W20L.getMachineTypeId());

	}

	/**
	 * 车门/AC报警位对应检测线，不做实际报警类型
	 */
	public static final Integer ALARM_LINE_1 = 1;
	public static final Integer ALARM_LINE_2 = 2;
	public static final Integer ALARM_LINE_3 = 3;

	public static final Map<String, Integer> ALARM_LINE_MAP = new HashMap<>();

	static {
		ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1, ALARM_LINE_1);
		ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE2, ALARM_LINE_2);
		ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE3, ALARM_LINE_3);
	}
}