package com.swd.ljdw.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.user.entity.pojo.AppPush;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import com.swd.ljdw.user.entity.pojo.phone.vo.FriendsJPushVO;
import com.swd.ljdw.user.service.JiGuangService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.UserPushInfoService;
import com.swd.ljdw.user.service.mq.MQProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class JiGuangServiceImpl implements JiGuangService {

    private static final String FRIEND_REQUEST_TITLE = "好友申请";
    private static final String FRIEND_NOTIFICATION_TITLE = "好友通知";
    private static final String EXT_DATA = "{\"friendInvitation\":true}";

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserPushInfoService userPushInfoService;

    @Override
    public void invite(FriendsJPushVO friendsJPushVO) {
        String maskedPhone = friendsJPushVO.getPhone().substring(0, 3)+"****"+friendsJPushVO.getPhone().substring(7,11);
        sendAppPush(FkIdType.CLIENT_USER, friendsJPushVO.getUserId(), FRIEND_REQUEST_TITLE,
                maskedPhone + "申请成为你的好友，请查看", EXT_DATA);
    }

    @Override
    public void accept(FriendsJPushVO friendsJPushVO) {
        String maskedPhone = friendsJPushVO.getPhone().substring(0, 3)+"****"+friendsJPushVO.getPhone().substring(7,11);
        sendAppPush(FkIdType.CLIENT_USER, friendsJPushVO.getUserId(), FRIEND_REQUEST_TITLE,
                maskedPhone + "已同意成为你的好友，快来查看他的位置吧", EXT_DATA);
    }

    @Override
    public void release(FriendsJPushVO friendsJPushVO) {
        String maskedPhone = friendsJPushVO.getPhone().substring(0, 3)+"****"+friendsJPushVO.getPhone().substring(7,11);
        sendAppPush(FkIdType.CLIENT_USER, friendsJPushVO.getUserId(), FRIEND_NOTIFICATION_TITLE,
                maskedPhone + "已解除与你的好友关系，请查看", EXT_DATA);
    }

    private void sendAppPush(Integer userType, Long userId, String title, String content, String extData) {
        AppPush appPush = this.getByTypeAndId(userType, userId);
        if (Objects.isNull(appPush)) {
            return;
        }
        UserPushInfo pushInfo = userPushInfoService.getPushInfo(userType, userId);
        // 总开关
        if (Objects.isNull(pushInfo) || !pushInfo.getIsOpen()) {
            return;
        }
        AppPushMsgDto appPushMsgDto = new AppPushMsgDto();
        appPushMsgDto.setClientType(appPush.getClientType());
        appPushMsgDto.setRegistrationId(appPush.getClientId());
        appPushMsgDto.setAlertContent(title+"\n"+content);
        appPushMsgDto.setMsgTitle(title);
        appPushMsgDto.setMsgContent(content);
        appPushMsgDto.setExtrasParams(extData);
        appPushMsgDto.setRing(pushInfo.getRing());
        appPushMsgDto.setDisturb(pushInfo.getDisturb());
        appPushMsgDto.setExtrasParamMap(JSONObject.parseObject(extData));
        appPushMsgDto.setPushType(appPushMsgDto.getPushType());
        mqProducer.sendAppPushMsg(RocketMQConstant.TOPIC_APP_PUSH_MSG, JSON.toJSONString(appPushMsgDto));
    }

    @Deprecated
    private AppPush getByTypeAndId(Integer type, Long id) {
        String appPushId = RedisConstant.getAppPushId(type, id);
        String appPushStr = redisService.get(appPushId);
        return JSONObject.parseObject(appPushStr, AppPush.class);
    }

}

