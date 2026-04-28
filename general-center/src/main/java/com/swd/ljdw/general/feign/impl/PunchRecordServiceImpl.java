package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.user.RemotePunchRecordService;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordListDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.PunchRecord;
import com.swd.ljdw.general.feign.PunchRecordService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class PunchRecordServiceImpl implements PunchRecordService {

    @Autowired
    private RemotePunchRecordService remotePunchRecordService;

    @Override
    public List<PunchRecord> getListByImei(String imei, String startTime, String endTime, Integer timeZoneSecond) {
        JsonResult<List<RemotePunchRecordVo>> jsonResult = remotePunchRecordService.getListByImei(imei, startTime, endTime, timeZoneSecond);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, PunchRecord.class))
                .orElse(null);
    }

    @Override
    public List<PunchRecord> getListByImeiList(List<String> imeiList, String startTime, String endTime, Integer timeZoneSecond) {
        RemotePunchRecordListDto remotePunchRecordListDto = new RemotePunchRecordListDto(imeiList, startTime, endTime, timeZoneSecond);
        JsonResult<List<RemotePunchRecordVo>> jsonResult = remotePunchRecordService.getListByImeiList(remotePunchRecordListDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, PunchRecord.class))
                .orElse(null);
    }

}
