package com.swd.ljdw.user.service.fleet;

import com.swd.ljdw.user.entity.dto.fleet.DriveGetRequestDto;
import com.swd.ljdw.user.entity.dto.fleet.FleetDriverDto;

import java.util.List;

/**
 * @author huangjd
 * @date 2024/7/5 16:28
 */
public interface FleetDriverService {
    /**
     * 查询司机列表信息
     * @param userId 当前登录用户的用户id
     * @return 司机列表信息
     */
    List<FleetDriverDto> selectFleetDriverListInfo(DriveGetRequestDto driveGetRequestDto);

    int getAllFleetDriverListInfocCount(DriveGetRequestDto driveGetRequestDto);


    /**
     * 新增司机列表信息
     * @param fleetDriverDto 司机列表对象
     */
    void insertFleetDriverInfo(FleetDriverDto fleetDriverDto);

    void updateFleetDriverInfo(FleetDriverDto fleetDriverDto);

    void delFleetDriverInfo(Long id);
}
