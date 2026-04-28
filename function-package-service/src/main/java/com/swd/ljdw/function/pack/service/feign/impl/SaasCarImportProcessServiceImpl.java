package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteSaasCarBatchProcessService;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.service.feign.SaasCarImportProcessService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class SaasCarImportProcessServiceImpl implements SaasCarImportProcessService {

    @Autowired
    private RemoteSaasCarBatchProcessService remoteSaasCarBatchProcessService;

    @Override
    public List<SaasCarBatchProcess> getByCarBatchId(Long carBatchId, Integer operateType) {
        JsonResult<List<RemoteSaasCarBatchProcessDto>> jsonResult = remoteSaasCarBatchProcessService.getByCarBatchId(carBatchId, operateType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, SaasCarBatchProcess.class))
                .orElse(null);
    }

    @Override
    public boolean deleteByCarBatchId(Long carBatchId, Integer operateType) {
        JsonResult<Boolean> jsonResult = remoteSaasCarBatchProcessService.deleteByCarBatchId(carBatchId, operateType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(false);
    }

}
