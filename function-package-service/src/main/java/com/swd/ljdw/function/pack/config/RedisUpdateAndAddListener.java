package com.swd.ljdw.function.pack.config;

import com.dangdang.ddframe.job.util.env.IpUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
@Data
@Slf4j
public class RedisUpdateAndAddListener implements MessageListener {

    //监听的主题
    private  final PatternTopic topic = new PatternTopic("__keyevent@*__:set");

    private final static String REQ_LIMIT_KEY = "function_package_service:r_l_k";

    @Override
    public void onMessage(Message message, byte[] pattern){
        String topic = new String(pattern);
        String msg = new String(message.getBody());
        try {
            String hostName = InetAddress.getLocalHost().getHostName();
            String hostAddress = InetAddress.getLocalHost().getHostAddress();
            String ip = IpUtils.getIp();
            log.info("收到key更新或修改，消息主题是：{},消息内容是：{}, IP:{},hostName:{},ip:{}",topic,msg, hostAddress , hostName, ip);
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }
}
