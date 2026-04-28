package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.TestUserPageCurrentTableResDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveResDto;
import com.swd.ljdw.user.entity.po.TestUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 测试用户转换器
 * @author ivanhuang
 */
@Mapper
public interface TestUserConvertor {

    TestUserConvertor INSTANCE = Mappers.getMapper(TestUserConvertor.class);

    @Mappings({
            @Mapping(target = "userTestName", source = "name"),
            @Mapping(target = "userTestAge", source = "age"),
            @Mapping(target = "userTestDesc", source = "desc"),
            @Mapping(target = "createTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "updateTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "deleted", source = "deleted", defaultValue = "0")
     })
    TestUser poFromSaveReqDto(TestUserSaveReqDto testUserSaveReqDto);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestUserSaveResDto saveResDtoFromPo(TestUser testUserPo);

    @Mappings({
            @Mapping(target = "userTestId", source = "userTestId"),
            @Mapping(target = "userTestName", source = "userTestName"),
            @Mapping(target = "userTestAge", source = "userTestAge"),
            @Mapping(target = "userTestDesc", source = "userTestDesc"),
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")

    })
    TestUserPageCurrentTableResDto pageCurrentTableFromPo(TestUser testUserPo);

}
