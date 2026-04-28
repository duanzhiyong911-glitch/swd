package com.swd.ljdw.protocol.constant;

public class TerControlCmd {


	//808协议
	public static final String OIL_ELECTRICITY_OFF ="stopoil";
	
	public static final String OIL_ELECTRICITY_ON ="supplyoil";

	/**
	 * S15L、W15L查询版本指令
	 */
	public static final String CHECK_VERSION ="<CKVER>";

	/**
	 * ix106： 设置电话簿
	 */
	public static final String PHONE_BOOK ="sosNum";

	//G480立即定位指令
	public static final String LJDW_CONTROL ="LJDW#";

	/**
	 * S15L、W15L下发手动录音指令
	 */
	public static final String CMD_VOICE ="SOUND,";

	/**
	 * G12下发手动录音指令 格式：SOUND,"录音时长","SessionId"
	 */
	public static final String CMD_VOICE_G12 ="SOUND,";
	/**
	 * S105L查询状态指令
	 */
	public static final String CHECK_STATUS ="STA#";

//	public static final String ALARM_CLICK_MODEL = "<SPBSJ*P:BSJGPS*7H:2,R,";
	
	//定时回传
	public static final String TIMER_INTERVAL_UPLOAD = "HX,";
	//闹钟模式
	public static final String TIMER_CLOCK_WAKE = "WAKEUP,";
	
	public static final String ALARM_OPEN_DISMANTLE = "FALL,3#";
	
	public static final String ALARM_CLOSE_DISMANTLE = "FALL,1#";
	
	public static final String REFENCE_PARAM = "PARAM#";
	
	public static final String STATUS_PARAM = "STATUS#";

	//06协议
//	RELAY,1#s
//	RELAY,0#
	//S11远程开机指令
	public static final String REMOTE_ON = "SLEEP,0#";

	//S16L、S420L、S16LA、S16LB远程开机指令
	//G480系列远程开机指令
	public static final String REMOTE_ON_S16L = "OFFLINE,OFF#";

	//G431系列远程开机指令
	public static final String REMOTE_ON_G431 = "offline,0";

	/**
	 * V6-S重启指令
	 */
	public static final String COMMAND_RESTART = "<EXT00ARMRST>";


	// S309、S309L开启时间段模式指令前缀
	public static final String PERIOD_ON_PREFIX = "PERIOD,1,1,";
	// S309、S309L关闭时间段模式指令
	public static final String PERIOD_OFF = "PERIOD,1,0,0,,,,,,,,#";
	// S309、S309L开启打卡模式指令
	public static final String WORKSW_ON = "worksw,ON#";
	// S309、S309L关闭打卡模式指令
	public static final String WORKSW_OFF = "worksw,OFF#";

	// S28L 省电模式
	public static final String S28L_POWER_SAVING_PATTERNS = "SL,DZMS4,";
	// S28L 常用模式
	public static final String S28L_COMMON_PATTERNS = "SL,INTV";
	// S28L 点名模式
	public static final String S28L_ROLL_CALL_PATTERNS = "SL,Position";

	// S28L 点名指令
	public static final String S28L_ROLL_CALL_COMMAND = "Locating";

	// S28L 震动报警开关
	public static final String S28L_VIBRATION_ALARM_COMMAND = "SENALM,";
	// S28L 低电报警开关
	public static final String S28L_LOW_POWER_ALARM_COMMAND = "BATALM,";



}
