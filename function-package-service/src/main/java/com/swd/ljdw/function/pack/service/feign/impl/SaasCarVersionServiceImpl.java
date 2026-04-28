package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteSaasCarVersionService;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarVersion;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.dto.feign.SaasCarVersion;
import com.swd.ljdw.function.pack.service.feign.SaasCarVersionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class SaasCarVersionServiceImpl implements SaasCarVersionService {

    @Autowired
    private RemoteSaasCarVersionService remoteSaasCarVersionService;

    @Override
    public SaasCarVersion getByCarId(Long carId) {
        JsonResult<RemoteSaasCarVersion> jsonResult = remoteSaasCarVersionService.getByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToEntity(val, SaasCarVersion.class))
                .orElse(null);
    }

    @Override
    public SaasCarVersion getByCarIdAndVersionId(Long carId, Long versionId) {
        JsonResult<RemoteSaasCarVersion> jsonResult = remoteSaasCarVersionService.getByCarIdAndVersionId(carId, versionId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToEntity(val, SaasCarVersion.class))
                .orElse(null);
    }

    @Override
    public Boolean exist(Long versionId) {
        JsonResult<Boolean> jsonResult = remoteSaasCarVersionService.exist(versionId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Boolean.FALSE);
    }

    @Override
    public List<Long> getCarIdsByEntId(Long entId) {
        JsonResult<List<Long>> jsonResult = remoteSaasCarVersionService.getCarIdsByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.EMPTY_LIST);
    }

    @Override
    public void updateSassCarVersionId(RemoteUpdateSassCarVersionDto dto) {
        remoteSaasCarVersionService.updateSassCarVersionId(dto);
    }


}
