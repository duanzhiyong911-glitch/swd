package com.swd.ljdw.protocol.protoIridium.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.protoIridium.common.IridiumConstant;
import com.swd.ljdw.protocol.protoIridium.entity.ContentData;
import com.swd.ljdw.protocol.protoIridium.entity.MoHeader;
import com.swd.ljdw.protocol.util.BitOperator;
import lombok.extern.slf4j.Slf4j;

/**
 * @author ch
 */
@Slf4j
public class IridiumDataParser extends MsgDecoderBase {


    /**
     * Parse top-level MO header (protocolId + moDataTotalLength + MO header IEI/element + header fields)
     * <p>
     * Layout reference (indices start at 0):
     * [0] protocolId (1)
     * [1-2] moDataTotalLength (2)
     * [3] MO header IEI (1)
     * [4-5] MO Element length (2) -> N (typically 28)
     * [6 .. 6+N-1] header body (CDR ref, IMEI(15), session status, MOMSN, MTMSN, time...)
     */
    public static MoHeader parseHeader(byte[] data) {
        MoHeader header = new MoHeader();
        if (data == null || data.length < IridiumConstant.MO_ELEMENT_LENGTH_INDEX + IridiumConstant.MO_ELEMENT_LENGTH_LENGTH) {
            return header;
        }
        try {
            header.protocolId = BitOperator.oneByteToInteger(data[IridiumConstant.PROTOCOL_ID_INDEX]);
            header.moDataTotalLength = BitOperator.parseIntFromBytes(data, IridiumConstant.MO_TOTAL_LENGTH_INDEX, IridiumConstant.MO_TOTAL_LENGTH_LENGTH);

            header.moHeaderIEI = BitOperator.oneByteToInteger(data[IridiumConstant.MO_HEADER_IEI_INDEX]);
            header.moElementLength = BitOperator.parseIntFromBytes(data, IridiumConstant.MO_ELEMENT_LENGTH_INDEX, IridiumConstant.MO_ELEMENT_LENGTH_LENGTH);


            int bodyStart = IridiumConstant.CALL_DATA_RECORD_INDEX;
            if (data.length < bodyStart + header.moElementLength) {
                log.warn("MO header body length not satisfied, need {} bytes but got {}", header.moElementLength, data.length - bodyStart);
                return header;
            }


            header.cdrReference = BitOperator.bytes2Long(BitOperator.getByteRange(data, IridiumConstant.CALL_DATA_RECORD_INDEX, IridiumConstant.CALL_DATA_RECORD_LENGTH));


            if (data.length >= IridiumConstant.IMEI_INDEX + IridiumConstant.IMEI_LENGTH) {
                byte[] imeiBytes = BitOperator.getByteRange(data, IridiumConstant.IMEI_INDEX, IridiumConstant.IMEI_LENGTH);
                header.imei = new String(imeiBytes).trim();
            }


            if (data.length > IridiumConstant.Session_Status_INDEX) {
                header.sessionStatus = BitOperator.oneByteToInteger(data[IridiumConstant.Session_Status_INDEX]);
            }


            if (data.length >= IridiumConstant.MOMSN_INDEX + IridiumConstant.MOMSN_LENGTH) {
                header.momsn = BitOperator.parseIntFromBytes(data, IridiumConstant.MOMSN_INDEX, IridiumConstant.MOMSN_LENGTH);
            }


            if (data.length >= IridiumConstant.MOTMSN_INDEX + IridiumConstant.MTMSN_LENGTH) {
                header.mtmsn = BitOperator.parseIntFromBytes(data, IridiumConstant.MOTMSN_INDEX, IridiumConstant.MTMSN_LENGTH);
            }


            if (data.length >= IridiumConstant.TIME_OF_SESSION_INDEX + IridiumConstant.TIME_OF_SESSION_LENGTH) {
                header.timeOfSession = BitOperator.bytes2Long(BitOperator.getByteRange(data, IridiumConstant.TIME_OF_SESSION_INDEX, IridiumConstant.TIME_OF_SESSION_LENGTH));
            }
        } catch (Exception e) {
            log.error("parseHeader error: {}", e.getMessage(), e);
        }
        return header;
    }

    /**
     * 解析内容数据
     *
     * @param data
     * @return
     */
    public static ContentData parseContentData(byte[] data, String consumeSwitchSignal) {
        if (data == null || data.length < 1) {
            return null;
        }
        ContentData contentData = ContentDataParser.parse(data);
        ContentDataParser.parseDoorStatus(contentData, data, consumeSwitchSignal);
        return contentData;
    }

}


