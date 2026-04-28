package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.config.rabbitmq.MqConfig;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.service.ConsistentHashingService;
import com.swd.ljdw.protocol.util.HashUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * @author LSY
 * @since 2023/2/28
 */
@Slf4j
@Service
public class ConsistentHashingServiceImpl implements ConsistentHashingService, InitializingBean {
    @Autowired
    private MqConfig mqConfig;

    private final TreeMap<Integer, String> hashVirtualNodeMap = new TreeMap<>();
    private String firstPartition;

    @Override
    public void afterPropertiesSet() {
        int nodeCnt = mqConfig.getNodeCnt();
        if (nodeCnt <= 0) {
            throw new IllegalArgumentException("节点数量配置必须大于0");
        }
        int partitionCnt = mqConfig.getPartitionCnt();
        if (partitionCnt <= 0) {
            throw new IllegalArgumentException("节点分区数量配置必须大于0");
        }
        for (int node = 0; node < nodeCnt; node++) {
            for (int partition = 0; partition < partitionCnt; partition++) {
                String virtualNode = node + PacketShare.DOT + partition;
                hashVirtualNodeMap.put(HashUtil.getHash(virtualNode), PacketShare.DOT + mqConfig.getVer() + PacketShare.DOT + virtualNode);
            }
        }
        firstPartition = hashVirtualNodeMap.firstEntry().getValue();
        log.info("hashVirtualNodeMap结果为{}", JSON.toJSONString(hashVirtualNodeMap));
    }

    @Override
    public String getPartitionById(String id) {
        return Optional.ofNullable(id)
                .map(HashUtil::getHash)
                .map(hashVirtualNodeMap::ceilingEntry)
                .map(Map.Entry::getValue)
                .orElse(firstPartition);
    }
}
