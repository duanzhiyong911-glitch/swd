package com.swd.ljdw.protocol.protoCoBan.server.codec;

import com.swd.ljdw.protocol.protoCoBan.common.PacketUtil;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonPositionMsg;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanPositionDecoder extends MessageToMessageDecoder<String> {

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        try {
            String result = msg.replaceFirst("^imei:", "");
            String[] msgBodyArr = result.split(",");
            String imei = msgBodyArr[0];
            log.info(">>>>>>>[默认位置包],imei={},originalBytes={}", imei, msg);
            CoBanCommonPositionMsg coBanCommonPositionMsg = PacketUtil.positionCommonMsgDecode(msgBodyArr);
            out.add(coBanCommonPositionMsg);
        } catch (Exception e) {
            log.error("包格式异常，解析失败! originalBytes：{},异常信息：{}", msg, e);
        }
    }

}
