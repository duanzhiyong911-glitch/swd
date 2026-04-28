package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.common.event.PunchEvent;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.PunchMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.UploadMsg;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/9/20
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class UploadMsgDecoder extends ByteToMessageDecoder {
    @Autowired
    private TerminalService terminalService;
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[数据上行透传],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        if(MachineTypeEnum.G612A.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.S18L.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.S18LX.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.S18LZ.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.S18LQ.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.S18LP.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.CD71.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V6.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V7.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V7PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V6PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V8.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                || MachineTypeEnum.V8PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
        ){
            // 按协议中消息头的消息体长度获取消息体内容
            ByteBuf msgBody = PacketUtil.getMsgBody(in);
            if (PackageConstant.RFID_PUNCH_SUB_SIGNALING == msgBody.readByte()){
                byte length = msgBody.readByte();
                ByteBuf byteBuf = msgBody.readBytes(length);
                ByteBuf rfidByteBuf = byteBuf.readBytes(8);
                String rfid = rfidByteBuf.readCharSequence(rfidByteBuf.readableBytes(), StandardCharsets.US_ASCII).toString();
                //跳过0d 0a RFID内容结束符,是否定位
                byteBuf.skipBytes(2);
                // 是否定位
                byte isPoint = byteBuf.readByte();
                Boolean isPointed = false;
                if(isPoint == 'A'){
                    isPointed = Boolean.TRUE;
                }
                if (Boolean.TRUE.equals(isPointed)) {
                    PunchMsg punchMsg = null;
                    try {
                        String dateTime  = BCD8421Operater.byteArrayToBcdHexString(ByteBufUtil.getBytes(byteBuf.readBytes(6)));
                        punchMsg = new PunchMsg();
                        punchMsg.setImei(imei);
                        // 设备打卡
                        punchMsg.setPunchMethod(1);
                        // 正常打卡
                        punchMsg.setPunchStatus(1);
                        // 打卡
                        punchMsg.setPunchType(1);
                        punchMsg.setCardNumber(rfid);
                        punchMsg.setReusePos(!isPointed);
                        long longTime = DateTimeUtil.bcdStringToDateTime(dateTime).getTime();
                        longTime = DateTimeUtil.fixGpsTimeReset(longTime);
                        dateTime = DateTimeUtil.getUTCTime(longTime);
                        punchMsg.setPunchTime(dateTime);
                        if (MachineTypeEnum.V8.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                                || MachineTypeEnum.V8PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())) {
                            byte[] latByteArr = new byte[4];
                            byteBuf.readBytes(latByteArr);
                            double latitude = parseLonLatV8(latByteArr);
                            punchMsg.setLat(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));

                            byte[] lonByteArr = new byte[4];
                            byteBuf.readBytes(lonByteArr);
                            double longitude = parseLonLatV8(lonByteArr);
                            punchMsg.setLon(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
                        } else {
                            // 纬度
                            byte[] latByteArr = new byte[4];
                            byteBuf.readBytes(latByteArr);
                            String lat = HexStringUtils.toHexString(latByteArr);
                            int signBit = Integer.valueOf(lat.substring(0, 1));

                            double latitude = parseLonLat(lat, null, latByteArr);
                            punchMsg.setLat(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
                            //经度
                            byte[] lonByteArr = new byte[4];
                            byteBuf.readBytes(lonByteArr);
                            String lon = HexStringUtils.toHexString(lonByteArr);
                            double longitude = parseLonLat(lon, signBit, lonByteArr);
                            punchMsg.setLon(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
                        }
                        ctx.fireUserEventTriggered(new PunchEvent(punchMsg));
                    } catch (Exception e) {
                        log.error("imei={} RFID打卡信息解析异常={}", imei, e);
                    }
                    log.info("imei={} RFID打卡信息={}", imei, punchMsg);
                }
            } else {
                String msg = msgBody.toString(StandardCharsets.US_ASCII);
                CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
                cmdReplyMsg.setImei(imei);
                cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
                cmdReplyMsg.setControlRspData(msg);
                // 触发指令回复事件
                ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
            }
        }
        out.add(UploadMsg.DEFAULT);
        in.skipBytes(in.readableBytes());
    }

    /**
     * V8/V8PRO 经纬度解析：
     * 4 字节共 8 个十六进制字符：第 1 个十六进制字符（最高4位）为符号位，其余 28 位为数值。
     * getBitRange 从右往左计数：bit 0 是最低位（LSB），bit 31 是最高位（MSB）
     * 例如：
     *   06C2DE04 -> 符号位 0，为正；数值 6C2DE04
     *   16C2DE04 -> 符号位 1，为负；数值同上，结果取负
     */
    private double parseLonLatV8(byte[] lonLatByteArr) {
        if (lonLatByteArr == null || lonLatByteArr.length != 4) {
            return 0D;
        }
        // 提取最高4位作为符号位
        int signBit = BitOperator.getBitRange(lonLatByteArr, 28, 31);
        // 提取剩余28位作为数值部分
        long lonLat = BitOperator.getBitRange(lonLatByteArr, 0, 27) & 0x0FFFFFFFL;
        double lonLatDouble = lonLat / 1000000.0D;
        if (signBit == 1) {
            return -lonLatDouble;
        }
        return lonLatDouble;
    }

    private double parseLonLat(String lonlat,Integer signBit,byte[] lonLatByteArr) {
        boolean lonFlag = false;
        if (Objects.isNull(signBit)){
            signBit = Integer.valueOf(lonlat.substring(0, 1));
        } else {
            int lonSignBit = Integer.valueOf(lonlat.substring(0, 1));
            signBit = lonSignBit - signBit;
            lonFlag = true;
        }
        String lonLatStr = lonlat.substring(1);
        int lonLat = Integer.parseInt(lonLatStr);
        if (lonFlag){
            lonLat = Integer.parseInt(signBit + lonLatStr);
        }
        double lonLatDouble = lonLat/100000.0;

        boolean positiveOrNot = signBit(lonLatByteArr[0]);
        if (positiveOrNot) {
            return lonLatDouble;
        }else {
            return -(lonLatDouble);
        }
    }

    /**
     * 判断字节的符号位是否为正
     * @param b 要检查的字节
     * @return 如果符号位为正则返回true，否则返回false
     */
    public static boolean signBit(byte b) {
        // 如果最高位（即符号位）为1，则为负数
        return (b & 0x80) == 0;
    }
}
