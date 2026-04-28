package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.feign.DepartmentService;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.pojo.user.department.GetDepartmentByDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author Jaffer
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private RemoteDepartmentService remoteDepartmentService;

    @Override
    public RemoteDepartmentDto getDepartment(Long deptId){
        JsonResult<RemoteDepartmentDto> jsonResult = remoteDepartmentService.getDepartment(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


    @Override
    public List<RemoteDepartmentDto> getDepartmentByDeptIdList(List<Long> deptIds){
        GetDepartmentByDeptIdListReqDto reqDto = new GetDepartmentByDeptIdListReqDto();
        reqDto.setDeptIdList(deptIds);
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDepartmentByDeptIdList(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag) {
        JsonResult<List<Long>> childrenDeptIds = remoteDepartmentService.getChildrenDeptIdsByDeptId(deptId, subFlag, selfFlag);
        return Optional.ofNullable(childrenDeptIds)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getDeptIdsByEntId(Long entId) {
        JsonResult<List<Long>> childrenDeptIds = remoteDepartmentService.getDeptIdsByEntId(entId);
        return Optional.ofNullable(childrenDeptIds)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
