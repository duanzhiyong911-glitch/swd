package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoCoBan.common.PackageConstant;
import com.swd.ljdw.protocol.protoCoBan.common.PacketUtil;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonPositionMsg;
import com.swd.ljdw.protocol.protoCoBan.server.MsgProcessServiceImpl;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Objects;


/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanPositionHandler extends AbstractCommHandler<CoBanCommonPositionMsg> {
    @Autowired
    private RedisService redisService;

    @Override
    protected Object process(ChannelHandlerContext ctx, CoBanCommonPositionMsg msg) throws Exception {
        if (Objects.nonNull(msg)) {
            // 是否指令回复标志
            boolean replyKeywordID = PackageConstant.COMMAND_REPLY_LIST.contains(msg.getKeywords());
            // 指令流水号
            String downFlowId = ctx.channel().attr(MsgProcessServiceImpl.DOWN_FLOW_ID_ATTR_KEY).get();
            String controlName = redisService.get(RedisConstant.OrderControl + msg.getImei() + "." + downFlowId);
            if (replyKeywordID || (StringUtil.isNotBlank(controlName) && controlName.matches(PackageConstant.positioningCommandRegex)
                    && msg.getKeywords().contains(PackageConstant.TRACKER_KEYWORD))) {
                msg.setIsCommandReply(true);
            }
            Position position = PacketUtil.getPosition(msg);
            log.info("位置信息:{}", JSON.toJSONString(position, true));
            ctx.fireUserEventTriggered(new PositionEvent(position));
            Boolean isCommandReply = msg.getIsCommandReply();
            if (isCommandReply) {
                log.info(">>>>>>>[指令回复],imei={},originalBytes={}", msg.getImei(), msg);
                // 按协议中消息头的消息体长度获取消息体内容
                CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
                cmdReplyMsg.setImei(msg.getImei());
                cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
                cmdReplyMsg.setControlRspData(msg.getKeywords());
                // 触发指令回复事件
                ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
            }
        } else {
            log.error("位置信息处理失败！");
        }
        return null;
    }
}
