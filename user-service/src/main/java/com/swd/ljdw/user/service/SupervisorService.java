package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.res.SupervisorResDto;

import java.util.List;

/**
 * @author lrk
 * @date 2025/6/20
 */
public interface SupervisorService {

    /**
     * 查询该用户拥有的监管员（包含下级）
     */
    List<SupervisorResDto> querySupervisor(SupervisorQueryDto supervisorQueryDto, Long entId);

}
