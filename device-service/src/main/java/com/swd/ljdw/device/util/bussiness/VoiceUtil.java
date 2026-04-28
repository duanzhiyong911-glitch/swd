package com.swd.ljdw.device.util.bussiness;

import com.swd.ljdw.device.constant.VoiceConstant;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;
import com.swd.ljdw.device.entity.pojo.VoiceMessage;
import com.swd.ljdw.device.entity.pojo.vo.UserCarVo;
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
    public static void setCommomVoiceMessage(VoiceMessageDto message, UserCarVo userCar) {
        BeanUtils.copyProperties(userCar, message);
//        String nowTime = DateTimeUtil.getUTCNowTime();
//        message.setCreateTime(nowTime);
//        message.setMachineName(userCar.getMachineName());
//        message.setCarId(userCar.getCarId());
//        message.setUserId(userCar.getUserId());
//        message.setUserIype(userCar.setUserType(););

//        message.setMsg("");
        //默认成功
        message.setState(VoiceConstant.StateEnum.SUCCESS.getCode());
        //默认未读
        message.setReadFlag(0);
        //默认发送者为系统
        message.setSender(VoiceConstant.SENDER_SYSTEM);
        message.setMsgType(VoiceConstant.ExpireMsgTypeEnum.ORDERY_CONTENT.getCode());
    }
}
