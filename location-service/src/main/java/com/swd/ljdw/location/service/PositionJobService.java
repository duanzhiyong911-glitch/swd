package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.entity.dto.position.PoisitionArchiveDto;
import com.swd.ljdw.location.entity.dto.third.GroupCarDto;
import com.swd.ljdw.location.entity.po.Position;

import java.util.List;
import java.util.Map;

public interface PositionJobService {

    void queryCalcPosition(PoisitionArchiveDto poisitionArchiveDto);

    List<Position> getCertainTimePosition(String imei, String endTime, Integer pageSize);

    List<GroupCarDto> getOverSpeedByImei(Map<String, Object> params);

    List<GroupCarDto> getOverSpeedByImeiV2(Map<String, Object> params,String yesterday);

    void fixCalcPositionArchive(PoisitionArchiveDto dto);

    void drivingAnalysisArchiveHandler(CarDto car, String qStartTime, String qEndTime);
}
