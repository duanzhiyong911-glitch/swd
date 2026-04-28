package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 74023
* @description 针对表【label_alarm_switch(子标签报警开关)】的数据库操作Mapper
* @createDate 2024-07-29 18:10:44
* @Entity com.swd.ljdw.web..pojo.LabelAlarmSwitch
*/
@Mapper
public interface LabelAlarmSwitchMapper extends BaseMapper<LabelAlarmSwitch> {
    
    void insertOrUpdateBatch(@Param("labelAlarmSwitchList") List<LabelAlarmSwitch> labelAlarmSwitchList);

    List<LabelAlarmSwitch> listByLabelId(@Param("labelIdList") List<Long> labelIdList);

    void insertLabelAlarmSwitch(@Param("param") LabelAlarmSwitch param);

    void updateByLabelIdAndType(@Param("param") LabelAlarmSwitch param);
}




