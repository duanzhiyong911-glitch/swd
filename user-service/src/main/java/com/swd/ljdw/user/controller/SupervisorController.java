package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteSupervisorService;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorDto;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorQueryDto;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.req.SupervisorQueryDto;
import com.swd.ljdw.user.entity.dto.res.SupervisorResDto;
import com.swd.ljdw.user.service.SupervisorService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/6/20
 */
@RestController
@RequestMapping(RemoteSupervisorService.PATH)
public class SupervisorController implements RemoteSupervisorService {

    @Autowired
    private SupervisorService supervisorService;


    @ApiOperation(value = "查询监管员")
    @PostMapping("/querySupervisor")
    public JsonResult<List<SupervisorResDto>> querySupervisor(@RequestBody @NotNull SupervisorQueryDto supervisorQueryDto,
                                                              @GetSassTokenUser TokenUser user) {
        return JsonResponseUtil.succ(supervisorService.querySupervisor(supervisorQueryDto, user.getEntId()));
    }

    @Override
    public JsonResult<List<RemoteSupervisorDto>> querySupervisorFeign(@RequestBody @NotNull RemoteSupervisorQueryDto remoteSupervisorQueryDto) {
        SupervisorQueryDto supervisorQueryDto = new SupervisorQueryDto();
        BeanUtils.copyProperties(remoteSupervisorQueryDto, supervisorQueryDto);
        List<SupervisorResDto> supervisorResDtos = supervisorService.querySupervisor(supervisorQueryDto, remoteSupervisorQueryDto.getEntId());
        return JsonResponseUtil.succ(BeanUtil.copyToList(supervisorResDtos, RemoteSupervisorDto.class));
    }
}
