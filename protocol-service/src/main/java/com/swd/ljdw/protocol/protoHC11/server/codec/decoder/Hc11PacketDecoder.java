package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.MsgHeader;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.util.AttributeKey;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
public class Hc11PacketDecoder extends ByteToMessageDecoder {
    public static final String DEVICE_ID_KEY = "deviceId";
    public static final String IMEI_KEY = "IMEI";
    public static final AttributeKey<String> DEVICE_ID_ATTR_KEY = AttributeKey.valueOf(DEVICE_ID_KEY);
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] original = in.array();
        PackageData packageData = strPackageDataDecode(in, original);
        if (Objects.isNull(packageData)) {
            packageData = hexPackageDataDecode(in, original);
        }
        log.debug(">>>>>>>[包信息],PackageData={}", JSON.toJSONString(packageData));
        String imei = PacketUtil.deviceIdToImei(packageData.getMsgHeader().getDeviceId());

        ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).set(imei);
        ctx.channel().attr(DEVICE_ID_ATTR_KEY).set(packageData.getMsgHeader().getDeviceId());
        out.add(packageData);
        // 不做这步，会抛解码异常
        in.skipBytes(in.readableBytes());
    }


    private static PackageData hexPackageDataDecode(ByteBuf in, byte[] original) {
        byte[] startCode = ByteBufUtil.getBytes(in, 0, 2);
        boolean hexStartMatch = BitOperator.byteMatch(startCode, 0, 1, PackageConstant.START_CODE);
        if (hexStartMatch) {
            // 读取长度字段的字节序列
            byte[] lenBytes = ByteBufUtil.getBytes(in, 16, 2);
            // 消息体长度
            int len = BitOperator.byteToInteger(lenBytes);
            // 协议号
            byte[] msgIdBytes = ByteBufUtil.getBytes(in, 4, 1);
            String msgId = PacketUtil.byteArrayToHexStr(msgIdBytes);

            // 读取长度字段的字节序列
            byte[] deviceIdBytes = ByteBufUtil.getBytes(in, 5, 5);
            // 设备号
            String deviceId = BCD8421Operater.bcdString(deviceIdBytes);
            // +8 是加的文件总长度，文件总包数，序列号，当前包长度
            byte[] msgBody = ByteBufUtil.getBytes(in, 10, len + 8);

            MsgHeader msgHeader = MsgHeader.builder().build();
            msgHeader.setDeviceId(deviceId);
            msgHeader.setMsgId(msgId);
            msgHeader.setMsgBodyLength(len);

            PackageData packageData = PackageData.builder()
                    .msgHeader(msgHeader)
                    .msgBodyBytes(msgBody)
                    .originalBytes(original).build();
            return packageData;
        }
        return null;
    }

    private static PackageData strPackageDataDecode(ByteBuf in, byte[] original) {
        byte[] startCode = ByteBufUtil.getBytes(in, 0, 1);
        boolean strStartMatch = BitOperator.byteMatch(startCode, 0, 0, PackageConstant.STR_START_CODE_EX.getBytes());
        if (strStartMatch) {
            // 读取长度字段的字节序列
            ByteBuf lenBuf = in.slice(in.readerIndex() + 15, 4);
            String lenStr = lenBuf.toString(Charset.forName("US-ASCII"));
            // 消息体长度
            int len = Integer.parseInt(lenStr, 16);
            byte[] msgBody = ByteBufUtil.getBytes(in, 20, len);
            // 去除开始位和结束位报文
            byte[] sourceBytes = Arrays.copyOfRange(in.array(), 1, in.readableBytes() - 1);
            String asciiString = new String(sourceBytes, CharsetUtil.US_ASCII);
            String[] strPack = asciiString.split(",");
            String[] split = strPack[0].split("\\*");

            MsgHeader msgHeader = MsgHeader.builder().build();
            msgHeader.setDeviceId(split[1]);
            msgHeader.setMsgId(split[3]);
            msgHeader.setMsgBodyLength(len);

            PackageData packageData = PackageData.builder()
                    .msgHeader(msgHeader)
                    .msgBodyBytes(msgBody)
                    .originalBytes(original).build();
            return packageData;
        }
        return null;
    }

}
