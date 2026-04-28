package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.internal.MacAddressUtil;

import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/3/14
 */
public class PositionWifiDataParser {

    public static class ExtFC {
        private static final byte WIFI_DATA_STRING_DELIMITER = ',';

        private static final int WIFI_DATA_FIELD_COUNT = 5;


        public static Position parse(AttachInfo attachInfo, Position position) {
            byte[] infoData = attachInfo.getInfoData();
            ByteBuf byteBuf = null;
            try {
                byteBuf = Unpooled.copiedBuffer(infoData);
                List<ByteBuf> splitList = splitByteBuf(byteBuf);
                byte wifiCount = splitList.remove(0).readByte();
                if (wifiCount <= 0) {
                    return position;
                }

                List<WifiInfo> wifiInfoList = new LinkedList<>();
                while (splitList.size() >= WIFI_DATA_FIELD_COUNT) {
                    String ecn = splitList.remove(0).toString(StandardCharsets.UTF_8);
                    String ssid = splitList.remove(0).toString(StandardCharsets.UTF_8);
                    byte rssi = splitList.remove(0).readByte();
                    ByteBuf macByteBuf = splitList.remove(0);
                    String mac = macByteBuf.toString(StandardCharsets.UTF_8);
                    byte[] orgMac = MacAddressUtil.parseMAC(mac);
                    byte channel = splitList.remove(0).readByte();
                    WifiInfo wifiInfo = new WifiInfo();
                    wifiInfo.setMac(mac);
                    wifiInfo.setOrgMac(orgMac);
                    wifiInfo.setSignal((int) rssi);
                    wifiInfoList.add(wifiInfo);
                }
                position.setWifiInfoList(wifiInfoList);
                if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)) {
                    position.setPointType(LocationEumDef.POINT_TYPE_WIFI);
                }
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
            return position;
        }

        private static List<ByteBuf> splitByteBuf(ByteBuf byteBuf) {
            List<ByteBuf> list = new LinkedList<>();
            while (byteBuf.isReadable()) {
                int index = byteBuf.indexOf(byteBuf.readerIndex(), byteBuf.writerIndex(), WIFI_DATA_STRING_DELIMITER);
                if (index == -1) {
                    index = byteBuf.writerIndex();
                }
                list.add(byteBuf.readSlice(index - byteBuf.readerIndex()));
                if (byteBuf.isReadable()) {
                    // 跳过WIFI_DATA_STRING_DELIMITER
                    byteBuf.readByte();
                }
            }
            return list;
        }

    }

    public static class Ext54 {
        private static final int MAC_LENGTH = 6;
        public static Position parse(AttachInfo attachInfo, Position position) {
            byte[] infoData = attachInfo.getInfoData();
            ByteBuf byteBuf = null;
            try {
                byteBuf = Unpooled.copiedBuffer(infoData);

                short count = byteBuf.readUnsignedByte();
                if (count <= 0) {
                    return position;
                }

                List<WifiInfo> wifiInfoList = new LinkedList<>();
                for (int index = 0; index < count; index++) {
                    ByteBuf macByteBuf = byteBuf.readSlice(MAC_LENGTH);
                    byte[] macBytes = ByteBufUtil.getBytes(macByteBuf);

                    WifiInfo wifiInfo = new WifiInfo();
                    wifiInfo.setMac(MacAddressUtil.formatAddress(macBytes));
                    wifiInfo.setOrgMac(macBytes);
                    wifiInfo.setSignal((int) byteBuf.readUnsignedByte());
                    wifiInfoList.add(wifiInfo);
                }

                position.setWifiInfoList(wifiInfoList);
                if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)) {
                    position.setPointType(LocationEumDef.POINT_TYPE_WIFI);
                }
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
            return position;
        }
    }
}
