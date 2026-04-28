package com.swd.ljdw.alarm;

import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.alarm.service.AppPushService;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @description: 终端消息推送
 * @author: yanliang
 * @create: 2025-11-11 14:34
 **/
@RunWith (SpringRunner.class)
@ActiveProfiles ("dev")
@SpringBootTest (classes = AlarmApplication.class)
public class AppPushTest {

	@Autowired
	private AppPushService appPushService;

	@Test
	public void test() {

		AppPush appPush = new AppPush();
		appPush.setFkIdType(3);
		appPush.setFkId(1925823551235948545L);
		appPush.setClientType(1);
		appPush.setClientId("IQAAAACy0p4rAACl8BatDzkh18kzkdpZ7GbPT3kgTpYRrnbDGKjO6VdeG3CAoMII8AVyBemvqDEcDB5BK-y6yePR8jdpf4sz2eCUnDzfPjhFUJmhww");
		appPush.setLang("zh_CN");
		appPush.setPushType(3);
		appPush.setUpdateTime(System.currentTimeMillis());
		appPushService.replaceInto(appPush);

	}
}
