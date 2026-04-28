package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDeptIdDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.UserConvertor;
import com.swd.ljdw.location.feign.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private RemoteUserService userService;
    @Autowired
    private RemoteDepartmentService departmentService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Override
    public List<UserDto> getByParentLink(Long userId) {
        JsonResult<List<RemoteUserResDto>> jsonResult = userService.getByParentLink(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDto2Dto)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public Map<Long, String> getEntNameMap(Set<Long> entIds) {
        GetEnterpriseByEntIdListReqDto getEnterpriseByEntIdListReqDto = new GetEnterpriseByEntIdListReqDto();
        getEnterpriseByEntIdListReqDto.setEntIds(new ArrayList<>(entIds));
        JsonResult<List<RemoteEnterpriseBriefInfoDto>> jsonResult = remoteEnterpriseService.getEnterpriseByEntIdList(getEnterpriseByEntIdListReqDto);
        List<RemoteEnterpriseBriefInfoDto> list = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        return list.stream()
                .collect(Collectors.toMap(RemoteEnterpriseBriefInfoDto::getEntId, RemoteEnterpriseBriefInfoDto::getEntName));
    }

    @Override
    public List<UserDto> getNameAndUserId(Collection userIds) {
        JsonResult<List<RemoteUserResDto>> jsonResult = userService.getNameAndUserId(userIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDto2Dto)
                .orElse(Collections.emptyList());
    }

    @Override
    public Boolean customUserCheck(TokenUser userDtoToken) {
        RemoteUserResDto remoteUserResDto = UserConvertor.INSTANCE.toremoteUserResDto(userDtoToken);
        JsonResult<Boolean> jsonResult = userService.customUserCheck(remoteUserResDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public List<UserDto> getList(int pageIndex, int pageSize) {
        JsonResult<List<RemoteUserResDto>> jsonResult = userService.getList(pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDto2Dto)
                .orElse(Collections.emptyList());
    }
    @Override
    public UserDto getByUserId(Long userId) {
        JsonResult<RemoteUserResDto> jsonResult = userService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteResDto2Dto)
                .orElse(null);
    }

    @Override
    public boolean checkDeviceAuth(TokenUser tokenUser, Long carId) {
        JsonResult<Boolean> jsonResult = userService.checkDeviceAuth(tokenUser, carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public Map<Long, String> getDeptNameMap(List<Long> deptList) {
        RemoteDeptIdDto remoteDeptIdDto = new RemoteDeptIdDto();
        remoteDeptIdDto.setDeptIds(deptList);
        JsonResult<List<RemoteDepartmentDto>> jsonResult = departmentService.getListByDeptIds(remoteDeptIdDto);
        List<RemoteDepartmentDto> departmentDtoList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return departmentDtoList.stream()
                .collect(Collectors.toMap(RemoteDepartmentDto::getDeptId, RemoteDepartmentDto::getDeptName, (v1, v2) -> v1));
    }

    @Override
    public List<RemoteEnterprise> getEntList(int pageIndex, int pageSize) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.getEntList(pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getAllChildId(Long userId) {
        JsonResult<RemoteChildIdResDto> jsonResult = userService.getAllChildId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }


}
