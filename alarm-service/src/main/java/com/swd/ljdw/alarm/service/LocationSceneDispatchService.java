package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

/**
 * @author LSY
 * @since 2022/8/5
 */
public interface LocationSceneDispatchService {
    void dispatch(PositionDto position);
}
