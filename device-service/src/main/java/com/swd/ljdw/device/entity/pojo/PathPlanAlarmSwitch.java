package com.swd.ljdw.device.entity.pojo;

import com.swd.ljdw.device.util.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PathPlanAlarmSwitch {
    private Long id;
    /** 线路id */
    private Long pathPlanId;
    /** 开始触发时间 */
    private String triggerStartTime;
    /** 结束触发时间 */
    private String triggerEndTime;
    /** 偏移距离 单位：米 */
    private Double offsetDistance;
    /** 总开关 */
    private Integer mainSwitch;
    /** 超速告警开关 */
    private Integer overSpeedOpen;
    /** 超速告警阈值 单位：km/s */
    private Double overSpeedThreshold;
    /** 偏移路径告警时间间隔 单位：秒 */
    private Integer alarmTimeInterval;

    private Long userId;

    private String points;

    /** 上次告警时间 UTC时间 */
    private String lastAlarmTime;

    public String getLastAlarmTime() {
        return lastAlarmTime;
    }

    public void setLastAlarmTime(String lastAlarmTime) {
        this.lastAlarmTime = lastAlarmTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPathPlanId() {
        return pathPlanId;
    }

    public void setPathPlanId(Long pathPlanId) {
        this.pathPlanId = pathPlanId;
    }

    public String getTriggerStartTime() {
        return triggerStartTime;
    }

    public void setTriggerStartTime(String triggerStartTime) {
        this.triggerStartTime = triggerStartTime;
    }

    public String getTriggerEndTime() {
        return triggerEndTime;
    }

    public void setTriggerEndTime(String triggerEndTime) {
        this.triggerEndTime = triggerEndTime;
    }

    public Double getOffsetDistance() {
        return offsetDistance;
    }

    public void setOffsetDistance(Double offsetDistance) {
        this.offsetDistance = offsetDistance;
    }

    public Integer getMainSwitch() {
        return mainSwitch;
    }

    public void setMainSwitch(Integer mainSwitch) {
        this.mainSwitch = mainSwitch;
    }

    public Integer getOverSpeedOpen() {
        return overSpeedOpen;
    }

    public void setOverSpeedOpen(Integer overSpeedOpen) {
        this.overSpeedOpen = overSpeedOpen;
    }

    public Double getOverSpeedThreshold() {
        return overSpeedThreshold;
    }

    public void setOverSpeedThreshold(Double overSpeedThreshold) {
        this.overSpeedThreshold = overSpeedThreshold;
    }

    public Integer getAlarmTimeInterval() {
        return alarmTimeInterval;
    }

    public void setAlarmTimeInterval(Integer alarmTimeInterval) {
        this.alarmTimeInterval = alarmTimeInterval;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPoints() {
        return points;
    }

    public void setPoints(String points) {
        this.points = points;
    }

    public List<Point> getPointList() {
        String localPoints = this.points;
        if (StringUtil.isBlank(localPoints)) {
            return Collections.emptyList();
        }
        String[] split = localPoints.split(";");
        List<Point> pointList = new ArrayList<>(split.length);
        for (String point : split) {
            String[] lngLat = point.split(",");
            pointList.add(new Point(Double.parseDouble(lngLat[0]), Double.parseDouble(lngLat[1])));
        }
        return pointList;
    }

    @Override
    public String toString() {
        return "PathPlanAlarmSwitch{" +
                "id=" + id +
                ", pathPlanId=" + pathPlanId +
                ", triggerStartTime='" + triggerStartTime + '\'' +
                ", triggerEndTime='" + triggerEndTime + '\'' +
                ", offsetDistance=" + offsetDistance +
                ", mainSwitch=" + mainSwitch +
                ", overSpeedOpen=" + overSpeedOpen +
                ", overSpeedThreshold=" + overSpeedThreshold +
                ", alarmTimeInterval=" + alarmTimeInterval +
                ", userId=" + userId +
                ", points='" + points + '\'' +
                '}';
    }
}
