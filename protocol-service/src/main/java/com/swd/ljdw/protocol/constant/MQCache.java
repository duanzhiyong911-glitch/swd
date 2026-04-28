package com.swd.ljdw.protocol.constant;

public class MQCache {

	public static final int MQ_MSGID_SYS = 0;

	// 设备告警开关变更
	public static final int MQ_MSGID_ALARM_SWITCH_UPDATE = 2;
	
	// tree服务启动
	public static final int MQ_MSGID_TREESTART = 3;
	
	// 终端geo变更通知
	public static final int MQ_MSGID_GEO_UPDATE = 1;
	// 风控围栏删除
	public static final int MQ_MSGID_RISK_GEO_DEL = 4;
	// 风控围栏更新
	public static final int MQ_MSGID_RISK_GEO_UPDATE = 5;
	
	// 围栏绑定关系增加
	public static final int MQ_MSGID_RISK_GEO_BOUND_ADD = 6;
	// 围栏绑定关系删除
	public static final int MQ_MSGID_RISK_GEO_BOUND_DEL = 7;
	// 二押增加
	public static final int MQ_MSGID_PAWN_GEO_ADD = 8;
	// 二押更新
	public static final int MQ_MSGID_PAWN_GEO_UPDATE = 9;
	// 二押删除
	public static final int MQ_MSGID_PAWN_GEO_DEL = 10;
	
	// 车辆划拨
	public static final int MQ_MSGID_CAR_MOVE = 11;
	// 车辆删除
	public static final int MQ_MSGID_CAR_DEL = 12;
	
	// 组划拨
	public static final int MQ_MSGID_GROUP_MOVE = 13;
	// 组删除
	public static final int MQ_MSGID_GROUP_DEL = 14;
	
	// 车辆的油箱配置变更
	public static final int MQ_MSGID_OIL_CHANGE = 15;
	
}
