package com.swd.ljdw.alarm.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmPushUserDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceAlarmStatisticDto;
import com.swd.ljdw.alarm.entity.dto.req.CarInOutFenceDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.FleetCarFenceAlarmDetailReq;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceStatisticVo;
import com.swd.ljdw.alarm.entity.dto.res.CarInOutFenceAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.CarFenceAlarm;
import com.swd.ljdw.alarm.entity.po.CarInOutFenceAlarm;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface CarFenceAlarmService {
    IPage<CarFenceStatisticVo> statistic(CarFenceAlarmStatisticDto carFenceAlarmStatisticDto, TokenUser user);

    void statisticExport(CarFenceAlarmStatisticDto carFenceAlarmStatisticDto, TokenUser user, HttpServletResponse response);

    IPage<CarInOutFenceAlarmVo> inOutFenceDetail(CarInOutFenceDetailDto carInOutFenceDetailDto, TokenUser user);

    void inOutFenceDetailExport(CarInOutFenceDetailDto inOutFenceDatailDto, TokenUser user, HttpServletResponse response);

    IPage<CarInOutFenceAlarmVo> carFinanceInOutFenceDetail(CarInOutFenceDetailDto carInOutFenceDetailDto, TokenUser user);

    IPage<CarFenceAlarmVo> fenceDetail(CarFenceAlarmDetailDto carFenceAlarmDetailDto, TokenUser user);

    void deleteByUserIdAndFenceId(Long userId, Long carFenceId);

    void fenceAlarmDetailExport(CarFenceAlarmDetailDto carFenceAlarmDetailDto, TokenUser user, HttpServletResponse response);

    void genFenceAlarmSaveData(List<AlarmPushUserDto> users, PositionDto position, Integer alarmType, Long aLong, RemoteCarResDto car, CarFence carFence);

    List<Long> findCarFenceIdByPage(RemoteCarFenceIdDto dto);

    List<CarFenceAlarm> findFenceAlarmsByPage(RemoteFenceAlarmDetailDto dto);

    List<CarInOutFenceAlarm> findInOutFenceByPage(InOutFenceAlarmListDto dto);

    List<CarInOutFenceAlarm> findInOutFenceByPageAndImeiList(InOutFenceAlarmListDto dto);

    List<CarInOutFenceAlarm> findInterval(InOutFenceIntervalDto dto);

    PageVO<CarFenceAlarmVo> fleetFenceDetail(FleetCarFenceAlarmDetailReq req, TokenUser tokenUser);

	void  carFenceAlarmDataCompensation (Long entId, Integer fenceType, String startTime, String endTime);
}
