package com.swd.ljdw.multimedia.util;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FtpConfig;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.constant.VideoFormatConstant;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoFormatDto;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.service.feign.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * ftp工具类
 */
@Component
public class FtpUtil extends FtpConfig {

    private static RemoteRemoteControlService remoteControlService;
    
    @Autowired
    public FtpUtil remoteControlService(RemoteRemoteControlService remoteControlService, CarService carService) {
        FtpUtil.remoteControlService = remoteControlService;
        return this;
    }
    
    /**
     * 创建ftp目录
     *
     * @param imei
     * @param time
     * @return
     */
    public static String createDir(String imei, String time) {
        String path = storeUrl.substring(storeUrl.indexOf("/", 1)) + time.substring(0, 10) + "/" + imei + "/";
        LogUtil.info("imei = {}, 调用接口创建目录");
        Map<String, String> param = new HashMap<>();
        param.put("path", path);
        return HttpClientUtils.doHttpPost(JSONUtil.toJsonStr(param), baseUrl + createDirUrl, "");
    }
    
    /**
     * 调用流媒体接口格式转换
     * @param videoStorage
     * @return
     */
    public static String fsToMp4(VideoStorage videoStorage, String imei) {
        // https://video.gpsnow.net:1443/vod/test/qichen/2024-07-01/863078343252394/CH1-20240701172932-20240701173031/
        String downloadUrl = videoStorage.getDownloadUrl();
        // /vod/test/qichen/2024-07-01/863078343252394/CH1-20240701172932-20240701173031/
        String basePath = downloadUrl.replaceFirst(baseUrl, "");
        // /test/qichen/2024-07-01/863078343252394/CH1-20240701172932-20240701173031/
        String substring = basePath.substring(basePath.indexOf("/", 1));
        VideoFormatDto videoFormatDto = VideoFormatDto.builder()
                .id(videoStorage.getId())
                .path(substring)
                .stream_id(imei)
                .channel_id(videoStorage.getChannelNumber())
                .start_time(DateTimeUtil.removeMillisecond(videoStorage.getStartTime()))
                .end_time(DateTimeUtil.removeMillisecond(videoStorage.getEndTime()))
                .input_format(VideoFormatConstant.VIDEO_FORMAT_TS)
                .output_format(VideoFormatConstant.VIDEO_FORMAT_MP4)
                .webhook_host(webHookHost)
                .webhook_port(webHookPort)
                // .webhook_url(webHookUrl)
                .build();
        // 调用流媒体接口格式转换
        String jsonStr = JSONUtil.toJsonStr(videoFormatDto);
        LogUtil.info("imei = {}, 发出视频转换请求, 请求内容: {}", imei, jsonStr);
        return HttpClientUtils.doHttpPost(jsonStr, baseUrl + formatUrl, "");
    }
    
    /**
     * 合并视频
     * @param videoStorage
     * @param imei
     * @return
     */
    public static String mergeVideo(VideoStorage videoStorage, String imei) {
        String downloadUrl = videoStorage.getDownloadUrl();
        String basePath = downloadUrl.replaceFirst(baseUrl, "");
        String substring = basePath.substring(basePath.indexOf("/", 1));
        VideoFormatDto videoFormatDto = VideoFormatDto.builder()
                .id(videoStorage.getId())
                .path(substring)
                .stream_id(imei)
                .channel_id(videoStorage.getChannelNumber())
                .start_time(DateTimeUtil.removeMillisecond(videoStorage.getStartTime()))
                .end_time(DateTimeUtil.removeMillisecond(videoStorage.getEndTime()))
                .webhook_host(webHookHost)
                .webhook_port(webHookPort)
                // .webhook_url(webHookUrl)
                .build();
        // 调用流媒体接口格式转换
        String jsonStr = JSONUtil.toJsonStr(videoFormatDto);
        LogUtil.info("imei = {}, 发出视频合并请求, 请求内容: {}", imei, jsonStr);
        return HttpClientUtils.doHttpPost(jsonStr, baseUrl + mergeVideoUrl, "");
    }

    /**
     * 调用流媒体接口删除视频
     * @param imei
     * @param url
     * @return
     */
    public static boolean deleteVideo(String imei, String url) {
        try {
            String basePath = url.replaceFirst(baseUrl, "");
            String path = basePath.substring(basePath.indexOf("/", 1));
            LogUtil.info("imei = {}, 调用接口删除视频", imei);
            if (!path.endsWith("/")) {
                path = path.substring(0, path.lastIndexOf("/") + 1);
            }
            String response = doFtpPost(imei, path, baseUrl + deleteUrl);
            JSONObject res = JSONUtil.parseObj(response);
            // 如果回复成功则删除文件
            return res.get("code").equals(0);
        } catch (Exception e) {
            LogUtil.error("deleteVideo error:{}", e);
            return false;
        }
    }

    private static String doFtpPost(String imei, String url, String postUrl) {
        Map<String, String> param = new HashMap<>();
        param.put("stream_id", imei);
        param.put("filename", url);
        String jsonStr = JSONUtil.toJsonStr(param);
        LogUtil.info("imei = {}, 调用接口删除视频,参数为: {}", imei, jsonStr);
        return HttpClientUtils.doHttpPost(jsonStr, postUrl, "");
    }

