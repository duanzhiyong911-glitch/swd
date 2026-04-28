package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
public class PictureParser {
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
    private static final int POSITION_LENGTH = 28;

    public static Multimedia parse(ChannelHandlerContext ctx, ByteBuf in, boolean hasPosition) {
        return parseMsgBody(ctx, in, hasPosition);
    }

    public static Multimedia parseMsgBody(ChannelHandlerContext ctx, ByteBuf in, boolean hasPosition) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        Multimedia multimedia = new Multimedia();
        multimedia.setImei(imei);
        //消息体属性
        int msgProperties = in.getUnsignedShort(PackageConstant.MSG_PROPERTIES_INDEX);
        //是否有分包
        int subcontractFlag = BitOperator.getBitAt(msgProperties, PackageConstant.SUBCONTRACT_FLAG_INDEX);
        if (subcontractFlag != PackageConstant.SUBCONTRACTED ) {
            log.debug("没有分包");
            buildMultimedia(ctx, msgBody, multimedia, hasPosition);
            return multimedia;
        }
        int totalPackage = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX);
        int packageSerialNum = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX + PackageConstant.MSG_CHUNK_COUNT_LENGTH);
        multimedia.setTotalPackage(totalPackage);
        multimedia.setSerialNum(packageSerialNum);
        //总数或包序号=1时
        if(totalPackage == 1 || packageSerialNum == 1){
            log.debug("首包或包总数=1");
            buildMultimedia(ctx, msgBody, multimedia, hasPosition);
            return multimedia;
        }
        //多媒体数据包
        byte[] multimediaData = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_ID_FLAG_INDEX, msgBody.readableBytes());
        multimedia.setMultimediaContent(multimediaData);
        return multimedia;
    }

    private static void buildMultimedia(ChannelHandlerContext ctx, ByteBuf msgBody, Multimedia multimedia, boolean hasPosition) {
        //多媒体ID
        byte[] id = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_ID_FLAG_INDEX, MULTIMEDIA_ID_FLAG_LENGTH);
        multimedia.setMultimediaId(BitOperator.byteToInteger(id));
        //多媒体类型
        byte[] type = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_TYPE_INDEX, MULTIMEDIA_TYPE_LENGTH);
        multimedia.setMultimediaType((short) BitOperator.byteToInteger(type));
        //多媒体格式编码
        byte[] formatEncoding = ByteBufUtil.getBytes(msgBody, MULTIMEDIA_FORMAT_ENCODING_INDEX, MULTIMEDIA_FORMAT_ENCODING_LENGTH);
        multimedia.setMultimediaFormatEncoding((short) BitOperator.byteToInteger(formatEncoding));
        //事件项编码
        byte[] eventEncoding = ByteBufUtil.getBytes(msgBody, EVENT_ENCODING_INDEX, EVENT_ENCODING_LENGTH);
        multimedia.setEventEncoding((short) BitOperator.byteToInteger(eventEncoding));
        //通道ID
        byte[] channelId = ByteBufUtil.getBytes(msgBody, CHANNEL_ID_INDEX, CHANNEL_ID_LENGTH);
        multimedia.setChannelId((short) BitOperator.byteToInteger(channelId));
        //位置信息汇报
        int index = CHANNEL_ID_INDEX + CHANNEL_ID_LENGTH;
        if (hasPosition || multimedia.getMultimediaType() == 0) {
            ByteBuf positionBuffer = Unpooled.buffer();
            msgBody.getBytes(index, positionBuffer, POSITION_LENGTH);
            Position position = PositionParser.parseFromMultimedia(ctx, positionBuffer);
            multimedia.setPosition(position);
            index += POSITION_LENGTH;
        }
        //接收时间
        multimedia.setRecTime(DateTimeUtil.getUTCNowTime());
        //多媒体数据包
        byte[] multimediaData = ByteBufUtil.getBytes(msgBody, index, msgBody.readableBytes() - index);
        multimedia.setMultimediaContent(multimediaData);
    }
}
