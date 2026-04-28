package com.swd.ljdw.device.constant;
/**
 * 远程指令常量
 * @author Leon
 * 2017年11月7日 下午2:34:38
 */
public class RemoteControlConstant {
	/**网关定义的指令状态*/
	/**下发指令成功*/
	public static final int REMOTE_CONTROL_SEND_SUCC=1;
	/**下发指令失败*/
	public static final int REMOTE_CONTROL_SEND_FAIL=2;
	/**终端不支持*/
	public static final int REMOTE_CONTROL_TER_NOTSUPPORT=3;
	/**离线指令已经缓存*/
	public static final int REMOTE_CONTROL_SEND_OFFLINE=4;
	/**终端回复成功*/
	public static final int REMOTE_CONTROL_TER_RESP_SUCC=10;
	/**终端回复失败*/
	public static final int REMOTE_CONTROL_TER_RESP_FAIL=11;
	
	
	/***平台定义的指令状态**/
	/**未发送*/
	public static final int STATE_CONTROL_SEND_NO=0;

	/**已下发*/
	public static final int STATE_CONTROL_SEND_SUCC=2;
	
	/**执行成功*/
	public static final int STATE_CONTROL_RESP_SUCC=3;
	/**执行失败*/
	public static final int STATE_CONTROL_RESP_FAIL=4;
	
	/**已失效*/
	public static final int STATE_CONTROL_INVALID=1;
	
	/**已发送无应答*/
	public static final int STATE_CONTROL_SEND_RESP_NO=5;

	//------------------------ 指令类型-----------------------
   /**
    * 自定义指令 类型
    * @author: saiuna
    * @Date: 2020/11/6  15:15
    */
   public static final Integer REMOTE_TYPE_VOICE = 3;
   public static final Integer REMOTE_TYPE_CUSTOM = 4;


	//--------------------------敏感指令关键字--------------
	/**敏感指令关键字*/
	public static final String SENSITIVE_SERVER = "SERVER";
	/**敏感指令关键字*/
	public static final String SENSITIVE_TRANSFER = "*T:";
	/**敏感指令关键字*/
	public static final String SENSITIVE_Q = "*Q:";
	/**敏感指令关键字*/
	public static final String SENSITIVE_GMNET = "GMNET";

	// 该指令不做敏感指令判定
	public static final String NOT_SENSITIVE_SERVER_QUERY = "SERVER#";
	public static final String REMOTE_CONTROL_PASSWD = "passwd";
	public static final String REMOTE_CONTROL_CHILD_ORDER = "orderId";


	//mq
//	/**终端回复成功*/
//	public static final int REMOTE_CONTROL_TER_RESP_SUCC=10;
//	/**终端回复失败*/
//	public static final int REMOTE_CONTROL_TER_RESP_FAIL=11;
}
