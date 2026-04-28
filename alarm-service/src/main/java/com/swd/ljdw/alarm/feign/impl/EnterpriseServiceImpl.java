package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class EnterpriseServiceImpl implements EnterpriseService {

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Override
    public List<EnterpriseDto> queryParentByEntId(Long entId, Boolean selfFlag) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.queryParentByEntId(entId, selfFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, EnterpriseDto.class))
                .orElse(null);
    }

    @Override
    public List<Long> queryParentEntIdByEntId(Long entId, Boolean selfFlag) {
        JsonResult<List<Long>> jsonResult = remoteEnterpriseService.queryParentEntIdByEntId(entId, selfFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public EnterpriseDto getEnterpriseById(Long entId) {
        JsonResult<RemoteEnterpriseBriefInfoDto> jsonResult = remoteEnterpriseService.getEnterpriseById(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(dto->cn.hutool.core.bean.BeanUtil.copyProperties(dto, EnterpriseDto.class))
                .orElse(null);
    }

    @Override
    public List<EnterpriseDto> getEnterpriseByIds(List<Long> entIds) {
        GetEnterpriseByEntIdListReqDto reqDto = new GetEnterpriseByEntIdListReqDto();
        reqDto.setEntIds(entIds);
        JsonResult<List<RemoteEnterpriseBriefInfoDto>> jsonResult = remoteEnterpriseService.getEnterpriseByEntIdList(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(dto->cn.hutool.core.bean.BeanUtil.copyToList(dto, EnterpriseDto.class))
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
    public List<RemoteEnterprise> queryChildrenByEntId(Long entId, Boolean subFlag) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.queryChildrenByEntId(entId, subFlag);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
