package com.swd.ljdw.multmedia.service.impl;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.MultimediaApplication;
import com.swd.ljdw.multimedia.controller.EventCenterController;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullReqVO;
import com.swd.ljdw.multimedia.entity.dto.res.EventCenterResDto;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
//import com.swd.ljdw.multimedia.mapper.core.AttachmentDao;
//import com.swd.ljdw.multimedia.mapper.his.VoiceDao;
import com.swd.ljdw.multimedia.mapper.core.AttachmentDao;
import com.swd.ljdw.multimedia.service.EventCenterService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.RemoteControlService;
import com.swd.ljdw.multimedia.service.feign.UserService;
import com.swd.ljdw.multimedia.service.impl.OpenVideoServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

//@RunWith(SpringRunner.class)
@SpringBootTest(classes = MultimediaApplication.class)
class VoiceTest {

//    @Autowired
//    private VoiceDao voiceDao;
//
//    @Autowired
//    private AttachmentDao attachmentDao;
    @Autowired
    private EventCenterService eventCenterService;
    @Autowired
    private UserService userService;
    @Autowired
    private EventCenterController eventCenterController;
    @Autowired
    private OpenVideoServiceImpl openVideoService;
    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private AttachmentDao attachmentDao;
    @Autowired
    private RedisService redisService;

    @Test
    void contextLoads() {

        VideoList videoListRes = remoteControlService.getVideoListRes("e377294c-7604-42c4-9470-b109125f4874", "2025-01-16 00:00:00", "2025-01-17 00:00:00", 28800);

        String typeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + "863018270666639", "type");

        MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO = JSON.parseObject("{\n" +
                "    \"deviceId\": \"521000000000013\",\n" +
                "    \"transMode\": 1,\n" +
                "    \"longitude\": \"113.433638\",\n" +
                "    \"channelNumber\": 1,\n" +
                "    \"platform\": 2,\n" +
                "    \"steamType\": 1,\n" +
                "    \"latitude\": \"23.168368\",\n" +
                "    \"tag\": 1,\n" +
                "    \"timeZoneSecond\": \"28800\"\n" +
                "}", MediaPlayBackStartPullReqVO.class);
//        JsonResult<PullUrlVO> pullUrlVOJsonResult = openVideoService.startPull(mediaPlayBackStartPullReqVO, "cn");
//        System.err.println(pullUrlVOJsonResult);

    }


    @Test
    void startPull() {
        String userString = "{\n" +
                "        \"userType\": 1,\n" +
                "        \"userId\": 3,\n" +
                "        \"userName\": \"swd-ge\",\n" +
                "        \"password\": \"B2CBC31C3F0C0EB8B3752CFC4B1BF9B9\",\n" +
                "        \"entId\": 1780872800121176065,\n" +
                "        \"entType\": 2,\n" +
                "        \"nickName\": \"ge\",\n" +
                "        \"phone\": \"13724700000\",\n" +
                "        \"remark\": \"ge\",\n" +
                "        \"status\": 0,\n" +
                "        \"timeZone\": 28800,\n" +
                "        \"lang\": \"cn\",\n" +
                "        \"deptId\": 4,\n" +
                "        \"clientType\": 0,\n" +
                "        \"buzType\": 1,\n" +
                "        \"token\": \"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ7XCJ1c2VyVHlwZVwiOjEsXCJ1c2VySWRcIjozLFwidXNlck5hbWVcIjpcInN3ZC1nZVwiLFwicGFzc3dvcmRcIjpcIkIyQ0JDMzFDM0YwQzBFQjhCMzc1MkNGQzRCMUJGOUI5XCIsXCJlbnRJZFwiOjE3ODA4NzI4MDAxMjExNzYwNjUsXCJlbnRUeXBlXCI6MixcIm5pY2tOYW1lXCI6XCJnZVwiLFwicGhvbmVcIjpcIjEzNzI0NzAwMDAwXCIsXCJsaW5rTWFuXCI6bnVsbCxcImVtYWlsXCI6bnVsbCxcImFkZHJlc3NcIjpudWxsLFwicG9zdGNvZGVcIjpudWxsLFwiaW1hZ2VVcmxcIjpudWxsLFwicmVtYXJrXCI6XCJnZVwiLFwic3RhdHVzXCI6MCxcInRpbWVab25lXCI6Mjg4MDAsXCJsYW5nXCI6XCJjblwiLFwicm9sZUlkXCI6bnVsbCxcImRlcHRJZFwiOjQsXCJjbGllbnRUeXBlXCI6MCxcImJ1elR5cGVcIjoxLFwiZW50VHlwZUNvbW1vblJlcVwiOntcImVudElkXCI6MTc4MDg3MjgwMDEyMTE3NjA2NSxcImVudFR5cGVcIjoyLFwiZGVwdElkXCI6NCxcImVtcGxveWVlSWRcIjozfX0iLCJpc3MiOiJhZG1pbiIsImlhdCI6MTcxNjM2MTczMCwiZXhwIjoxNzE2OTY2NTMwfQ.p7UWIuf8_TZqH74c3Pif8FZaxo2ZzFsuVJpZ718Pp-4\",\n" +
                "        \"mapStatus\": \"0\",\n" +
                "        \"entTypeCommonReq\": {\n" +
                "            \"entId\": 1780872800121176065,\n" +
                "            \"entType\": 2,\n" +
                "            \"deptId\": 4,\n" +
                "            \"employeeId\": 3\n" +
                "        }\n" +
                "    }";

        TokenUser user = JSON.parseObject(userString, TokenUser.class);
        MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO = new MediaPlayBackStartPullReqVO();
        mediaPlayBackStartPullReqVO.setStartTime("2022-05-21 23:23:23");
        mediaPlayBackStartPullReqVO.setEndTime("2024-05-21 23:23:23");
        mediaPlayBackStartPullReqVO.setTag(1);
        mediaPlayBackStartPullReqVO.setDeviceId("869314051042542");
        mediaPlayBackStartPullReqVO.setChannelNumber(1);
        mediaPlayBackStartPullReqVO.setLongitude("2443.234242");
        mediaPlayBackStartPullReqVO.setLatitude("23442.234242");
        mediaPlayBackStartPullReqVO.setSteamType(1);
        mediaPlayBackStartPullReqVO.setTransMode(1);
        mediaPlayBackStartPullReqVO.setPlatform(1);
//        JsonResult<PullUrlVO> pullUrlVOJsonResult = openVideoService.startPull(mediaPlayBackStartPullReqVO, user.getLang());
//        System.err.println(pullUrlVOJsonResult);
    }

    @Test
    void eventCenterList(){
        EventCenterReqDto eventCenterReqDto = new EventCenterReqDto();
        eventCenterReqDto.setPageIndex(1);
        eventCenterReqDto.setPageSize(20);
        eventCenterReqDto.setStartTime("2024-03-02 16:00:00");
        eventCenterReqDto.setEndTime("2024-06-03 15:59:59");
        eventCenterReqDto.setAlarmType("91,85,86,90,80,81,82,83");
        JsonResult<EventCenterResDto> list = eventCenterController.list(eventCenterReqDto);
        System.err.println(list);
    }

}
