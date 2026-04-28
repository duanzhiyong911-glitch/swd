package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.common.event.VideoListEvent;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.VideoList;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LJY
 * @since 2022/11/4
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class VideoListCommHandler extends AbstractCommHandler<VideoList> {
    @Autowired
    RedisService redisService;
    @Override
    protected Object process(ChannelHandlerContext ctx, VideoList msg) throws Exception {
        ctx.fireUserEventTriggered(new VideoListEvent(msg));
        // 20241125 修改 如果是cva1增加个指令回复处理
        try {
            String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
            String type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_TYPE);
            log.info("VideoListCommHandler_imei_type--{}--{}", imei,type);
            if(StringUtil.isBlank(type)) {
                return null;
            }
            String[] types = type.split(",");
            if(Objects.equals(String.valueOf(MachineTypeEnum.CVA1.getMachineTypeId()), types[0]) || Objects.equals(String.valueOf(MachineTypeEnum.CVA2.getMachineTypeId()), types[0])
                    || Objects.equals(String.valueOf(MachineTypeEnum.V5Pro.getMachineTypeId()), types[0])){
                doDealWithSerialNo(ctx, msg.getImei());
            }
        }catch (Exception e){
            log.info("VideoListCommHandler_Exception", e);
        }
        return null;
    }

    private void doDealWithSerialNo( ChannelHandlerContext ctx, String imei) {
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
        log.info("doDealWithSerialNo --{}", JSONObject.toJSONString(cmdReplyMsg));
        ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
    }
}
