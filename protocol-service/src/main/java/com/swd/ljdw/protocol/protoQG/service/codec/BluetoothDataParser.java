package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.BluetoothInfo;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.util.internal.MacAddressUtil;

/**
 * @author LSY
 * @since 2021/12/13
 */
public class BluetoothDataParser {
    private static final int MAC_START_INDEX = 0;
    private static final int MAC_LENGTH = 6;
    private static final int MAC_END_INDEX = MAC_START_INDEX + MAC_LENGTH;

    private static final int BLUE_TOOTH_LENGTH_START_INDEX = MAC_END_INDEX;
    private static final int BLUE_TOOTH_LENGTH_LENGTH = 1;
    private static final int BLUE_TOOTH_LENGTH_END_INDEX = BLUE_TOOTH_LENGTH_START_INDEX + BLUE_TOOTH_LENGTH_LENGTH;

    private static final int SIGNAL_LENGTH = 1;

    private static final int LENGTH_WITHOUT_SSID = MAC_LENGTH + BLUE_TOOTH_LENGTH_LENGTH + SIGNAL_LENGTH;

    public static int parse(ByteBuf in, Position position) {
        BluetoothInfo bluetoothInfo = new BluetoothInfo();
        // mac
        byte[] macByteArr = ByteBufUtil.getBytes(in, MAC_START_INDEX, MAC_LENGTH);
        bluetoothInfo.setMac(MacAddressUtil.formatAddress(macByteArr));
        // SSID长度
        byte ssidLength = in.getByte(BLUE_TOOTH_LENGTH_START_INDEX);
        // SSID不解析
        // 信号强度
        int signalStartIndex = BLUE_TOOTH_LENGTH_END_INDEX + ssidLength;
        bluetoothInfo.setSignal((int) in.getByte(signalStartIndex));
        position.getBluetoothInfoList().add(bluetoothInfo);
        position.setPointType(LocationEumDef.POINT_TYPE_BLUETOOTH);
        return LENGTH_WITHOUT_SSID + ssidLength;
    }
}
