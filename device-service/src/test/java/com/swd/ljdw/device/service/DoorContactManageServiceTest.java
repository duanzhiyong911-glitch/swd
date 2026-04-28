package com.swd.ljdw.device.service;

import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.entity.dto.req.DoorContactConfigReq;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author lrk
 * @date 2025/11/27
 */
@ActiveProfiles("test")
@RunWith(SpringRunner.class)
@SpringBootTest(classes = DeviceApplication.class)
public class DoorContactManageServiceTest {

    @Autowired
    private DoorContactManageService doorContactManageService;

    @Test
    public void testGetDoorContactConfig() {
        DoorContactConfigReq doorContactConfigReq = new DoorContactConfigReq();
        doorContactConfigReq.setCarId(1972596076091277312L);
        doorContactManageService.getDoorContactConfig(doorContactConfigReq);
    }
}
