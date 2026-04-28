package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.EnterpriseConvertor;
import com.swd.ljdw.device.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.feign.EnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author Jaffer
 */
@Service
public class EnterpriseServiceImpl implements EnterpriseService {

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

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
    public Long countQueryChildrenByCondition(Long entId, String condition){
        JsonResult<Long> listJsonResult = remoteEnterpriseService.countQueryChildrenByCondition(entId, condition);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

    @Override
    public List<EmployeeEnterpriseDto> queryChildrenByCondition(Long entId, String condition, Integer pageIndex, Integer pageSize){
        JsonResult<List<RemoteEmployeeEnterprise>> listJsonResult = remoteEnterpriseService.queryChildrenByCondition(entId, condition, pageIndex, pageSize);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEmployeeEnterprisesToDtoList)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public List<Long> queryChildrenIdsByEntId(Long entId, Boolean subFlag) {
        JsonResult<List<Long>> listJsonResult = remoteEnterpriseService.queryChildrenIdList(entId, subFlag);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public List<Long> queryChildrenIdsByEntId(Long entId, Boolean subFlag, Boolean selfFlag) {
        JsonResult<List<Long>> listJsonResult = remoteEnterpriseService.queryChildrenIdListByEntIdAndSelf(entId, subFlag, selfFlag);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public EnterpriseDto getEnterpriseById(Long entId) {
        JsonResult<RemoteEnterpriseBriefInfoDto> jsonResult = remoteEnterpriseService.getEnterpriseById(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEnterpriseBriefInfoDtoToDto)
                .orElse(null);
    }
    
    @Override
    public EnterpriseDto getBaseEntById(Long entId) {
        JsonResult<RemoteEnterpriseBriefInfoDto> jsonResult = remoteEnterpriseService.getBaseEntById(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteEnterpriseBriefInfoDtoToDto)
                .orElse(null);
    }

    @Override
    public RemoteEntResDto getParentEnt(Long entId) {
        JsonResult<RemoteEntResDto> jsonResult = remoteEnterpriseService.getParentEnt(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    
    @Override
    public List<Long> getAdminAndBizEntIds(int pageIndex, int pageSize) {
        return remoteEnterpriseService.getAdminAndBizUserIds(pageIndex, pageSize).getData();
    }
    
    @Override
    public JsonResult<RemoteEnterpriseTreeResDto> getDeviceCount(Long entId) {
        JsonResult<RemoteEnterpriseTreeResDto> countFeign = remoteEnterpriseService.getDeviceCountFeign(entId);
        return Optional.of(countFeign).orElse(JsonResponseUtil.succ(RemoteEnterpriseTreeResDto.builder().deviceCount(0).build()));
    }

    @Override
    public List<RemoteEnterprise> getChildrenEntIdList(Long entId, boolean subFlag) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.queryChildrenByEntId(entId, subFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    
    @Override
    public List<RemoteEnterpriseDto> getEnterpriseByEntIdList(List<Long> entIds) {
        JsonResult<List<RemoteEnterpriseDto>> jsonResult = remoteEnterpriseService.getEntListByEntIds(entIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }


    @Override
    public void deleteRedisTree(Long entId) {
        remoteEnterpriseService.deleteRedisTree(entId);
    }
    
    @Override
    public void deleteRedisTreeBatch(List<Long> entIds) {
        entIds.forEach(this::deleteRedisTree);
    }
}
