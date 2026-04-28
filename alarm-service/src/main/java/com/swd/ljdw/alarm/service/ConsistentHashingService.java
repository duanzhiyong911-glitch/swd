package com.swd.ljdw.alarm.service;

/**
 * @author LSY
 * @since 2023/2/28
 */
public interface ConsistentHashingService {
    String getPartitionById(String id);
}
