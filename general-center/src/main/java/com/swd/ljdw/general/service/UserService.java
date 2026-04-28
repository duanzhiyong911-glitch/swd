package com.swd.ljdw.general.service;

import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.commons.pojo.User;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/28
 */
public interface UserService {
    User getByName(String name);

    List<Long> getAllChildId(Long targetUserId);

    List<User> getByUserIdBatch(List<Long> userIds);

    String getEntName(Long entId);

    RemoteEmployeeBriefInfoDto getEmployeeByUserName(String userName);

    List<Long> queryEntChildrenIdList(Long targetEntId);

    List<RemoteEmployeeBriefInfoDto> getAllEmployeeByIds(List<Long> employeeIdList);

    List<RemoteEnterpriseBriefInfoDto> getEnterpriseByEntIdList(List<Long> enterpriseIdList);

    boolean isSwdAdmin(Long entId);
}
