package com.swd.ljdw.protocol.config.rabbitmq;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Getter
@Component
public class MqConfig {
    @Value("${spring.rabbitmq.consistent-hashing.ver}")
    private int ver;
    @Value("${spring.rabbitmq.consistent-hashing.node-cnt}")
    private int nodeCnt;
    @Value("${spring.rabbitmq.consistent-hashing.partition-cnt}")
    private int partitionCnt;
}
