package com.swd.ljdw.general.entity.dto.mq.push.fcm;


import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.Data;

@Data
public class FCMPushVO extends PushVO {
    private String data;
}
