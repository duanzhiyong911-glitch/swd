package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.VideoUploadResultTranslation;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.config.FtpConfig;
import com.swd.ljdw.multimedia.constant.VideoFormatConstant;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoFormatCallBackDto;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageListReq;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageVO;
import com.swd.ljdw.multimedia.mapper.core.VideoStorageMapper;
import com.swd.ljdw.multimedia.rocketmq.MQProducer;
import com.swd.ljdw.multimedia.service.LanguageTransService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.VideoStorageService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.videoUploadStrategy.VideoUploadStrategy;
import com.swd.ljdw.multimedia.service.videoUploadStrategy.VideoUploadStrategyFactory;
import com.swd.ljdw.multimedia.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VideoStorageServiceImpl extends ServiceImpl<VideoStorageMapper, VideoStorage> implements VideoStorageService {
    
    @Autowired
    private VideoUploadStrategyFactory videoUploadStrategyFactory;

    @Autowired
    private CarService carService;

    @Autowired
    private VideoStorageMapper videoStorageMapper;

    @Autowired
    private RemoteEmployeeService employeeService;


    @Autowired
    private RedisService redisService;

    @Autowired
    private MQProducer mqProducer;
    
    @Autowired
    private LanguageTransService languageTransService;
    
    @Autowired
    private RemoteEnterpriseService enterpriseService;

    private final List<Integer> unSupportedCancelType = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        // 初始化不支持取消的型号
        unSupportedCancelType.add(MachineTypeID.V5);
        unSupportedCancelType.add(MachineTypeID.V6);
        unSupportedCancelType.add(MachineTypeID.V6S);
    }

    /**
     * 新增上传任务
     *
     * @param videoList     redis中的视频列表
     * @param user          用户
     * @param deviceId      设备id
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param channelNumber 通道号
     * @param uploadCloud   是否上传云端
     */
    @Override
    public void createTask(TokenUser user, Long deviceId, String startTime, String endTime, Integer channelNumber, Integer uploadCloud, VideoList videoList, String videoListSerNo, Integer timeZoneSecond) {
        CarDto car = carService.getCarDtoByCarId(deviceId);
        String online = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + car.getImei(), RedisConstant.REDIS_TER_ONLINE);
        if (ObjectUtil.isEmpty(online) || !"1".equals(online)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        
        // 查询是否有历史记录，如果有则直接引用
        List<VideoStorage> videoStorageList = videoStorageMapper.getByParam(deviceId, channelNumber, startTime, endTime);
        if (CollUtil.isNotEmpty(videoStorageList)) {
            LogUtil.info("数据库已有记录,不用上传视频,直接复制");
            VideoStorage vsTemp = videoStorageList.get(0);
            this.saveCopy(user, vsTemp);
            return;
        }
        
        // 如果没有历史记录，则创建上传新的视频
        VideoStorage videoStorage;
        
        // V6需要转换客户时间为东八区时间
        timeZoneSecond = timeZoneSecond == null ? 28800 : timeZoneSecond;
        String userStartTime = startTime;
        String userEndTime = endTime;
        
        boolean needChangeTime = MachineTypeID.V6 == car.getMachineType() && timeZoneSecond != 28800;
        if (needChangeTime) {
            // 转换为UTC0时间
            startTime = DateTimeUtil.convertLocalTimeToUTC0(startTime, timeZoneSecond);
            // 转换为东八区时间
            startTime = DateTimeUtil.converUtC0ToLoaclTime(startTime, 28800);
            // 转换为UTC0时间
            endTime = DateTimeUtil.convertLocalTimeToUTC0(endTime, timeZoneSecond);
            // 转换为东八区时间
            endTime = DateTimeUtil.converUtC0ToLoaclTime(endTime, 28800);
        }
        
        String path = null;
        
        // 通过工厂创建上传策略
        VideoUploadStrategy videoUploadStrategy = videoUploadStrategyFactory.getVideoUploadStrategy(car.getMachineType());
        // 按策略校验时间
        VideoResourceList vr = videoUploadStrategy.checkTime(channelNumber, startTime, endTime, videoList);
        // 初步保存，并生成指令流水号
        videoStorage = this.saveVideoStorage(user, deviceId, channelNumber, startTime, endTime);
        if (uploadCloud == 1) {
            // 执行上传策略
            LogUtil.info("IMEI = {} 的设备开始执行上传策略", car.getImei());
            LogUtil.info("IMEI = {} 的设备上传视频的 channelNumber = {}, startTime = {}, endTime = {}", car.getImei(), channelNumber, startTime, endTime);
            path = videoUploadStrategy.uploadControl(user, car.getImei(), videoStorage, vr, videoListSerNo);
        } else {
            videoStorage.setDownloadStatus(1);
            videoStorage.setMessage(VideoUploadResultTranslation.USER_NOT_SELECT_UPLOAD_VIDEO.getMsg());
        }
        LogUtil.info("IMEI = {} 的设备上传视频信息已储存至数据库", car.getImei());
        if (StringUtil.isEmpty(path)) {
            return;
        }
        videoStorage.setDownloadUrl(path);
        videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
        if (needChangeTime) {
            videoStorage.setStartTime(userStartTime);
            videoStorage.setEndTime(userEndTime);
        }
        // 将任务保存在数据库中
        this.updateById(videoStorage);

        // 异步MQ执行，指令发出 n 秒钟后验证是否收到回复，如果没有则显示上传失败，默认为两倍视频时长
        LogUtil.info("IMEI = {} 的设备开始执行等待回复策略, 等待时长: {} 秒钟", car.getImei(), FtpConfig.getWaitMinutes());
        this.waitReply(videoStorage.getId(), videoStorage.getSerNo());
    }

    private void waitReply(String videoStorageId, String serNo) {
        try {
            // 发送延时队列，延时 n 秒后执行
            MqMsg mqMsg = new MqMsg();
            mqMsg.setMsgId(MqConstant.VIDEO_UPLOAD);
            mqMsg.setSerNo(serNo);
            mqMsg.setData(videoStorageId);
            mqProducer.sendDelayQueue(RocketMQConstant.TOPIC_VIDEO_UPLOAD, JSONUtil.toJsonStr(mqMsg), 30 * 60);
        } catch (Exception e) {
            LogUtil.error("视频上传延时队列发送失败,任务id={}, 错误:{}", videoStorageId, e);
        }
    }

    /**
     * 复制任务保存
     * @param user 用户
     * @param vs 参考任务数据
     */
    private void saveCopy(TokenUser user, VideoStorage vs) {
        VideoStorage videoStorage = BeanUtil.copyToEntity(vs, VideoStorage.class);
        videoStorage.setId(null);
        videoStorage.setCreateTime(DateTimeUtil.getUTCNowTime());
        videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
        videoStorage.setMessage("");
        videoStorage.setSerNo(UUID.randomUUID().toString());
        videoStorage.setDownFlowId(-1);
        videoStorage.setFkId(user.getUserId());
        videoStorage.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        videoStorage.setEntId(user.getEntId());
        
        this.save(videoStorage);
    }

    /**
     * 流媒体转换格式成功后回调方法
     *
     * @param videoFormatCallBackDto 回调参数
     */
    @Override
    public void callback(VideoFormatCallBackDto videoFormatCallBackDto) {
        VideoStorage videoStorage = videoStorageMapper.selectById(videoFormatCallBackDto.getId());
        if (videoStorage != null) {
            String formatResult = videoFormatCallBackDto.getFormatResult();
            videoStorage.setDownloadStatus("1".equals(formatResult) ? 3 : 2);
            videoStorage.setDownloadUrl(videoFormatCallBackDto.getDownloadUrl());
            CarDto car = carService.getByImei(videoFormatCallBackDto.getDeviceid());
            if (car.getMachineType() == MachineTypeID.V7) {
                videoStorage.setMessage("1".equals(formatResult) ? "" : VideoUploadResultTranslation.VIDEO_FORMAT_CONVERSION_FAILED.getMsg());
            } else {
                videoStorage.setMessage("1".equals(formatResult) ? "" : VideoUploadResultTranslation.VIDEO_MERGE_FAILED.getMsg());
            }
            videoStorage.setFileSize(videoFormatCallBackDto.getFileSize());
            videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
            videoStorage.setDownFlowId(-1);
            videoStorageMapper.updateById(videoStorage);
        }
    }

    /**
     * 根据请求参数查询列表
     * @param user
     * @param req
     * @return
     */
    @Override
    public JsonResult<List<VideoStorageVO>> getByMutiParam(TokenUser user, VideoStorageListReq req) {
        RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(req.getOperateEntId()).getData();
        if (enterprise == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        
        // 补充父级链
        req.setParentLink(enterprise.getParentLink());
        req.setUtcZero(DateTimeUtil.getUTCNowTime());
        Page<VideoStorage> queryPage = Page.of(req.getPageIndex(), req.getPageSize());
        IPage<VideoStorage> videoStorageIPage = videoStorageMapper.getByParamJoin(queryPage, req);
        
        List<VideoStorageVO> videoStorageVOs = BeanUtil.copyToList(videoStorageIPage.getRecords(), VideoStorageVO.class);
        if (!videoStorageVOs.isEmpty()) {
            List<Long> listUserIds = videoStorageVOs.stream().map(VideoStorageVO::getFkId).collect(Collectors.toList());
            List<Long> listCarIds = videoStorageVOs.stream().map(VideoStorageVO::getDeviceId).collect(Collectors.toList());
            Map<Long, String> userNameMap = employeeService.getAllEmployeeByIds(listUserIds).getData().stream().collect(Collectors.toMap(RemoteEmployeeBriefInfoDto::getEmployeeId, RemoteEmployeeBriefInfoDto::getNickName));
            Map<Long, String> carNameMap = carService.queryByCarIdBatch(listCarIds).stream().collect(Collectors.toMap(RemoteCarResDto::getCarId, RemoteCarResDto::getMachineName));
            videoStorageVOs.forEach(vs -> {
                String taskUserName;
                if (Objects.equals(vs.getFkIdType(), FkIdType.DEVICE)) {
                    taskUserName = carNameMap.get(vs.getDeviceId());
                } else {
                    taskUserName = userNameMap.get(vs.getFkId());
                }
                vs.setUserId(vs.getFkId());
                vs.setUserName(taskUserName);
                vs.setDeviceName(carNameMap.get(vs.getDeviceId()));
                String message = vs.getMessage();
                if (StringUtil.isNotBlank(message)) {
                    Integer code = VideoUploadResultTranslation.getTransCode(message);
                    vs.setMessage(code == null ? message : languageTransService.translate(TranslationTypeEnum.EXPORT, code, user.getLang()));
                }
                vs.setCreateTime(DateTimeUtil.removeMillisecond(vs.getCreateTime()));
                vs.setStartTime(DateTimeUtil.removeMillisecond(vs.getStartTime()));
                vs.setEndTime(DateTimeUtil.removeMillisecond(vs.getEndTime()));
            });
        }
        return JsonResponseUtil.succ(videoStorageVOs, Long.valueOf(videoStorageIPage.getTotal()).intValue());
    }
    
    private Map<String, Object> createGenericQueryParam(VideoStorageListReq req) {
        Map<String, Object> params = new HashMap<>();
        if (ObjectUtil.isNotEmpty(req.getEndTime())) {
            params.put("endTime", req.getEndTime());
        }
        if (ObjectUtil.isNotEmpty(req.getStartTime())) {
            params.put("startTime", req.getStartTime());
        }
        if (ObjectUtil.isNotEmpty(req.getDownloadStatus())) {
            params.put("downloadStatus", req.getDownloadStatus());
        }
        params.put("offset", (req.getPageIndex() - 1) * req.getPageSize());
        params.put("rowCount", req.getPageSize());
        return params;
    }
    
    @Override
    public void removeTask(TokenUser user, VideoStorage vs) {
        if (vs.getDownloadStatus() == 0) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        vs.setDeleted(1);
        vs.setMessage(VideoUploadResultTranslation.USER_MANUALLY_DELETED.getMsg());
        vs.setUpdateTime(DateTimeUtil.getUTCNowTime());
        vs.setDownFlowId(-1);
        CarDto car = carService.getCarDtoByCarId(vs.getDeviceId());
        LogUtil.info("IMEI = {} 的设备开始执行删除视频文件", car.getImei());

        // 如果状态为已取消或失败，可直接标记为删除
        if (vs.getDownloadStatus() != 3) {
            this.updateById(vs);
            return;
        }
        // 若状态为成功，则需判断是否有重复视频
        List<VideoStorage> multiVs = videoStorageMapper.getByParam(vs.getDeviceId(), vs.getChannelNumber(), vs.getStartTime(), vs.getEndTime());
        // 调用流媒体接口删除视频文件, 如果只有一个记录，则调用流媒体删除，删除失败则报错
        if (multiVs.size() == 1 && !FtpUtil.deleteVideo(car.getImei(), vs.getDownloadUrl())) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        this.updateById(vs);
    }

    /**
     * 取消任务
     *
     * @param user
     * @param vs
     */
    @Override
    public void cancelTask(TokenUser user, VideoStorage vs) {
        CarDto car = carService.getCarDtoByCarId(vs.getDeviceId());
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 校验设备是否支持取消任务
        if (unSupportedCancelType.contains(car.getMachineType())) {
            vs.setUpdateTime(DateTimeUtil.getUTCNowTime());
            vs.setDownloadStatus(1);
            vs.setDownFlowId(-1);
            vs.setMessage(VideoUploadResultTranslation.USER_MANUALLY_CANCELED.getMsg());
            this.updateById(vs);
            return;
            // throw new BaseException(DetailedErrorType.DEVICE_NOT_SUPPORT_CANCEL);
        }

        String online = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + car.getImei(), RedisConstant.REDIS_TER_ONLINE);
        if (ObjectUtil.isEmpty(online) || !"1".equals(online)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        if (vs.getDownloadStatus() != 0) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 发出取消指令
        try {
            // 一共尝试两次
            LogUtil.info("imei = {}, 取消指令下发第 1 次", car.getImei());
            FtpUtil.cancelVideo(user, vs);
            // 2秒后检查状态
            Thread.sleep(1000);
            VideoStorage vsNew = this.getById(vs.getId());
            if (vsNew.getDownloadStatus() == 1) {
                LogUtil.info("imei = {}, 取消指令下发成功", car.getImei());
                return;
            }
            // 异步重新下发指令
            this.cancelAgain(user, vs.getId(), car.getImei());
            
            LogUtil.debug("imei = {}, 第一次取消指令下发失败", car.getImei());
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        } catch (InterruptedException e) {
            LogUtil.debug("imei = {}, 取消指令失败", car.getImei(), e);
        }
    }
    
    /**
     * 异步取消
     *
     * @param user
     * @param id
     * @param imei
     */
    private void cancelAgain(TokenUser user, String id, String imei) {
        LogUtil.info("imei = {}, 取消指令下发第 2 次", imei);
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("user", user);
            map.put("id", id);
            map.put("imei", imei);
            // 发送延时队列，延时 n 秒后执行
            MqMsg mqMsg = new MqMsg();
            mqMsg.setMsgId(MqConstant.VIDEO_CANCEL_UPLOAD);
            mqMsg.setData(map);
            mqProducer.sendDelayQueue(RocketMQConstant.TOPIC_VIDEO_UPLOAD, JSONUtil.toJsonStr(mqMsg), 10);
        } catch (Exception e) {
            LogUtil.error("视频上传取消队列发送失败,任务id={}, 错误:{}", id, e);
        }
    }
    
    /**
     * 获取原始视频列表
     * @param serNO
     * @return
     */
    @Override
    public VideoList getOriginalList(String serNO) {
        VideoList videoListCache =
                JSONObject.parseObject(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNO), VideoList.class);
        
        // 将原始列表缓存
        if (videoListCache == null) {
            VideoList videoList = JSONObject.parseObject(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST + serNO), VideoList.class);
            if (videoList == null) {
                return null;
            }
            // 将时间列表倒序排列
            List<VideoResourceList> newVideoResourceList =
                    videoList.getVideoResourceLists().stream().sorted((o1, o2) -> o2.getBeginTime().compareTo(o1.getBeginTime())).collect(Collectors.toList());
            videoList.setVideoResourceLists(newVideoResourceList);
            redisService.add(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNO, JSONObject.toJSONString(videoList), 300);
            videoListCache = videoList;
        }
        
        String imei = videoListCache.getImei();
        CarDto car = carService.getByImei(imei);
        if (car == null) {
            return null;
        }
        // 根据设备类型选择列表策略
        VideoUploadStrategy videoUploadStrategy = videoUploadStrategyFactory.getVideoUploadStrategy(car.getMachineType());
        return videoUploadStrategy.mergeVideo(videoListCache);
    }


    /**
     * 获得下载地址
     *
     * @param user
     * @param id
     * @return
     */
    @Override
    public String getDownloadUrl(TokenUser user, String id) {
        VideoStorage videoStorage = this.getById(id);
        if (videoStorage == null || videoStorage.getDeleted() == 1) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String downloadUrl = videoStorage.getDownloadUrl();
        if (StringUtil.isBlank(downloadUrl) || videoStorage.getDownloadStatus() != 3) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        String basePath = downloadUrl.replaceFirst(FtpConfig.getBaseUrl(), "");
        int index = basePath.indexOf("/", 1);
        String substring = basePath.substring(index);
        return FtpConfig.getBaseUrl() + FtpConfig.getDownloadUrl() + substring;
    }
    
    @Override
    public List<Long> getExitCarIds(VideoStorageListReq req) {
        return videoStorageMapper.getExitCarIds(req);
    }
    
    private VideoStorage saveVideoStorage(TokenUser user, Long deviceId, Integer channelNumber, String startTime, String endTime) {
        /**生成流水号*/
        String serNO= StringUtil.getUUID();
        VideoStorage videoStorage = VideoStorage.builder()
                .channelNumber(channelNumber)
                .deviceId(deviceId)
                .startTime(startTime)
                .endTime(endTime)
                .durationTime(Integer.toUnsignedLong(DateTimeUtil.getSeconds(startTime, endTime)))
                .fileFormat(VideoFormatConstant.VIDEO_FORMAT_MP4)
                .downloadStatus(0)
                .entId(user.getEntId())
                .fkId(user.getUserId())
                .fkIdType(FkIdType.fromUserType(user.getUserType()))
                .serNo(serNO)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .deleted(0)
                .build();
        this.save(videoStorage);
        return videoStorage;
    }
}
