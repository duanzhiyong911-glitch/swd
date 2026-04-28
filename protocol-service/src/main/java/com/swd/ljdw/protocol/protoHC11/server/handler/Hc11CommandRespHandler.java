package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.RemoteOnOffEventHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.common.event.RemoteOnOffEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommandRespMsg;
import com.swd.ljdw.protocol.service.RedisService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import static com.swd.ljdw.protocol.protoHC11.server.MsgProcessServiceImpl.DOWN_FLOW_ID_ATTR_KEY;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class Hc11CommandRespHandler extends AbstractCommHandler<Hc11CommandRespMsg> {

    // 远程关机指令 回复
    private static final String CLOSEMODE = "CLOSEMODE";

    // 远程开机指令
    private static final String CLOSEMODE_OPEN = "CLOSEMODE,1";

    // 远程关机指令
    private static final String CLOSEMODE_CLOSE = "CLOSEMODE,0";

    @Autowired
    RedisService redisService;
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11CommandRespMsg msg) throws Exception {
        // 按协议中消息头的消息体长度获取消息体内容

        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(msg.getImei());
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(msg.getMsg());
        // 触发指令回复事件
        ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));

        // 20241210 修改 远程开关机指令 回复即代表切换成功
        log.info("Hc11CommandRespHandler msg ---,imei:{}, msg:{}", msg.getImei(), msg.getMsg());
        if(!StringUtils.isEmpty(msg.getMsg()) && msg.getMsg().contains(CLOSEMODE)){
            log.info("Hc11CommandRespHandler do With CLOSEMODE command");
            doCloseMode(ctx, msg);
        }
        return null;
    }

    /**
     * 远程开关机指令 只要判断下发远程开机 远程关机之后，设备是否有回复，有回复的话就是成功了
     */
    private void doCloseMode(ChannelHandlerContext ctx, Hc11CommandRespMsg msg) {
        // 指令流水号
        String downFlowId = ctx.channel().attr(DOWN_FLOW_ID_ATTR_KEY).get();
        String controlName = redisService.get(RedisConstant.OrderControl + msg.getImei() + "." + downFlowId);
        log.info("Hc11CommandRespHandler doCloseMode,imei--{}, downFlowId--{}, controlName--{}",msg.getImei(), downFlowId, controlName);
        RemoteOnOffEvent remoteOnOffEvent = null;

        if(StringUtils.isEmpty(controlName)){
            return;
        }
        if(controlName.contains(CLOSEMODE_OPEN)){
            remoteOnOffEvent = RemoteOnOffEvent.builder().imei(msg.getImei()).onOff(RemoteOnOffEventHandler.REMOTE_ON_STATUS).build();
            // 触发远程开关机事件
            ctx.fireUserEventTriggered(remoteOnOffEvent);
        }else if(controlName.contains(CLOSEMODE_CLOSE)){
            remoteOnOffEvent = RemoteOnOffEvent.builder().imei(msg.getImei()).onOff(RemoteOnOffEventHandler.REMOTE_OFF_STATUS).build();
            // 触发远程开关机事件
            ctx.fireUserEventTriggered(remoteOnOffEvent);
        }
    }
}
