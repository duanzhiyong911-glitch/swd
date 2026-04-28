package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.buffer.ByteBuf;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/11
 */
public class LbsDataParser {
    /** MCC */
    private static final int MCC_START_INDEX = 0;
    private static final int MCC_LENGTH = 2;
    private static final int MCC_END_INDEX = MCC_START_INDEX + MCC_LENGTH;
    /** MNC */
    private static final int MNC_START_INDEX = MCC_END_INDEX;
    private static final int MNC_LENGTH = 2;
    private static final int MNC_END_INDEX = MNC_START_INDEX + MNC_LENGTH;
    /** LAC */
    private static final int LAC_START_INDEX = MNC_END_INDEX;
    private static final int LAC_LENGTH = 2;
    private static final int LAC_END_INDEX = LAC_START_INDEX + LAC_LENGTH;
    /** cellId */
    private static final int CELL_ID_START_INDEX = LAC_END_INDEX;
    private static final int CELL_ID_LENGTH = 4;
    private static final int CELL_ID_END_INDEX = CELL_ID_START_INDEX + CELL_ID_LENGTH;
    /** 信号强度 */
    private static final int LBS_SIGNAL_START_INDEX = CELL_ID_END_INDEX;
    private static final int LBS_SIGNAL_LENGTH = 1;
    private static final int LBS_SIGNAL_END_INDEX = LBS_SIGNAL_START_INDEX + LBS_SIGNAL_LENGTH;

    /** 单个LBS数据长度 */
    private static final int SINGLE_LBS_LENGTH = MCC_LENGTH + MNC_LENGTH + LAC_LENGTH + CELL_ID_LENGTH + LBS_SIGNAL_LENGTH;

    public static int parse(ByteBuf in, Position position) {
        Assert.notNull(position);
        if (Objects.nonNull(position.getLbsInfo())) {
            // 目前只支持单基站，已有基站信息时不再解析其余基站
            return SINGLE_LBS_LENGTH;
        }
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setMnc((int) in.getShort(MNC_START_INDEX));
        lbsInfo.setMcc((int) in.getShort(MCC_START_INDEX));
        lbsInfo.setLac((int) in.getShort(LAC_START_INDEX));
        lbsInfo.setCellId(in.getInt(CELL_ID_START_INDEX));
        position.setLbsInfo(lbsInfo);
        position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        return SINGLE_LBS_LENGTH;
    }
}
