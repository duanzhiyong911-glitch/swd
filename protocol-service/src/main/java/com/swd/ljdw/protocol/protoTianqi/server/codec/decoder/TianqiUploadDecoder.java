package com.swd.ljdw.protocol.protoTianqi.server.codec.decoder;

import com.swd.ljdw.protocol.protoTianqi.common.PackageConstant;
import com.swd.ljdw.protocol.protoTianqi.common.PacketUtil;
import com.swd.ljdw.protocol.protoTianqi.entity.BatchContentData;
import com.swd.ljdw.protocol.protoTianqi.entity.ContentData;
import com.swd.ljdw.protocol.protoTianqi.server.codec.parser.ContentDataParser;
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

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class TianqiUploadDecoder extends ByteToMessageDecoder {
    private final TerminalService terminalService;
    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        String imei = channelHandlerContext.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();

        log.info("天启报文：{}", HexStringUtils.splitHexString(byteBuf));
        // 获取卫星id
        String satelliteId = PacketUtil.getSatelliteId(byteBuf);
        // 获取内容字节
        byte[] contentBody = PacketUtil.getContentBody(byteBuf);
        log.info("天启报文contentBody：{}", HexStringUtils.splitHexString(contentBody));
        if (contentBody == null || contentBody.length == 0) {
            byteBuf.skipBytes(byteBuf.readableBytes());
            return;
        }

        if (contentBody.length > 20) {
            log.info("卫星id:{},内容字节长度:{}", satelliteId, contentBody.length);
        }



        List<ContentData> contentDataList = getContentData(contentBody, satelliteId,imei);

        if (!contentDataList.isEmpty()) {
            BatchContentData batch = BatchContentData.builder()
                    .satelliteId(satelliteId)
                    .contentData(contentDataList)
                    .build();
            list.add(batch);
        }

        byteBuf.skipBytes(byteBuf.readableBytes());
    }


    private  List<ContentData> getContentData(byte[] contentBody, String satelliteId,String imei) {
        String consumeSwitchSignal = terminalService.getConsumeSwitchSignal(imei);
        final int CHUNK_SIZE = 20;
        int offset = 0;
        List<ContentData> contentDataList = new ArrayList<>();
        while (offset + CHUNK_SIZE <= contentBody.length) {
            byte[] segment = new byte[CHUNK_SIZE];
            System.arraycopy(contentBody, offset, segment, 0, CHUNK_SIZE);
            ContentData contentData = ContentDataParser.parse(segment);
            ContentDataParser.parseDoorStatus(contentData,segment, consumeSwitchSignal);
            contentData.setSatelliteId(satelliteId);
            contentDataList.add(contentData);
            offset += CHUNK_SIZE;
        }

        // 处理剩余字节（不足 20 字节）
        if (offset < contentBody.length) {
            int remaining = contentBody.length - offset;
            byte[] tail = new byte[remaining];
            System.arraycopy(contentBody, offset, tail, 0, remaining);
            log.warn("卫星id:{} 内容长度不是20的整数倍，剩余字节数:{}，已忽略。", satelliteId, remaining);
            // 如果需要将不完整包也解析，请在此处改为解析 tail 并加入 items
        }
        return contentDataList;
    }
}
