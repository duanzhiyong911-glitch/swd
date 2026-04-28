package com.swd.ljdw.general.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushVO;
import com.swd.ljdw.general.service.AppPushTestService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-12 15:38
 **/

@Slf4j
@SpringBootTest
public class AppPushTest {


	@Autowired
	private AppPushTestService appPushTestService;

	@Test
	public void testIosPush() {

		String str="{\"deviceToken\":\"8022ab2acbb0bb827a78816147f3d2ef19a04724ad5634d314d39f6b030e06896e45f40f49e637f1021a8e3f8808a9704b7a7afa126b686ab9f53887b405d39ee52ac1c74083e8a49ff7dc7582a523db\",\"alertTitle\":\"推送标题\",\"alertBody\":\"推送内容\",\"pushTypeId\":1,\"topic\":\"com.geopin.www\",\"contentAvailable\":true,\"appName\":\"customUser_73\"}";
		IOSPushDTO iosPushDTO = JSON.parseObject(str, IOSPushDTO.class);
		IOSPushVO iosPushVO = appPushTestService.pushIosMessage(iosPushDTO);

	}
}
