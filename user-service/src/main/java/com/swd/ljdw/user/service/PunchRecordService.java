package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import com.swd.ljdw.user.entity.pojo.vo.WorkTimeVo;

import java.util.List;
import java.util.Map;

/**
 * 打卡统计
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public interface PunchRecordService  {


    /**
     * 获取 列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     * @param params
     * @param addressFlag
     * @param mapType
     * @param subFlag
     * @param name
     */
    List<PunchRecord> getList(Map<String, Object> params, Boolean addressFlag, Integer mapType, Boolean subFlag, String name, TokenUser user);

    Integer getListCount(Map<String, Object> params);


    void update(RemotePunchRecordDto punchRecord);

    PunchRecord selectById(Long recordId);

    void insert(RemotePunchRecordDto punchRecord);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    void removeByIds(List<Long> recordIds);


    /**
     * 根据Imei及日期范围获取全量打卡统计
     * @author saiuna
     * @Date: 2021/4/2  13:50
     */
    List<PunchRecord> getListByImei(String imei, String startTime, String endTime, Integer timeZoneSecond);

    /**
     * 根据ImeiList及日期范围获取全量打卡统计
     */
    List<PunchRecord> getListByImeiList(List<String> imeiList, String startTime, String endTime, Integer timeZoneSecond);

    List<WorkTimeVo> getWorkTimes(String imei, String startTime, String endTime, Integer timeZoneSecond);

    List<PunchRecord> getByTop(Integer topSize);

    List<PunchRecord> getTaskByPage(Map<String, Object> params, TimeRangePageDto pageDto);

    RemotePunchRecordVo getLatestRecord(String imei);
}

