package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class MultiLocationMsgDecoder extends ByteToMessageDecoder {
    private static final int COUNT_INDEX = 0;
    private static final int COUNT_LENGTH = 2;
    private static final int TYPE_INDEX = COUNT_INDEX + COUNT_LENGTH;
    private static final int TYPE_LENGTH = 1;
    private static final int SUB_PAK_START_INDEX = TYPE_INDEX + TYPE_LENGTH;
    private static final int SUB_PAK_LENGTH_LENGTH = 2;

    @Autowired
    private TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[位置信息批量汇报],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        Terminal terminal = terminalService.getTypeByImei(imei);
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        //消息体属性
        int msgProperties = in.getUnsignedShort(PackageConstant.MSG_PROPERTIES_INDEX);
        //是否有分包
        int subcontractFlag = BitOperator.getBitAt(msgProperties, PackageConstant.SUBCONTRACT_FLAG_INDEX);
        int totalPackage = -1;
        int packageSerialNum = -2;
        List<Position> positionList = new ArrayList<>();
        if (subcontractFlag == PackageConstant.SUBCONTRACTED) {
            //有分包逻辑
            totalPackage = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX);
            packageSerialNum = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX + PackageConstant.MSG_CHUNK_COUNT_LENGTH);
            List<byte[]> byteList = CacheData.multiLocationCache.get(imei);
            if (packageSerialNum == 1) {
                CacheData.multimediaCache.remove(imei);
                ArrayList<byte[]> byteListTmp = new ArrayList<>(totalPackage);
                byte[] bytes = ByteBufUtil.getBytes(msgBody);
                byteListTmp.add(bytes);
                CacheData.multiLocationCache.put(imei, byteListTmp);
            } else {
                byteList.add(packageSerialNum - 1, ByteBufUtil.getBytes(msgBody));
                CacheData.multiLocationCache.put(imei, byteList);
            }
        }
        byte[] locationBytes;
        if (totalPackage == packageSerialNum || subcontractFlag != PackageConstant.SUBCONTRACTED) {
            if (totalPackage == packageSerialNum) {
                locationBytes = BitOperator.concatAll(CacheData.multiLocationCache.get(imei));
            } else {
                locationBytes = ByteBufUtil.getBytes(msgBody);
            }
            int count = BitOperator.byteToInteger(BitOperator.getByteRange(locationBytes, COUNT_INDEX, COUNT_LENGTH));
            positionList = new ArrayList<>(count);
            int subPakIndex = SUB_PAK_START_INDEX;
            for (int i = 0; i < count; i++) {
                try{
                    int subPakLength = BitOperator.byteToInteger(BitOperator.getByteRange(locationBytes, subPakIndex, SUB_PAK_LENGTH_LENGTH));
                    byte[] subPakByteArr = BitOperator.getByteRange(locationBytes, subPakIndex + SUB_PAK_LENGTH_LENGTH, subPakLength);
                    Position position = PositionParser.parseMsgBody(ctx, Unpooled.copiedBuffer(subPakByteArr), terminal);
                    PositionParser.postHandle(position, terminal);
                    positionList.add(position);
                    subPakIndex += SUB_PAK_LENGTH_LENGTH + subPakLength;
                }catch (Exception e){
                    log.warn("imei={},位置解析错误,Exception:{}", imei, e.getMessage());
                }
            }
        }
        out.add(positionList);
        in.skipBytes(in.readableBytes());
    }
}
