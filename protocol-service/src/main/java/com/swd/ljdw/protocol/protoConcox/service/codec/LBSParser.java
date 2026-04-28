package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/1/19
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class LBSParser {
    private static final int MCC_LENGTH = 2;
    private static final int MNC_LENGTH = 1;
    private static final int LAC_LENGTH = 2;
    private static final int CELL_ID_LENGTH = 3;

    private static final int MCC_LENGTH_4G = 2;
    private static final int MNC_LENGTH_SIGN_MASK = 0x8000;
    private static final int MCC_MASK = MNC_LENGTH_SIGN_MASK - 1;
    private static final int LAC_LENGTH_4G = 4;
    private static final int CELL_ID_LENGTH_4G = 8;

    public static int parseLBS(int bodyStartIndex, ByteBuf in, Position position) {
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setMcc((int) in.getShort(bodyStartIndex));
        bodyStartIndex += MCC_LENGTH;
        lbsInfo.setMnc((int) in.getByte(bodyStartIndex));
        bodyStartIndex += MNC_LENGTH;
        lbsInfo.setLac((int) in.getShort(bodyStartIndex));
        bodyStartIndex += LAC_LENGTH;
        byte[] cellIdArr = ByteBufUtil.getBytes(in, bodyStartIndex, CELL_ID_LENGTH);
        bodyStartIndex += CELL_ID_LENGTH;
        lbsInfo.setCellId(BitOperator.parseIntFromBytes(cellIdArr,0 ,CELL_ID_LENGTH));
        position.setLbsInfo(lbsInfo);
        if (Objects.isNull(position.getPointType()) || Objects.equals(LocationEumDef.POINT_TYPE_UNKNOWN, position.getPointType())) {
            position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        }
        return bodyStartIndex;
    }

    public static int parse4GLBS(int bodyStartIndex, ByteBuf in, Position position) {
        LbsInfo lbsInfo = new LbsInfo();
        short signAndMcc = in.getShort(bodyStartIndex);
        int mncLength4G = getMncLength4G(signAndMcc);
        lbsInfo.setMcc(signAndMcc & MCC_MASK);
        bodyStartIndex += MCC_LENGTH_4G;
        byte[] mncByteArr = ByteBufUtil.getBytes(in, bodyStartIndex, mncLength4G);
        lbsInfo.setMnc(BitOperator.parseIntFromBytes(mncByteArr, 0, mncLength4G));
        bodyStartIndex += mncLength4G;
        lbsInfo.setLac(in.getInt(bodyStartIndex));
        bodyStartIndex += LAC_LENGTH_4G;
        // TODO 需要修改字段类型为long
        lbsInfo.setCellId((int) in.getLong(bodyStartIndex));
        bodyStartIndex += CELL_ID_LENGTH_4G;
        position.setLbsInfo(lbsInfo);
        if (Objects.isNull(position.getPointType()) || Objects.equals(LocationEumDef.POINT_TYPE_UNKNOWN, position.getPointType())) {
            position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        }
        return bodyStartIndex;
    }

    public static int getMncLength4G(short signAndMcc) {
        return (signAndMcc & MNC_LENGTH_SIGN_MASK) == 0 ? 1 : 2;
    }

    // TODO 目前不支持多基站，只解析一个
    public static int parseMultiLBS(int bodyStartIndex, ByteBuf in, Position position) {
        LbsInfo lbsInfo = new LbsInfo();

        short signAndMcc = in.getShort(bodyStartIndex);
        int mncLength4G = getMncLength4G(signAndMcc);
        lbsInfo.setMcc(signAndMcc & MCC_MASK);
        bodyStartIndex += MCC_LENGTH_4G;
        byte[] mncByteArr = ByteBufUtil.getBytes(in, bodyStartIndex, mncLength4G);
        lbsInfo.setMnc(BitOperator.parseIntFromBytes(mncByteArr, 0, mncLength4G));
        bodyStartIndex += mncLength4G;
        lbsInfo.setLac(in.getInt(bodyStartIndex));
        bodyStartIndex += LAC_LENGTH_4G;
        // TODO 需要修改字段类型为long
        lbsInfo.setCellId((int) in.getLong(bodyStartIndex));
        bodyStartIndex += CELL_ID_LENGTH_4G;

        position.setLbsInfo(lbsInfo);
        if (Objects.isNull(position.getPointType()) || Objects.equals(LocationEumDef.POINT_TYPE_UNKNOWN, position.getPointType())) {
            position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        }
        return bodyStartIndex;
    }
}
