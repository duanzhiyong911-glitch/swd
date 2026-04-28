package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.convertor.*;
import com.swd.ljdw.alarm.entity.dto.mid.DepartmentDto;
import com.swd.ljdw.alarm.entity.dto.mid.UserChildVo;
import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.PunchTimeRule;
import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.api.feign.user.*;
import com.swd.ljdw.api.pojo.user.department.GetDepartmentByDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchtimerule.RemotePunchTimeRuleVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteUserMsgDigestService remoteUserMsgDigestService;
    @Autowired
    private RemotePunchRecordService remotePunchRecordService;
    @Autowired
    private RemotePunchTimeRuleService remotePunchTimeRuleService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteEmployeeService remoteEmployeeService;
    @Autowired
    private RemoteClientUserService remoteClientUserService;
    @Autowired
    private RemoteEntAuthConfigService remoteEntAuthConfigService;

    @Override
    public UserVo getByUserId(Long userId) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByUserIdBatch(Collections.singletonList(userId));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CollectionUtils::firstElement)
                .map(UserConvertor.INSTANCE::remoteUserResDtoToVo)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public Boolean supportControlOil(Long userId) {
        JsonResult<Boolean> jsonResult = remoteUserService.supportControlOil(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Boolean.FALSE);
    }

    @Override
    public Boolean demoCheck(Long userId) {
        RemoteUserResDto remoteUserResDto = new RemoteUserResDto();
        remoteUserResDto.setUserId(userId);
        JsonResult<Boolean> jsonResult = remoteUserService.demoCheck(remoteUserResDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(pass -> !pass)
                .orElseThrow(() -> new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION));
    }

    @Override
    public void updateSubAlarm(TokenUser user, Boolean subAlarm) {
        remoteUserService.updateSubAlarmFeign(subAlarm, user);
    }

    @Override
    public List<UserVo> getByParentLink(Long targetUserId) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByParentLink(targetUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getAllChildId(Long userId) {
        JsonResult<RemoteChildIdResDto> jsonResult = remoteUserService.getAllChildId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }

    @Override
    public void updateAllReadByUserAndKind(Integer primaryKind, Long userId, Integer userType, Integer minorKind) {
        UpdateAllReadByUserAndKindDto updateAllReadByUserAndKindDto = new UpdateAllReadByUserAndKindDto();
        updateAllReadByUserAndKindDto.setPrimaryKind(primaryKind);
        updateAllReadByUserAndKindDto.setUserId(userId);
        updateAllReadByUserAndKindDto.setUserType(userType);
        updateAllReadByUserAndKindDto.setMinorKind(minorKind);
        remoteUserMsgDigestService.updateAllReadByUserAndKind(updateAllReadByUserAndKindDto);
    }

    @Override
    public void deleteUserMsgDigestByDetailId(String detailId, Long userId) {
        DeleteByDetailIdDto deleteByDetailIdDto = new DeleteByDetailIdDto();
        deleteByDetailIdDto.setMaintainMsgId(detailId);
        deleteByDetailIdDto.setFkId(userId);
        remoteUserMsgDigestService.deleteByDetailId(deleteByDetailIdDto);
    }

    @Override
    public Long findMaxUserId() {
        JsonResult<Long> jsonResult = remoteUserService.findMaxUserId();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public List<RemoteUserResDto> getByUserIdBatch(List<Long> userIds) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByUserIdBatch(userIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public String getIndexParentLinkStr(Long userId) {
        JsonResult<String> jsonResult = remoteUserService.getIndexParentLinkStr(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<Long> getChildIdsByParentIds(List<Long> userIds) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getChildIdsByParentIds(userIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public void insertUserMsgDigestBatch(List<UserMsgDigest> userMsgDigestes) {
        remoteUserMsgDigestService.insertBatch(UserMsgDigestConvertor.INSTANCE.toDtoList(userMsgDigestes));
    }

    @Override
    public List<PunchTimeRule> getPunchTimeRuleByImei(String imei) {
        JsonResult<List<RemotePunchTimeRuleVo>> jsonResult = remotePunchTimeRuleService.getByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(PunchTimeRuleConvertor.INSTANCE::fromVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public void updatePunchRecordState(RemotePunchRecordDto punchRecord) {
        remotePunchRecordService.update(punchRecord);
    }

    @Override
    public RemotePunchRecordDto getLatestPunchRecord(String imei) {
        return PunchRecordConvertor.INSTANCE.voToDto(remotePunchRecordService.getLatestRecord(imei));
    }

    @Override
    public void updatePunchRecordPos(RemotePunchRecordDto record) {
        remotePunchRecordService.update(record);
    }

    @Override
    public void savePunchRecord(RemotePunchRecordDto punchRecord) {
        remotePunchRecordService.save(punchRecord);
    }

    @Override
    public List<UserChildVo> findChildIdsByUserIds(List<Long> subAlarmUserIds) {
        // TODO feign  可以改由树组件获取
        return null;
    }

    @Override
    public DepartmentDto getByDeptId(Long deptId){
        DepartmentDto departmentDto = null;
        GetDepartmentByDeptIdListReqDto getDepartmentByDeptIdListReqDto = new GetDepartmentByDeptIdListReqDto();
        getDepartmentByDeptIdListReqDto.setDeptIdList(Collections.singletonList(deptId));
        JsonResult<List<RemoteDepartmentDto>> departmentByDeptIdList = remoteDepartmentService.getDepartmentByDeptIdList(getDepartmentByDeptIdListReqDto);
        List<RemoteDepartmentDto> remoteDepartmentDtoList = Optional.ofNullable(departmentByDeptIdList)
                .map(JsonResult::getData)
                .orElse(null);
        if(remoteDepartmentDtoList != null && remoteDepartmentDtoList.size() > 0){
            departmentDto = DepartmentConvertor.INSTANCE.fromRemoteDto(remoteDepartmentDtoList.get(0));
        }
        return departmentDto;
    }

    @Override
    public Integer getTimeZoneByFkId(Long fkId, Integer fkIdType) {
        Integer timeZone = null;
        if (Objects.equals(fkIdType, FkIdType.EMPLOYEE)) {
            JsonResult<RemoteEmployeeBriefInfoDto> employee = remoteEmployeeService.getEmployee(fkId);
            timeZone = Optional.ofNullable(employee)
                    .map(JsonResult::getData)
                    .map(RemoteEmployeeBriefInfoDto::getTimeZone)
                    .orElse(null);
        } else if (Objects.equals(fkIdType, FkIdType.CLIENT_USER)) {
            JsonResult<RemoteClientUserVo> clientUser = remoteClientUserService.getByUserId(fkId);
            timeZone = Optional.ofNullable(clientUser)
                    .map(JsonResult::getData)
                    .map(RemoteClientUserVo::getTimeZoneSecond)
                    .orElse(null);
        }
        return Objects.isNull(timeZone) ? 0 : timeZone;
    }

    @Override
    public List<UserMsgDigest> listByUser(Long userId, Integer userType) {
        JsonResult<List<RemoteUserMsgDigest>> jsonResult = remoteUserMsgDigestService.listByUser(userId, userType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserMsgDigestToPo)
                .orElse(null);
    }

    @Override
    public List<UserMsgDigest> listByDetailIds(String detailIds, Long userId, Integer userType) {
        ListByDetailIdsDto listByDetailIdsDto = new ListByDetailIdsDto();
        listByDetailIdsDto.setDetailIds(detailIds);
        listByDetailIdsDto.setFkId(userId);
        listByDetailIdsDto.setFkIdType(FkIdType.fromUserType(userType));
        //todo 用户层级改造未确定
        JsonResult<List<RemoteUserMsgDigest>> jsonResult = remoteUserMsgDigestService.listByDetailIds(listByDetailIdsDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserMsgDigestToPo)
                .orElse(null);
    }

    @Override
    public Integer insert(UserMsgDigest userMsgDigest) {

        RemoteUserMsgDigest remoteUserMsgDigest = UserConvertor.INSTANCE.userMsgDigestToRemote(userMsgDigest);
        JsonResult<Integer> result = remoteUserMsgDigestService.insert(remoteUserMsgDigest);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(()->new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Integer insertBatch(List<UserMsgDigest> userMsgDigests) {
        JsonResult<Integer> result = remoteUserMsgDigestService.insertBatch(UserConvertor.INSTANCE.userMsgDigestToRemoteList(userMsgDigests));
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Integer updateReadByIdsBatch(String ids, Long userId, Integer userType) {
        JsonResult<Integer> result = remoteUserMsgDigestService.updateReadByIdsBatch(ids, userId, FkIdType.fromUserType(userType));
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Integer deleteByIdsBatch(String ids, Long userId, Integer userType) {
        JsonResult<Integer> result = remoteUserMsgDigestService.deleteByIdsBatch(ids, userId, FkIdType.fromUserType(userType));
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Integer deleteAllByUserAndKind(Integer primaryKind, Long userId, Integer userType, Boolean readFlag, Integer minorKind) {
        DeleteAllByUserAndKindDto deleteAllByUserAndKindDto = new DeleteAllByUserAndKindDto();
        deleteAllByUserAndKindDto.setPrimaryKind(primaryKind);
        deleteAllByUserAndKindDto.setFkId(userId);
        deleteAllByUserAndKindDto.setFkIdType(userType);
        deleteAllByUserAndKindDto.setReadFlag(readFlag);
        deleteAllByUserAndKindDto.setMinorKind(minorKind);
        JsonResult<Integer> result = remoteUserMsgDigestService.deleteAllByUserAndKind(deleteAllByUserAndKindDto);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public void delete(String digestIds) {
        remoteUserMsgDigestService.delete(digestIds);
    }

    @Override
    public RemoteFkIdResDto getConfigFkId(TokenUser userToken) {
        JsonResult<RemoteFkIdResDto> jsonResult = remoteUserService.getConfigFkId(userToken);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public List<RemoteDepartmentDto> getAllParentDept(Long deptId) {
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getAllParentDept(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }
    
    @Override
    public List<RemoteEntResDto> getAllParentEnt(Long entId) {
        JsonResult<List<RemoteEntResDto>> parentEnt = remoteEnterpriseService.getAllParentEnt(entId);
        return Optional.ofNullable(parentEnt)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public List<RemoteEnterpriseEmployeeResDto> getAllEmployee(List<Long> entIdList) {
        JsonResult<List<RemoteEnterpriseEmployeeResDto>> jsonResult = remoteEmployeeService.getAllEmployee(entIdList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public RemoteEmployeeBriefInfoDto getEmployee(Long employeeId) {
        JsonResult<RemoteEmployeeBriefInfoDto> jsonResult = remoteEmployeeService.getEmployee(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public boolean checkDeviceAuth(TokenUser tokenUser, Long carId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuth(tokenUser, carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public DataPermissions getDataPermissions(TokenUser tokenUser, boolean subFlag) {
        JsonResult<DataPermissions> jsonResult = remoteUserService.getDataPermissions(tokenUser, subFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Boolean isAdmin(Long employeeId) {
        JsonResult<Boolean> jsonResult = remoteUserService.isAdmin(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId) {
        JsonResult<List<Long>> jsonResult = remoteDepartmentService.getDeptIdListByRole(employeeId, deptId, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public RemoteEntAuthConfigResDto getEntAuthConfigByEntId(Long entId) {
        JsonResult<RemoteEntAuthConfigResDto> jsonResult = remoteEntAuthConfigService.getByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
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
    public RemoteEntResDto getByEntId(Long objectId) {
        JsonResult<RemoteEnterprise> enterprise = remoteEnterpriseService.getEnterpriseByEntId(objectId);
        return Optional.ofNullable(enterprise)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::enter2Res)
                .orElse(null);
    }

    @Override
    public RemoteEmployeeBriefInfoDto getSupperAdminOfEnt(Long entId) {
        JsonResult<List<RemoteEmployeeBriefInfoDto>> jsonResult = remoteEmployeeService.getSupperAdminOfEnt(Collections.singleton(entId));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CollectionUtils::firstElement)
                .orElse(null);
    }

    @Override
    public boolean checkEntAuth(TokenUser user, Long entId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkEntAuth(user, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public boolean isSwdAdmin(Long entId) {
        JsonResult<Boolean> jsonResult = remoteEnterpriseService.isSwdAdmin(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }
}
