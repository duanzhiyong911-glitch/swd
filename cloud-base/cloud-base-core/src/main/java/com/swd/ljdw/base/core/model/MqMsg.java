package com.swd.ljdw.base.core.model;

import org.apache.skywalking.apm.toolkit.trace.TraceContext;


/**
 * 通用Mq消息实体
 * @author liduchang
 */

public class MqMsg<T> extends TraceId {

	/**topic*/
	private String topic;
	/**消息id*/
	private Integer msgId;

	/**数据*/
	private T data;

	/** 生产者发送时间戳 */
	private Long sendTime = System.currentTimeMillis();

	public MqMsg() {
		super();
	}

	public MqMsg(String topic, Integer msgId, T data) {
		super();
		this.topic = topic;
		this.msgId = msgId;
		this.data = data;
		this.traceId = TraceContext.traceId();
	}

	public String getTopic() {
		return topic;
	}

	public void setTopic(String topic) {
		this.topic = topic;
	}

	public Integer getMsgId() {
		return msgId;
	}

	public void setMsgId(Integer msgId) {
		this.msgId = msgId;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
