package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PathPlanAlarmSwitchMapper {

    List<PathPlanAlarmSwitch> queryByPathPlanIds(@Param("pathPlanIds")List<Long> pathPlanIds, @Param("userId")Long userId);

    List<PathPlanAlarmSwitch> queryByPathPlanId(@Param("pathPlanId")Long pathPlanId, @Param("userId")Long userId);

    void deleteById(@Param("id") Long id);

    void deleteByIds(@Param("ids") List<Long> ids);

    IPage<CarPathPlanAlarmVo> queryNoCarIdByPage(Page<CarPathPlanAlarmVo> page, @Param("dto") CarPathPlanAlarmSwitchQueryDto dto);

    IPage<CarPathPlanAlarmVo> queryHaveCarIdByPage(Page<CarPathPlanAlarmVo> page, @Param("dto") CarPathPlanAlarmSwitchQueryDto dto);

    CarPathPlanAlarmVo queryPathPlanAndAlarmById(Long id);

    List<CarPathPlanAlarmVo> queryPathPlanAndAlarmByIds(@Param("ids")List<Long> ids);

    void insert(PathPlanAlarmSwitch pathPlanAlarmSwitch);

    void update(PathPlanAlarmSwitch pathPlanAlarmSwitch);

    PathPlanAlarmSwitch queryById(Long id);

    void updateExperienceAccountTime(@Param("time") String time,
                                     @Param("startId") Long pathPlanAlarmSwitchStartId,
                                     @Param("endId") Long pathPlanAlarmSwitchEndId);

    List<Long> queryExperienceAccountCarId(@Param("startId") Long pathPlanAlarmSwitchStartId,@Param("endId") Long pathPlanAlarmSwitchEndId);
}
