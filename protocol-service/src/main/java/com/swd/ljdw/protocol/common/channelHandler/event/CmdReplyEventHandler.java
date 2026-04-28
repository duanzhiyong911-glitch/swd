package com.swd.ljdw.protocol.common.channelHandler.event;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/20
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class CmdReplyEventHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mQProducer;
    public static final AttributeKey<String> DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf("DOWN_FLOW_ID");

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof CmdReplyEvent) {
            confirm(ctx, ((CmdReplyEvent) evt).getCmdReplyMsg());
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void confirm(ChannelHandlerContext ctx, CmdReplyMsg msg) {
        if(Objects.isNull(msg)){
            return;
        }
        String imei = msg.getImei();
        String serNo = null;
        if(StringUtil.isBlank(msg.getDownFlowId())){
            // 兼容不带指令id的回复。但只能匹配最近的指令，可能存在匹配错误。
            String downFlowId = ctx.channel().attr(DOWN_FLOW_ID_ATTR_KEY).get();
            serNo = redisService.get(RedisConstant.Order + imei + "." + downFlowId);
        }else {
            serNo = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        }
        log.info("msg:"+JSONObject.toJSONString(msg));
        if (StringUtil.isBlank(serNo)) {
            log.warn("终端回复已超时:{}", JSON.toJSONString(msg));
            return;
        }
        mQProducer.sendCmdReplyMsg((JSONObject) JSON.toJSON(msg), serNo);
    }
}
