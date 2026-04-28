package com.swd.ljdw.protocol.protoGB32960.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoGB32960.entity.CustomCommandRespMsg;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 平台登入命令处理器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CustomCommandRespCommHandler extends AbstractCommHandler<CustomCommandRespMsg> {


    @Override
    protected Object process(ChannelHandlerContext ctx, CustomCommandRespMsg msg) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info("收到自定义指令回复 imei={},msg:{}", imei, msg);

        // 触发指令回复事件
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(msg.getTransparentContent());
        ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
        return null;
    }
}
