package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.util.internal.MacAddressUtil;

/**
 * @author LSY
 * @since 2021/12/11
 */
public class WifiDataParser {
    private static final int MAC_START_INDEX = 0;
    private static final int MAC_LENGTH = 6;
    private static final int MAC_END_INDEX = MAC_START_INDEX + MAC_LENGTH;

    private static final int SSID_LENGTH_START_INDEX = MAC_END_INDEX;
    private static final int SSID_LENGTH_LENGTH = 1;
    private static final int SSID_LENGTH_END_INDEX = SSID_LENGTH_START_INDEX + SSID_LENGTH_LENGTH;

    private static final int SIGNAL_LENGTH = 1;

    private static final int LENGTH_WITHOUT_SSID = MAC_LENGTH + SSID_LENGTH_LENGTH + SIGNAL_LENGTH;

    public static int parse(ByteBuf in, Position position) {
        WifiInfo wifiInfo = new WifiInfo();
        // mac
        byte[] macByteArr = ByteBufUtil.getBytes(in, MAC_START_INDEX, MAC_LENGTH);
        wifiInfo.setMac(MacAddressUtil.formatAddress(macByteArr));
        wifiInfo.setOrgMac(macByteArr);
        // SSID长度
        byte ssidLength = in.getByte(SSID_LENGTH_START_INDEX);
        // SSID不解析
        // 信号强度
        int signalStartIndex = SSID_LENGTH_END_INDEX + ssidLength;
        wifiInfo.setSignal((int) in.getByte(signalStartIndex));
        position.getWifiInfoList().add(wifiInfo);
        position.setPointType(LocationEumDef.POINT_TYPE_WIFI);
        return LENGTH_WITHOUT_SSID + ssidLength;
    }
}
