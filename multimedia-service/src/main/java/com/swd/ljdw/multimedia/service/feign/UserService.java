package com.swd.ljdw.multimedia.service.feign;

import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.multimedia.entity.dto.UserDto;

import java.util.List;

public interface UserService {

    List<Long> getAllChildId(Long userId);

    /**
     * 分页信息查询用户
     * @return
     */
    List<UserDto> selectUserByPage(Integer pageIndex,Integer pageSize);

    String getDeptParentLink(Long deptId);

    Long getDeptIdByEmployeeId(Long employeeId);

    /**
     * 获取下级部门列表
     * @param employeeId 当前登录用户id
     * @param deptId 所属部门id
     * @param entId 所属企业id
     * @return 部门列表
     */
    List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId);

    boolean checkDeviceAuth(TokenUser tokenUser, Long carId);
    boolean checkDeviceAuth(TokenUser tokenUser, List<Long> carIds);
    
    List<Long> filterUserAuth(TokenUser user, List<Long> carIds);
}
