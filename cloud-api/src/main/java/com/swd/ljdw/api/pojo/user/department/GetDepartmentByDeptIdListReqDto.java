package com.swd.ljdw.api.pojo.user.department;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/10
 */
@Data
public class GetDepartmentByDeptIdListReqDto {
    List<Long> deptIdList;
}
