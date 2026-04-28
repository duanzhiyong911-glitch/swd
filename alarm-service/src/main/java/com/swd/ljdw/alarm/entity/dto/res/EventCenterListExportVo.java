package com.swd.ljdw.alarm.entity.dto.res;

import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/03/20
 */
@Data
@Builder
public class EventCenterListExportVo {

    private String alarmTypeName;

    private String machineName;

    private String handleStatus;

    private String riskLevel;

    private String location;

    private String alarmTime;

    private String userName;

    private String imageUrls;

    private String videoUrl;

    public List<String> convert2ExcelResult() {
        return Lists.newArrayList(getAlarmTypeName(), getMachineName(), getHandleStatus(), getRiskLevel(), getUserName(),
                getImageUrls(), getVideoUrl(), getLocation(), getAlarmTime());
    }

}
