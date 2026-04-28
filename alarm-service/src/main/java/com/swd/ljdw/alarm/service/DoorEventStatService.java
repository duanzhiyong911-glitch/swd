package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.DoorEventStat;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.DoorEventStatReq;
import com.swd.ljdw.alarm.entity.dto.res.DoorEventStatRes;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.TokenUser;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author lrk
 * @date 2025/11/24
 */
public interface DoorEventStatService extends IService<DoorEventStat> {

    void save(PositionDto positionDto, BluetoothBizType bluetoothBizType, Long carId);

    void updateLastRecord(PositionDto position, BluetoothBizType bluetoothBizType, Long carId);

    Page<DoorEventStatRes> pageList(DoorEventStatReq doorEventStatReq);

    void exportStat(HttpServletResponse response, String lang, DoorEventStatReq doorEventStatReq, TokenUser tokenUser);

    List<DoorEventStatRes> listDoorEventStat(List<Long> carIds, String startTime, String endTime);
}
