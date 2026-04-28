package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.convertor.UserConvertor;
import com.swd.ljdw.general.service.UserService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/8/28
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteEmployeeService remoteEmployeeService;

    @Override
    public User getByName(String name) {
        JsonResult<RemoteUserResDto> jsonResult = remoteUserService.getByName(name);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::fromDto)
                .orElse(null);
    }

    @Override
    public List<Long> getAllChildId(Long targetUserId) {
        JsonResult<RemoteChildIdResDto> allChildId = remoteUserService.getAllChildId(targetUserId);
        return Optional.ofNullable(allChildId)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<User> getByUserIdBatch(List<Long> userIds) {
        JsonResult<List<RemoteUserResDto>> byUserIdBatch = remoteUserService.getByUserIdBatch(userIds);
        return Optional.ofNullable(byUserIdBatch)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::fromDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public String getEntName(Long entId) {
        JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteEnterprise::getEntName)
                .orElse(null);
    }

    @Override
    public RemoteEmployeeBriefInfoDto getEmployeeByUserName(String userName) {
        JsonResult<RemoteEmployeeBriefInfoDto> jsonResult = remoteEmployeeService.getEmployeeByUserName(userName);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<Long> queryEntChildrenIdList(Long targetEntId) {
        JsonResult<List<Long>> jsonResult = remoteEnterpriseService.queryChildrenIdList(targetEntId, true);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteEmployeeBriefInfoDto> getAllEmployeeByIds(List<Long> employeeIdList) {
        if (CollectionUtils.isEmpty(employeeIdList)) {
            return Collections.emptyList();
        }
        JsonResult<List<RemoteEmployeeBriefInfoDto>> jsonResult = remoteEmployeeService.getAllEmployeeByIds(employeeIdList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteEnterpriseBriefInfoDto> getEnterpriseByEntIdList(List<Long> enterpriseIdList) {
        if (CollectionUtils.isEmpty(enterpriseIdList)) {
            return Collections.emptyList();
        }
        GetEnterpriseByEntIdListReqDto getEnterpriseByEntIdListReqDto = new GetEnterpriseByEntIdListReqDto();
        getEnterpriseByEntIdListReqDto.setEntIds(enterpriseIdList);
        JsonResult<List<RemoteEnterpriseBriefInfoDto>> jsonResult = remoteEnterpriseService.getEnterpriseByEntIdList(getEnterpriseByEntIdListReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public boolean isSwdAdmin(Long entId) {
        JsonResult<Boolean> jsonResult = remoteEnterpriseService.isSwdAdmin(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }
}
