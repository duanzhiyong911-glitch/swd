package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.protoTeltonika.common.BitUtil;
import com.swd.ljdw.protocol.protoTeltonika.common.UnitsConverter;
import com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant;
import com.swd.ljdw.protocol.protoTeltonika.entity.ReplyMessage;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPosition;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPositionEvent;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;

import static com.swd.ljdw.protocol.protoTeltonika.common.BitUtil.CRC16_IBM;
import static com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant.*;

@Slf4j
@Component("positionServerHandlerTeltonika")
@ChannelHandler.Sharable
public class PositionServerHandler extends ServerHandlerBase {


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        try {
            ReferenceCountUtil.retain(msg);
            ByteBuf buf = (ByteBuf) msg;
            if (buf.getShort(0) > 0){
                return;
            }
            String imei = ctx.channel().attr(TELTONIKA_IMEI_ATTR_KEY).get();
            if (ObjectUtils.isEmpty(imei)){
                log.info("Teltonika设备未登录,channelId:{}",ctx.channel().id());
                return;
            }

            ByteBuf byteBuf = Unpooled.buffer(buf.readableBytes() -12);
            int readableBytes = buf.readableBytes();
            buf.getBytes(8,byteBuf,readableBytes -12);
            byte[] check = new byte[readableBytes - 12];
            byteBuf.readBytes(check);


            Integer i = CRC16_IBM(check, 0, check.length);
            int unsignedInt = (int)buf.getUnsignedInt(readableBytes - 4);

            if (!i.equals(unsignedInt)){
                log.info("Teltonika 定位报文校验不合法，原始报文：{}",HexStringUtils.splitHexString(buf));
                return;
            }
            int codec = buf.getUnsignedByte(CODEC_ID);
            // 设备响应
            if (codec == CODEC_12){
                ReplyMessage replyMessage = new ReplyMessage();
                replyMessage.setMsgBodyBytes(ByteBufUtil.getBytes(buf,8,buf.readableBytes()-12));
                replyMessage.setOriginalBytes(ByteBufUtil.getBytes(buf));
                ctx.fireChannelRead(replyMessage);
            }else {
                List<TeltonikaPosition> teltonikaPositions = parseData(ctx.channel(), buf);
                if (teltonikaPositions != null && teltonikaPositions.size() > 0){
                    Collections.sort(teltonikaPositions);
                    Collections.reverse(teltonikaPositions);
                    ctx.fireUserEventTriggered(new TeltonikaPositionEvent(teltonikaPositions));
                }
            }


        }finally {
            ReferenceCountUtil.release(msg);
        }
    }


    private List<TeltonikaPosition> parseData(
            Channel channel, ByteBuf buf) {
        String imei = channel.attr(TELTONIKA_IMEI_ATTR_KEY).get();
        log.info("IMEI:{},Teltonika 定位报文：{}",imei,HexStringUtils.splitHexString(buf));
        List<TeltonikaPosition> teltonikaPositions = new ArrayList<>();

        int length = (int)buf.getUnsignedInt(TeltonikaConstant.ALV_DATA_LENGTH);// data length
        int codec = buf.getUnsignedByte(CODEC_ID);//ID Codec ID
        int count = buf.getUnsignedByte(AVL_DATA_NUNMBER);//多少个AVL Data  Number of Data (8 records)
        buf.skipBytes(AVL_DATA_NUNMBER + 1);
        for (int i = 0; i < count; i++) {
            TeltonikaPosition teltonikaPosition = new TeltonikaPosition();
            if (codec == CODEC_8 || codec == CODEC_8_EXT){
                decodeLocation(teltonikaPosition, buf, codec);
            }else {
                //此版本只解析0x08
                break;
            }
            if (teltonikaPosition != null) {
                teltonikaPositions.add(teltonikaPosition);
            }
        }

        if (ObjectUtils.isEmpty(teltonikaPositions)){
            return null;
        }

        buf.resetReaderIndex();
        buf.skipBytes(length+DATA_LENGTH);

        if (channel != null && codec != CODEC_12 && codec != CODEC_13) {
            ByteBuf response = Unpooled.buffer();
            response.writeInt(count);
            log.info("IMEI:{},Teltonika 定位回复设备：{}",imei,HexStringUtils.splitHexString(response));
            channel.writeAndFlush(response);
        }
        return  teltonikaPositions;
    }

    private void decodeLocation(TeltonikaPosition teltonikaPosition, ByteBuf buf, int codec) {

        int globalMask = 0x0f;
        long l = buf.readLong();
        teltonikaPosition.setLongTime(l);//时间戳
        teltonikaPosition.setPointDt(DateTimeUtil.getUTCTime(l));
        teltonikaPosition.setPriority((int)buf.readUnsignedByte());//优先级
        teltonikaPosition.setLon(buf.readInt() / 10000000.0);//经度
        teltonikaPosition.setLat(buf.readInt() / 10000000.0);//纬度
        teltonikaPosition.setAltitude((int)buf.readShort());//海拔高度
        teltonikaPosition.setDir(buf.readUnsignedShort());//角度
        teltonikaPosition.setSatellites((int)buf.readUnsignedByte());//卫星个数

        teltonikaPosition.setSpeed(UnitsConverter.knotsFromKph(buf.readUnsignedShort()).intValue());//速度

        teltonikaPosition.setEvent(readExtByte(buf, codec, CODEC_8_EXT, CODEC_16));

        readExtByte(buf, codec, CODEC_8_EXT); // total IO data records

        // Read 1 byte data
        if (BitUtil.check(globalMask, 1)) {
            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
            for (int j = 0; j < cnt; j++) {
                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 1, codec, null);
            }
        }

        // Read 2 byte data
        if (BitUtil.check(globalMask, 2)) {
            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
            for (int j = 0; j < cnt; j++) {
                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 2, codec, null);
            }
        }

        // Read 4 byte data
        if (BitUtil.check(globalMask, 3)) {
            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
            for (int j = 0; j < cnt; j++) {
                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 4, codec, null);
            }
        }

        // Read 8 byte data
        if (codec == CODEC_8 || codec == CODEC_8_EXT || codec == CODEC_16) {
            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
            for (int j = 0; j < cnt; j++) {
                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 8, codec, null);
            }
        }

        // Read X byte data
        if (codec == CODEC_8_EXT) {
            int cnt = buf.readUnsignedShort();
            for (int j = 0; j < cnt; j++) {
                int id = buf.readUnsignedShort();
                int length = buf.readUnsignedShort();
                if (id == 256) {
                    teltonikaPosition.set(TeltonikaConstant.KEY_VIN,
                            buf.readSlice(length).toString(StandardCharsets.US_ASCII));
                } else if (id == 281) {
                    teltonikaPosition.set(TeltonikaConstant.KEY_DTCS,
                            buf.readSlice(length).toString(StandardCharsets.US_ASCII).replace(',', ' '));
                } else if (id == 385) {
                    ByteBuf data = buf.readSlice(length);
                    data.readUnsignedByte(); // data part
                    int index = 1;
                    while (data.isReadable()) {
                        int flags = data.readUnsignedByte();
                        if (BitUtil.from(flags, 4) > 0) {
                            teltonikaPosition.set("beacon" + index + "Uuid", ByteBufUtil.hexDump(data.readSlice(16)));
                            teltonikaPosition.set("beacon" + index + "Major", data.readUnsignedShort());
                            teltonikaPosition.set("beacon" + index + "Minor", data.readUnsignedShort());
                        } else {
                            teltonikaPosition.set("beacon" + index + "Namespace", ByteBufUtil.hexDump(data.readSlice(10)));
                            teltonikaPosition.set("beacon" + index + "Instance", ByteBufUtil.hexDump(data.readSlice(6)));
                        }
                        teltonikaPosition.set("beacon" + index + "Rssi", (int) data.readByte());
                        if (BitUtil.check(flags, 1)) {
                            teltonikaPosition.set("beacon" + index + "Battery", data.readUnsignedShort() * 0.01);
                        }
                        if (BitUtil.check(flags, 2)) {
                            teltonikaPosition.set("beacon" + index + "Temp", data.readUnsignedShort());
                        }
                        index += 1;
                    }
                } else if (id == 548 || id == 10829 || id == 10831) {
                    ByteBuf data = buf.readSlice(length);
                    data.readUnsignedByte(); // header
                    for (int i = 1; data.isReadable(); i++) {
                        ByteBuf beacon = data.readSlice(data.readUnsignedByte());
                        while (beacon.isReadable()) {
                            int parameterId = beacon.readUnsignedByte();
                            int parameterLength = beacon.readUnsignedByte();
                            switch (parameterId) {
                                case 0:
                                    teltonikaPosition.set("tag" + i + "Rssi", (int) beacon.readByte());
                                    break;
                                case 1: {
                                    String beaconId = ByteBufUtil.hexDump(beacon.readSlice(parameterLength));
                                    teltonikaPosition.set("tag" + i + "Id", beaconId);
                                    break;
                                }
                                case 2: {
                                    ByteBuf beaconData = beacon.readSlice(parameterLength);
                                    int flag = beaconData.readUnsignedByte();
                                    if (BitUtil.check(flag, 6)) {
                                        teltonikaPosition.set("tag" + i + "LowBattery", true);
                                    }
                                    if (BitUtil.check(flag, 7)) {
                                        teltonikaPosition.set("tag" + i + "Voltage", beaconData.readUnsignedByte() * 10 + 2000);
                                    }
                                    break;
                                }
                                case 13:
                                    teltonikaPosition.set("tag" + i + "LowBattery", beacon.readUnsignedByte());
                                    break;
                                case 14:
                                    teltonikaPosition.set("tag" + i + "Battery", beacon.readUnsignedShort());
                                    break;
                                default:
                                    beacon.skipBytes(parameterLength);
                                    break;
                            }
                        }
                    }
                } else {
                    teltonikaPosition.set(TeltonikaConstant.PREFIX_IO + id, ByteBufUtil.hexDump(buf.readSlice(length)));
                }
            }
        }
