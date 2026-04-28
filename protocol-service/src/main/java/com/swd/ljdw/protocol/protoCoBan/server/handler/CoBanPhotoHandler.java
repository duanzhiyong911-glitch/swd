package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanPhotoMsg;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanPhotoHandler extends AbstractCommHandler<CoBanPhotoMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CoBanPhotoMsg msg) throws Exception {
        try {
            log.info("照片数据包:{}", msg);
//            ctx.fireUserEventTriggered();
        } catch (Exception e) {
            log.error("照片数据包处理失败！",e);
        }
        return null;
    }
}
