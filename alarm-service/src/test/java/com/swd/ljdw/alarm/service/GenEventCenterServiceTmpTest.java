package com.swd.ljdw.alarm.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GenEventCenterServiceTmpTest {

    @Autowired
    private GenEventCenterService genEventCenterService;

    @Test
    void testGen() {
        genEventCenterService.gen();
    }

    @Test
    void testGenV2() {
        genEventCenterService.genV2();
    }
}