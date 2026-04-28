package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;

/**
 * @author LSY
 * @since 2022/9/13
 */
public class CaptureResponseParser {
    private static final int MULTIMEDIA_ID_FLAG_INDEX = 0;
    private static final int MULTIMEDIA_ID_FLAG_LENGTH = 4;
    private static final int MULTIMEDIA_TYPE_INDEX = MULTIMEDIA_ID_FLAG_INDEX + MULTIMEDIA_ID_FLAG_LENGTH;
    private static final int MULTIMEDIA_TYPE_LENGTH = 1;
    private static final int MULTIMEDIA_FORMAT_ENCODING_INDEX = MULTIMEDIA_TYPE_INDEX + MULTIMEDIA_TYPE_LENGTH;
    private static final int MULTIMEDIA_FORMAT_ENCODING_LENGTH = 1;
    private static final int EVENT_ENCODING_INDEX = MULTIMEDIA_FORMAT_ENCODING_INDEX + MULTIMEDIA_FORMAT_ENCODING_LENGTH;
    private static final int EVENT_ENCODING_LENGTH = 1;
    private static final int CHANNEL_ID_INDEX = EVENT_ENCODING_INDEX + EVENT_ENCODING_LENGTH;
    private static final int CHANNEL_ID_LENGTH = 1;
    private static final int POSITION_INDEX = CHANNEL_ID_INDEX + CHANNEL_ID_LENGTH;
    private static final int POSITION_LENGTH = 28;
    private static final int MULTIMEDIA_DATA_INDEX = POSITION_INDEX + POSITION_LENGTH;

    public static Multimedia parse(ChannelHandlerContext ctx, ByteBuf in) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        return parseMsgBody(ctx, msgBody);
    }

    public static Multimedia parseMsgBody(ChannelHandlerContext ctx,  ByteBuf msgBody) {
        Multimedia multimedia = new Multimedia();
        byte[] id = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_ID_FLAG_INDEX, MULTIMEDIA_ID_FLAG_LENGTH);
        multimedia.setMultimediaId(BitOperator.byteToInteger(id));
        byte[] type = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_TYPE_INDEX, MULTIMEDIA_TYPE_LENGTH);
        multimedia.setMultimediaType((short)BitOperator.byteToInteger(type));
        byte[] formatEncoding = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_FORMAT_ENCODING_INDEX, MULTIMEDIA_FORMAT_ENCODING_LENGTH);
        multimedia.setMultimediaFormatEncoding((short)BitOperator.byteToInteger(formatEncoding));
        byte[] eventEncoding = ByteBufUtil.getBytes(msgBody, EVENT_ENCODING_INDEX, EVENT_ENCODING_LENGTH);
        multimedia.setEventEncoding((short) BitOperator.byteToInteger(eventEncoding));
        byte[] channelId = ByteBufUtil.getBytes(msgBody, CHANNEL_ID_INDEX, CHANNEL_ID_LENGTH);
        multimedia.setChannelId((short) BitOperator.byteToInteger(channelId));
        byte[] array = new byte[POSITION_LENGTH];
        ByteBuf positionData = msgBody.getBytes(POSITION_INDEX, array);
        Position position = PositionParser.parse(ctx, positionData, null);
        multimedia.setPosition(position);
        byte[] multimediaData = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_DATA_INDEX,msgBody.capacity()-msgBody.readableBytes());
        multimedia.setMultimediaContent(multimediaData);
        multimedia.setRecTime(DateTimeUtil.getUTCNowTime());
        return multimedia;
    }
}
