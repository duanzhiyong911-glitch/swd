package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.util.URLUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FunctionConfig;
import com.swd.ljdw.multimedia.config.SnowFlakeComponent;
import com.swd.ljdw.multimedia.convertor.VoiceDownloadTaskConvertor;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.VoiceDownloadTask;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceDownloadTaskReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.VoiceDownloadTaskResDto;
import com.swd.ljdw.multimedia.mapper.core.VoiceDownloadTaskDao;
import com.swd.ljdw.multimedia.rocketmq.MQProducer;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.VoiceDownloadTaskService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Service
@Slf4j
public class VoiceDownloadTaskServiceImpl implements VoiceDownloadTaskService {
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private FunctionConfig zipOssFunctionConfig;
    @Autowired
    private VoiceDownloadTaskDao voiceDownloadTaskDao;
    @Autowired
    private CarService carService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private AuthService authService;

    /** 任务记录30天过期，录音文件通过OSS生命周期配置31天过期，避免出现任务没下载文件的问题 */
    private static final int VALID_DAYS = 30;

    @Override
    public void processTask(VoiceDownloadTask voiceDownloadTask) {
        try {
            doProcessTask(voiceDownloadTask);
        } catch (Exception ex) {
            log.error("录音任务执行异常,任务id: " + voiceDownloadTask.getId(), ex);
            // 执行失败
            voiceDownloadTask.setTaskStatus(3);
        }
        voiceDownloadTask.setUpdateTime(LocalDateTime.now(ZoneOffset.UTC));
        voiceDownloadTaskDao.update(VoiceDownloadTaskConvertor.INSTANCE.toPo(voiceDownloadTask));
    }

    private void doProcessTask(VoiceDownloadTask voiceDownloadTask) {
        CarDto carDtoByCarId = carService.getCarDtoByCarId(voiceDownloadTask.getCarId());
        String imei = carDtoByCarId.getImei();
        List<String> sourceFileList = getSourceFileList(voiceDownloadTask, imei);

        if (CollectionUtils.isEmpty(sourceFileList)) {
            log.warn("录音任务不存在录音文件,标识为失败,任务id{}", voiceDownloadTask.getId());
            // 执行失败
            voiceDownloadTask.setTaskStatus(3);
        } else {
            String destObjectName = getDestObjectName(voiceDownloadTask);
            destObjectName = AliFunctionUtil.zipOss(sourceFileList, destObjectName, zipOssFunctionConfig);
            // 已完成
            voiceDownloadTask.setTaskStatus(2);
            voiceDownloadTask.setOssObjectName(destObjectName);
        }
    }

    private static String getDestObjectName(VoiceDownloadTask voiceDownloadTask) {
        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();
        return new StringJoiner(AliFunctionUtil.SLASH)
                .add(AliFunctionUtil.VOICE_ZIP_DIR)
                .add(date)
                .add(hour)
                // 添加任务id层级，避免任务名称冲突
                .add(Objects.toString(voiceDownloadTask.getId()))
                .add(voiceDownloadTask.getTaskName() + AliFunctionUtil.ZIP_FILE_EXT)
                .toString();
    }

    @NotNull
    private List<String> getSourceFileList(VoiceDownloadTask voiceDownloadTask, String imei) {
        List<Voice> generalVoiceUrlList = voiceService.getGeneralVoiceUrl(imei, voiceDownloadTask.getVoiceStartTime(), voiceDownloadTask.getVoiceEndTime());
        return generalVoiceUrlList.stream()
                .map(VoiceDownloadTaskServiceImpl::getObjectName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Nullable
    private static String getObjectName(Voice voice) {
        String url = voice.getUrl();
        String ossUrl = voice.getOssUrl();
        if (StringUtil.isNotBlank(url)) {
            return StringUtils.trimLeadingCharacter(URLUtil.getPath(url), AliFunctionUtil.SLASH_CHAR);
        } else if (StringUtil.isNotBlank(ossUrl)) {
            return ossUrl;
        } else {
            return null;
        }
    }

    @Override
    public List<VoiceDownloadTaskResDto> getTaskList(Long carId, Long taskId) {
        List<VoiceDownloadTask> voiceDownloadTaskList = VoiceDownloadTaskConvertor.INSTANCE.fromPoList(voiceDownloadTaskDao.getList(carId, taskId));
        return voiceDownloadTaskList.stream()
                .map(VoiceDownloadTaskServiceImpl::getVoiceDownloadTaskVo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private static VoiceDownloadTaskResDto getVoiceDownloadTaskVo(VoiceDownloadTask voiceDownloadTask) {
        VoiceDownloadTaskResDto voiceDownloadTaskVo = BeanUtil.copyToEntity(voiceDownloadTask, VoiceDownloadTaskResDto.class);
        if (Objects.isNull(voiceDownloadTaskVo)) {
            return null;
        }
        if (StringUtil.isNotBlank(voiceDownloadTask.getOssObjectName())) {
            voiceDownloadTaskVo.setUrl(AliOSSUtil.getUrl(voiceDownloadTask.getOssObjectName()));
        }

        LocalDateTime updateTime = voiceDownloadTaskVo.getUpdateTime();
        LocalDate invalidDate = updateTime.plusDays(VALID_DAYS).toLocalDate();
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        voiceDownloadTaskVo.setRemainingDays(Period.between(now, invalidDate).getDays());
        return voiceDownloadTaskVo;
    }

    @Override
    public VoiceDownloadTaskResDto addTask(VoiceDownloadTaskReqDto voiceDownloadTaskDTO) {
        VoiceDownloadTask voiceDownloadTask = getVoiceDownloadTask(voiceDownloadTaskDTO);

        mqProducer.sendVoiceDownloadTask(JSON.toJSONString(voiceDownloadTask));

        voiceDownloadTaskDao.insert(VoiceDownloadTaskConvertor.INSTANCE.toPo(voiceDownloadTask));
        return getVoiceDownloadTaskVo(voiceDownloadTask);
    }

    @NotNull
    private static VoiceDownloadTask getVoiceDownloadTask(VoiceDownloadTaskReqDto voiceDownloadTaskDTO) {
        VoiceDownloadTask voiceDownloadTask = BeanUtil.copyToEntity(voiceDownloadTaskDTO, VoiceDownloadTask.class);
        voiceDownloadTask.setId(SnowFlakeComponent.getInstance().nextId());
        voiceDownloadTask.setTaskStatus(1);
        LocalDateTime nowUTC = LocalDateTime.now(ZoneOffset.UTC);
        voiceDownloadTask.setCreateTime(nowUTC);
        voiceDownloadTask.setUpdateTime(nowUTC);
        return voiceDownloadTask;
    }

    @Override
    public VoiceDownloadTaskResDto getTask(Long taskId) {
        return getVoiceDownloadTaskVo(VoiceDownloadTaskConvertor.INSTANCE.formPo(voiceDownloadTaskDao.getById(taskId)));
    }

    @Override
    public void deleteTask(TokenUser user, Long taskId) {
        VoiceDownloadTask voiceDownloadTask = VoiceDownloadTaskConvertor.INSTANCE.formPo(voiceDownloadTaskDao.getById(taskId));
        if (Objects.isNull(voiceDownloadTask)) {
            return;
        }

        // 判断用户是否有操作的权限
        authService.checkDeviceAuth(user, voiceDownloadTask.getCarId());

        voiceDownloadTaskDao.deleteById(taskId);

        String ossObjectName = voiceDownloadTask.getOssObjectName();
        if (StringUtil.isNotBlank(ossObjectName)) {
            AliOSSUtil.deleteFile(ossObjectName);
        }
    }
}
