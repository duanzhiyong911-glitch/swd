package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.PunchRecord;

import java.util.List;

/**
 * @author zcone
 */
public interface PunchRecordService {

    List<PunchRecord> getListByImei(String imei, String startTime, String endTime, Integer timeZoneSecond);

    List<PunchRecord> getListByImeiList(List<String> imeiList, String startTime, String endTime, Integer timeZoneSecond);

}
