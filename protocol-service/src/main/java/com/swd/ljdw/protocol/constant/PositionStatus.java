package com.swd.ljdw.protocol.constant;

public class PositionStatus {
	// 未设防
	public static final Integer STATUS_UNLOCK = 0;
	
	// 已设防
	public static final Integer STATUS_LOCK = 1;

	// 休眠
	public static final Integer STATUS_SLEEP = 2;

	// 断电（外接电源断电）
	public static final Integer STATUS_POWEROFF = 3;

	// 运动
	public static final Integer STATUS_MOVE = 4;

	// ACC开
	public static final Integer STATUS_ACCON = 5;

	// 车门开
	public static final Integer STATUS_DOORON = 6;

	// 油门断（油车油门断）
	public static final Integer STATUS_OILOFF = 7;

	// 电门断（电车电门断）
	public static final Integer STATUS_SWON = 8;

	// 电机锁
	public static final Integer STATUS_EMLOCK = 9;

	// 外电电压过低
	public static final Integer STATUS_POWER_LOW = 10;

	// 拆除状态
	public static final Integer STATUS_TEAR_DOWN = 11;
	// 断油电状态（油路继电器断开状态）
	public static final Integer STATUS_CUT_OFF = 12;
}
