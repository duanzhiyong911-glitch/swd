package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.req.VideoCalendarReq;
import com.swd.ljdw.multimedia.entity.dto.req.VideoListReq;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.service.feign.CarService;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.io.IOException;
import java.util.List;

@SpringBootTest
@ActiveProfiles("dev")
@RunWith(MockitoJUnitRunner.class)
class VideoCalendarServiceImplTest {

    private static final String SER_NO = "test";

    @SpyBean
    private CarService carService;

    @MockBean
    private RemoteCarFunctionService remoteCarFunctionService;

    @Autowired
    private VideoCalendarServiceImpl videoCalendarService;

    @Test
    void testGetVideoCalendarRes() throws IOException {
        // 863018270761007
        Mockito.when(carService.getVideoListRes(SER_NO))
                .thenReturn(JSONObject.parseObject(FileUtils.readFileToString(new File("src/test/resources/tmp/video_resouce.txt")), VideoList.class));
        JsonResult<List<Long>> jsonResult = new JsonResult<>();
        jsonResult.setData(Lists.newArrayList(1L));
        Mockito.when(remoteCarFunctionService.filterCarVersion(Mockito.any(RemoteValidCarVersionReqDto.class)))
                .thenReturn(jsonResult);

        TokenUser tokenUser = new TokenUser();
        tokenUser.setRoleId(RoleConstant.ADMIN_ROLE_ID);
        VideoCalendarReq videoCalendarReq = new VideoCalendarReq();
        videoCalendarReq.setSerNO(SER_NO);
        videoCalendarReq.setMonth("2025-09");
        videoCalendarReq.setTimeZoneSecond(28800);
        Assert.notEmpty(videoCalendarService.getVideoCalendarRes(videoCalendarReq, tokenUser), "视频回放日历获取失败！");
    }

    @Test
    void testGetVideoListCache() {
        TokenUser tokenUser = new TokenUser();
        tokenUser.setRoleId(RoleConstant.ADMIN_ROLE_ID);
        VideoListReq videoListReq = new VideoListReq();
        videoListReq.setCarId(1932740497130913792L);
        videoListReq.setTimeZoneSecond(28800);
        videoListReq.setStartTime("2025-09-10 00:00:00");
        videoListReq.setEndTime("2025-09-11 00:00:00");

        JsonResult<List<Long>> jsonResult = new JsonResult<>();
        jsonResult.setData(Lists.newArrayList(1L));
        Mockito.when(remoteCarFunctionService.filterCarVersion(Mockito.any(RemoteValidCarVersionReqDto.class)))
                .thenReturn(jsonResult);
        videoCalendarService.getVideoListCache(videoListReq, tokenUser);
    }
}