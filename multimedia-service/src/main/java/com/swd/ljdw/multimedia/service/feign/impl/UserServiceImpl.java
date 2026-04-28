package com.swd.ljdw.multimedia.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.UserConvertor;
import com.swd.ljdw.multimedia.entity.dto.UserDto;
import com.swd.ljdw.multimedia.service.feign.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;

    @Override
    public List<Long> getAllChildId(Long userId) {
        JsonResult<RemoteChildIdResDto> jsonResult = remoteUserService.getAllChildId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserDto> selectUserByPage(Integer pageIndex, Integer pageSize) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getList(pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public String getDeptParentLink(Long deptId) {
        JsonResult<String> jsonResult = remoteDepartmentService.getDeptParentLink(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Long getDeptIdByEmployeeId(Long employeeId) {
        JsonResult<Long> jsonResult = remoteDepartmentService.getDeptIdByEmployeeId(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    @Override
    public List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId) {
        JsonResult<List<Long>> jsonResult = remoteDepartmentService.getDeptIdListByRole(employeeId, deptId, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public boolean checkDeviceAuth(TokenUser tokenUser, Long carId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuth(tokenUser, carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }
    
    @Override
    public boolean checkDeviceAuth(TokenUser tokenUser, List<Long> carIds) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuthBatch(tokenUser, carIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }
    
    @Override
    public List<Long> filterUserAuth(TokenUser user, List<Long> carIds) {
        JsonResult<List<Long>> jsonResult = remoteUserService.filterUserAuth(user, carIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
