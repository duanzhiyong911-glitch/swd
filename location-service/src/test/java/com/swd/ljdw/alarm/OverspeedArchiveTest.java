package com.swd.ljdw.alarm;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.LocationApplication;
import com.swd.ljdw.location.elasticjob.handler.PositionJobHandler;
import com.swd.ljdw.location.entity.dto.third.GroupCarDto;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.service.PositionJobService;
import com.swd.ljdw.location.service.impl.PositionJobServiceImpl;
import com.swd.ljdw.location.util.CarStatusUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.*;

/**
 * @author xJh
 * @date 2025/4/17
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(classes = LocationApplication.class)
public class OverspeedArchiveTest {

    @Autowired
    private PositionJobHandler positionJobHandler;

    @Autowired
    private PositionJobService positionJobService;

    //测试修复前的
    @Test
    public void testCalcSpeedsPositionPre() {


        String  time =null;
        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }

        yesterday = yesterday.substring(0, 10);
        Map<String, Object> params = new HashMap<>(8);
        //模拟统计的日期为21号
        params.put("imei", "999999980000001");
//        params.put("startTime", "2025-01-21" + " 00:00:00");
//        params.put("endTime", "2025-01-21" + " 23:59:59");
//        params.put("appendTime", "2025-01-21" + " ");
        //  List<GroupCarDto> overSpeedByImei = positionJobService.getOverSpeedByImei(params);

        String year ="2025-01-21";
        Map<String, PositionArchive> groupHourByDays = getGroupHourByDays(year, "999999980000001", 10287L);

        List<GroupCarDto> overSpeedByImei = positionJobService.getOverSpeedByImei(params);
        handleCalcSpeedsPosition(groupHourByDays, overSpeedByImei);
        Collection<PositionArchive> values = groupHourByDays.values();
        List<PositionArchive> insertList = new ArrayList<>(values);
        System.out.println(overSpeedByImei);
        System.out.println(insertList);

    }

    //超速统计逻辑测试 [测试修复后的]
    @Test
    public void testCalcSpeedsPosition() {


        String  time =null;
        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }

        yesterday = yesterday.substring(0, 10);
        Map<String, Object> params = new HashMap<>(8);
        //模拟统计的日期为21号
        params.put("imei", "999999980000001");
//        params.put("startTime", "2025-01-21" + " 00:00:00");
//        params.put("endTime", "2025-01-21" + " 23:59:59");
//        params.put("appendTime", "2025-01-21" + " ");
      //  List<GroupCarDto> overSpeedByImei = positionJobService.getOverSpeedByImei(params);

        String year ="2025-01-21";
        Map<String, PositionArchive> groupHourByDays = getGroupHourByDays(year, "999999980000001", 10287L);

        List<GroupCarDto> overSpeedByImei = positionJobService.getOverSpeedByImeiV2(params,year);
        handleCalcSpeedsPosition(groupHourByDays, overSpeedByImei);
        Collection<PositionArchive> values = groupHourByDays.values();
        List<PositionArchive> insertList = new ArrayList<>(values);
        System.out.println(overSpeedByImei);
        System.out.println(insertList);

    }
    private void handleCalcSpeedsPosition(Map<String, PositionArchive> groupHourByDays, List<GroupCarDto> speeds) {
        if (speeds == null || speeds.size() == 0) {
            return;
        }
        for (GroupCarDto speed : speeds) {
            String timeKey = speed.getCreateTime();
            if (groupHourByDays.containsKey(timeKey)) {
                groupHourByDays.get(timeKey).setSpeeds(speed.getSpeeds());
            }
        }
    }

    public static Map<String, PositionArchive> getGroupHourByDays(String dataStr, String imei, Long carId) {
        Map<String, PositionArchive> groupHours = new HashMap<>(33);
        for (int i = 0; i < 24; i++) {
            String createTime;
            if (i < 10) {
                createTime = dataStr + " 0" + i + ":00:00";
            } else {
                createTime = dataStr + " " + i + ":00:00";
            }
            PositionArchive positionArchive = new PositionArchive(imei, carId, createTime);
            groupHours.put(createTime, positionArchive);
        }
        return groupHours;
    }
    public static void main(String[] args) {

        String  time =null;
        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }

        yesterday = yesterday.substring(0, 10);
        Map<String, Object> params = new HashMap<>(8);
        params.put("imei", "999999980000001");
        params.put("startTime", yesterday + " 00:00:00");
        params.put("endTime", yesterday + " 23:59:59");
        params.put("appendTime", yesterday + " ");
        System.out.println(params);
     //   {startTime=2025-04-16 00:00:00, endTime=2025-04-16 23:59:59, appendTime=2025-04-16 }


    }

    /**
     * 验证结果：
     * Pre结果：
     * [PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 08:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 18:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 13:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 23:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 03:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 15:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 05:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 00:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 10:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 02:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 09:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 17:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 22:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 12:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 19:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 20:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 04:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 07:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 14:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 06:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 16:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 01:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 11:00:00'}, PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=0, mileages=0, timeZone=null, createTime='2025-01-21 21:00:00'}]
     * New结果：
     *PositionArchive{imei='999999980000001', carId=10287, stops=0, speeds=2, mileages=0, timeZone=null, createTime='2025-01-21 08:00:00'}
     */
}
