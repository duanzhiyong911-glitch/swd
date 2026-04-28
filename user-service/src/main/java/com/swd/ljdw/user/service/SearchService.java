package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeptOrEmployeeResDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;

import java.util.List;

/**
 * @author LSY
 * @since 2024/2/20
 */
public interface SearchService {
    GetDeptOrEmployeeResDto getDeptOrEmployee(TokenUser user, String queryStr);

    List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdmin(TokenUser tokenUser, String queryStr, Boolean subFlag, Integer limitSize);

    List<GetDepartmentResDto> getDepartment(TokenUser tokenUser, String queryStr);
}
