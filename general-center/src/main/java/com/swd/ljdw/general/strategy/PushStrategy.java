package com.swd.ljdw.general.strategy;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.PushVO;

public interface PushStrategy<T extends PushDTO, R extends PushVO> {

    PushTypeEnum getTypeInfo();

    /**
     * 推送接口
     *
     * @param t
     * @return
     */
    R doPushMessage(T t);
    
}
