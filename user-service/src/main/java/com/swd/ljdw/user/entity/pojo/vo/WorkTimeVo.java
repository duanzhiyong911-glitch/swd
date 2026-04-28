package com.swd.ljdw.user.entity.pojo.vo;

import java.io.Serializable;

/**
 * 
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public class WorkTimeVo implements Serializable {


	private static final long serialVersionUID = -1469324135058136610L;
	/**
	 * 日期
	 */
	private String workDay;

	/**
	 * 工作时长 s
	 */
	private Long workTime;

	public WorkTimeVo() {
	}

	public WorkTimeVo(String workDay, Long workTime) {
		this.workDay = workDay;
		this.workTime = workTime;
	}

	public String getWorkDay() {
		return workDay;
	}

	public void setWorkDay(String workDay) {
		this.workDay = workDay;
	}

	public Long getWorkTime() {
		return workTime;
	}

	public void setWorkTime(Long workTime) {
		this.workTime = workTime;
	}
}
