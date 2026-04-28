package com.swd.ljdw.protocol.protoTeltonika.common;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTeltonika.entity.NetworkMessage;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPosition;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPosition;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.experimental.var;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;

///**
// * 自定义包解析
// */
//public class ByteDecoder extends ByteToMessageDecoder {
//
//    @Autowired
//    SessionManageService sessionManageService;
//
//    public static final int CODEC_GH3000 = 0x07;
//    public static final int CODEC_8 = 0x08;
//    public static final int CODEC_8_EXT = 0x8E;
//    public static final int CODEC_12 = 0x0C;
//    public static final int CODEC_13 = 0x0D;
//    public static final int CODEC_16 = 0x10;
//
//    private static final Map<Integer, Map<Set<String>, BiConsumer<TeltonikaPosition, ByteBuf>>> PARAMETERS = new HashMap<>();
//
//    private static void register(int id, Set<String> models, BiConsumer<TeltonikaPosition, ByteBuf> handler) {
//        PARAMETERS.computeIfAbsent(id, key -> new HashMap<>()).put(models, handler);
//    }
//
//    static {
//        Set<String> fmbXXX = new HashSet<String>();
//        fmbXXX.add("FMB920");
//
//        register(1, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_IN + 1, b.readUnsignedByte() > 0));
//        register(2, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_IN + 2, b.readUnsignedByte() > 0));
//        register(3, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_IN + 3, b.readUnsignedByte() > 0));
//        register(4, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_IN + 4, b.readUnsignedByte() > 0));
//        register(9, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_ADC + 1, b.readUnsignedShort() * 0.001));
//        register(10, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_ADC + 2, b.readUnsignedShort() * 0.001));
//        register(11, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_ICCID, String.valueOf(b.readLong())));
//        register(12, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_FUEL_USED, b.readUnsignedInt() * 0.001));
//        register(13, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_FUEL_CONSUMPTION, b.readUnsignedShort() * 0.01));
//        register(16, null, (p, b) -> p.set(TeltonikaPosition.KEY_ODOMETER, b.readUnsignedInt()));
//        register(17, null, (p, b) -> p.set("axisX", b.readShort()));
//        register(18, null, (p, b) -> p.set("axisY", b.readShort()));
//        register(19, null, (p, b) -> p.set("axisZ", b.readShort()));
//        register(21, null, (p, b) -> p.set(TeltonikaPosition.KEY_RSSI, b.readUnsignedByte()));
//        register(24, fmbXXX, (p, b) -> p.setSpeed(UnitsConverter.knotsFromKph(b.readUnsignedShort()).intValue()));
//        register(25, null, (p, b) -> p.set("bleTemp1", b.readShort() * 0.01));
//        register(26, null, (p, b) -> p.set("bleTemp2", b.readShort() * 0.01));
//        register(27, null, (p, b) -> p.set("bleTemp3", b.readShort() * 0.01));
//        register(28, null, (p, b) -> p.set("bleTemp4", b.readShort() * 0.01));
//        register(30, fmbXXX, (p, b) -> p.set("faultCount", b.readUnsignedByte()));
//        register(32, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_COOLANT_TEMP, b.readByte()));
//        register(66, null, (p, b) -> p.set(TeltonikaPosition.KEY_POWER, b.readUnsignedShort() * 0.001));
//        register(67, null, (p, b) -> p.set(TeltonikaPosition.KEY_BATTERY, b.readUnsignedShort() * 0.001));
//        register(68, fmbXXX, (p, b) -> p.set("batteryCurrent", b.readUnsignedShort() * 0.001));
//        register(72, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_TEMP + 1, b.readInt() * 0.1));
//        register(73, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_TEMP + 2, b.readInt() * 0.1));
//        register(74, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_TEMP + 3, b.readInt() * 0.1));
//        register(75, fmbXXX, (p, b) -> p.set(TeltonikaPosition.PREFIX_TEMP + 4, b.readInt() * 0.1));
//        register(78, null, (p, b) -> {
//            long driverUniqueId = b.readLong();
//            if (driverUniqueId > 0) {
//                p.set(TeltonikaPosition.KEY_DRIVER_UNIQUE_ID, String.format("%016X", driverUniqueId));
//            }
//        });
//        register(80, fmbXXX, (p, b) -> p.set("dataMode", b.readUnsignedByte()));
//        register(81, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_OBD_SPEED, b.readUnsignedByte()));
//        register(82, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_THROTTLE, b.readUnsignedByte()));
//        register(83, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_FUEL_USED, b.readUnsignedInt() * 0.1));
//        register(84, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_FUEL_LEVEL, b.readUnsignedShort() * 0.1));
//        register(85, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_RPM, b.readUnsignedShort()));
//        register(87, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_OBD_ODOMETER, b.readUnsignedInt() * 0.001));
//        register(89, fmbXXX, (p, b) -> p.set("fuelLevelPercentage", b.readUnsignedByte()));
//        register(90, null, (p, b) -> p.set(TeltonikaPosition.KEY_DOOR, b.readUnsignedShort()));
//        register(110, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_FUEL_CONSUMPTION, b.readUnsignedShort() * 0.1));
//        register(113, fmbXXX, (p, b) -> p.set(TeltonikaPosition.KEY_BATTERY_LEVEL, b.readUnsignedByte()));
//        register(179, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_OUT + 1, b.readUnsignedByte() > 0));
//        register(180, null, (p, b) -> p.set(TeltonikaPosition.PREFIX_OUT + 2, b.readUnsignedByte() > 0));
//        register(181, null, (p, b) -> p.set(TeltonikaPosition.KEY_PDOP, b.readUnsignedShort() * 0.1));
//        register(182, null, (p, b) -> p.set(TeltonikaPosition.KEY_HDOP, b.readUnsignedShort() * 0.1));
//        register(199, null, (p, b) -> p.set(TeltonikaPosition.KEY_ODOMETER_TRIP, b.readUnsignedInt()));
//        register(200, fmbXXX, (p, b) -> p.set("sleepMode", b.readUnsignedByte()));
//        register(205, fmbXXX, (p, b) -> p.set("cid2g", b.readUnsignedShort()));
//        register(206, fmbXXX, (p, b) -> p.set("lac", b.readUnsignedShort()));
//        register(232, fmbXXX, (p, b) -> p.set("cngStatus", b.readUnsignedByte() > 0));
//        register(233, fmbXXX, (p, b) -> p.set("cngUsed", b.readUnsignedInt() * 0.1));
//        register(234, fmbXXX, (p, b) -> p.set("cngLevel", b.readUnsignedShort()));
//        register(235, fmbXXX, (p, b) -> p.set("oilLevel", b.readUnsignedByte()));
//        register(236, null, (p, b) -> {
//            p.set(TeltonikaPosition.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaPosition.ALARM_GENERAL : null);
//        });
//        register(239, null, (p, b) -> p.set(TeltonikaPosition.KEY_IGNITION, b.readUnsignedByte() > 0));
//        register(240, null, (p, b) -> p.set(TeltonikaPosition.KEY_MOTION, b.readUnsignedByte() > 0));
//        register(241, null, (p, b) -> p.set(TeltonikaPosition.KEY_OPERATOR, b.readUnsignedInt()));
//        register(246, fmbXXX, (p, b) -> {
//            p.set(TeltonikaPosition.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaPosition.ALARM_TOW : null);
//        });
//        register(247, fmbXXX, (p, b) -> {
//            p.set(TeltonikaPosition.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaPosition.ALARM_ACCIDENT : null);
//        });
//        register(249, fmbXXX, (p, b) -> {
//            p.set(TeltonikaPosition.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaPosition.ALARM_JAMMING : null);
//        });
//        register(252, fmbXXX, (p, b) -> {
//            p.set(TeltonikaPosition.KEY_ALARM, b.readUnsignedByte() > 0 ? TeltonikaPosition.ALARM_POWER_CUT : null);
//        });
//        register(253, null, (p, b) -> {
//            switch (b.readUnsignedByte()) {
//                case 1:
//                    p.set(TeltonikaPosition.KEY_ALARM, TeltonikaPosition.ALARM_ACCELERATION);
//                    break;
//                case 2:
//                    p.set(TeltonikaPosition.KEY_ALARM, TeltonikaPosition.ALARM_BRAKING);
//                    break;
//                case 3:
//                    p.set(TeltonikaPosition.KEY_ALARM, TeltonikaPosition.ALARM_CORNERING);
//                    break;
//                default:
//                    break;
//            }
//        });
//        register(636, fmbXXX, (p, b) -> p.set("cid4g", b.readUnsignedInt()));
//    }
//
//    @Override
//    protected void decode(ChannelHandlerContext ctx, ByteBuf buf, List<Object> out) throws Exception {
//        log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buf));
//        // 防止socket字节攻击或者缓存过大
//        if (buf.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {
//            buf.skipBytes(buf.readableBytes());
//            return;
//        }
//        //两种情况  一种是登陆包   一种是数据包
//        if (buf.readableBytes() == 1 && buf.readUnsignedByte() == 0xff) {
//            return;
//        } else if (buf.getUnsignedShort(0) > 0) {
//            parseIdentification(ctx.channel(),ctx.channel().remoteAddress(), buf);
//        } else {
//            List<TeltonikaPosition> teltonikaPositions = parseData(ctx.channel(), ctx.channel().remoteAddress(), buf, 0);
//            out.add(teltonikaPositions);
//        }
//    }
//
//    private void parseIdentification(Channel channel,SocketAddress socketAddress,ByteBuf buf) {
//
//        int length = buf.readUnsignedShort();
//        String imei = buf.toString(buf.readerIndex(), length, StandardCharsets.US_ASCII);
////        Session sessionByIMEI = sessionManageService.getSessionByIMEI(imei);
//
//        if (channel != null) {
//            ByteBuf response = Unpooled.buffer(1);
//            response.writeByte(0x01);
//            channel.writeAndFlush(response);
//            buf.skipBytes(length);
//        }
//    }
//
//    private List<TeltonikaPosition> parseData(
//            Channel channel, SocketAddress remoteAddress, ByteBuf buf, int locationPacketId) {
//
//        List<TeltonikaPosition> teltonikaPositions = new LinkedList<>();
//
//        int length = (int)buf.getUnsignedInt(4);// data length
//        int codec = buf.getUnsignedByte(8);//ID Codec ID
//        int count = buf.getUnsignedByte(9);//多少个AVL Data  Number of Data (8 records)
//        buf.skipBytes(10);
//        for (int i = 0; i < count; i++) {
//            TeltonikaPosition teltonikaPosition = new TeltonikaPosition();
//            if (codec == CODEC_8){
//                decodeLocation(teltonikaPosition, buf, codec);
//            }else {
//                //此版本只解析0x08
//                break;
//            }
//            if (teltonikaPosition != null) {
//                teltonikaPositions.add(teltonikaPosition);
//            }
//        }
//
////        if (channel != null && codec != CODEC_12 && codec != CODEC_13) {
////            ByteBuf response = Unpooled.buffer();
////            if (connectionless) {
////                response.writeShort(5);
////                response.writeShort(0);
////                response.writeByte(0x01);
////                response.writeByte(locationPacketId);
////                response.writeByte(count);
////            } else {
////                response.writeInt(count);
////            }
////            channel.writeAndFlush(new NetworkMessage(response, remoteAddress));
////        }
//        buf.resetReaderIndex();
//        buf.skipBytes(length+12);
//
//        if (channel != null && codec != CODEC_12 && codec != CODEC_13) {
//            ByteBuf response = Unpooled.buffer();
//            response.writeShort(5);
//            response.writeShort(0);
//            response.writeByte(0x01);
//            response.writeByte(locationPacketId);
//            response.writeByte(count);
//            channel.writeAndFlush(response);
//            System.out.println("发送回复成功");
//        }
//        return teltonikaPositions.isEmpty() ? null : teltonikaPositions;
//    }
//
//
//    private void decodeLocation(TeltonikaPosition teltonikaPosition, ByteBuf buf, int codec) {
//
//        int globalMask = 0x0f;
//
//        teltonikaPosition.setLongTime(buf.readLong());//时间戳
//        teltonikaPosition.setPriority((int)buf.readUnsignedByte());//优先级
//        teltonikaPosition.setLon(buf.readInt() / 10000000.0);//经度
//        teltonikaPosition.setLat(buf.readInt() / 10000000.0);//纬度
//        teltonikaPosition.setAltitude((int)buf.readShort());//海拔高度
//        teltonikaPosition.setDir(buf.readUnsignedShort());//角度
//        teltonikaPosition.setSatellites((int)buf.readUnsignedByte());//卫星个数
////
////        position.setValid(satellites != 0);
////
//        teltonikaPosition.setSpeed(UnitsConverter.knotsFromKph(buf.readUnsignedShort()).intValue());//速度
//
//        teltonikaPosition.setEvent(readExtByte(buf, codec, CODEC_8_EXT, CODEC_16));
//
//        readExtByte(buf, codec, CODEC_8_EXT); // total IO data records
//
//        // Read 1 byte data
//        if (BitUtil.check(globalMask, 1)) {
//            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
//            for (int j = 0; j < cnt; j++) {
//                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 1, codec, null);
//            }
//        }
//
//        // Read 2 byte data
//        if (BitUtil.check(globalMask, 2)) {
//            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
//            for (int j = 0; j < cnt; j++) {
//                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 2, codec, null);
//            }
//        }
//
//        // Read 4 byte data
//        if (BitUtil.check(globalMask, 3)) {
//            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
//            for (int j = 0; j < cnt; j++) {
//                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 4, codec, null);
//            }
//        }
//
//        // Read 8 byte data
//        if (codec == CODEC_8 || codec == CODEC_8_EXT || codec == CODEC_16) {
//            int cnt = readExtByte(buf, codec, CODEC_8_EXT);
//            for (int j = 0; j < cnt; j++) {
//                decodeParameter(teltonikaPosition, readExtByte(buf, codec, CODEC_8_EXT, CODEC_16), buf, 8, codec, null);
//            }
//        }
//
////        decodeNetwork(position, model);
//
//    }
//
//    private int readExtByte(ByteBuf buf, int codec, int... codecs) {
//        // buf数据   codec 0x08  codecs 0x8E
//        boolean ext = false;
//        for (int c : codecs) {
//            if (codec == c) {
//                ext = true;
//                break;
//            }
//        }
//        if (ext) {
//            return buf.readUnsignedShort();
//        } else {
//            return buf.readUnsignedByte();
//        }
//    }
//
//    private void decodeParameter(TeltonikaPosition teltonikaPosition, int id, ByteBuf buf, int length, int codec, String model) {
//
//        int index = buf.readerIndex();
//        boolean decoded = false;
//        for (Map.Entry entry : PARAMETERS.getOrDefault(id, new HashMap<>()).entrySet()) {
//            if (entry.getKey() == null ) {
//                ((BiConsumer<TeltonikaPosition, ByteBuf>)entry.getValue()).accept(teltonikaPosition, buf);
//                decoded = true;
//                break;
//            }
//        }
//        if (decoded) {
//            buf.readerIndex(index + length);
//        } else {
//            teltonikaPosition.set(TeltonikaPosition.PREFIX_IO + id, readValue(buf, length));
//        }
//
//    }
//
//    private long readValue(ByteBuf buf, int length) {
//        switch (length) {
//            case 1:
//                return buf.readUnsignedByte();
//            case 2:
//                return buf.readUnsignedShort();
//            case 4:
//                return buf.readUnsignedInt();
//            default:
//                return buf.readLong();
//        }
//    }
//
////    private void decodeNetwork(Position position, String model) {
////        if ("TAT100".equals(model)) {
////            Network network = new Network();
////            decodeCell(position, network, "io1200", "io287", "io288", "io289");
////            decodeCell(position, network, "io1201", "io290", "io291", "io292");
////            decodeCell(position, network, "io1202", "io293", "io294", "io295");
////            decodeCell(position, network, "io1203", "io296", "io297", "io298");
////            if (network.getCellTowers() != null) {
////                position.setNetwork(network);
////            }
////        } else {
////            Integer cid2g = (Integer) position.getAttributes().remove("cid2g");
////            Long cid4g = (Long) position.getAttributes().remove("cid4g");
////            Integer lac = (Integer) position.getAttributes().remove("lac");
////            if (lac != null && (cid2g != null || cid4g != null)) {
////                Network network = new Network();
////                CellTower cellTower;
////                if (cid2g != null) {
////                    cellTower = CellTower.fromLacCid(getConfig(), lac, cid2g);
////                } else {
////                    cellTower = CellTower.fromLacCid(getConfig(), lac, cid4g);
////                    network.setRadioType("lte");
////                }
////                long operator = position.getInteger(Position.KEY_OPERATOR);
////                if (operator >= 1000) {
////                    cellTower.setOperator(operator);
////                }
////                network.addCellTower(cellTower);
////                position.setNetwork(new Network(cellTower));
////            }
////        }
////    }
//}

