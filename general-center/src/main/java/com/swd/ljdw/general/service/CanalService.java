package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.dto.mq.CanalMsgDto;

/**
 * @Description CanalService
 * @Author wangyi
 * @Date 2025-01-23
 */
public interface CanalService {
    void produceMsg(CanalMsgDto canalMsgDto);
    
    String getTableName();
}
