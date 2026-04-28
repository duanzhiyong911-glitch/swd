package com.swd.ljdw.general.entity.dto.mq.push.huawei;


import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HuaweiPushVO extends PushVO {
    private String requestId;
}

