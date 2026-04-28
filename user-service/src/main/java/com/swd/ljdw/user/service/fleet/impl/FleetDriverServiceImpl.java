package com.swd.ljdw.user.service.fleet.impl;

import com.swd.ljdw.user.entity.dto.fleet.DriveGetRequestDto;
import com.swd.ljdw.user.entity.dto.fleet.FleetDriverDto;
import com.swd.ljdw.user.mapper.fleet.FleetDriverDao;
import com.swd.ljdw.user.service.fleet.FleetDriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author huangjd
 * @date 2024/7/9 14:38
 */
@Service
public class FleetDriverServiceImpl implements FleetDriverService {
    @Autowired
    private FleetDriverDao fleetDriverDao;

    @Override
    public List<FleetDriverDto> selectFleetDriverListInfo(DriveGetRequestDto driveGetRequestDto) {
        return fleetDriverDao.selectFleetDriverListInfo(driveGetRequestDto);
    }

    @Override
    public int getAllFleetDriverListInfocCount(DriveGetRequestDto driveGetRequestDto) {
        return fleetDriverDao.getAllFleetDriverListInfoCount(driveGetRequestDto);
    }

    @Override
    public void insertFleetDriverInfo(FleetDriverDto fleetDriverDto) {
        fleetDriverDao.insert(fleetDriverDto);
    }

    @Override
    public void updateFleetDriverInfo(FleetDriverDto fleetDriverDto) {
        fleetDriverDao.updateFleetDriverInfo(fleetDriverDto);
    }

    @Override
    public void delFleetDriverInfo(Long id) {
        fleetDriverDao.delFleetDriverInfo(id);
    }
}
