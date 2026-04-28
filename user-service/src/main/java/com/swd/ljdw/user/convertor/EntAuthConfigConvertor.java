package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.commons.constant.SeparatorConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigInsertReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigSearchReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigUpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;
import com.swd.ljdw.user.entity.pojo.EntAuthConfig;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/10/25
 */
@Mapper(imports = {SnowFlakeComponent.class, DateTimeUtil.class, StringUtils.class, Objects.class})
public interface EntAuthConfigConvertor {
    EntAuthConfigConvertor INSTANCE = Mappers.getMapper(EntAuthConfigConvertor.class);

    @Mappings({
            @Mapping(target = "id", expression = "java(SnowFlakeComponent.getInstance().nextId())"),
            @Mapping(target = "configItem", expression = "java(parseConfigItem(entAuthConfigInsertReqDto.getConfigItem()))"),
            @Mapping(target = "isChild", expression = "java(!Objects.isNull(entAuthConfigInsertReqDto.getIsChild()) && entAuthConfigInsertReqDto.getIsChild())"),
            @Mapping(target = "createTime", expression = "java(DateTimeUtil.getUTCDate())"),
            @Mapping(target = "updateTime", expression = "java(DateTimeUtil.getUTCDate())")
    })
    EntAuthConfig formEntAuthConfigInsertReqDto(EntAuthConfigInsertReqDto entAuthConfigInsertReqDto);

    @Mappings({
            @Mapping(target = "configItem", expression = "java(parseConfigItem(entAuthConfigUpdateReqDto.getConfigItem()))"),
            @Mapping(target = "updateTime", expression = "java(DateTimeUtil.getUTCDate())")
    })
    EntAuthConfig fromEntAuthConfigUpdateReqDto(EntAuthConfigUpdateReqDto entAuthConfigUpdateReqDto);

    @Mappings({
            @Mapping(target = "configItem", expression = "java(parseConfigItem(entAuthConfigSearchReqDto.getConfigItem()))")
    })
    EntAuthConfig fromEntAuthConfigSearchReqDto(EntAuthConfigSearchReqDto entAuthConfigSearchReqDto);

    @Mappings({
            @Mapping(target = "configItem", expression = "java(parseConfigItem(entAuthConfigResDto.getConfigItem()))")
    })
    RemoteEntAuthConfigResDto entAuthConfigResDtoToRemoteEntAuthConfigResDto(EntAuthConfigResDto entAuthConfigResDto);

    default String parseConfigItem(List<Integer> configItemList) {
        if (CollectionUtils.isEmpty(configItemList)) {
            return StringUtils.EMPTY;
        }
        configItemList.sort(Integer::compareTo);
        return StringUtils.join(configItemList.toArray(), SeparatorConstant.COMMA);
    }

    default List<Integer> parseConfigItem(String configItem) {
        if (StringUtils.isBlank(configItem)) {
            return Collections.emptyList();
        }
        return Arrays.stream(configItem.split(SeparatorConstant.COMMA))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}
