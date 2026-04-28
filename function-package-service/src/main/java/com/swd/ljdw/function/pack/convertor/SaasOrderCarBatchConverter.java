package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailCarBatchResDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrderCarBatch;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/11
 */
@Mapper
public interface SaasOrderCarBatchConverter {
    SaasOrderCarBatchConverter INSTANCE = Mappers.getMapper(SaasOrderCarBatchConverter.class);

    List<RemoteSaasOrderDetailCarBatchResDto> toRemoteSaasOrderDetailCarBatchResDtoList(List<SaasOrderCarBatch> saasOrderCarBatches);
}
