package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;

import java.util.List;

/**
 * @author zcone
 */
public interface SaasCarImportProcessService {

    List<SaasCarBatchProcess> getByCarBatchId(Long carBatchId, Integer operateType);

    boolean deleteByCarBatchId(Long carBatchId, Integer operateType);

}
