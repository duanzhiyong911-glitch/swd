package com.swd.ljdw.device.feign.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.department.GetDepartmentByDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.userdto.GetPhoneByClientUserReqDto;
import com.swd.ljdw.api.pojo.user.userdto.GetPhoneByClientUserResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteGetResourceFkIdDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteObjectDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserCount;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.query.EntTypeCommonReq;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.EnterpriseConvertor;
import com.swd.ljdw.device.convertor.UserConvertor;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.ObjectDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.vo.UserVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/29 16:45
 */
@RefreshScope
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteClientUserService remoteClientUserService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;
    @Autowired
    private RemoteEmployeeService remoteEmployeeService;

    @Value("${open.poil.userId:#{null}}")
    private String poilUserId;

    @Value("${open.poil.parentId:#{null}}")
    private String poilParentId;

    @Override
    public UserDto getByUserId(Long userId) {
        JsonResult<RemoteUserResDto> jsonResult = remoteUserService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoToDto)
                .orElse(null);
    }

    @Override
    public List<UserDto> getByUserIdBatch(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByUserIdBatch(userIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserDto> getByParentId(Long parentId) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByParentId(parentId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getAllChildId(Long entId) {
        JsonResult<RemoteChildIdResDto> jsonResult = remoteUserService.getAllChildId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }

    @Override
    public void checkPassword(UserDto user, String password) {
        JsonResult jsonResult = remoteUserService.checkPassword(UserConvertor.INSTANCE.userVoToRemoteUserResDto(user), password);
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            throw new BaseException(ErrorTranslateCode.PASSWORD_ERROR);
        }
    }

    @Override
    public List<Long> getChildIdByUser(UserDto user, boolean sub) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getChildIdByUser(UserConvertor.INSTANCE.userVoToRemoteUserResDto(user), sub);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getUserIdsByParentId(Long userId) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getUserIdsByParentId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserDto> getByParentLink(Long userId) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getByParentLink(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserDto> queryByUserNameOrName(String condition) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.queryByUserNameOrName(condition);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }


    @Override
    public void demoCheck(UserDto user) {
        remoteUserService.demoCheck(UserConvertor.INSTANCE.userVoToRemoteUserResDto(user));
    }

    @Override
    public boolean checkOpenPoilPermission(UserVo user) {
        // 验证客户白名单（不包括下级）
        if (StringUtil.isNotBlank(poilUserId)) {
            List<String> userIds = Arrays.asList(poilUserId.split(StrPool.COMMA));
            boolean contains = userIds.contains(user.getEntId().toString());
            if (contains) {
                return true;
            }
        }
        // 验证客户白名单（包含下级）
        if (StringUtil.isNotBlank(poilParentId)) {
            List<String> parentIds = Arrays.asList(poilParentId.split(StrPool.COMMA));
            for (String parentId : parentIds) {
                List<Long> allChildId = getAllChildId(Long.parseLong(parentId));
                if (allChildId.contains(user.getEntId())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String getIndexParentLinkStr(Long entId) {
        JsonResult<String> jsonResult = remoteUserService.getIndexParentLinkStr(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse("");
    }

    @Override
    public LinkedList<Long> getLinkedParentIdsWithOwn(Long userId) {
        JsonResult<LinkedList<Long>> jsonResult = remoteUserService.getLinkedParentIdsWithOwn(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(new LinkedList<>());
    }

    @Override
    public LinkedList<Long> getLinkedParentIdsWithoutOwn(Long userId) {
        JsonResult<LinkedList<Long>> jsonResult = remoteUserService.getLinkedParentIdsWithoutOwn(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(new LinkedList<>());
    }

    @Override
    public List<UserDto> getList(Integer pageIndex, Integer pageSize) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.getList(pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::remoteUserResDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getAdminAndBizUserIds(Integer pageIndex, Integer pageSize) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getAdminAndBizUserIds(pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getBusinessIdsByParentId(Long parentId) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getBusinessIdsByParentId(parentId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getEntIdListByEmployee(TokenUser user, Long entId) {
        JsonResult<List<Long>> jsonResult = remoteEnterpriseService.getEntIdListByUser(user, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public Boolean isAdmin(Long employeeId) {
        JsonResult<Boolean> jsonResult = remoteUserService.isAdmin(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Boolean.FALSE);
    }

    @Override
    public Map<Long, String> getPhoneByClientUser(List<Long> userIdList) {
        GetPhoneByClientUserReqDto getPhoneByClientUserReqDto = new GetPhoneByClientUserReqDto();
        getPhoneByClientUserReqDto.setUserIdList(userIdList);
        JsonResult<List<GetPhoneByClientUserResDto>> jsonResult = remoteClientUserService.getPhoneByClientUser(getPhoneByClientUserReqDto);
        List<GetPhoneByClientUserResDto> resList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return resList.stream().collect(Collectors.toMap(GetPhoneByClientUserResDto::getUserId, GetPhoneByClientUserResDto::getPhone));
    }

    @Override
    public List<Long> getDeptIdListByEmployee(Long employeeId, Long deptId) {
        GetDeptIdListReqDto getDeptIdListReqDto = new GetDeptIdListReqDto();
        getDeptIdListReqDto.setEmployeeId(employeeId);
        getDeptIdListReqDto.setDeptId(deptId);
        JsonResult<List<Long>> jsonResult = remoteDepartmentService.getDeptIdListByUser(getDeptIdListReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getDeptIdListByRole(Long employeeId, Long deptId, Long entId) {
        JsonResult<List<Long>> jsonResult = remoteDepartmentService.getDeptIdListByRole(employeeId, deptId, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public Map<Long, String> getEntNameByEmployee(TokenUser user) {
        JsonResult<List<RemoteEnterpriseDto>> jsonResult = remoteEnterpriseService.getEntListByUser(user);
        List<RemoteEnterpriseDto> remoteEnterpriseDtoList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return remoteEnterpriseDtoList.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName));
    }

    @Override
    public RemoteEnterpriseChangeInfoResDto getEnterpriseChangeInfoById(Long entId) {
        JsonResult<RemoteEnterpriseChangeInfoResDto> jsonResult = remoteEnterpriseService.getEnterpriseChangeInfoById(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteEnterpriseBriefInfoDto getEnterpriseById(Long entId) {
        GetEnterpriseByEntIdListReqDto getEnterpriseByEntIdListReqDto = new GetEnterpriseByEntIdListReqDto();
        getEnterpriseByEntIdListReqDto.setEntIds(Collections.singletonList(entId));
        JsonResult<List<RemoteEnterpriseBriefInfoDto>> jsonResult = remoteEnterpriseService.getEnterpriseByEntIdList(getEnterpriseByEntIdListReqDto);
        List<RemoteEnterpriseBriefInfoDto> list = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return CollectionUtils.firstElement(list);
    }

    @Override
    public RemoteDepartmentDto getDepartment(Long deptId) {
        GetDepartmentByDeptIdListReqDto getDepartmentByDeptIdListReqDto = new GetDepartmentByDeptIdListReqDto();
        getDepartmentByDeptIdListReqDto.setDeptIdList(Collections.singletonList(deptId));
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDepartmentByDeptIdList(getDepartmentByDeptIdListReqDto);
        List<RemoteDepartmentDto> list = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return CollectionUtils.firstElement(list);
    }

    @Override
    public Long getDeptIdByEmployeeId(Long employeeId) {
        JsonResult<Long> jsonResult = remoteDepartmentService.getDeptIdByEmployeeId(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Map<Long, String> getDeptNameByEmployee(Long employeeId) {
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDeptListByUser(employeeId);
        List<RemoteDepartmentDto> remoteDepartmentDtoList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return remoteDepartmentDtoList.stream()
                .collect(Collectors.toMap(RemoteDepartmentDto::getDeptId, RemoteDepartmentDto::getDeptName));
    }

    @Override
    public String getDeptParentLink(Long deptId) {
        JsonResult<String> jsonResult = remoteDepartmentService.getDeptParentLink(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteFkIdResDto getResourceFkId(Integer userType, Long userId, Long entId) {
        RemoteGetResourceFkIdDto resourceFkIdDto = new RemoteGetResourceFkIdDto();
        resourceFkIdDto.setUserType(userType);
        resourceFkIdDto.setUserId(userId);
        resourceFkIdDto.setEntId(entId);
        JsonResult<RemoteFkIdResDto> jsonResult = remoteUserService.getResourceFkId(resourceFkIdDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Map<Long, String> getUserNameMap(Set<Long> userIds) {
        List<UserDto> userList = getByUserIdBatch(new ArrayList<>(userIds));
        return userList.stream()
                .collect(Collectors.toMap(UserDto::getUserId, UserDto::getUserName));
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
    public Map<Long, String> getDeptNameMap(List<Long> deptIds) {
        GetDepartmentByDeptIdListReqDto getDepartmentByDeptIdListReqDto = new GetDepartmentByDeptIdListReqDto();
        getDepartmentByDeptIdListReqDto.setDeptIdList(deptIds);
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDepartmentByDeptIdList(getDepartmentByDeptIdListReqDto);
        List<RemoteDepartmentDto> list = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        return list.stream()
                .collect(Collectors.toMap(RemoteDepartmentDto::getDeptId, RemoteDepartmentDto::getDeptName));
    }

    @Override
    public List<RemoteEmployeeBriefInfoDto> getSupperAdminOfEnt(Set<Long> entIds) {
        JsonResult<List<RemoteEmployeeBriefInfoDto>> jsonResult = remoteEmployeeService.getSupperAdminOfEnt(entIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Map<Long, RemoteEmployeeBriefInfoDto> getSupperAdminOfEntMap(Set<Long> entIds) {
        List<RemoteEmployeeBriefInfoDto> adminList = getSupperAdminOfEnt(entIds);
        return adminList.stream()
                .collect(Collectors.toMap(RemoteEmployeeBriefInfoDto::getEntId, Function.identity()));
    }

    @Override
    public RemoteEmployeeBriefInfoDto getEmployee(Long employeeId) {
        JsonResult<RemoteEmployeeBriefInfoDto> jsonResult = remoteEmployeeService.getEmployee(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteClientUserVo getClientUser(Long clientUserId) {
        JsonResult<RemoteClientUserVo> jsonResult = remoteClientUserService.getByUserId(clientUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    @Override
    public Integer getObjectList(Boolean includeSubFlag, TokenUser user, List<Long> objectIdList) {
        EntTypeCommonReq entTypeCommonReq = user.getEntTypeCommonReq();
        // 20241129 取消政企判断和部门查找
        if(Boolean.TRUE.equals(includeSubFlag)){
            List<Long> entIdListByEmployee = getEntIdListByEmployee(user, entTypeCommonReq.getEntId());
            objectIdList.addAll(entIdListByEmployee);
        } else {
            objectIdList.add(entTypeCommonReq.getEntId());
        }
        return ObjectTypeEnum.ORGANIZATION.getType();
    }

    @Override
    public List<Long> getAllObjectId(Integer type) {
        JsonResult<List<Long>> jsonResult = remoteUserService.getAllObjectId(type);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<ObjectDto> getAllObjectDto(Integer type) {
        JsonResult<List<RemoteObjectDto>> jsonResult = remoteUserService.getAllObjectDto(type);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::fromRemoteObjectDto)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserCount> findLivelyUserCountAll() {
        JsonResult<List<RemoteUserCount>> jsonResult = remoteUserService.findLivelyUserCountAll();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::fromRemoteUserCount)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<UserCount> findUserCountAll() {
        JsonResult<List<RemoteUserCount>> jsonResult = remoteUserService.findUserCountAll();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserConvertor.INSTANCE::fromRemoteUserCount)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<EnterpriseDto> queryByEntName(Long entId, String condition, Integer size){

        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.queryByEntName(entId, condition, size);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEnterpriseToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public EnterpriseDto queryByEntName(Long entId, String condition) {
        JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.queryByEntNameOne(entId, condition);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEnterpriseToDto)
                .orElse(null);
    }

    @Override
    public List<EnterpriseDto> queryChildrenByEntId(Long entId, Boolean subFlag){
        JsonResult<List<RemoteEnterprise>> listJsonResult = remoteEnterpriseService.queryChildrenByEntId(entId, subFlag);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEnterpriseToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> queryChildrenIdList(Long entId, Boolean subFlag){
        JsonResult<List<Long>> listJsonResult = remoteEnterpriseService.queryChildrenIdList(entId, subFlag);
        return Optional.ofNullable(listJsonResult)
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
    public boolean checkDeviceAuth(Long entId, Long carId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuthByEntId(entId, carId);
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
    public RemoteDepartmentDto getRootDepartment(Long entId) {
        JsonResult<RemoteDepartmentDto> jsonResult = remoteDepartmentService.getRootDepartment(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<Long> filterSubEnt(Long entId, List<Long> entIdList) {
        JsonResult<List<Long>> jsonResult = remoteEnterpriseService.filterSubEnt(entId, entIdList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getChildrenDeptIdsByDeptId(Long deptId, Boolean subFlag, Boolean selfFlag){
        JsonResult<List<Long>> jsonResult = remoteDepartmentService.getChildrenDeptIdsByDeptId(deptId, subFlag, selfFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<Long> getDeptIdListByUser(TokenUser tokenUser, Long deptId) {
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDepartmentListByUser(tokenUser, deptId);
        List<RemoteDepartmentDto> departmentDtoList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        return departmentDtoList.stream()
                .map(RemoteDepartmentDto::getDeptId)
                .collect(Collectors.toList());
    }

    @Override
    public List<RemoteDepartmentDto> getDepartmentListByUser(TokenUser tokenUser, Long deptId) {
        JsonResult<List<RemoteDepartmentDto>> jsonResult = remoteDepartmentService.getDepartmentListByUser(tokenUser, deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<Long> getAllEmployeeIdByEnt(Long entId) {
        JsonResult<List<Long>> jsonResult = remoteEmployeeService.getAllEmployeeIdByEnt(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getAllEmployeeIdByDept(Long deptId) {
        JsonResult<List<Long>> jsonResult = remoteEmployeeService.getAllEmployeeIdByDept(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getObjectListByRole(Boolean includeSubFlag, TokenUser user) {
        if (includeSubFlag){
            JsonResult<List<Long>> listJsonResult = remoteEnterpriseService.queryChildrenIdList(user.getEntId(), true);
            return listJsonResult.getData();
        } else {
            return Lists.newArrayList(user.getEntId());
        }
    }

    @Override
    public List<Long> getEntIdListParentLink(Long entId) {
        JsonResult<List<Long>> jsonResult = remoteEnterpriseService.getEntIdListParentLink(entId);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteEnterprise> getEntIdAfterId(Long lastEntId, Integer batchSize) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.getEntIdAfterId(lastEntId, batchSize);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public boolean isSwdAdmin(Long entId) {
        JsonResult<Boolean> jsonResult = remoteEnterpriseService.isSwdAdmin(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Boolean.FALSE);
    }

    @Override
    public boolean checkEntAuth(TokenUser tokenUser, Long entId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkEntAuth(tokenUser, entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public boolean checkEntAuth(Long entId, Long targetEntId) {
        JsonResult<Boolean> jsonResult = remoteUserService.checkEntAuthByEntId(entId, targetEntId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public boolean hasChild(Long targetEntId) {
        JsonResult<Boolean> jsonResult = remoteEnterpriseService.hasChild(targetEntId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

    @Override
    public List<RemoteUserCountForSaleArchive> getUserCountList() {
        JsonResult<List<RemoteUserCountForSaleArchive>> jsonResult = remoteEnterpriseService.getUserCountList();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
