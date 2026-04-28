package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchAddOrUpdateDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;
import java.util.Map;

public interface CarPathPlanAlarmSwitchService {

    List<PathPlanAlarmSwitch> queryByPathPlanIds(List<Long> pathPlanIds, Long userId);

    void deleteByPathPlanId(Long pathPlanId, Long userId);

    void deleteById(Long id);

    void deleteByIds(List<Long> ids);

    IPage<CarPathPlanAlarmVo> queryList(CarPathPlanAlarmSwitchQueryDto dto);

    CarPathPlanAlarmVo query(Long id);

    void addOrUpdate(CarPathPlanAlarmSwitchAddOrUpdateDto dto, boolean update, TokenUser user);

    Map<Long, CarPathPlanAlarmVo> queryIds(List<Long> ids);
}
