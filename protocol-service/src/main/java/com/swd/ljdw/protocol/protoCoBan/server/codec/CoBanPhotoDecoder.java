package com.swd.ljdw.protocol.protoCoBan.server.codec;

import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanPhotoMsg;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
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
public class CoBanPhotoDecoder extends MessageToMessageDecoder<String> {

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String result = msg.replaceFirst("^imei:", "");
        String[] msgBodyArr = result.split(",");
        String imei = msgBodyArr[0];
        log.info(">>>>>>>[照片数据包],imei={},originalBytes={}", imei, msg);

        // data packet
        ByteBuf buf = Unpooled.wrappedBuffer(HexStringUtils.hexString2Bytes(msg.substring(24, msg.endsWith(";") ? msg.length() - 1 : msg.length())));
        // Packet ID
        int index = buf.readUnsignedShortLE();
        CoBanPhotoMsg.setPhotoPackets(index);
        ByteBuf photo = CoBanPhotoMsg.getPhoto();
        photo.writeBytes(buf, buf.readerIndex() + 2, buf.readableBytes() - 4);

        out.add(null);
    }

}
