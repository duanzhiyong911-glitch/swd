package com.swd.ljdw.alarm.entity.dto.mid;

public class AlarmDto implements Comparable<AlarmDto> {
    private String alarmId;
    private String alarmValue;

    public String getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(String alarmId) {
        this.alarmId = alarmId;
    }

    public String getAlarmValue() {
        return alarmValue;
    }

    public void setAlarmValue(String alarmValue) {
        this.alarmValue = alarmValue;
    }

    public AlarmDto(String alarmId, String alarmValue) {
        this.alarmId = alarmId;
        this.alarmValue = alarmValue;
    }

    @Override
    public int compareTo(AlarmDto dto) {
        return this.alarmId.compareTo(dto.getAlarmId());
    }

}
