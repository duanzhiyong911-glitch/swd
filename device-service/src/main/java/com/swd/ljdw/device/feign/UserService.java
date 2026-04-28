package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.ObjectDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.vo.UserVo;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/29 16:45
 */
public interface UserService {


    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    UserDto getByUserId(Long userId);

    /**
     * 根据用户id批量查询
     * @param userIds
     * @return
     */
    List<UserDto> getByUserIdBatch(List<Long> userIds);

    /**
     * 根据父id查询
     * @param parentId
     * @return
     */
    List<UserDto> getByParentId(Long parentId);

    /**
     * 获取所有子代理商ID，包括自己
     * @param userId
     * @return
     */
    List<Long> getAllChildId(Long entId);

    void checkPassword(UserDto user, String password);

    /**
     * 不用数据库递归的方式 获取所有的用户包括子集
     * @param sub 是否包含自身
     * @return 单车用户返回自身
     * @author: saiuna
     * @Date: 2021/1/25  16:46
     */
    List<Long> getChildIdByUser(UserDto user, boolean sub);

    /**
     * 获取直属下级的编号
     * @author saiuna
     * @Date: 2021/3/12  14:50
     */
    List<Long> getUserIdsByParentId(Long userId);

    List<UserDto> getByParentLink(Long userId);

    /**
     * 根据用户名或者登录名查询
     *
     * @param condition
     * @return
     */
    List<UserDto> queryByUserNameOrName(String condition);


    /**
     * 检查是不是体验用户
     * @param user
     */
    void demoCheck(UserDto user);

    /**
     * 检查是否拥有断开油电的权限
     * */
    boolean checkOpenPoilPermission(UserVo user);

    String getIndexParentLinkStr(Long entId);

    LinkedList<Long> getLinkedParentIdsWithOwn(Long userId);

    LinkedList<Long> getLinkedParentIdsWithoutOwn(Long userId);

    List<UserDto> getList(Integer pageIndex, Integer pageSize);

    List<Long> getAdminAndBizUserIds(Integer pageIndex, Integer pageSize);

    List<Long> getBusinessIdsByParentId(Long parentId);

    List<Long> getEntIdListByEmployee(TokenUser user, Long entId);

    Boolean isAdmin(Long employeeId);

    Map<Long, String> getPhoneByClientUser(List<Long> userIdList);

    List<Long> getDeptIdListByEmployee(Long employeeId, Long deptId);

    /**
     * 查询部门id列表(角色权限)
     * @param employeeId 用户id
     * @param deptId 所属部门id
     * @param entId 所属组织id
     * @return 部门id列表
     */
    List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId);

    Map<Long, String> getEntNameByEmployee(TokenUser user);

    RemoteEnterpriseChangeInfoResDto getEnterpriseChangeInfoById(Long entId);

    RemoteEnterpriseBriefInfoDto getEnterpriseById(Long entId);

    RemoteDepartmentDto getDepartment(Long deptId);

    Long getDeptIdByEmployeeId(Long employeeId);

    Map<Long, String> getDeptNameByEmployee(Long employeeId);

    String getDeptParentLink(Long deptId);

    RemoteFkIdResDto getResourceFkId(Integer userType, Long userId, Long entId);

    Map<Long, String> getUserNameMap(Set<Long> userIds);

    Map<Long, String> getEntNameMap(Set<Long> entIds);

    Map<Long, String> getDeptNameMap(List<Long> deptIds);

    List<RemoteEmployeeBriefInfoDto> getSupperAdminOfEnt(Set<Long> entIds);

    Map<Long, RemoteEmployeeBriefInfoDto> getSupperAdminOfEntMap(Set<Long> entIds);

    RemoteEmployeeBriefInfoDto getEmployee(Long employeeId);

    RemoteClientUserVo getClientUser(Long clientUserId);

    /**
     * 获取对象列表
     * @param includeSubFlag 是否包含下级
     * @param user TokenUser
     * @param objectIdList 对象id列表
     * @return 对象类型
     */
    Integer getObjectList(Boolean includeSubFlag, TokenUser user, List<Long> objectIdList);

    /**
     * 获取所有对象id
     * @param type 对象类型 1.组织 2.部门
     * @return 组织id列表
     */
    List<Long> getAllObjectId(Integer type);

    /**
     * 获取所有非删除的组织或者部门信息
     * @param type 对象类型 1.组织 2.部门
     * @return List<ObjectDto>
     */
    List<ObjectDto> getAllObjectDto(Integer type);


    /**
     * 用户活跃度 数量  （包含下级，排除车辆用户）
     * @return List<UserCount>
     */
    List<UserCount>  findLivelyUserCountAll();


    List<UserCount> findUserCountAll();

    /***
     * 根据组织名称模糊查询
     * @param entId 企业id
     * @param condition 组织名
     * @param size 返回条目
     * @return 组织列表
     */
    List<EnterpriseDto> queryByEntName(Long entId, String condition, Integer size);

    /***
     * 根据组织名称精确查询
     * @param entId 企业id
     * @param condition 组织名
     * @return 组织
     */
    EnterpriseDto queryByEntName(Long entId, String condition);

    /**
     * 根据组织id查询下级组织
     * @param entId 当前用户的组织id
     * @param subFlag 是否包含全部下级
     * @return List<EnterpriseDto>
     */
    List<EnterpriseDto> queryChildrenByEntId(Long entId, Boolean subFlag);
    /**
     * 根据组织id查询下级组织
     * @param entId 当前用户的组织id
     * @param subFlag 是否包含全部下级
     * @return 组织id列表
     */
    List<Long> queryChildrenIdList(Long entId, Boolean subFlag);

    boolean checkDeviceAuth(TokenUser tokenUser, Long carId);
    boolean checkDeviceAuth(Long entId, Long carId);

    DataPermissions getDataPermissions(TokenUser tokenUser, boolean subFlag);

    RemoteDepartmentDto getRootDepartment(Long entId);

    List<Long> filterSubEnt(Long entId, List<Long> entIdList);

    List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag);

    List<Long> getDeptIdListByUser(TokenUser tokenUser, Long deptId);

    List<RemoteDepartmentDto> getDepartmentListByUser(TokenUser tokenUser, Long deptId);

    List<Long> getAllEmployeeIdByEnt(Long entId);

    List<Long> getAllEmployeeIdByDept(Long deptId);

    List<Long> getObjectListByRole(Boolean subFlag, TokenUser tokenUser);

    List<Long> getEntIdListParentLink(Long entId);

    List<RemoteEnterprise> getEntIdAfterId(Long lastEntId, Integer batchSize);
    
    boolean isSwdAdmin(Long entId);

    boolean checkEntAuth(TokenUser tokenUser, Long entId);

    boolean checkEntAuth(Long entId, Long targetEntId);

    boolean hasChild(Long targetEntId);

    List<RemoteUserCountForSaleArchive> getUserCountList();
}
