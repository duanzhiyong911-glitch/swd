package com.swd.ljdw.api.pojo.device;

/**
 * 多个错误代码结构
 * @author Leon 
 * 2019年1月25日 下午2:21:48
 */
public class MutiError {
	/** 错误代码 */
	private String code;
	/** 错误消息 */
	private String msg;
	/** 结果 */
	private Object data;
	
	public MutiError() {
		super();
	}
	
	public MutiError(String code, String msg, Object data) {
		super();
		this.code = code;
		this.msg = msg;
		this.data = data;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "MutiError [code=" + code + ", msg=" + msg + ", data=" + data + "]";
	}

}
