package com.swd.ljdw.alarm.entity.po;

import com.swd.ljdw.alarm.entity.dto.mid.Point;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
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
    /**
     * 对象id
     */
    private Long objectId;
    /**
     * 对象类型
     */
    private Integer objectType;

    private String points;

    /** 上次告警时间 UTC时间 */
    private String lastAlarmTime;

    private String createTime;
    private String updateTime;

    public List<Point> getPointList() {
        String localPoints = this.points;
        if (StringUtils.isBlank(localPoints)) {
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

}
