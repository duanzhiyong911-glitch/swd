package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/3/3
 */
public class PositionBaseStationDataParser {

    public static class ExtFB {

        private static final int TIME_LENGTH = 6;

        private static final byte BASE_STATION_DATA_STRING_DELIMITER = ',';

        private static final int MCC_INDEX = 0;
        private static final int MNC_INDEX = MCC_INDEX + 1;
        private static final int BASE_NUM_INDEX = MNC_INDEX + 1;
        private static final int LAC_INDEX = BASE_NUM_INDEX + 1;
        private static final int CELL_ID_INDEX = LAC_INDEX + 1;
        private static final int SIGNAL_INDEX = CELL_ID_INDEX + 1;

        public static Position parse(AttachInfo attachInfo, Position position) {
            byte[] infoData = attachInfo.getInfoData();
            ByteBuf byteBuf = null;
            try {
                byteBuf = Unpooled.copiedBuffer(infoData);

                // 读取触发时间。目前不使用
                byteBuf.readSlice(TIME_LENGTH);
                List<ByteBuf> splitList = splitByteBuf(byteBuf);
                // 判断是否有基站数据
                ByteBuf baseNumByteBuf = splitList.get(BASE_NUM_INDEX);
                if (Objects.isNull(baseNumByteBuf) || baseNumByteBuf.readByte() <= 0) {
                    return position;
                }

                // 目前仅支持单基站
                LbsInfo lbsInfo = new LbsInfo();
                lbsInfo.setMcc(Integer.valueOf(splitList.get(MCC_INDEX).toString(StandardCharsets.UTF_8)));
                lbsInfo.setMnc(Integer.valueOf(splitList.get(MNC_INDEX).toString(StandardCharsets.UTF_8)));
                lbsInfo.setLac(Integer.valueOf(splitList.get(LAC_INDEX).toString(StandardCharsets.UTF_8)));
                lbsInfo.setCellId(Integer.valueOf(splitList.get(CELL_ID_INDEX).toString(StandardCharsets.UTF_8)));
                lbsInfo.setSignal(Integer.valueOf(splitList.get(SIGNAL_INDEX).toString(StandardCharsets.UTF_8)));
                position.setLbsInfo(lbsInfo);
                if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)
                        && !Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_WIFI)) {
                    position.setPointType(LocationEumDef.POINT_TYPE_CELL);
                }
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
            return position;
        }

        private static List<ByteBuf> splitByteBuf(ByteBuf byteBuf) {
            List<ByteBuf> list = new LinkedList<>();
            while (byteBuf.isReadable()) {
                int index = byteBuf.indexOf(byteBuf.readerIndex(), byteBuf.writerIndex(), BASE_STATION_DATA_STRING_DELIMITER);
                if (index == -1) {
                    index = byteBuf.writerIndex();
                }
                list.add(byteBuf.readSlice(index - byteBuf.readerIndex()));
                if (byteBuf.isReadable()) {
                    // 跳过BASE_STATION_DATA_STRING_DELIMITER
                    byteBuf.readByte();
                }
            }
            return list;
        }
    }

    public static class Ext5D {
        private static final int CNT_INDEX = 0;
        private static final int CNT_LENGTH = 1;
        private static final int MCC_INDEX = CNT_INDEX + CNT_LENGTH;
        private static final int MCC_LENGTH = 2;
        private static final int MNC_INDEX = MCC_INDEX + MCC_LENGTH;
        private static final int MNC_LENGTH = 1;
        private static final int LAC_INDEX = MNC_INDEX + MNC_LENGTH;
        private static final int LAC_LENGTH = 2;
        private static final int CELL_ID_INDEX = LAC_INDEX + LAC_LENGTH;
        private static final int CELL_ID_LENGTH = 4;
        private static final int SIGNAL_INDEX = CELL_ID_INDEX + CELL_ID_LENGTH;
        private static final int SIGNAL_LENGTH = 1;
        public static Position parse(AttachInfo attachInfo, Position position) {
            byte[] infoData = attachInfo.getInfoData();
            ByteBuf byteBuf = null;
            try {
                byteBuf = Unpooled.copiedBuffer(infoData);

                short count = byteBuf.getUnsignedByte(CNT_INDEX);
                if (count <= 0) {
                    return position;
                }

                // 目前仅支持单基站
                LbsInfo lbsInfo = new LbsInfo();
                lbsInfo.setMcc(byteBuf.getUnsignedShort(MCC_INDEX));
                lbsInfo.setMnc((int) byteBuf.getUnsignedByte(MNC_INDEX));
                lbsInfo.setLac(byteBuf.getUnsignedShort(LAC_INDEX));
                // TODO 存在截断问题, 需要统一修改类型为Long
                lbsInfo.setCellId((int) byteBuf.getUnsignedInt(CELL_ID_INDEX));
                lbsInfo.setSignal((int) byteBuf.getUnsignedByte(SIGNAL_INDEX));
                position.setLbsInfo(lbsInfo);
                if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)
                        && !Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_WIFI)) {
                    position.setPointType(LocationEumDef.POINT_TYPE_CELL);
                }
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
            return position;
        }
    }

    public static class Ext53 {
        private static final int CNT_INDEX = 0;
        private static final int CNT_LENGTH = 1;
        private static final int MCC_INDEX = CNT_INDEX + CNT_LENGTH;
        private static final int MCC_LENGTH = 2;
        private static final int MNC_INDEX = MCC_INDEX + MCC_LENGTH;
        private static final int MNC_LENGTH = 1;
        private static final int LAC_INDEX = MNC_INDEX + MNC_LENGTH;
        private static final int LAC_LENGTH = 2;
        private static final int CELL_ID_INDEX = LAC_INDEX + LAC_LENGTH;
        private static final int CELL_ID_LENGTH = 2;
        private static final int SIGNAL_INDEX = CELL_ID_INDEX + CELL_ID_LENGTH;
        private static final int SIGNAL_LENGTH = 1;
        public static Position parse(AttachInfo attachInfo, Position position) {
            byte[] infoData = attachInfo.getInfoData();
            ByteBuf byteBuf = null;
            try {
                byteBuf = Unpooled.copiedBuffer(infoData);

                short count = byteBuf.getUnsignedByte(CNT_INDEX);
                if (count <= 0) {
                    return position;
                }

                // 目前仅支持单基站
                LbsInfo lbsInfo = new LbsInfo();
                lbsInfo.setMcc(byteBuf.getUnsignedShort(MCC_INDEX));
                lbsInfo.setMnc((int) byteBuf.getUnsignedByte(MNC_INDEX));
                lbsInfo.setLac(byteBuf.getUnsignedShort(LAC_INDEX));
                lbsInfo.setCellId(byteBuf.getUnsignedShort(CELL_ID_INDEX));
                lbsInfo.setSignal((int) byteBuf.getUnsignedByte(SIGNAL_INDEX));
                position.setLbsInfo(lbsInfo);
                if (!Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_GPS)
                        && !Objects.equals(position.getPointType(), LocationEumDef.POINT_TYPE_WIFI)) {
                    position.setPointType(LocationEumDef.POINT_TYPE_CELL);
                }
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
            return position;
        }

    }

}
