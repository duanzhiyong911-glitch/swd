package com.swd.ljdw.device.service.fleet;



import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.fleet.CarStatusReq;
import com.swd.ljdw.device.entity.fleet.CarStatusResp;
import com.swd.ljdw.device.entity.fleet.FleetMonitoringCarInfoResp;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarInfoListReqDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutRequestDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.fleet.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IFleetCarService {

    List<CarStatusResp> getCarStatusBarV2(CarStatusReq req);

    /**
     * 获取设备信息
     *
     * @param carId
     * @param mapType
     * @return
     */
    FleetMonitoringCarInfoResp getCarInfo(Long carId, Integer mapType, TokenUser user);

    List<FleetCarCountAndCarInfoListVO> getCarInfoListV2(FleetCarInfoListReqDto fleetCarInfoListDTO, TokenUser user);

    FleetCarDto getFleetCarDetailsByCarId(TokenUser user, Long carId, Integer mapType);

    void updateFleetCarDetails(FleetCarRequestDto fleetCarRequestDto, TokenUser user);

    RemoteControlResDto setOilCut(OilCutRequestDto oilCutRequestDto, TokenUser tokenUser);

    FleetMachineTypeFunctionDto getFleetMachineFunction();

    FleetCarOilStatusDto getOilCutStatus(Long carId);

    IPage<OilCutLogDto> getOilCutLogPage(OilCutLogRequestDto oilCutLogRequestDto);

    FleetExpiredCarInfoDto getFleetExpiredCarInfoDto(TokenUser tokenUser, FleetExpiredCarRequestDto fleetExpiredCarRequestDto);

    void downloadFleetExpiredCarInfoDto(TokenUser tokenUser, Long entId, Integer exportType, Integer timeZoneSecond, HttpServletResponse response);
}
