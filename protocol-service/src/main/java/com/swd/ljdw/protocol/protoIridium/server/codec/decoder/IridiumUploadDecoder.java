package com.swd.ljdw.protocol.protoIridium.server.codec.decoder;

import com.swd.ljdw.protocol.protoIridium.common.PacketUtil;
import com.swd.ljdw.protocol.protoIridium.entity.ContentData;
import com.swd.ljdw.protocol.protoIridium.server.codec.parser.IridiumDataParser;
import com.swd.ljdw.protocol.protoTianqi.common.PackageConstant;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author ch
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class IridiumUploadDecoder extends ByteToMessageDecoder {

    private final TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        String imei = channelHandlerContext.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        log.info("依星报文：{}", HexStringUtils.splitHexString(byteBuf));
        // 获取卫星id
        String satelliteId = PacketUtil.getSatelliteId(byteBuf);
        // 获取内容字节
        byte[] contentBody = PacketUtil.getContentBody(byteBuf);
        log.info("依星报文contentBody：{}", HexStringUtils.splitHexString(contentBody));
        if (contentBody == null || contentBody.length == 0) {
            byteBuf.skipBytes(byteBuf.readableBytes());
            return;
        }
        ContentData contentData = getContentData(contentBody, satelliteId, imei);
        list.add(contentData);
        byteBuf.skipBytes(byteBuf.readableBytes());
    }

    /**
     * 获取内容数据
     *
     * @param contentBody
     * @param satelliteId
     * @return
     */
    private ContentData getContentData(byte[] contentBody, String satelliteId, String imei) {
        String consumeSwitchSignal = terminalService.getConsumeSwitchSignal(imei);
        ContentData contentData = IridiumDataParser.parseContentData(contentBody, consumeSwitchSignal);
        if (contentData != null) {
            contentData.setSatelliteId(satelliteId);
            // 依星 一个包只有一个定位 ContentData 默认为true
            contentData.setIsValidPacket(true);
        } else {
            log.warn("卫星id:{} 无可解析内容", satelliteId);
        }
        return contentData;
    }
}
