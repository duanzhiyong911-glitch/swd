package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.po.SaasOrderCarBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface SaasOrderCarBatchMapper extends BaseMapper<SaasOrderCarBatch> {
    List<SaasOrderCarBatch> getList(@Param("carBatchIdList") List<Long> carBatchIdList);

    void insertBatch(@Param("list")List<SaasOrderCarBatch> orderCarBatches);
}
