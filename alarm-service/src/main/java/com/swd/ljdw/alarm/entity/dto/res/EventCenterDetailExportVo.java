package com.swd.ljdw.alarm.entity.dto.res;

import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/3/20
 */
@Data
@Builder
public class EventCenterDetailExportVo {

    private String title;

    private String handleStatus;

    private String machineName;

    private String machineTypeName;

    private String speed;

    private String alarmTime;

    private String location;

    private List<EventCenterDetailLogExportVo> logs;

    public String getExcelHead() {
        return title + "#" + title;
    }

    public List<List<String>> getLogRecordingExcelData() {
        return getLogs().stream()
                .map(v -> Lists.newArrayList(v.getTime(), v.getLogTypeName(), v.getContent()))
                .collect(Collectors.toList());
    }

    @Data
    @Builder
    public static class EventCenterDetailLogExportVo {
        private String time;
        private String logTypeName;
        private String content;
    }

}
