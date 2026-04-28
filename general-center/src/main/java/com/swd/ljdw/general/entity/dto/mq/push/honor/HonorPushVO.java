package com.swd.ljdw.general.entity.dto.mq.push.honor;


import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HonorPushVO extends PushVO {
    private String requestId;
}

