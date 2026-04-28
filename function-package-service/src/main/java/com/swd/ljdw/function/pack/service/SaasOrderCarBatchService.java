package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.po.SaasOrderCarBatch;

import java.util.List;

/**
 * @author zcone
 */
public interface SaasOrderCarBatchService extends IService<SaasOrderCarBatch> {
    List<SaasOrderCarBatch> getList(List<Long> carBatchIdList);
}
