package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.VideoList;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
public class VideoListParser {
    private static final int MACHINE_SERIAL_ID_INDEX = 0;
    private static final int MACHINE_SERIAL_ID_LENGTH = 2;
    private static final int RESOURCE_TOTAL_INDEX = MACHINE_SERIAL_ID_INDEX + MACHINE_SERIAL_ID_LENGTH;
    private static final int RESOURCE_TOTAL_LENGTH = 4;
    private static final int RESOURCE_DATA_LIST_INDEX = RESOURCE_TOTAL_INDEX + RESOURCE_TOTAL_LENGTH;

    public static VideoList parse(ChannelHandlerContext ctx, ByteBuf in) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        VideoList videoList = parseMsgBody(ctx, msgBody, in);
        return videoList;
    }

    public static VideoList parseMsgBody(ChannelHandlerContext ctx, ByteBuf msgBody, ByteBuf in) {
        VideoList videoList = new VideoList();
        //消息体属性
        int msgProperties = in.getUnsignedShort(PackageConstant.MSG_PROPERTIES_INDEX);
        //是否有分包
        int subcontractFlag = BitOperator.getBitAt(msgProperties, PackageConstant.SUBCONTRACT_FLAG_INDEX);
        //消息体长度
        int msgBodyLength = BitOperator.getBitRange(msgProperties, 0, PackageConstant.MSG_LENGTH_LENGTH - 1);
        if (subcontractFlag != PackageConstant.SUBCONTRACTED) {
            log.info("没有分包");
            //默认设为1
            videoList.setTotalPackage(1);
            videoList.setSerialNum(1);
            buildMultimedia(ctx, msgBody, videoList, msgBodyLength);
            return videoList;
        }
        int totalPackage = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX);
        int packageSerialNum = in.getUnsignedShort(PackageConstant.MSG_PACKET_ENCAPSULATION_INDEX + PackageConstant.MSG_CHUNK_COUNT_LENGTH);
        videoList.setTotalPackage(totalPackage);
        videoList.setSerialNum(packageSerialNum);
        //总数或包序号=1时
        if (totalPackage == 1 || packageSerialNum == 1) {
            log.info("首包，或包总数=1,数据包数量：" + totalPackage);
            buildMultimedia(ctx, msgBody, videoList, msgBodyLength);
            return videoList;
        }
        //log.info("非首包");
        //数据包(从首位开始)
        byte[] multimediaData = ByteBufUtil.getBytes(msgBody, MACHINE_SERIAL_ID_INDEX, msgBodyLength);
        videoList.setDataContent(multimediaData);
        return videoList;
    }

    private static void buildMultimedia(ChannelHandlerContext ctx, ByteBuf msgBody, VideoList videoList, int msgBodyLength) {
        //log.info("msgBody:"+ HexStringUtils.splitHexString(msgBody));
        //流水号
        byte[] machineSerialNo = ByteBufUtil.getBytes(msgBody, MACHINE_SERIAL_ID_INDEX, MACHINE_SERIAL_ID_LENGTH);
        videoList.setMachineSerialNo(BitOperator.byteToInteger(machineSerialNo));
        //log.info("machineSerialNo:"+ videoList.getMachineSerialNo());
        //音视频资源总数
        byte[] resourceTotal = ByteBufUtil.getBytes(msgBody, RESOURCE_TOTAL_INDEX, RESOURCE_TOTAL_LENGTH);
        videoList.setResourceTotal(BitOperator.byteToInteger(resourceTotal));
        //音视频资源列表
        byte[] resourceDateList = ByteBufUtil.getBytes(msgBody, RESOURCE_DATA_LIST_INDEX, msgBodyLength-RESOURCE_DATA_LIST_INDEX);
        //log.info("resourceDateList:"+HexStringUtils.splitHexString(resourceDateList));
        videoList.setDataContent(resourceDateList);
    }
}
