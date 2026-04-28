package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddReqDto;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/2
 */
@Mapper
public interface UserPreferenceConvertor {
    UserPreferenceConvertor INSTANCE = Mappers.getMapper(UserPreferenceConvertor.class);

    Userperfence formUserPreferenceAddReqDto(UserPreferenceAddReqDto userPreferenceAddReqDto);
    List<RemoteUserperfenceDto> dto2Feign(List<Userperfence> userPreferences);
}
