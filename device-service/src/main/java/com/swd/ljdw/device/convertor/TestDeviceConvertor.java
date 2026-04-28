package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveResDto;
import com.swd.ljdw.device.entity.dto.TestDevicePageCurrentTableResDto;
import com.swd.ljdw.device.entity.po.TestDevice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 测试设备转换器
 * @author ivanhuang
 */
@Mapper
public interface TestDeviceConvertor {

    TestDeviceConvertor INSTANCE = Mappers.getMapper(TestDeviceConvertor.class);

    @Mappings({
            @Mapping(target = "deviceTestName", source = "name"),
            @Mapping(target = "deviceTestDesc", source = "desc"),
            @Mapping(target = "createTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "updateTime", expression = "java(new java.util.Date())"),
            @Mapping(target = "deleted", source = "deleted", defaultValue = "0"),
            @Mapping(target = "userTestId", source = "userId")
     })
    TestDevice poFromSaveReqDto(TestDeviceSaveReqDto testDeviceSaveReqDto);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestDeviceSaveResDto saveResDtoFromPo(TestDevice testDevice);

    @Mappings({
            @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd")
    })
    TestDevicePageCurrentTableResDto pageCurrentTableFromPo(TestDevice testDevicePo);

}
