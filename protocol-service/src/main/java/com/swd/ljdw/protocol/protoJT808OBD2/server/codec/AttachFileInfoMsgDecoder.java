package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachFileInfoMsg;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class AttachFileInfoMsgDecoder extends ByteToMessageDecoder {

    private static final int START_INDEX = 0;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, PackageConstant.PHONE_NUM_INDEX, PackageConstant.PHONE_NUM_LENGTH);
        String phoneNum = NumberUtils.addZeroForNum(Long.valueOf(BCD8421Operater.bcdString(imeiByteArr)),12);
        String imei = PacketUtil.phoneToImei(phoneNum);
        log.info(">>>>>>>>>[文件信息上报],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private AttachFileInfoMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        ByteBuf body = PacketUtil.getMsgBody(in);
        int startIndex = START_INDEX;
        short fileNameLength = body.getUnsignedByte(startIndex++);
        String fileName = body.toString(startIndex, fileNameLength, StandardCharsets.UTF_8);
        startIndex += fileNameLength;
        short fileType = body.getUnsignedByte(startIndex++);
        long fileSize = body.getUnsignedInt(startIndex);

        AttachFileInfoMsg attachFileInfoMsg = new AttachFileInfoMsg();
        attachFileInfoMsg.setFileName(fileName);
        attachFileInfoMsg.setFileType(fileType);
        attachFileInfoMsg.setFileSize(fileSize);
        return attachFileInfoMsg;
    }
}
