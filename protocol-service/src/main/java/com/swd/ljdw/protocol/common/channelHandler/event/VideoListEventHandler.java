package com.swd.ljdw.protocol.common.channelHandler.event;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.event.VideoListEvent;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.VideoList;
import com.swd.ljdw.protocol.pojo.VideoResourceList;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.JTVideoListInfo;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VideoOrderAck;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class VideoListEventHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private MQProducer mQProducerService;
    @Autowired
    private RedisService redisService;

    @Autowired
    private SessionManageService sessionManageService;

    public static final Integer LOGIC_ID_INDEX = 0;
    public static final Integer LOGIC_ID_LENGTH = 1;
    public static final Integer BEGIN_TIME_INDEX = LOGIC_ID_INDEX + LOGIC_ID_LENGTH;
    public static final Integer BEGIN_TIME_LENGTH = 6;
    public static final Integer END_TIME_INDEX = BEGIN_TIME_INDEX + BEGIN_TIME_LENGTH;
    public static final Integer END_TIME_LENGTH = 6;
    public static final Integer ALARM_SIGNS_INDEX = END_TIME_INDEX + END_TIME_LENGTH;
    public static final Integer ALARM_SIGNS_LENGTH = 8;
    public static final Integer RESOURCE_TYPE_INDEX = ALARM_SIGNS_INDEX + ALARM_SIGNS_LENGTH;
    public static final Integer RESOURCE_TYPE_LENGTH = 1;
    public static final Integer STEAM_TYPE_INDEX = RESOURCE_TYPE_INDEX + RESOURCE_TYPE_LENGTH;
    public static final Integer STEAM_TYPE_LENGTH = 1;
    public static final Integer MEMORIZER_TYPE_INDEX = STEAM_TYPE_INDEX + STEAM_TYPE_LENGTH;
    public static final Integer MEMORIZER_TYPE_LENGTH = 1;
    public static final Integer FILE_SIZE_INDEX = MEMORIZER_TYPE_INDEX + MEMORIZER_TYPE_LENGTH;
    public static final Integer FILE_SIZE_LENGTH = 4;

    public static final Integer RESOURCE_LIST_SIZE = 28;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof VideoListEvent) {
            record(ctx, ((VideoListEvent) evt).getVideoList());
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void record(ChannelHandlerContext ctx, VideoList videoList) {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        //Session session = sessionManageService.getSessionByIMEI(imei);
        Integer serialNum = videoList.getSerialNum();
        VideoList videoListCache = CacheData.videoListCache.get(imei);
        if (serialNum == 1) {
            if (videoListCache != null) {
                log.warn("imei=[{}],音视频资源列表首包，删除顺序异常内容[{}]", imei, HexStringUtils.splitHexString(videoListCache.getDataContent()));
                CacheData.videoListCache.remove(imei);
            }
            videoListCache = videoList;
            CacheData.videoListCache.put(imei, videoListCache);
        } else {
            if (serialNum <= videoListCache.getSerialNum()) {
                log.warn("imei=[{}],音视频资源列表数据包序号=[{}],数据包顺序异常[{}]大于[{}]", imei, serialNum, videoListCache.getSerialNum(), serialNum);
            }
            videoListCache.setSerialNum(serialNum);
            videoListCache.setDataContent(BitOperator.concatAll(videoListCache.getDataContent(), videoList.getDataContent()));
        }
        byte[] dataContent = videoListCache.getDataContent();
        //将字节码转为字段
        if (videoList.getSerialNum().equals(videoList.getTotalPackage())) {
            ArrayList<VideoResourceList> videoResourceLists = new ArrayList<>();
            for (int i = 0; i < dataContent.length; i += RESOURCE_LIST_SIZE) {
                VideoResourceList videoResourceList = new VideoResourceList();
                //逻辑通道号
                byte logicId = dataContent[i + LOGIC_ID_INDEX];
                videoResourceList.setLogicChannelId(BitOperator.oneByteToInteger(logicId));
                //开始时间
                byte[] beginTime = BitOperator.getByteRange(dataContent, i + BEGIN_TIME_INDEX, BEGIN_TIME_LENGTH);
                videoResourceList.setBeginTime(DateTimeUtil.getTimeByByte(beginTime));
                //结束时间
                byte[] endTime = BitOperator.getByteRange(dataContent, i + END_TIME_INDEX, END_TIME_LENGTH);
                videoResourceList.setEndTime(DateTimeUtil.getTimeByByte(endTime));
                //报警标志
                videoResourceList.setAlarmSigns(BitOperator.getByteRange(dataContent, i + ALARM_SIGNS_INDEX, ALARM_SIGNS_LENGTH));
                //音视频资源类型
                byte resourceType = dataContent[i + RESOURCE_TYPE_INDEX];
                videoResourceList.setResourceType(BitOperator.oneByteToInteger(resourceType));
                //码流类型
                byte steamType = dataContent[i + STEAM_TYPE_INDEX];
                videoResourceList.setStreamType(BitOperator.oneByteToInteger(steamType));
                //存储器类型
                byte memorizer = dataContent[i + MEMORIZER_TYPE_INDEX];
                videoResourceList.setMemorizerType(BitOperator.oneByteToInteger(memorizer));
                //文件大小
                byte[] fileSize = BitOperator.getByteRange(dataContent, i + FILE_SIZE_INDEX, FILE_SIZE_LENGTH);
                videoResourceList.setFileSize(BitOperator.byteToInteger(fileSize));
                videoResourceLists.add(videoResourceList);
            }
            videoListCache.setVideoResourceLists(videoResourceLists);
            //保存到redis
            //videoListCache.setSerialNo(session.getCtx().channel().attr(PackageConstant.SERIAL_NO_ATTR_KEY).get());
            String serNO = redisService.get(RedisConstant.SER_NO + imei);
            videoListCache.setSerialNo(serNO);
            videoListCache.setImei(imei);
            videoListCache.setDataContent(null);
            String key = RedisConstant.GATEWAY_VIDEO_LIST + videoListCache.getSerialNo();
            log.info("VideoListEventHandler key:{}, videoListCache:{}", key, JSONObject.toJSONString(videoListCache));
            redisService.add(key, JSONObject.toJSONString(videoListCache), RedisConstant.GATEWAY_PICTURE_TIMEOUT);

            //设置RTVS录像列表应答
            setRTVSReidsInfo(videoListCache,imei);
            CacheData.videoListCache.remove(imei);
        }
    }

    private void setRTVSReidsInfo(VideoList videoListCache,String imei) {
        //对接RTVS的录像列表应答
        VideoOrderAck videoOrderAck = new VideoOrderAck();
        JTVideoListInfo jtVideoListInfo = new JTVideoListInfo();
        jtVideoListInfo.setFileList(videoListCache.getVideoResourceLists());
        jtVideoListInfo.setSerialNumber(videoListCache.getMachineSerialNo());
        jtVideoListInfo.setFileCount(videoListCache.getResourceTotal());
        videoOrderAck.setStatus(1);
        videoOrderAck.setVideoList(jtVideoListInfo);
        String rtvsKey = RedisConstant.RTVS_VIDEO_LIST + imei + videoListCache.getMachineSerialNo();
        String rtvsKeySerNo = RedisConstant.RTVS_VIDEO_LIST + imei;
        redisService.add(rtvsKeySerNo,  videoListCache.getMachineSerialNo().toString(),RedisConstant.GATEWAY_PICTURE_TIMEOUT);
        redisService.add(rtvsKey, JSON.toJSONString(videoOrderAck),RedisConstant.GATEWAY_PICTURE_TIMEOUT);

    }
}
