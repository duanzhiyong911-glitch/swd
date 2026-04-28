package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.PathPlanSwitchDto;
import com.swd.ljdw.alarm.entity.po.PathPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Mapper
public interface PathPlanMapper extends BaseMapper<PathPlan> {
    void update(PathPlan entity);

    void deleteById(@Param("id") Long id);

    /**
     * 分页查询
     * @param page 分页信息
     * @param deptId
     * @param name
     * @return
     */
    IPage<PathPlan> queryByObjectTypePage(Page<PathPlan> page, @Param("objectId") Long objectId, @Param("objectType") Integer objectType, @Param("name") String name);

    PathPlan queryById(@Param("id") Long id);

    String getPathName(Long pathPlanAlarmSwitchId);

    List<PathPlanSwitchDto> listPathPlanByIds(@Param("ids")List<Long> ids);
}
