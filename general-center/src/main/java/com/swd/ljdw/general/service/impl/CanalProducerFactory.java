package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.general.service.CanalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description CanalProducerFactory
 * @Author wangyi
 * @Date 2025-01-23
 */
@Component
public class CanalProducerFactory {
    @Autowired
    private List<CanalService> canalServices;
    
    public CanalService getCanalService(String tableName) {
        for (CanalService canalService : canalServices) {
            if (canalService.getTableName().equals(tableName)) {
                return canalService;
            }
        }
        return null;
    }
    
}
