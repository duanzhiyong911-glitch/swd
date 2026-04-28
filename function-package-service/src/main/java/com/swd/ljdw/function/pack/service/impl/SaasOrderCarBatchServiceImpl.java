package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.po.SaasOrderCarBatch;
import com.swd.ljdw.function.pack.mapper.core.SaasOrderCarBatchMapper;
import com.swd.ljdw.function.pack.service.SaasOrderCarBatchService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * @author zcone
 */
@Service
public class SaasOrderCarBatchServiceImpl extends ServiceImpl<SaasOrderCarBatchMapper, SaasOrderCarBatch> implements SaasOrderCarBatchService {

    @Override
    public List<SaasOrderCarBatch> getList(List<Long> carBatchIdList) {
        if (CollectionUtils.isEmpty(carBatchIdList)) {
            return Collections.emptyList();
        }
        return baseMapper.getList(carBatchIdList);
    }
}
