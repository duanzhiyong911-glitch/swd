package com.swd.ljdw.gateway.config.redis;

import io.lettuce.core.ReadFrom;
import io.lettuce.core.models.role.RedisNodeDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class ReadFormConfig extends ReadFrom {

    private static AtomicInteger slaveIndexNode = new AtomicInteger(0);
    //从节点
    private static String REPLICA = "REPLICA";
    private static String SLAVE = "SLAVE";
    //主节点
    private static String UPSTREAM = "UPSTREAM";
    private static String MASTER = "MASTER";

    //自定义实现负载均衡策略  优先slave  其次是master
    @Override
    public List<RedisNodeDescription> select(Nodes nodes) {

        List<RedisNodeDescription> allNodes = nodes.getNodes();
        List<RedisNodeDescription> slaveNode = new ArrayList<>();
        List<RedisNodeDescription> masterNode = new ArrayList<>();
        List<RedisNodeDescription> selection = new ArrayList<>();
        try{
            for (RedisNodeDescription redisNodeDescription : allNodes){
                String role = redisNodeDescription.getRole().toString();
                if (role.equals(REPLICA) || role.equals(SLAVE)){
                    slaveNode.add(redisNodeDescription);
                }

                if (role.equals(UPSTREAM)|| role.equals(MASTER)){
                    masterNode.add(redisNodeDescription);
                }
            }
            //优先salve
            if ( slaveNode.size() != 0){
                int i = slaveIndexNode.incrementAndGet();
                if (i > slaveNode.size()){
                    i = 1;
                    slaveIndexNode = new AtomicInteger(1);
                }
                selection.add(slaveNode.get(i-1));
                return selection;
            }
            //当salve挂掉之后，再选择master;
            selection.add(masterNode.get(0));
            return selection;
        }catch (Exception e){
            //异常处理
            if (slaveNode.size() > 0){
                int index = ThreadLocalRandom.current().nextInt(slaveNode.size());
                selection.add(slaveNode.get(index));
                return selection;
            }
            selection.add(masterNode.get(0));
            return selection;
        }
    }

    @Override
    protected boolean isOrderSensitive() {
        return true;
    }
}
