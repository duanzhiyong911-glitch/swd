package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushVO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushVO;
import com.swd.ljdw.general.service.AppPushTestService;
import com.swd.ljdw.general.strategy.PushContext;
import com.swd.ljdw.general.strategy.ios.IOSPushStrategyImpl;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-09 15:18
 **/
@Slf4j
@Service
public class AppPushTestServiceImpl implements AppPushTestService {
    @Resource
    private PushContext pushContext;

	@Override
	public FCMPushVO pushAndroidFcmMessage (FCMPushDTO fcMPushDTO) {
		fcMPushDTO.setPushTypeId(PushTypeEnum.FCM_ANDROID.getId());
		// 默认声音
		if (StringUtil.isEmpty(fcMPushDTO.getSound())) {
			fcMPushDTO.setSound("0");
		}
		return (FCMPushVO) pushContext.pushMessage(fcMPushDTO);
	}


	@Resource
	private IOSPushStrategyImpl iosPushStrategyImpl;

	@Override
	public IOSPushVO pushIosMessage (IOSPushDTO iosPushDTO) {
		iosPushDTO.setPushTypeId(PushTypeEnum.APNS_IOS.getId());
		return iosPushStrategyImpl.testPushMessage(iosPushDTO);
	}
}
