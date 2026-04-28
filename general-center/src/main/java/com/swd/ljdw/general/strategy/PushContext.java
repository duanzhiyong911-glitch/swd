package com.swd.ljdw.general.strategy;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class PushContext {

    private final Map<Integer, PushStrategy> pushStrategyMap = new HashMap<>();

    @Autowired
    private List<PushStrategy> pushStrategyList;

    @Autowired
    private DefaultPushStrategyImpl defaultPushStrategy;

    @PostConstruct
    public void initStrategy() {
        pushStrategyList.forEach(item -> {
            Optional<PushTypeEnum> typeInfo = Optional.ofNullable(item.getTypeInfo());
            typeInfo.ifPresent(typeEnum -> {
                pushStrategyMap.put(typeEnum.getId(), item);
                log.info("初始化[{}]推送策略成功", typeEnum.getDesc());
            });
        });
    }


    /**
     * 推送消息
     *
     * @param pushDTO
     * @return
     */
    public PushVO pushMessage(PushDTO pushDTO) {
        try {
            Integer pushTypeId = pushDTO.getPushTypeId();
            PushStrategy pushStrategy = pushStrategyMap.getOrDefault(pushTypeId, defaultPushStrategy);
            PushTypeEnum typeInfo = pushStrategy.getTypeInfo();
            log.info("推送方式id：{}，推送系统：{}，推送方式：{}，推送消息内容：{}", typeInfo.getId(),
                    typeInfo.getSystemType(), typeInfo.getDesc(), JSON.toJSONString(pushDTO));
            return pushStrategy.doPushMessage(pushDTO);
        } catch (Exception e) {
            log.error("pushMessage错误", e);
            throw new RuntimeException(e);
        }
    }

}
