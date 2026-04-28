package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.util.DateTimeUtil;

import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/17
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class LBSMsgDecoder extends MessageToMessageDecoder<String> {
    private static final int LBS_START_INDEX = 18;
    private static final int LBS_LENGTH = 17;
    private static final int LBS_END_INDEX = LBS_START_INDEX + LBS_LENGTH;

    private static final String LBS_SPLIT = ",";

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (Objects.isNull(imei)) {
            throw new NoSuchElementException("can not found attributeKey of " + SessionCheckHandler.IMEI_ATTR_KEY);
        }
        log.info(">>>>>>>[位置信息],imei={},orgin={}",imei, msg);

        String lbsString = StringUtil.getSubStringOrThrow(msg,LBS_START_INDEX, LBS_END_INDEX, PackageConstant.DECODE_EXCEPTION);
        String[] split = lbsString.split(LBS_SPLIT);
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setMnc(Integer.parseInt(split[0]));
        lbsInfo.setMcc(Integer.parseInt(split[1]));
        lbsInfo.setLac(Integer.parseInt(split[2]));
        lbsInfo.setCellId(Integer.parseInt(split[3]));
        Position position = new Position();
        position.setImei(imei);
        long now = LocalDateTime.now().toInstant(PacketShare.UTC8).toEpochMilli();
        position.setLongTime(now);
        position.setPointDt(DateTimeUtil.getUTCTime(now));
        position.setPointType(LocationEumDef.POINT_TYPE_CELL);
        position.setLbsInfo(lbsInfo);
        position.setIsPointed(Boolean.TRUE);

        out.add(position);
    }
}
