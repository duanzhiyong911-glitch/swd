package com.swd.ljdw.alarm.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.PathPlanSwitchDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanQueryDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanUpdateDto;
import com.swd.ljdw.alarm.entity.dto.res.PathPlanVo;
import com.swd.ljdw.alarm.entity.po.PathPlan;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

public interface PathPlanService {

    IPage<PathPlanVo> query(PathPlanQueryDto dto, TokenUser user);

    void deleteById(Long id, TokenUser user);

    void add(PathPlanAddDto pathPlanAddDto, TokenUser user);

    PathPlan queryById(Long pathPlanId);

    void update(PathPlanUpdateDto dto, TokenUser user);

    String getPathName(Long aLong);

    List<PathPlanSwitchDto> listPathPlanByIds(List<Long> ids);
}
