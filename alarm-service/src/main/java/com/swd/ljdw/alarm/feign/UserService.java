package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.alarm.entity.dto.mid.DepartmentDto;
import com.swd.ljdw.alarm.entity.dto.mid.UserChildVo;
import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.PunchTimeRule;
import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface UserService {
    UserVo getByUserId(Long userId);

    Boolean supportControlOil(Long userId);

    Boolean demoCheck(Long userId);

    void updateSubAlarm(TokenUser user, Boolean subAlarm);

    List<UserVo> getByParentLink(Long targetUserId);

    List<Long> getAllChildId(Long userId);

    Long findMaxUserId();

    List<RemoteUserResDto> getByUserIdBatch(List<Long> userIds);

    void updateAllReadByUserAndKind(Integer alarm, Long userId, Integer userType, Integer alarmType);

    void deleteUserMsgDigestByDetailId(String detailId, Long userId);

    String getIndexParentLinkStr(Long userId);

    List<Long> getChildIdsByParentIds(List<Long> userIds);

    void insertUserMsgDigestBatch(List<UserMsgDigest> userMsgDigestes);

    List<PunchTimeRule> getPunchTimeRuleByImei(String imei);

    void updatePunchRecordState(RemotePunchRecordDto punchRecord);

    RemotePunchRecordDto getLatestPunchRecord(String imei);

    void updatePunchRecordPos(RemotePunchRecordDto record);

    void savePunchRecord(RemotePunchRecordDto punchRecord);

    List<UserChildVo> findChildIdsByUserIds(List<Long> subAlarmUserIds);

    /**
     * 通过部门id查询部门信息
     * @param deptId 部门id
     * @return DepartmentDto
     */
    DepartmentDto getByDeptId(Long deptId);

    Integer getTimeZoneByFkId(Long fkId, Integer fkIdType);

    List<UserMsgDigest> listByUser(Long userId, Integer userType);

    List<UserMsgDigest> listByDetailIds(String detailIds, Long objectId, Integer objectType);

    Integer insert(UserMsgDigest userMsgDigest);

    Integer insertBatch(List<UserMsgDigest> userMsgDigests);

    Integer updateReadByIdsBatch(String ids, Long userId, Integer userType);

    Integer deleteByIdsBatch(String ids, Long userId, Integer userType);

    Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind);

    void delete(String digestIds);

    RemoteFkIdResDto getConfigFkId(TokenUser userToken);

    /**
     *查询当前部门的所有父级部门信息（包含自己）
     * @param deptId
     * @return
     */
    List<RemoteDepartmentDto> getAllParentDept(Long deptId);
    
    List<RemoteEntResDto> getAllParentEnt(Long entId);
    
    /**
     * 查询部门下的成员
     * @param deptIdList
     * @return
     */
    List<RemoteEnterpriseEmployeeResDto> getAllEmployee(List<Long> deptIdList);

    public RemoteEmployeeBriefInfoDto getEmployee(Long employeeId);

    boolean checkDeviceAuth(TokenUser tokenUser, Long carId);

    DataPermissions getDataPermissions(TokenUser tokenUser, boolean subFlag);

    Boolean isAdmin(Long employeeId);

    /**
     * 获取下级部门列表
     * @param employeeId 当前登录用户id
     * @param deptId 所属部门id
     * @param entId 所属企业id
     * @return 部门列表
     */
    List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId);

    RemoteEntAuthConfigResDto getEntAuthConfigByEntId(Long entId);

    RemoteEmployeeBriefInfoDto getEmployeeByUserName(String userName);
    
    RemoteEntResDto getByEntId(Long objectId);

    RemoteEmployeeBriefInfoDto getSupperAdminOfEnt(Long entId);

    boolean checkEntAuth(TokenUser user, Long entId);

    boolean isSwdAdmin(Long entId);
}
