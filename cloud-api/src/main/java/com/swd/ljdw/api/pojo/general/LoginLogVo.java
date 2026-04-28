package com.swd.ljdw.api.pojo.general;

/**
 * 登录日志
 * @author Leon
 * 2017年4月26日 下午7:28:29
 */
public class LoginLogVo {

	private String userName;

	private String name;
	/**库日期*/
	private String date;
	/**用户类型*/
	private Integer type;
	/**用户id*/
	private Long id;
	/**登录时间*/
	private String loginTime;
	/**ip*/
	private String ip;
	/**代理*/
	private String agent;

	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public Integer getType() {
		return type;
	}
	public void setType(Integer type) {
		this.type = type;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getLoginTime() {
		return loginTime;
	}
	public void setLoginTime(String loginTime) {
		this.loginTime = loginTime;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public String getAgent() {
		return agent;
	}
	public void setAgent(String agent) {
		this.agent = agent;
	}
	@Override
	public String toString() {
		return "LoginLog [type=" + type + ", id=" + id + ", loginTime=" + loginTime + ", ip=" + ip + ", agent=" + agent + "]";
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
