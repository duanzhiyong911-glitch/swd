package com.swd.ljdw.pay.convertor;

import com.swd.ljdw.pay.entity.dto.TestPayPageCurrentTableResDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveReqDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveResDto;
import com.swd.ljdw.pay.entity.po.TestPay;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 测试设备转换器
 * @author ivanhuang
 */
@Mapper
public interface TestPayConvertor {

    TestPayConvertor INSTANCE = Mappers.getMapper(TestPayConvertor.class);

    @Mappings({
            @Mapping(target = "payTestName", source = "name"),
            @Mapping(target = "payTestDesc", source = "desc"),
            @Mapping(target = "createTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "updateTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "deleted", source = "deleted", defaultValue = "0"),
            @Mapping(target = "userTestId", source = "userId")
     })
    TestPay poFromSaveReqDto(TestPaySaveReqDto testPaySaveReqDto);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestPaySaveResDto saveResDtoFromPo(TestPay testPay);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestPayPageCurrentTableResDto pageCurrentTableFromPo(TestPay testPayPo);

}
