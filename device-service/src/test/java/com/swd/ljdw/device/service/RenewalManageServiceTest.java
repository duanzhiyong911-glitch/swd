package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalQueryReqDto;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = DeviceApplication.class)
@ActiveProfiles("test")
class RenewalManageServiceTest {

    @Autowired
    private RenewalManageService renewalManageService;

    @Test
    public void testPageList() {
        TokenUser tokenUser = new TokenUser();
        tokenUser.setLang("cn");
        tokenUser.setTimeZoneSecond(28800);
        DeviceRenewalQueryReqDto deviceRenewalQueryReqDto = new DeviceRenewalQueryReqDto();
        deviceRenewalQueryReqDto.setSubFlag(true);
        deviceRenewalQueryReqDto.setToRenewal(true);
        deviceRenewalQueryReqDto.setPageIndex(1);
        deviceRenewalQueryReqDto.setPageSize(10);
        deviceRenewalQueryReqDto.setEntId(87L);
        deviceRenewalQueryReqDto.setExpireTimeType(1);
        deviceRenewalQueryReqDto.setExpireType(1);
        renewalManageService.pageList(tokenUser, deviceRenewalQueryReqDto);
    }
}