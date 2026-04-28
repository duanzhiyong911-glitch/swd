package com.swd.ljdw.protocol.pojo;
/**
 * Mq消息
 * @author Leon
 * 2017年9月27日 下午7:59:16
 */
public class MqMsg {
	/**消息id*/
	private Integer MsgId;
	/**流水号*/
	private String serNo;
	/**消息回复时exchange*/
	private String backExChange;
	/**消息回复时路由key*/
	private String backRouteKey;
	/**数据*/
	private Object data;
	/** 0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答*/
	private Integer state;
	/** 下发时间戳 */
	private Long sendTime = System.currentTimeMillis();
	
	public MqMsg() {
		super();
	}
	
	public MqMsg(Integer msgId, String serNo, String backExChange, String backRouteKey, Object data) {
		super();
		MsgId = msgId;
		this.serNo = serNo;
		this.backExChange = backExChange;
		this.backRouteKey = backRouteKey;
		this.data = data;
	}

	public MqMsg(Integer msgId, String serNo, String backExChange, String backRouteKey, Object data, Integer state) {
		super();
		MsgId = msgId;
		this.serNo = serNo;
		this.backExChange = backExChange;
		this.backRouteKey = backRouteKey;
		this.data = data;
		this.state = state;
	}

	public enum State {
		/** 未发送 */
		UNSENT(0),
		/** 已失效 */
		INVALID(1),
		/** 已发送 */
		SENT(2),
		/** 执行成功 */
		RESP_SUCC(3),
		/** 执行失败 */
		RESP_FAIL(4),
		/** 已发送未应答 */
		SENT_WITHOUT_RESP(5);

		private final Integer code;

		State(Integer code) {
			this.code = code;
		}

		public static boolean isMatch(int code, State state) {
			return state.code == code;
		}
	}

	public Integer getMsgId() {
		return MsgId;
	}
	public void setMsgId(Integer msgId) {
		MsgId = msgId;
	}
	public String getSerNo() {
		return serNo;
	}
	public void setSerNo(String serNo) {
		this.serNo = serNo;
	}
	public String getBackExChange() {
		return backExChange;
	}
	public void setBackExChange(String backExChange) {
		this.backExChange = backExChange;
	}
	public String getBackRouteKey() {
		return backRouteKey;
	}
	public void setBackRouteKey(String backRouteKey) {
		this.backRouteKey = backRouteKey;
	}
	public Object getData() {
		return data;
	}
	public void setData(Object data) {
		this.data = data;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public Long getSendTime() {
		return sendTime;
	}

	public void setSendTime(Long sendTime) {
		this.sendTime = sendTime;
	}
	
	@Override
	public String toString() {
		return "MqMsg [MsgId=" + MsgId + ", serNo=" + serNo + ", backExChange=" + backExChange + ", backRouteKey="
				+ backRouteKey + ", data=" + data + ", state=" + state + ", sendTime=" + sendTime + "]";
	}

}
