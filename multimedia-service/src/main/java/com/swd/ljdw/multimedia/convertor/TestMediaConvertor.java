package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.multimedia.entity.dto.TestMediaPageCurrentTableResDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveReqDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveResDto;
import com.swd.ljdw.multimedia.entity.po.TestMedia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 测试用户转换器
 * @author ivanhuang
 */
@Mapper
public interface TestMediaConvertor {

    TestMediaConvertor INSTANCE = Mappers.getMapper(TestMediaConvertor.class);

    @Mappings({
            @Mapping(target = "mediaTestName", source = "name"),
            @Mapping(target = "mediaTestDesc", source = "desc"),
            @Mapping(target = "createTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "updateTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "deleted", source = "deleted", defaultValue = "0"),
            @Mapping(target = "userTestId", source = "userId")
     })
    TestMedia poFromSaveReqDto(TestMediaSaveReqDto testmediaSaveReqDto);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestMediaSaveResDto saveResDtoFromPo(TestMedia testMediaPo);

    @Mappings({
            @Mapping(target = "mediaTestId", source = "mediaTestId"),
            @Mapping(target = "mediaTestName", source = "mediaTestName"),
            @Mapping(target = "mediaTestDesc", source = "mediaTestDesc"),
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestMediaPageCurrentTableResDto pageCurrentTableFromPo(TestMedia testMediaPo);

}
