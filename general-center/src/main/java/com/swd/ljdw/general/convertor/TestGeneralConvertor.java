package com.swd.ljdw.general.convertor;

import com.swd.ljdw.general.entity.dto.TestGeneralPageCurrentTableResDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveReqDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveResDto;
import com.swd.ljdw.general.entity.po.TestGeneral;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 测试设备转换器
 * @author ivanhuang
 */
@Mapper
public interface TestGeneralConvertor {

    TestGeneralConvertor INSTANCE = Mappers.getMapper(TestGeneralConvertor.class);

    @Mappings({
            @Mapping(target = "generalTestName", source = "name"),
            @Mapping(target = "generalTestDesc", source = "desc"),
            @Mapping(target = "createTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "updateTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "deleted", source = "deleted", defaultValue = "0"),
            @Mapping(target = "userTestId", source = "userId")
     })
    TestGeneral poFromSaveReqDto(TestGeneralSaveReqDto testGeneralSaveReqDto);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestGeneralSaveResDto saveResDtoFromPo(TestGeneral testGeneral);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestGeneralPageCurrentTableResDto pageCurrentTableFromPo(TestGeneral testGeneralPo);

}
