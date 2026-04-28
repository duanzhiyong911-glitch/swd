package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.device.entity.dto.CarAddReqDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.*;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;


/**
 * 转换器
 * @author ivanhuang
 */
@Mapper
public interface CarConvertor {

    CarConvertor INSTANCE = Mappers.getMapper(CarConvertor.class);

    /**
     * po转dto
     * @param car po
     * @return dto
     */
    @Mappings({
            @Mapping(target = "imeiLoginFlag", expression = "java(com.swd.ljdw.device.convertor.BooleanToIntConvertor.intToBoolean(car.getImeiLoginFlag()))")
    })
    CarDto saveDtoFromPo(Car car);

    /**
     * po转dto
     * @param cars po
     * @return dto
     */
    List<CarDto> saveDtoListFromPoList(List<Car> cars);

    /**
     * po转dto
     * @param cars po
     * @return dto
     */
    List<CarDto> saveDtoListFromCarChangeInfoList(List<CarChangeInfoDto> cars);

    /**
     * reqDto转Dto
     * @param carAddReqDto 添加设备请求实体
     * @return CarDto
     */
    CarDto saveDtoFromAddReq(CarAddReqDto carAddReqDto);

    /**
     * dto转po
     * @param carDto dto
     * @return po
     */
    @Mappings({
            @Mapping(target = "imeiLoginFlag", expression = "java(com.swd.ljdw.device.convertor.BooleanToIntConvertor.booleanToInt(carDto.getImeiLoginFlag()))")
    })
    Car savePoFromDto(CarDto carDto);

    @Mappings({
            @Mapping(source = "carNO", target = "carNo"),
            @Mapping(source = "simNO", target = "simNo"),
    })
    DeviceDetailResDto toDeviceDetailResDto(Car car);

    CarBriefInfoResDto toCarBriefInfoResDto(Car car);

    List<CarBriefInfoResDto> toCarBriefInfoResDtoList(List<Car> carList);

    SearchDistributorDevicePageReqDto exportToSearchForDistributor(ExportDistributorDeviceReqDto reqDto);

    SearchGovernmentEnterpriseDevicePageReqDto exportToSearchForGovernmentEnterprise(ExportGovernmentEnterpriseDeviceReqDto reqDto);

    StatisticDeviceCount statisticEnterpriseDeviceCountToStatisticDeviceCount(StatisticEnterpriseDeviceCount data);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    SearchGovernmentEnterpriseDevicePageReqDto searchDevicePageReqDtoToSearchGovernmentEnterpriseDevicePageReqDto(SearchDevicePageReqDto reqDto);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    SearchDistributorDevicePageReqDto searchDevicePageReqDtoToSearchDistributorDevicePageReqDto(SearchDevicePageReqDto reqDto);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    SearchServiceProviderDevicePageReqDto searchDevicePageReqDtoToSearchServiceProviderDevicePageReqDto(SearchDevicePageReqDto reqDto);


    List<SearchDevicePageResDto> searchDistributorDevicePageResDtoListToSearchDevicePageResDtoList(List<SearchDistributorDevicePageResDto> searchDistributorDevicePageResDtos);

    List<SearchDevicePageResDto> searchServiceProviderDevicePageResDtoListToSearchDevicePageResDtoList(List<SearchServiceProviderDevicePageResDto> searchServiceProviderDevicePageResDtos);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    ExportGovernmentEnterpriseDeviceReqDto exportDeviceReqDtoToExportGovernmentEnterpriseDeviceReqDto(ExportDeviceReqDto reqDto);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    ExportDistributorDeviceReqDto exportDeviceReqDtoToExportDistributorDeviceReqDto(ExportDeviceReqDto reqDto);

    @Mappings({
            @Mapping(source = "id", target = "entId")
    })
    ExportServiceProviderDeviceReqDto exportDeviceReqDtoToExportServiceProviderDeviceReqDto(ExportDeviceReqDto reqDto);

    RemoteCarResDto dto2RemoteDto(CarDto carDto);

    List<RemoteCarResDto> dtoList2RemoteDtoList(List<CarDto> carDtos);

    List<RemoteCarImeiDto> toRemoteCarImeiDtoList(List<CarBriefInfoResDto> deviceByEnt);

    List<CarDto> fromRemotePlatformUpdateReqDtoList(List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList);

    @Mappings({
            @Mapping(target = "userId", source = "entId"),
            @Mapping(target = "serviceTime", source = "customExpireTime"),
            @Mapping(target = "serviceTimeOrigin", source = "customExpireTime"),
            @Mapping(target = "platformTime", source = "serviceTime"),
    })
    com.swd.ljdw.api.pojo.device.api.CarDto carDtoToApiCarDto(CarDto byCarId);

    @Mappings({
            @Mapping(source = "userId", target = "entId"),
            @Mapping(source = "serviceTime", target = "customExpireTime"),
            @Mapping(source = "platformTime", target = "serviceTime"),
    })
    CarDto apiCarDtoToCarDto(com.swd.ljdw.api.pojo.device.api.CarDto car);

    @Mappings({
            @Mapping(target = "customExpireTime", expression = "java(java.time.LocalDateTime.parse(carDto.getCustomExpireTime(), com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER))"),
            @Mapping(target = "createTime", expression = "java(java.time.LocalDateTime.parse(carDto.getCreateTime(), com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER))"),
            @Mapping(target = "updateTime", expression = "java(java.time.LocalDateTime.parse(carDto.getUpdateTime(), com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER))")
    })
    CarJoin carDtoToCarJoin(CarDto carDto);

    List<com.swd.ljdw.api.pojo.device.api.CarDto> carDtoListToApiCarDtoList(List<CarDto> carDtoList);
}
