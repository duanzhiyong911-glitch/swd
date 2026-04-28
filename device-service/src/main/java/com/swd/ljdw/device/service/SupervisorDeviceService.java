package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.*;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;

import java.util.List;

/**
 * @author lrk
 * @date 2025/6/19
 */
public interface SupervisorDeviceService {

    SupervisorDeviceAddResDto bind(TokenUser user, SupervisorDeviceAddDto supervisorDeviceAddDto);

    void unbind(TokenUser user, SupervisorDeviceDeleteDto supervisorDeviceDeleteDto);

    IPage<SupervisorDeviceOverviewDto> supervisorDeviceOverview(SupervisorDeviceQueryDto supervisorDeviceQueryDto, TokenUser user);

    IPage<SupervisorDeviceDto> queryRelatedDevice(SupervisorDeviceQueryDto queryDto, TokenUser user);

    IPage<SupervisorDeviceDto> queryUnrelatedDevice(SupervisorDeviceQueryDto queryDto, TokenUser user);

    List<String[]> queryExportData(SupervisorDeviceQueryDto queryDto, TokenUser user);

    FicMonitorCarGroupVo getMonitorCarsCountInfo(TokenUser user);

    List<CarDto> searchByNameOrImei(TokenUser user, String searchValue);

    List<FicMonitorCarsVo> getMonitorCars(FicMonitorCarsDto monitorCarsDto, TokenUser user);

    List<CarDto> getCarList(CarUserDTO carUserDTO, TokenUser user);

    String getExportHeader(String lang);

    JsonResult<List<SearchDistributorDevicePageResDto>> searchSupervisorDevicePage(TokenUser tokenUser, SearchDistributorDevicePageReqDto searchDistributorDevicePageReqDto);
}