//        decodeNetwork(position, model);

    }

    private int readExtByte(ByteBuf buf, int codec, int... codecs) {
        // buf数据   codec 0x08  codecs 0x8E
        boolean ext = false;
        for (int c : codecs) {
            if (codec == c) {
                ext = true;
                break;
            }
        }
        if (ext) {
            return buf.readUnsignedShort();
        } else {
            return buf.readUnsignedByte();
        }
    }

    private void decodeParameter(TeltonikaPosition teltonikaPosition, int id, ByteBuf buf, int length, int codec, String model) {

        int index = buf.readerIndex();
        boolean decoded = false;
        for (Map.Entry entry : PARAMETERS.getOrDefault(id, new HashMap<>()).entrySet()) {
            if (entry.getKey() == null ) {
                ((BiConsumer<TeltonikaPosition, ByteBuf>)entry.getValue()).accept(teltonikaPosition, buf);
                decoded = true;
                break;
            }
        }
        if (decoded) {
            buf.readerIndex(index + length);
        } else {
            teltonikaPosition.set(TeltonikaConstant.PREFIX_IO + id, readValue(buf, length));
        }

    }

    private long readValue(ByteBuf buf, int length) {
        switch (length) {
            case 1:
                return buf.readUnsignedByte();
            case 2:
                return buf.readUnsignedShort();
            case 4:
                return buf.readUnsignedInt();
            default:
                return buf.readLong();
        }
    }


}
