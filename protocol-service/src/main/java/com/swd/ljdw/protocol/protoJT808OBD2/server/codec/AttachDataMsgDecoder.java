package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author LSY
 * @since 2022/11/10
 */
@Slf4j
public class AttachDataMsgDecoder extends ByteToMessageDecoder {

    public static final String HANDLER_NAME = "attachDataMsgDecoder";

    private static final int FRAME_LENGTH = 4;
    private static final int FILE_NAME_INDEX = FRAME_LENGTH;
    private static final int FILE_NAME_LENGTH = 50;
    private static final int FILE_OFFSET_INDEX = FILE_NAME_INDEX + FILE_NAME_LENGTH;
    private static final int FILE_OFFSET_LENGTH = 4;
    private static final int FILE_LENGTH_INDEX = FILE_OFFSET_INDEX + FILE_OFFSET_LENGTH;
    private static final int FILE_LENGTH_LENGTH = 4;
    private static final int FILE_DATA_INDEX = FILE_LENGTH_INDEX + FILE_LENGTH_LENGTH;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[文件数据上报]");
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private AttachDataMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        String fileName = in.toString(FILE_NAME_INDEX, FILE_NAME_LENGTH, StandardCharsets.UTF_8);
        long fileOffset = in.getUnsignedInt(FILE_OFFSET_INDEX);
        long fileLength = in.getUnsignedInt(FILE_LENGTH_INDEX);
        byte[] fileData = ByteBufUtil.getBytes(in, FILE_DATA_INDEX, in.readableBytes() - FILE_DATA_INDEX);
        AttachDataMsg attachDataMsg = new AttachDataMsg();
        attachDataMsg.setFileName(fileName);
        attachDataMsg.setOffset(fileOffset);
        attachDataMsg.setLength(fileLength);
        attachDataMsg.setData(fileData);
        return attachDataMsg;
    }
}
