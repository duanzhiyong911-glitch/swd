package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mid.AlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;

/**
 * @author LSY
 * @since 2023/2/3
 */
public interface AlarmHandler {
    int handleAlarmId();
    void handle(PositionDto prePosition, PositionDto position, AlarmDto alarmDto);

    AlarmHandler DEFAULT = new DefaultAlarmHandler();

    class DefaultAlarmHandler implements AlarmHandler {

        private DefaultAlarmHandler(){}

        @Override
        public int handleAlarmId() {
            return AlarmTypeConstant.ALARM_TYPE_UN_KNOW;
        }

        @Override
        public void handle(PositionDto prePosition, PositionDto position, AlarmDto alarmDto) {
            // do nothing
        }
    }
}
