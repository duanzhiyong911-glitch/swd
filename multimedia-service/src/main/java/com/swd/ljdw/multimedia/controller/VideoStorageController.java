package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.db.PageResult;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.multimedia.RemoteVideoUploadService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.general.RemoteVideoFormatCallBackDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.VideoUploadResultTranslation;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.constant.RemoteControlConstant;
import com.swd.ljdw.multimedia.convertor.VideoFormatCallBackConvertor;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageListReq;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageVO;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.VersionService;
import com.swd.ljdw.multimedia.service.VideoStorageService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description VideoStorageController
 * @Author wangyi
 * @Date 2024-11-02
 */
@Slf4j
@RestController
@Api(tags = "视频云存储接口")
@RequestMapping(RemoteVideoUploadService.PATH)
public class VideoStorageController extends AbstractController implements RemoteVideoUploadService {
    
    @Autowired
    private VideoStorageService videoStorageService;
    @Autowired
    private CarService carService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteEmployeeService employeeService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private VersionService versionService;
    
    @ApiOperation("新增上传任务接口")
    @PostMapping("/createTask")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "deviceId", value = "设备id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间（yyyy-MM-dd HH:mm:ss）", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间（yyyy-MM-dd HH:mm:ss）", required = true, dataType = "String"),
            @ApiImplicitParam(name = "channelNumber", value = "通道号", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "serNo", value = "设备视频序列号", required = true, dataType = "String"),
            @ApiImplicitParam(name = "uploadCloud", value = "是否上传云端", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "timeZoneSecond", value = "时区", required = false, dataType = "Integer")
    })
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_VIDEO_REPLAY, columnKey = "deviceId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Void> createTask(Long deviceId, String startTime, String endTime, Integer channelNumber, String serNo
            , Integer uploadCloud, Integer timeZoneSecond) {
        LogUtil.info("新增上传任务接口参数: deviceId = {}, startTime = {}, endTime = {}, channelNumber = {}, serNo = {}, uploadCloud = {}",
                deviceId, startTime, endTime, channelNumber, serNo, uploadCloud);
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        // 校验传参
        Assert.notNull(deviceId, DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(channelNumber, DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(serNo, DetailedErrorType.PARAM_IS_NULL, lang);
        
        // 时间间隔不超过10分钟
        int diffSecond = DateTimeUtil.getTime(startTime, endTime);
        if (diffSecond < 0 || diffSecond > 600) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR, lang);
        }
        // 验证开始时间和结束时间是否合理
        if (DateTimeUtil.compare_date(endTime, startTime)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR, lang);
        }
        // 验证车辆操作权限
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            deviceId = user.getUserId();
        } else {
            Assert.notNull(deviceId, DetailedErrorType.PARAM_IS_NULL, lang);
        }
        authService.checkDeviceAuth(user, deviceId);
        
        uploadCloud = uploadCloud == null ? 1 : uploadCloud;
        // 获取设备上传的视频列表
        VideoList videoList = JSONObject.parseObject(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNo),
                VideoList.class);
        if (ObjectUtil.isEmpty(videoList) || CollUtil.isEmpty(videoList.getVideoResourceLists())) {
            throw new BaseException(ErrorTranslateCode.VIDEO_NOT_EXISTS, null);
        }
        LogUtil.info("获取设备上传的视频列表: {}", JSONObject.toJSONString(videoList));
        // 将任务保存在数据库中，发出上传指令给设备，并且调用流媒体，将视频保存在流媒体，并且约定好流媒体的地址
        videoStorageService.createTask(user, deviceId, startTime, endTime, channelNumber, uploadCloud, videoList,
                serNo, timeZoneSecond);
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("流媒体服务回调接口")
    @PutMapping("/liveStream/callback")
    @Override
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "任务id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "deviceid", value = "设备id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "channelNumber", value = "通道号", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "视频开始时间", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "视频结束时间", required = true, dataType = "String"),
            @ApiImplicitParam(name = "downloadUrl", value = "文件下载地址", required = true, dataType = "String"),
            @ApiImplicitParam(name = "formatResult", value = "格式转换结果：0, 失败；1, 成功", required = true, dataType = "String"),
            @ApiImplicitParam(name = "fileSize", value = "文件大小, 单位byte", required = true, dataType = "Long")
    })
    public JsonResult<Void> callback(@RequestBody RemoteVideoFormatCallBackDto videoFormatCallBackDto) {
        LogUtil.info("流媒体回调参数: {}", videoFormatCallBackDto);
        Assert.notNull(videoFormatCallBackDto.getId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(videoFormatCallBackDto.getDownloadUrl(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(videoFormatCallBackDto.getFileSize(), DetailedErrorType.PARAM_IS_NULL);
        videoStorageService.callback(VideoFormatCallBackConvertor.INSTANCE.remote2dto(videoFormatCallBackDto));
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("查询下载任务列表")
    @GetMapping("/list")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "operateEntId", value = "查询用户id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "searchValue", value = "设备名称/imei", required = false, dataType = "String"),
            @ApiImplicitParam(name = "startTime", value = "开始时间（yyyy-MM-dd HH:mm:ss）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间（yyyy-MM-dd HH:mm:ss）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "downloadStatus", value = "0 上传中/1 已取消/ 2 上传失败/3 上传成功", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "subFlag", value = "是否包含下级", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNo", value = "页码", required = false, defaultValue = "1", dataType = "Integer"),
            @ApiImplicitParam(name = "rowCount", value = "行数", required = false, defaultValue = "10", dataType = "Integer")
    })
    public JsonResult<List<VideoStorageVO>> list(VideoStorageListReq req) {
        LogUtil.info("查询下载任务列表入参: {}", req);
        TokenUser user = getTokenUser();
        req.setOperateEntId(req.getOperateEntId() == null ? user.getEntId() : req.getOperateEntId());
        
        // 版本校验
        if (!carFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_VIDEO_REPLAY, req.getOperateEntId(), req.getSubFlag(), null).getData()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        req.setVersionIds(versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_VIDEO_REPLAY));
        
        String searchValue = req.getSearchValue();
        List<Long> carIds = new ArrayList<>();
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            carIds.add(user.getUserId());
            req.setFkIdType(FkIdType.DEVICE);
        }
        // 根据搜索条件查询车辆
        if (StringUtil.isNotBlank(searchValue)) {
            List<CarDto> car = carService.queryByMachineNameOrImei(searchValue);
            if (car.isEmpty() && carIds.isEmpty()) {
                return JsonResponseUtil.succ(new PageResult<>(), 0);
            }
            carIds = car.stream()
                    .map(CarDto::getCarId)
                    .collect(Collectors.toList());
        }

        if (carIds.isEmpty() && !StringUtil.isBlank(req.getSearchValue())) {
            return JsonResponseUtil.succ(new PageResult<>(), 0);
        }
        
        req.setCarIds(carIds);
        if (req.getPageIndex() == null) {
            req.setPageIndex(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(10);
        }
        return videoStorageService.getByMutiParam(user, req);
    }
    
    @ApiOperation("上传任务删除")
    @PutMapping("/removeTask")
    @ApiImplicitParam(name = "id", value = "视频存储记录id", required = true, dataType = "String")
    public JsonResult<Void> removeTask(String id) {
        TokenUser user = getTokenUser();
        LogUtil.info("删除上传任务入参: {}, 操作人: {}, 操作人类型: {}", id, user.getUserId(), user.getUserType());
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        // 校验用户权限
        VideoStorage vs = videoStorageService.getById(id);
        if (vs == null || vs.getDeleted() == 1) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS, user.getLang());
        }
        authService.checkDeviceAuth(user, vs.getDeviceId());
        // 逻辑删除数据库，并调用流媒体物理删除视频文件
        videoStorageService.removeTask(user, vs);
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("上传任务取消")
    @PutMapping("/cancel")
    @ApiImplicitParam(name = "id", value = "视频存储记录id", required = true, dataType = "String")
    public JsonResult<Void> cancel(String id) {
        TokenUser user = getTokenUser();
        LogUtil.info("取消上传任务入参: {}, 操作人: {}, 操作人类型: {}", id, user.getUserId(), user.getUserType());
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        // 校验用户权限
        VideoStorage vs = videoStorageService.getById(id);
        if (vs == null || vs.getDeleted() == 1) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS, user.getLang());
        }
        authService.checkDeviceAuth(user, vs.getDeviceId());
        videoStorageService.cancelTask(user, vs);
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("获取原始列表")
    @GetMapping("/getOriginalList")
    public JsonResult<List<VideoResourceList>> getOriginalList(String serNO, Integer timeZoneSecond) {
        TokenUser user = getTokenUser();
        if (UserUtils.isExperienceAccount(user.getRoleId())) {
            throw new BaseException(DetailedErrorType.VIDEO_LIST_ISNULL, user.getLang());
        }

        Assert.notNull(serNO, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        timeZoneSecond = timeZoneSecond == null ? 28800 : timeZoneSecond;
        // 获取原始视频列表
        VideoList videoList = videoStorageService.getOriginalList(serNO);
        if (videoList == null || CollUtil.isEmpty(videoList.getVideoResourceLists())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS, user.getLang());
        }
        String imei = videoList.getImei();
        CarDto car = carService.getByImei(imei);
        List<VideoResourceList> videoResourceLists = videoList.getVideoResourceLists();
        // V6需要做时区转换
        if (car.getMachineType() == MachineTypeID.V6 && timeZoneSecond != 28800) {
            VideoListUtil.exchangeTimeZone(videoResourceLists, timeZoneSecond);
        }
        return JsonResponseUtil.succ(videoResourceLists);
    }
    
    @ApiOperation("获取下载地址")
    @GetMapping("/getDownloadUrl")
    public JsonResult<String> getDownloadUrl(String id) {
        TokenUser user = getTokenUser();
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL, user.getLang());
        return JsonResponseUtil.succ(videoStorageService.getDownloadUrl(user, id));
    }
    
    @Override
    public JsonResult<Void>  updateVideoUploadState(String imei, String serNo, Integer controlRet, Integer downFlowId) {
        if (downFlowId == null || serNo == null) {
            return JsonResponseUtil.succ();
        }
        // 通过downFlowId获取命令
        String orderControl = redisService.get(RedisConstant.OrderControl + imei + "." + downFlowId);
        LogUtil.info("IMEI = {}, 获得通用应答的指令: {}", imei, orderControl);
        if (orderControl == null) {
            return JsonResponseUtil.succ();
        }
        VideoStorage videoStorage = new VideoStorage();
        if (PackageConstant.FTP_UPLOAD_REQUEST.equals(orderControl)) {
            // 如果是上传任务
            LogUtil.info("IMEI = {}, 上传指令通用应答: {}", imei, controlRet);
            LambdaQueryWrapper<VideoStorage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(VideoStorage::getSerNo, serNo);
            videoStorage = videoStorageService.getOne(wrapper);
            if (videoStorage == null) {
                return JsonResponseUtil.succ();
            }
            videoStorage.setDownFlowId(downFlowId);
            if (controlRet == RemoteControlConstant.REMOTE_CONTROL_SEND_FAIL) {
                // 指令下发失败
                videoStorage.setDownloadStatus(2);
                videoStorage.setMessage(VideoUploadResultTranslation.INSTRUCTION_DELIVERY_FAILURE.getMsg());
            } else if (controlRet != RemoteControlConstant.REMOTE_CONTROL_SEND_SUCC && controlRet != RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC) {
                // 指令下发成功，但终端解析失败
                videoStorage.setDownloadStatus(2);
                videoStorage.setMessage(VideoUploadResultTranslation.TERMINAL_DOES_NOT_SUPPORT_OR_REPLY_FAILED.getMsg());
            }
        } else if (PackageConstant.FTP_CANCEL_REQUEST.equals(orderControl)) {
            // 如果是取消任务，则从缓存获取上传指令流水
            LogUtil.info("IMEI = {}, 取消上传指令通用应答: {}", imei, controlRet);
            String uploadSerNo = redisService.get(RedisConstant.Order_Video + imei + "." + downFlowId);
            if (StringUtil.isBlank(uploadSerNo)) {
                return JsonResponseUtil.succ();
            }
            LambdaQueryWrapper<VideoStorage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(VideoStorage::getSerNo, uploadSerNo);
            videoStorage = videoStorageService.getOne(wrapper);
            if (videoStorage == null) {
                return JsonResponseUtil.succ();
            }
            if (videoStorage.getDownloadStatus() != 0) {
                return JsonResponseUtil.succ();
            }
            if (controlRet == RemoteControlConstant.REMOTE_CONTROL_SEND_FAIL) {
                // 指令下发失败
                videoStorage.setDownloadStatus(2);
                videoStorage.setMessage(VideoUploadResultTranslation.INSTRUCTION_DELIVERY_FAILURE.getMsg());
            } else if (controlRet != RemoteControlConstant.REMOTE_CONTROL_SEND_SUCC && controlRet != RemoteControlConstant.REMOTE_CONTROL_TER_RESP_SUCC) {
                // 指令下发成功，但终端解析失败
                videoStorage.setDownloadStatus(2);
                videoStorage.setMessage(VideoUploadResultTranslation.TERMINAL_DOES_NOT_SUPPORT_OR_REPLY_FAILED.getMsg());
            } else {
                // 指令下发成功，终端解析成功
                videoStorage.setDownloadStatus(1);
                videoStorage.setMessage(VideoUploadResultTranslation.USER_MANUALLY_CANCELED.getMsg());
            }
            videoStorage.setDownFlowId(-1);
            FtpUtil.deleteVideo(imei, videoStorage.getDownloadUrl());
        } else {
            return JsonResponseUtil.succ();
        }
        LogUtil.info("IMEI = {}, 更新上传指令状态: {}", imei, videoStorage);
        videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
        videoStorageService.updateById(videoStorage);
        return JsonResponseUtil.succ();
    }
}
