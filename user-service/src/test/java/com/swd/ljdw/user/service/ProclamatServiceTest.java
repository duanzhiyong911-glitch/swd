package com.swd.ljdw.user.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.UserApplication;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = UserApplication.class)
@ActiveProfiles("test")
class ProclamatServiceTest {


    @Autowired
    private ProclamatService proclamatService;

    @Test
    public void testSelectById() {
        proclamatService.selectById(107L);
    }

    @Test
    public void testInsert() throws InterruptedException {
        TokenUser user = new TokenUser();
        user.setUserId(1L);
        user.setUserName("swd");
        UserContextHolder.setCurrentUser(user);
        String str = "{\"title\":\"续费引导测试9\",\"subTitle\":\"test\",\"publishFlag\":true,\"publishTime\":\"2025-10-27 07:18:47\",\"content\":\"<p>test</p>\",\"platform\":3,\"proclamaType\":1,\"effectiveStartTime\":\"2025-10-27 00:00:00\",\"effectiveEndTime\":\"2025-10-28 23:59:59\",\"notificationScope\":1,\"notificationRecipient\":[],\"notificationRules\":1}";
        proclamatService.insert(JSONObject.parseObject(str, Proclamat.class));
        Thread.sleep(1000 * 20);
    }
}