package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.PushSetting;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2023/5/26
 */
public interface PushSettingMapper {

    PushSetting findAlarmSettingByFkId(@Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

    PushSetting findPosSettingByEntId(@Param("fkId") Long fkId);
}
