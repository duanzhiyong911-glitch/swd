package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zcone
 */
public interface VersionAgentConfigDetailService extends IService<VersionAgentConfigDetail> {

    boolean updateBatchByIdIgnoreNull(List<VersionAgentConfigDetail> entityList);

    Map<Long, BigDecimal> getAgentPrice(List<Long> versionIdList, Long entId, Integer liftTime);

    BigDecimal getAgentPrice(Long versionId, Long entId, Integer liftTime);

}