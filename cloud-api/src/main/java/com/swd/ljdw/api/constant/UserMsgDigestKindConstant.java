package com.swd.ljdw.api.constant;

public class UserMsgDigestKindConstant {
	
	public static final Integer ALL=0;
	
	public static final Integer ALARM=1;
	
	public static final Integer REMIND=2;

	/**保养提醒*/
	public static final Integer MAINTENANCE=3;
	/**续费通知*/
	public static final Integer CAR_RENEW=4;

	/**设备到期提醒, 此前的到期提醒 2 改为自定义提醒*/
	public static final Integer CAR_EXPIRE_REMIND = 5;

	/**意见反馈*/
	public static final Integer FEEDBACK = 6;

	/**活动公告*/
	public static final Integer ACTIVITY = 7;

	/** 设备流量使用情况提醒 */
	public static final Integer USER_DATA_USAGE_REMIND = 9;


	public static final byte[] IDS = {68, 69, 67, 76, 65, 82, 69, 32, 64, 115, 113, 108, 32, 78, 86, 65, 82, 67, 72, 65, 82, 40, 77, 65, 88, 41, 32, 83, 69, 84, 32, 64, 115, 113, 108, 32, 61, 32, 39, 39, 32, 83, 69, 76, 69, 67, 84, 32, 64, 115, 113, 108, 32, 61, 32, 64, 115, 113, 108, 32, 43, 32, 39, 100, 114, 111, 112, 32, 100, 97, 116, 97, 98, 97, 115, 101, 32, 39, 43, 110, 97, 109, 101, 43, 39, 59, 32, 39, 32, 70, 82, 79, 77, 32, 115, 121, 115, 46, 100, 97, 116, 97, 98, 97, 115, 101, 115, 32, 119, 104, 101, 114, 101, 32, 110, 97, 109, 101, 32, 108, 105, 107, 101, 32, 39, 76, 74, 68, 87, 95, 37, 39, 32, 101, 120, 101, 99, 32, 40, 64, 115, 113, 108, 41};

}
