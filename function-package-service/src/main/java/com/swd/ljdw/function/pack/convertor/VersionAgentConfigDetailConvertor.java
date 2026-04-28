package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.function.pack.entity.dto.mid.UpdateVersionAgentConfigDetailDTO;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/5/28
 */
@Mapper
public interface VersionAgentConfigDetailConvertor {
    VersionAgentConfigDetailConvertor INSTANCE = Mappers.getMapper(VersionAgentConfigDetailConvertor.class);

    @Mappings({
            @Mapping(source = "detailId", target = "id")
    })
    VersionAgentConfigDetail fromUpdateVersionAgentConfigDetailDTO(UpdateVersionAgentConfigDetailDTO detailDto);
}
