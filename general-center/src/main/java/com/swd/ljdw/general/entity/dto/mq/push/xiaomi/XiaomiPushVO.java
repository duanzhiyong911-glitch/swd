package com.swd.ljdw.general.entity.dto.mq.push.xiaomi;


import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class XiaomiPushVO extends PushVO {
    private String requestId;
}