    public static void uploadControl(TokenUser user, String serNo, Long carId, Integer channelNumber, String startTime, String endTime
            , VideoResourceList vr, String condition) {
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setControlType(6);
        remoteControl.setCarId(carId);
        remoteControl.setLang(user.getLang());
        remoteControl.setParamName(PackageConstant.FTP_UPLOAD_REQUEST);
        // 视频则是："VIDEO,逻辑通道号,报警标志,音视频资源类型,码流类型,任务执行条件"
        StringJoiner paramValue = new StringJoiner(",");
        // 类型标志
        paramValue.add("VIDEO");
        // 逻辑通道号
        paramValue.add(channelNumber.toString());
        // 报警标志 16位16进制，共64bits
        paramValue.add("0000000000000000");
        // 音视频资源类型 0：音视频，1：音频，2：视频，3：视频或音视频
        paramValue.add(vr.getResourceType().toString());
        // 码流类型 0：主码流或子码流，1：主码流，2：子码流
        paramValue.add(vr.getStreamType().toString());
        // 任务执行条件
        paramValue.add(condition);
        remoteControl.setParamValue(paramValue.toString());
        remoteControl.setStartTime(DateTimeUtil.StringToDateTime(startTime));
        remoteControl.setEndTime(DateTimeUtil.StringToDateTime(endTime));
        // 存储类型 0：主存储器或灾备存储器，1：主存储器，2：灾备存储器
        remoteControl.setMemorizerType(new Short(vr.getMemorizerType().toString()));
        
        // 构件Feign参数
        RemoteRemoteControlReqDto controlReqDto = BeanUtil.copyToEntity(remoteControl, RemoteRemoteControlReqDto.class);
        controlReqDto.setFkId(user.getUserId());
        controlReqDto.setFkIdType(user.getUserType());
        controlReqDto.setSerNO(serNo);
        
        remoteControlService.control(controlReqDto);
    }


    /**
     * 取消视频上传
     *
     * @param user
     * @param vs
     */
    public static boolean cancelVideo(TokenUser user, VideoStorage vs) {
        if (vs.getDownFlowId() == null) {
            return false;
        }

        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setControlType(6);
        remoteControl.setCarId(vs.getDeviceId());
        remoteControl.setLang(user.getLang());
        remoteControl.setParamName(PackageConstant.FTP_CANCEL_REQUEST);
        remoteControl.setParamValue("downFlowId:" + vs.getDownFlowId());
        
        // 构件Feign参数
        RemoteRemoteControlReqDto controlReqDto = BeanUtil.copyToEntity(remoteControl, RemoteRemoteControlReqDto.class);
        controlReqDto.setFkId(user.getUserId());
        controlReqDto.setFkIdType(user.getUserType());

        RemoteControlVo control = remoteControlService.control(controlReqDto).getData();
        return control.getOnline();
    }
    
    /**
     * 调用流媒体获取文件大小
     * @param imei
     * @param url
     * @return
     */
    public static Long getVideoFileSize(String imei, String url) {
        try {
            String basePath = url.replaceFirst(baseUrl, "");
            String path = basePath.substring(basePath.indexOf("/", 1));
            LogUtil.info("imei = {}, 调用接口查询文件大小", imei);
            String response = doFtpPost(imei, path, baseUrl + fileSizeUrl);
            JSONObject res = JSONUtil.parseObj(response);
            // 如果回复成功则返回文件大小，单位byte
            if (res.get("code").equals(0)) {
                Integer fileSize = (Integer) res.get("fileSize");
                return fileSize.longValue();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 批量删除ftp视频
     * @return
     */
    public static String deleteBatch(List<String> pathList) {
        List<String> pathBases = pathList.stream().map(path -> {
            // 从头到最后一个/之间的内容
            return path.substring(0, path.lastIndexOf("/") + 1);
        }).collect(Collectors.toList());
        LogUtil.info("批量删除ftp视频: {}", pathBases);
        return HttpClientUtils.doHttpPost(JSONUtil.toJsonStr(pathBases), baseUrl + deleteBatchUrl, "");
    }

    public void testControl() {
        RemoteRemoteControlReqDto remoteControl = new RemoteRemoteControlReqDto();
        remoteControl.setControlType(6);
        remoteControl.setCarId(10118L);
        remoteControl.setLang("cn");
        remoteControl.setParamName(PackageConstant.FTP_UPLOAD_REQUEST);
        // 视频则是："VIDEO,逻辑通道号,报警标志,音视频资源类型,码流类型,任务执行条件"
        StringJoiner paramValue = new StringJoiner(",");
        // 类型标志
        paramValue.add("VIDEO");
        // 逻辑通道号
        paramValue.add("1");
        // 报警标志 16位16进制，共64bits
        paramValue.add("0000000000000000");
        // 音视频资源类型 0：音视频，1：音频，2：视频，3：视频或音视频
        paramValue.add("0");
        // 码流类型 0：主码流或子码流，1：主码流，2：子码流
        paramValue.add("0");
        // 任务执行条件
        paramValue.add(PackageConstant.TASK_EXEC_CONDITION_ALL_DEFAULT);
        remoteControl.setParamValue(paramValue.toString());
        String startTime = "2024-06-27 14:28:15";
        String endTime = "2024-06-27 14:32:00";
        remoteControl.setStartTime(DateTimeUtil.StringToDateTime(startTime));
        remoteControl.setEndTime(DateTimeUtil.StringToDateTime(endTime));
        remoteControl.setMemorizerType(new Short("0"));
        remoteControl.setFkId(1L);
        remoteControl.setFkIdType(0);
        remoteControlService.control(remoteControl);
    }

    public void testCancel() {
        RemoteRemoteControlReqDto remoteControl = new RemoteRemoteControlReqDto();
        remoteControl.setControlType(6);
        remoteControl.setCarId(10118L);
        remoteControl.setLang("cn");
        remoteControl.setParamName(PackageConstant.FTP_CANCEL_REQUEST);
        remoteControl.setParamValue("downFlowId:52");
        remoteControl.setFkId(1L);
        remoteControl.setFkIdType(0);
        remoteControlService.control(remoteControl);
    }
}
