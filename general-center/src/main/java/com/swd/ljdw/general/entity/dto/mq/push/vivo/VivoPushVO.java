package com.swd.ljdw.general.entity.dto.mq.push.vivo;


import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VivoPushVO extends PushVO {
    private String requestId;
}

