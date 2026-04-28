package com.swd.ljdw.user.service;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.UserApplication;
import com.swd.ljdw.user.entity.dto.req.CustomFieldDictQueryReq;
import com.swd.ljdw.user.entity.dto.req.UserCustomFieldConfigUpdateReq;
import com.swd.ljdw.user.entity.dto.res.UserCustomFieldConfigAndDictRes;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = UserApplication.class)
@ActiveProfiles("test")
class CustomFieldManageTest {

    @Autowired
    private CustomFieldManageService customFieldManageService;

    @Test
    public void testGetUserConfigAndDict() {
        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(87L);
        tokenUser.setUserType(1);
        CustomFieldDictQueryReq queryReq = new CustomFieldDictQueryReq();
        queryReq.setModuleType(1);
        List<UserCustomFieldConfigAndDictRes> result = customFieldManageService.getUserConfigAndDict(queryReq, tokenUser, "cn");
        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void testUpdateUserConfig() {
        TokenUser tokenUser = new TokenUser();
        tokenUser.setUserId(87L);
        tokenUser.setUserType(1);
        UserCustomFieldConfigUpdateReq userCustomFieldConfigUpdateReq = new UserCustomFieldConfigUpdateReq();
        userCustomFieldConfigUpdateReq.setModuleType(1);
//        userCustomFieldConfigUpdateReq.setTitle(2);
//        userCustomFieldConfigUpdateReq.setSubTitle(3);
//        userCustomFieldConfigUpdateReq.setBottomContent(4);
        userCustomFieldConfigUpdateReq.setSensor("21;22;23;24;25;26;27;28;29;30;31;32;10;11;12;13;14;15;16;17;18;19;20;33;34;35;36;37;38;39;40");
        userCustomFieldConfigUpdateReq.setOpenSensor("21;22;23;24;25;26;27;28;29;30;31;32;39;40");
        customFieldManageService.updateUserConfig(userCustomFieldConfigUpdateReq, tokenUser);
    }

}