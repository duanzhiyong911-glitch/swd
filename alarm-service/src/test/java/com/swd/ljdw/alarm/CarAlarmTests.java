package com.swd.ljdw.alarm;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.controller.AlarmStaController;
import com.swd.ljdw.alarm.controller.CarAlarmController;
import com.swd.ljdw.alarm.controller.MachineAlarmController;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.CarInOutFenceAlarmVo;
import com.swd.ljdw.alarm.mapper.core.AreaMapper;
import com.swd.ljdw.alarm.mapper.core.MachineAlarmMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.mapper.core.AppPushMapper;
import com.swd.ljdw.alarm.mapper.sharding.CarAlarmMapper;
import com.swd.ljdw.alarm.service.impl.MachineAlarmServiceImpl;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = AlarmApplication.class)
class CarAlarmTests {

    @Autowired
    private CarAlarmService carAlarmService;

    @Autowired
    private CarAlarmMapper carAlarmMapper;

    @Autowired
    private AppPushMapper appPushMapper;

    @Autowired
    private CarAlarmController carAlarmController;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CarFenceAlarmService carFenceAlarmService;
    @Autowired
    private AlarmStaService alarmStaService;
    @Autowired
    private AlarmStaController alarmStaController;
    @Autowired
    private CarAlarmHandleService carAlarmHandleService;
    @Autowired
    private MachineAlarmMapper machineAlarmMapper;
    @Autowired
    private MachineAlarmServiceImpl machineAlarmService;
    @Autowired
    private MachineAlarmController machineAlarmController;
    @Autowired
    private AreaMapper areaMapper;

    @Test
    void contextLoads() {
//        List<LabelPointHistoryDto> labelPointHistoryDtos = JSON.parseArray("[{\"lat\":23.168753,\"lon\":113.4342,\"pointDt\":\"2024-11-06 10:06:53\",\"power\":40,\"tagId\":\"FE9770153114\",\"temperature\":-1586}]", LabelPointHistoryDto.class);
//        LabelTemperaturePlatformAlarmProducer bean = ApplicationContextUtils.getBean(LabelTemperaturePlatformAlarmProducer.class);
//        List<String> labelAlarmList = Collections.synchronizedList(new ArrayList<>());
//
//        // 使用线程池，异步处理子标签温度
//        CountDownLatch latch = new CountDownLatch(labelPointHistoryDtos.size());
//        for (LabelPointHistoryDto labelPointHistory : labelPointHistoryDtos) {
//            bean.produceLabelAlarm("351969561643934", labelPointHistory, labelAlarmList);
//        }


        String userStr = "{\n" +
                "        \"userType\": 2,\n" +
                "        \"userId\": 1822824502287925248,\n" +
                "        \"userName\": \"520111111111591\",\n" +
                "        \"nickName\": \"AaS16L-111591\",\n" +
                "        \"timeZone\": 28800,\n" +
                "        \"lang\": \"cn\",\n" +
                "        \"clientType\": 0,\n" +
                "        \"buzType\": 1,\n" +
                "        \"token\": \"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ7XCJ1c2VyVHlwZVwiOjIsXCJ1c2VySWRcIjoxODIyODI0NTAyMjg3OTI1MjQ4LFwidXNlck5hbWVcIjpcIjUyMDExMTExMTExMTU5MVwiLFwicGFzc3dvcmRcIjpudWxsLFwiZW50SWRcIjpudWxsLFwiZW50VHlwZVwiOm51bGwsXCJuaWNrTmFtZVwiOlwiQWFTMTZMLTExMTU5MVwiLFwicGhvbmVcIjpudWxsLFwibGlua01hblwiOm51bGwsXCJlbWFpbFwiOm51bGwsXCJhZGRyZXNzXCI6bnVsbCxcInBvc3Rjb2RlXCI6bnVsbCxcImltYWdlVXJsXCI6bnVsbCxcInJlbWFya1wiOm51bGwsXCJzdGF0dXNcIjpudWxsLFwidGltZVpvbmVcIjoyODgwMCxcImxhbmdcIjpcImNuXCIsXCJyb2xlSWRcIjpudWxsLFwiZGVwdElkXCI6bnVsbCxcImNsaWVudFR5cGVcIjowLFwiYnV6VHlwZVwiOjEsXCJyb290RW50RW1wbG95ZWVcIjpudWxsLFwiZW50VHlwZUNvbW1vblJlcVwiOntcImVudElkXCI6bnVsbCxcImVudFR5cGVcIjpudWxsLFwiZGVwdElkXCI6bnVsbCxcImVtcGxveWVlSWRcIjoxODIyODI0NTAyMjg3OTI1MjQ4fX0iLCJpc3MiOiJhZG1pbiIsImlhdCI6MTcyNTUxOTIxMywiZXhwIjoxNzI2MTI0MDEzfQ.oxCSSU6XSTFBrV1jdMayQwLZXWBvgfje6dxzVN2IWWw\",\n" +
                "        \"mapStatus\": \"0\",\n" +
                "        \"entTypeCommonReq\": {\n" +
                "            \"employeeId\": 1822824502287925248\n" +
                "        }\n" +
                "    }";
        TokenUser user = JSON.parseObject(userStr, TokenUser.class);
        CarInOutFenceDetailDto carInOutFenceDetailDto = JSON.parseObject("{\"offset\":0,\"mapType\":1,\"pageIndex\":1,\"pageSize\":20,\"startTime\":\"2024-08-05 16:00:00\",\"endTime\":\"2024-09-05 15:59:59\"}", CarInOutFenceDetailDto.class);
        IPage<CarInOutFenceAlarmVo> page = carFenceAlarmService.inOutFenceDetail(carInOutFenceDetailDto, user);
        System.err.println(page);
    }

}
