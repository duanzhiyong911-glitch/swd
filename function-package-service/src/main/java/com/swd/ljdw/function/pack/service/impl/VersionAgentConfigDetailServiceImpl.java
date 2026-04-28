package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;
import com.swd.ljdw.function.pack.entity.po.VersionAgentPrice;
import com.swd.ljdw.function.pack.mapper.core.VersionAgentConfigDetailMapper;
import com.swd.ljdw.function.pack.service.VersionAgentConfigDetailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class VersionAgentConfigDetailServiceImpl extends ServiceImpl<VersionAgentConfigDetailMapper, VersionAgentConfigDetail> implements VersionAgentConfigDetailService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBatchByIdIgnoreNull(List<VersionAgentConfigDetail> entityList) {
        String sqlStatement = this.getSqlStatement(SqlMethod.UPDATE);
        Function<VersionAgentConfigDetail, LambdaUpdateWrapper<VersionAgentConfigDetail>> function = item -> Wrappers.lambdaUpdate(VersionAgentConfigDetail.class)
                                                                                                                .eq(VersionAgentConfigDetail::getId, item.getId());
        return executeBatch(entityList, DEFAULT_BATCH_SIZE, (sqlSession, entity) -> {
            Map<String, Object> map = CollectionUtils.newHashMapWithExpectedSize(2);
            map.put(Constants.ENTITY, entity);
            map.put(Constants.WRAPPER, function.apply(entity));
            sqlSession.update(sqlStatement, map);
        });
    }

    @Override
    public Map<Long, BigDecimal> getAgentPrice(List<Long> versionIdList, Long entId, Integer liftTime) {
        if (CollectionUtils.isEmpty(versionIdList)) {
            return Collections.emptyMap();
        }
        List<VersionAgentPrice> versionAgentPriceList = baseMapper.getVersionAgentConfigDetail(versionIdList, entId, liftTime);
        return versionAgentPriceList.stream()
                .collect(Collectors.toMap(VersionAgentPrice::getVersionId, VersionAgentPrice::getAgentPrice));
    }

    @Override
    public BigDecimal getAgentPrice(Long versionId, Long entId, Integer liftTime) {
        return getAgentPrice(Collections.singletonList(versionId), entId, liftTime).get(versionId);
    }
}