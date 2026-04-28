package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class FtpUploadFinishedCommHandler extends AbstractCommHandler<FtpUploadMsg> {
    @Autowired
    private MQProducer mqProducer;

    @Override
    protected Object process(ChannelHandlerContext ctx, FtpUploadMsg msg) throws Exception {
        log.info("文件上传完成信息={}", JSON.toJSONString(msg));
        // 向MQ发送文件结果上传消息
        mqProducer.sendVideoUploadFinishedMsg(msg);
        return null;
    }
}
