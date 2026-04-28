package com.swd.ljdw.multimedia.util;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.UserCarVo;
import org.springframework.beans.BeanUtils;

/**
 * 录音 指令相关
 * @author: saiuna
 * @Date: 2020/11/18  19:04
 */
public class VoiceUtil {

    /**
     * 赋予默认值
     *
     * @author: saiuna
     * @Date: 2020/11/18  19:25
     * @return state 默认 1 ，成功， Sender 默认为系统， readFlag = 0
     */
    public static void setCommomVoiceMessage(RemoteVoiceMessageDto message, UserCarVo userCar) {
        BeanUtils.copyProperties(userCar, message);
        //默认成功
        message.setState(VoiceConstant.StateEnum.SUCCESS.getCode());
        //默认未读
        message.setReadFlag(0);
        //默认发送者为系统
        message.setSender(VoiceConstant.SENDER_SYSTEM);
        message.setMsgType(VoiceConstant.ExpireMsgTypeEnum.ORDERY_CONTENT.getCode());
    }
}
