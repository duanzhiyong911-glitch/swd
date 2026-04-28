package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.user.entity.dto.mid.AlarmCountDto;
import com.swd.ljdw.user.entity.pojo.alarmsta.AlarmCount;

import java.util.List;

/**
 * 风控网页平台信息
 * @author Leon 
 * 2017年10月14日 下午4:10:11
 */
public class FKPlatformInfo {
	/**用户id*/
	private Long userId;
	/** 关注总数 */
	private Integer focusCount;
	/** 离线数量 */
	private Integer offlineCount;
	/** 到期数量 */
	private List<AlarmCountDto> alarmCounts;
	
	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getFocusCount() {
		return focusCount;
	}

	public void setFocusCount(Integer focusCount) {
		this.focusCount = focusCount;
	}

	public Integer getOfflineCount() {
		return offlineCount;
	}

	public void setOfflineCount(Integer offlineCount) {
		this.offlineCount = offlineCount;
	}

	public List<AlarmCountDto> getAlarmCounts() {
		return alarmCounts;
	}

	public void setAlarmCounts(List<AlarmCountDto> alarmCounts) {
		this.alarmCounts = alarmCounts;
	}

	@Override
	public String toString() {
		return "FKPlatformInfo [userId=" + userId + ", focusCount=" + focusCount + ", offlineCount=" + offlineCount + ", alarmCounts=" + alarmCounts + "]";
	}

}
