package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.entity.pojo.CommonLocalCacheUpdateMqMsg;
import com.swd.ljdw.general.mapper.core.LanguageTransMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 语言本地缓存更新
 */
@Component
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_LOCAL_CACHE_UPDATE_OR_INSERT, consumerGroup = RocketMQConstant.GROUP_LOCAL_CACHE_UPDATE_OR_INSERT, messageModel= MessageModel.BROADCASTING)
public class LanguageLocalCacheUpdateListener implements RocketMQListener<String> {

    @Autowired
    private LanguageTransMapper languageTransMapper;

    @Override
    public void onMessage(String respMsg) {
        try {
            log.info("语言本地缓存mq监听 {}", respMsg);
            JSONObject jsonObject = JSON.parseObject(respMsg);
            Integer code = JSON.parseObject(jsonObject.getString("data"), Integer.class);
            CommonLocalCacheUpdateMqMsg.OperateEnum operateType = JSON.parseObject(jsonObject.getString("operateType"), CommonLocalCacheUpdateMqMsg.OperateEnum.class);
            CommonLocalCacheUpdateMqMsg.OperateTable operateTable = JSON.parseObject(jsonObject.getString("operateTable"), CommonLocalCacheUpdateMqMsg.OperateTable.class);


        } catch (Exception ex) {
            log.error("语言本地缓存mq监听更新失败失败", ex);
        }

    }
}
