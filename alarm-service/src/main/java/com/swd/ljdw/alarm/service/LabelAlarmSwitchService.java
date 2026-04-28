package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;

import java.util.List;

/**
* @author 74023
* @description 针对表【label_alarm_switch(子标签报警开关)】的数据库操作Service
* @createDate 2024-07-29 18:10:44
*/
public interface LabelAlarmSwitchService extends IService<LabelAlarmSwitch> {
    
    void insertBatch(List<LabelAlarmSwitch> labelAlarmSwitch);
}
