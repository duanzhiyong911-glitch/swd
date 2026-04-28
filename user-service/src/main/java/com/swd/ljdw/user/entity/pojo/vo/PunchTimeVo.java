package com.swd.ljdw.user.entity.pojo.vo;

/**
 * 上下班打卡时间
 * 
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public class PunchTimeVo {

	/**
	 * 开始时间
	 */
	private String startTime;
	/**
	 * 结束时间
	 */
	private String endTime;


	public String getStartTime() {
		return startTime;
	}

	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	public String getEndTime() {
		return endTime;
	}

	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("PunchTimeVo{");
		sb.append("startTime='").append(startTime).append('\'');
		sb.append(", endTime='").append(endTime).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
