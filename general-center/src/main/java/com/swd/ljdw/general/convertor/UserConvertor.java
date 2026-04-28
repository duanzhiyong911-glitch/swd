package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.device.RemoteUserVo;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetParentUserInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.UpdateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author 50121
 * @since 2023/8/28
 */
@Mapper
public interface UserConvertor {
    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);

    User fromDto(RemoteUserResDto remoteUserResDto);

    List<User> fromDtoList(List<RemoteUserResDto> remoteUserResDtoList);

    @Mappings({
            @Mapping(target = "parentId", source = "parentId"),
            @Mapping(target = "entName", source = "name"),
            @Mapping(target = "userName", source = "userName"),
            @Mapping(target = "password", expression = "java(com.swd.ljdw.commons.util.MD5PasswordUtil.MD5(user.getPassword()))"),
            @Mapping(target = "entType", expression = "java(getEntType(user))"),
            @Mapping(target = "linkMan", source = "linkMan"),
            @Mapping(target = "phone", source = "linkPhone"),
            @Mapping(target = "address", source = "address"),
            @Mapping(target = "email", source = "email"),
            @Mapping(target = "remark", source = "remark")
    })
    CreateEnterpriseReqDto toCreateEnterpriseReqDto(com.swd.ljdw.api.pojo.user.api.User user);

    default Integer getEntType(com.swd.ljdw.api.pojo.user.api.User user) {
        Integer userType = user.getUserType();
        switch (userType) {
            case 0:
            case 1:
                return EntType.DISTRIBUTOR.getValue();
            case 2:
                return EntType.COMMON_USER.getValue();
            default:
                return EntType.GOVERNMENT_ENTERPRISE.getValue();
        }
    }

    @Mappings({
            @Mapping(target = "entId", source = "userId"),
            @Mapping(target = "entType", expression = "java(getEntType(user))"),
            @Mapping(target = "entName", source = "name"),
            @Mapping(target = "phone", source = "linkPhone"),
            @Mapping(target = "linkMan", source = "linkMan"),
            @Mapping(target = "email", source = "email"),
            @Mapping(target = "address", source = "address"),
            @Mapping(target = "remark", source = "remark"),
            @Mapping(target = "subAlarm", expression = "java(getSubAlarm(user))"),
            @Mapping(target = "status", expression = "java(getStatus(user))")
    })
    UpdateEnterpriseReqDto toUpdateEnterpriseReqDto(com.swd.ljdw.api.pojo.user.api.User user);

    default Integer getSubAlarm(com.swd.ljdw.api.pojo.user.api.User user) {
        return Objects.equals(user.getSubAlarm(), Boolean.TRUE) ? 1 : 0;
    }

    default Integer getStatus(com.swd.ljdw.api.pojo.user.api.User user) {
        return Objects.equals(user.getAvailable(), Boolean.TRUE) ? 1 : 0;
    }

    com.swd.ljdw.api.pojo.user.api.User formRemoteUserVo(RemoteUserVo data);

    @Mappings({
            @Mapping(target = "userId", source = "entId"),
            @Mapping(target = "parentId", source = "parentId"),
            @Mapping(target = "userName", source = "userName"),
            @Mapping(target = "joinTime", source = "createTime"),
            @Mapping(target = "updateTime", source = "updateTime"),
            @Mapping(target = "name", source = "entName"),
            @Mapping(target = "linkMan", source = "linkMan"),
            @Mapping(target = "linkPhone", source = "phone"),
            @Mapping(target = "email", source = "email"),
            @Mapping(target = "address", source = "address"),
            @Mapping(target = "imageURL", source = "imageUrl"),
            @Mapping(target = "remark", source = "remark"),
            @Mapping(target = "subAlarm", source = "subAlarm"),
            @Mapping(target = "available", expression = "java(getAvailable(data))"),
            @Mapping(target = "timeZoneSecond", source = "timeZone"),
            @Mapping(target = "lang", source = "lang"),
            @Mapping(target = "parentLink", expression = "java(getParentLink(data))"),
            @Mapping(target = "indexParentLink", expression = "java(getIndexParentLink(data))")
    })
    com.swd.ljdw.api.pojo.user.api.User fromGetParentUserInfoResDto(GetParentUserInfoResDto data);

    default Boolean getAvailable(GetParentUserInfoResDto data) {
        return Objects.equals(data.getStatus(), 1);
    }

    default String getParentLink(GetParentUserInfoResDto data) {
        String parentLink = data.getParentLink();
        List<String> list = Arrays.asList(parentLink.split("\\."));
        Collections.reverse(list);
        return String.join(".", list);
    }

    default String getIndexParentLink(GetParentUserInfoResDto data) {
        return "." + data.getParentLink();
    }

}
