package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/17
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class LBSDataParser {
    private static final int LAC_INDEX = 0;
    private static final int CELL_ID_INDEX = LAC_INDEX + 1;
    private static final int RS_INDEX = CELL_ID_INDEX + 1;
    private static final int DBM_INDEX = RS_INDEX + 1;

    private static final int LBS_LENGTH = DBM_INDEX + 1;

    public static int parse(String[] in, Position position) {
        if (Objects.nonNull(position.getLbsInfo())) {
            return LBS_LENGTH;
        }
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setLac(Integer.valueOf(in[LAC_INDEX]));
        lbsInfo.setCellId(Integer.valueOf(in[CELL_ID_INDEX]));
        lbsInfo.setSignal(Integer.valueOf(in[DBM_INDEX]));
        position.setLbsInfo(lbsInfo);
        return LBS_LENGTH;
    }
}
