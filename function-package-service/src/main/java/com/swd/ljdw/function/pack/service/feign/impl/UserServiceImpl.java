package com.swd.ljdw.function.pack.service.feign.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteChildIdResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.UserConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.UserDto;
import com.swd.ljdw.function.pack.service.feign.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/29 16:45
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private RemoteUserService remoteUserService;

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
    public List<Long> getAllChildId(Long userId) {
        JsonResult<RemoteChildIdResDto> jsonResult = remoteUserService.getAllChildId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteChildIdResDto::getUserIds)
                .orElse(Collections.emptyList());
    }

    @Override
    public void checkPassword(UserDto user, String password) {
        remoteUserService.checkPassword(UserConvertor.INSTANCE.userVoToRemoteUserResDto(user), password);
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
    public List<UserDto> queryByUserNameOrNameType(Long userId, String condition, Integer size) {
        JsonResult<List<RemoteUserResDto>> jsonResult = remoteUserService.queryByEntName(condition, size, userId);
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
    public String getIndexParentLinkStr(Long userId) {
        JsonResult<String> jsonResult = remoteUserService.getIndexParentLinkStr(userId);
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
    public Boolean isAdmin(Long employeeId) {
        JsonResult<Boolean> jsonResult = remoteUserService.isAdmin(employeeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

}
