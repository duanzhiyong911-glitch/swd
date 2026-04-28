package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.QueryByUserNameOrNameResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/5/15
 */
@Mapper
public interface SearchConvertor {
    SearchConvertor INSTANCE = Mappers.getMapper(SearchConvertor.class);

    @Mappings({
            @Mapping(source = "deptId", target = "id"),
            @Mapping(source = "deptName", target = "name")
    })
    QueryByUserNameOrNameResDto getDepartmentResDtoToQueryByUserNameOrNameResDto(GetDepartmentResDto getDepartmentResDto);

    List<QueryByUserNameOrNameResDto> getDepartmentResDtoListToQueryByUserNameOrNameResDtoList(List<GetDepartmentResDto> getDepartmentResDtos);

    @Mappings({
            @Mapping(source = "entId", target = "id"),
            @Mapping(source = "entName", target = "name")
    })
    QueryByUserNameOrNameResDto getEnterpriseOrAdminResDtoToQueryByUserNameOrNameResDto(GetEnterpriseOrAdminResDto getEnterpriseOrAdminResDto);

    List<QueryByUserNameOrNameResDto> getEnterpriseOrAdminResDtoListToQueryByUserNameOrNameResDtoList(List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdminResDtos);

}
