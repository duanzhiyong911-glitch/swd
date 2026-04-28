package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushVO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushVO;

public interface AppPushTestService {

	FCMPushVO pushAndroidFcmMessage (FCMPushDTO fcMPushDTO);

	IOSPushVO pushIosMessage (IOSPushDTO iosPushDTO);
}
