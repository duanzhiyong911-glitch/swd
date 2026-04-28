package com.swd.ljdw.user.service;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.UserApplication;
import com.swd.ljdw.user.entity.dto.req.SaveUserCustomConfigReq;
import com.swd.ljdw.user.entity.dto.req.SearchHistoryRecordReqDto;
import com.swd.ljdw.user.entity.dto.res.UserCustomAndDefaultConfig;
import com.swd.ljdw.user.entity.vo.UserSearchHistoryRecordVO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @description: 用户历史搜索
 * @author: yanliang
 * @create: 2026-01-14 15:32
 **/
@RunWith (SpringRunner.class)
@SpringBootTest (classes = UserApplication.class)
@ActiveProfiles ("test")
public class UserSearchHistoryTest {

	@Resource
	private UserSearchHistoryService userSearchHistoryService;

	@Test
	public void testListUserSearchHistory() {

		TokenUser tokenUser = new TokenUser();
		tokenUser.setEntId(87L);
		UserSearchHistoryRecordVO userSearchHistoryRecordVO = userSearchHistoryService.listUserSearchHistory(87L, tokenUser);

		System.out.println(JSON.toJSONString(userSearchHistoryRecordVO));

	}

	@Test
	public void testSaveSearchHistoryRecord() {
		SearchHistoryRecordReqDto recordReqDto = new SearchHistoryRecordReqDto();
		recordReqDto.setKeyWord("测试关键词16593");
		TokenUser tokenUser = new TokenUser();
		tokenUser.setUserId(87L);
		userSearchHistoryService.saveSearchHistoryRecord(recordReqDto, tokenUser);
	}

	@Test
	public void testUpdateSearchRecord() {

		Long id = 1L;
		Integer isCollected = 1;
		TokenUser tokenUser = new TokenUser();
		tokenUser.setEntId(666L);
		userSearchHistoryService.updateSearchRecord(id, isCollected, tokenUser);

	}

	@Resource
	private CustomFieldManageService customFieldManageService;

	@Test
	public void getUserCustomAndDefaultConfig() {
		Integer moduleType = 3;
		TokenUser tokenUser = new TokenUser();
		tokenUser.setUserId(87L);
		tokenUser.setUserType(1);
		String lang = "ar";
		UserCustomAndDefaultConfig userCustomAndDefaultConfig = customFieldManageService.getUserCustomAndDefaultConfig(moduleType, tokenUser, lang);
		System.out.println(JSON.toJSONString(userCustomAndDefaultConfig));
	}

	@Test
	public void testSaveOrUpdateUserCustomConfig () {

		SaveUserCustomConfigReq updateReq = new SaveUserCustomConfigReq();
		updateReq.setModuleType(1);
		updateReq.setSensor("3;4;5;6;7;8;9;10;11;12;13;14;15;16;17;18;19;20;21;22;23;24;25;26;27;28;29;30;31;32;33;34;35;36;37;38;39;40;41");
		updateReq.setOpenSensor("3;4;5;6;7;8;9;10;17;18;19;20;21;22;23;24;25;26;27;28;29;30;31;32");

		TokenUser tokenUser = new TokenUser();
		tokenUser.setUserId(666L);
		tokenUser.setUserType(1);
		customFieldManageService.saveOrUpdateUserCustomConfig(updateReq, tokenUser);
	}




}
