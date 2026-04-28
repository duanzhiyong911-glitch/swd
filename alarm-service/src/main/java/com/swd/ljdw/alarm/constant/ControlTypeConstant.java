package com.swd.ljdw.alarm.constant;
/**
 * 终端指令控制类型
 * @author Leon
 * 2017年5月18日 下午3:39:01
 */
public class ControlTypeConstant {
	/**查询参数*/
	public static Integer CONTROL_TYPE_GET = 0;
	/**设置参数*/
	public static Integer CONTROL_TYPE_SET = 1;
	/**远程控制*/
	public static Integer CONTROL_TYPE_CONTROL = 2;
	/**录音*/
	public static Integer CONTROL_TYPE_VOICE = 3;
	/**自定义*/
	public static Integer CONTROL_TYPE_CUSTOM = 4;

	/*************远程控制参数结果**************/
	/**远程控制-成功*/
	public static String CONTROL_TYPE_SUCC = "1";
	/**远程控制-失败*/
	public static String CONTROL_TYPE_FAIL = "0";

}
