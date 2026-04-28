package com.swd.ljdw.alarm.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.api.pojo.alarm.AlarmDrivingStaVo;
import com.swd.ljdw.alarm.entity.dto.res.CarRouteAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.GetCountByCarIdResDto;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface AlarmStaService {

    IPage<MachineAlarmVo> queryDetail(CarAlarmDTO carAlarmDTO, TokenUser user);

    IPage<CarRouteAlarmVo> routeDetail(CarPathPlanAlarmDTO carPathPlanAlarmDTO, TokenUser user);

    IPage<CarRouteAlarmVo> routeDetailExport(CarPathPlanAlarmDTO carPathPlanAlarmDTO, TokenUser user, HttpServletResponse response);

    JsonResult<List<AlarmDrivingStaVo>> getDriveSta(DriveOverViewDto req);

    void getDriveStaExport(DrivingBehaviorDto req, HttpServletResponse response);

    JsonResult<AlarmDrivingStaVo> getDrivieOverView(DriveOverViewDto req);

    GetCountByCarIdResDto getCountByCarId(GetCountByCarIdReqDto resDto);
}
