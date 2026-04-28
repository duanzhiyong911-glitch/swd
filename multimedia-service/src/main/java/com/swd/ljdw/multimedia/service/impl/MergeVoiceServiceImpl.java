package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.multimedia.config.FilePathConfig;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.po.VoiceCache;
import com.swd.ljdw.multimedia.entity.po.VoiceMergeLog;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.MergeVoiceFileInfoParams;
import com.swd.ljdw.multimedia.enums.TR11FileTypeEnum;
import com.swd.ljdw.multimedia.enums.TR11SessionPackInfoEnum;
import com.swd.ljdw.multimedia.service.MergeVoiceService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.VoiceMergeLogService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.mq.MQProducerService;
import com.swd.ljdw.multimedia.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import ws.schild.jave.info.MultimediaInfo;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
public class MergeVoiceServiceImpl implements MergeVoiceService {
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private MQProducerService mqProducerService;
    @Autowired
    private FilePathConfig filePathConfig;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired(required = false)
    @Qualifier("voiceRedisTemplate")
    private RedisTemplate<String, String> voiceRedisTemplate;
    @Autowired
    private VoiceMergeLogService voiceMergeLogService;
    @Autowired
    @Qualifier("voiceMergerLogExecutor")
    private ThreadPoolExecutor voiceMergerLogExecutor;

    private static final String MERGE_VOICE_LIST_SESSION_ID_PREFIX = "voice:merge:list:%s:sessionId:%s";
    private static final String MERGE_VOICE_CONFIG_PREFIX = "voice:merge:config:";
    private static final String MERGE_VOICE_SESSION_COLLECTION_PREFIX = "voice:merge:sessionCollection:%s";
    private static final String MERGE_VOICE_SESSION_INFO_PREFIX = "voice:merge:sessionInfo:%s:sessionId:%s";

    @Override
    public void insert(Voice voice) {
        String voiceId = ShardingIdHandlerUtil.genVoiceId(voice.getImei());
        voice.setVoiceId(voiceId);
        voiceService.insert(voice);
    }

    @Override
    public void gatewayVoiceInsert(Voice voice) {
        String key = RedisConstant.GATEWAY_VOICE + voice.getImei() + "." + voice.getVoiceId();
        Pair<Boolean, String> pair = redisService.getVoice(key);
        byte[] voiceContent = JSON.parseObject(pair.getValue(), byte[].class);
        Tr11VoiceAttachInfo voiceAttInfo = JSON.parseObject(voice.getVoiceExtObj(), Tr11VoiceAttachInfo.class);

        // 非空包结束包条件校验
        if (!TR11SessionPackInfoEnum.EMPTY_END_PACKAGE.getType().equals(voiceAttInfo.getSessionPackInfo())) {
            voice.setVoiceContent(voiceContent);
            voice.setOriFileName(voice.getVoiceId());
            if ((voiceContent == null || voiceContent.length == 0)) {
                log.warn("录音合并设备：{} 录音消息redis已过期,voiceId=[{}]", voice.getImei(), voice.getVoiceId());
                return;
            }
            // 校验格式
            Boolean validFormat = checkFileFormat(voice, voiceContent);
            if (!validFormat) {
                voice.setVoiceContent(new byte[0]);
                log.error("录音合并设备：{} ，录音格式非WAV、OGG格式，暂不支持录音合并！voiceInfo：{}", voice.getImei(), JSON.toJSONString(voice));
                return;
            }
        }

        //录音标识默认默认值
        voice.setVoiceIdentification(Objects.isNull(voice.getVoiceIdentification()) ? VoiceConstant.VOICE_IDENTIFICATION_DEFAULT : voice.getVoiceIdentification());
        //录音音质默认普通录音
        voice.setVoiceQuality(Objects.isNull(voice.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : voice.getVoiceQuality());
        mergeVoiceInsert(voice, false);
        redisService.delVoice(key, pair.getKey());
    }

    @Override
    public void mergeVoiceFileEventHandle(Voice voice) {
        Tr11VoiceAttachInfo tr11VoiceAttachInfo = JSONObject.parseObject(voice.getVoiceExtObj(), Tr11VoiceAttachInfo.class);
        if (Objects.isNull(tr11VoiceAttachInfo) || StringUtil.isEmpty(tr11VoiceAttachInfo.getSessionId())) {
            log.error("录音合并设备：{},录音合并事件数据异常！！合并事件录音信息：{}", voice.getImei(), JSONObject.toJSONString(voice));
            return;
        }
        String mergeVoiceSessionInfoKey = getMergeVoiceSessionInfoKey(voice.getImei(), tr11VoiceAttachInfo.getSessionId());
        String mergeVoiceSessionInfoStr = redisService.get(mergeVoiceSessionInfoKey);
        if (StringUtil.isEmpty(mergeVoiceSessionInfoStr)) {
            log.error("录音合并设备：{},录音合并事件录音附属信息不存在！！录音信息：{}", voice.getImei(), JSONObject.toJSONString(voice));
            return;
        }
        voice.setVoiceExtObj(mergeVoiceSessionInfoStr);
        mergeVoiceInsert(voice, true);
    }


    /**
     * 合并录音并保存
     *
     * @param voice
     */
    private void mergeVoiceInsert(Voice voice, Boolean isMergeEvent) {
        MergeVoiceFileInfoParams voiceInfoParams = getMergeVoiceInfo(voice, isMergeEvent, VoiceConstant.FLAC_SUFFIX);
        Tr11VoiceAttachInfo voiceAttachInfo = voiceInfoParams.getVoiceAttachInfo();
        String sessionId = voiceAttachInfo.getSessionId();
        log.info("录音合并设备：{},合并录音信息：{}", voiceInfoParams.getImei(), JSONObject.toJSONString(voiceInfoParams));

        if (!voiceInfoParams.getIsMergeEvent()) {
            // 保存wav录音文件且把录音文件保存路径保存在缓存
            saveVoiceFileAndCacheVoiceList(voiceInfoParams, voice);
        }
        // 既不是结束包，也不是合包事件则不触发合并转码动作
        if (!voiceInfoParams.getIsOverPackage() && !voiceInfoParams.getIsMergeEvent()
                && !TR11SessionPackInfoEnum.SINGLE_PACKAGE.getType().equals(voiceAttachInfo.getSessionPackInfo())) {
            log.info("录音合并设备：{},非结束包/非合并事件/非单次包，【end-未达到】录音合并条件，会话id：{}", voiceInfoParams.getImei(), sessionId);
            return;
        }

        List<String> mergeVoiceList = getMergeVoiceList(voiceInfoParams);
        // 录音文件副本 用于计算时长
        List<String> mergeVoiceListSrcCopy = new ArrayList<>(mergeVoiceList);

        String emptyEndPackage = "";
        // 如果是空包结束包，最后一个空包结束包不参与
        if (TR11SessionPackInfoEnum.EMPTY_END_PACKAGE.getType().equals(voiceAttachInfo.getSessionPackInfo())) {
            emptyEndPackage = mergeVoiceList.remove(mergeVoiceList.size() - 1);
            mergeVoiceListSrcCopy.remove(mergeVoiceListSrcCopy.size() - 1);
        }

        if (CollectionUtils.isEmpty(mergeVoiceList)) {
            log.info("录音合并设备：{} ，【end】录音列表为空！", voiceInfoParams.getImei());
            return;
        }
        // 合并wav文件，并且转将wav文件转flac
        String flacFilePath = mergeVoiceAndConvertFlac(voiceInfoParams, voice, mergeVoiceList);
        if (StringUtil.isEmpty(flacFilePath)) {
            return;
        }

        // 上传文件到oss,设置文件地址
        uploadVoiceOss(voiceInfoParams, voice, flacFilePath);

        //DB保存mp3文件链接
        if (StringUtil.isEmpty(voice.getUrl())) {
            log.error("录音合并设备：{}，上传录音到oss失败！voiceInfo：{}", voice.getImei(), voice.getVoiceId());
            return;
        }

        voice.setVoiceContent(new byte[0]);
        voice.setVoiceId(voiceInfoParams.getMergeVoiceUuid());
        // 入库
        saveVoiceDbAndCache(voice, voiceAttachInfo.getPlatformId());

        // 空包结束包文件添加到删除集合中
        if (!StringUtil.isEmpty(emptyEndPackage)) {
            mergeVoiceList.add(emptyEndPackage);
        }
        // 异步保存录音合并日志
        voiceMergerLogExecutor.execute(() -> {
            saveMergeVoiceLogInfo(mergeVoiceListSrcCopy, sessionId, voiceInfoParams);
        });
        // 删除已合并完成的文件
        String[] mergeVoiceFilePathArr = mergeVoiceList.stream()
                .toArray(String[]::new);
        deleteFiles(mergeVoiceFilePathArr, voice.getImei());
    }

    private void saveMergeVoiceLogInfo(List<String> mergeVoiceListSrcCopy, String sessionId, MergeVoiceFileInfoParams voiceInfoParams) {
        String imei = voiceInfoParams.getImei();
        Tr11VoiceAttachInfo voiceAttachInfo = voiceInfoParams.getVoiceAttachInfo();
        Long platformId = voiceAttachInfo.getPlatformId();
        // 保存录音合并日志
        List<VoiceMergeLog> mergeVoiceLogList = new ArrayList<>();
        mergeVoiceListSrcCopy.forEach(filePath -> {
            String voiceStartTime = getVoiceStartTime(filePath);
            VoiceMergeLog mergeVoiceLog = VoiceMergeLog.builder()
                    .voiceStartTime(voiceStartTime)
                    .sessionId(sessionId)
                    .requestId(String.valueOf(platformId))
                    .voiceId(voiceInfoParams.getMergeVoiceUuid())
                    .fileName(getFileName(filePath))
                    .createTime(DateTimeUtil.getUTCNowTime())
                    .build();
            mergeVoiceLogList.add(mergeVoiceLog);
        });
        boolean res = voiceMergeLogService.saveBatch(mergeVoiceLogList);
        if (res) {
            log.info("录音合并设备：{} 保存录音合并日志成功！", imei);
        } else {
            log.error("录音合并设备：{} 保存录音合并日志失败！", imei);
        }
    }

    /**
     * 入库
     *
     * @param voice
     */
    private void saveVoiceDbAndCache(Voice voice, Long platformId) {
        if (StringUtil.isNotEmpty(voice.getUrl())) {
            // 默认逻辑不删除
            voice.setDeleted(0);
            voice.setRequestId(String.valueOf(platformId));
            voiceService.insert(voice);
            // 保留热点数据到redis，处理C端录音轮询页面
            saveToRedis(voice);
            log.info("录音合并设备：{} ，录音包合并成功！voiceInfo：{}", voice.getImei(), JSON.toJSONString(voice));
        }
    }

    /**
     * 获取合并录音文件信息
     *
     * @return
     */
    private MergeVoiceFileInfoParams getMergeVoiceInfo(Voice voice, Boolean isMergeEvent, String outputFormat) {
        String imei = voice.getImei();
        boolean isOverPackage = false;
        Tr11VoiceAttachInfo voiceAttInfo = JSON.parseObject(voice.getVoiceExtObj(), Tr11VoiceAttachInfo.class);
        Integer fileType = voiceAttInfo.getFileType();
        String inputFormat = TR11FileTypeEnum.getFileFormat(fileType);

        // 非合并事件会组装文件名，用于保存录音文件;
        // 是合并事件没有带voiceStartTime，则需从合并录音列表中获取首包的voiceStartTime，所以此处不做初始化
        StringJoiner outputFileName = new StringJoiner("_");
        // 录音包时间
        String voiceStartTime = convertToDateFormat(voiceAttInfo.getVoiceStartTime());

        // 名称格式:IMEI_录音模式_日期年月日_时间时分秒_会话ID_y_of_x_结束符.ogg
        outputFileName.add(imei)
                .add("mode" + voiceAttInfo.getVoiceMode())
                .add(voiceStartTime)
                .add(voiceAttInfo.getSessionId())
                .add(voiceAttInfo.getSessionPackSeqNumber())
                .add("of")
                .add(voiceAttInfo.getSessionPackTotal());
        boolean overPackage = isOverPackage(voiceAttInfo.getSessionPackInfo());
        if (overPackage) {
            outputFileName.add("final");
            isOverPackage = true;
        }


        // 当前时间
        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();
        String inputDir = getVoiceInputDir(date, hour);
        String mergeVoiceUuid = ShardingIdHandlerUtil.genVoiceId(imei);
        return MergeVoiceFileInfoParams.builder()
                .imei(imei)
                .date(date)
                .hour(hour)
                .inputDir(inputDir)
                .inputFormat(inputFormat)
                .outputDir(inputDir)
                .outputFormat(outputFormat)
                .mergeVoiceListKey(getMergeVoiceSessionListKey(imei, voiceAttInfo.getSessionId()))
                .mergeVoiceUuid(mergeVoiceUuid)
                .isMergeEvent(isMergeEvent)
                .outputFileName(outputFileName.toString())
                .isOverPackage(isOverPackage)
                .voiceAttachInfo(voiceAttInfo)
                .build();
    }

    /**
     * 是否是结束包
     *
     * @param sessionPackInfo
     * @return
     */
    private boolean isOverPackage(Integer sessionPackInfo) {
        if (TR11SessionPackInfoEnum.END_THE_PACKAGE.getType().equals(sessionPackInfo) ||
                TR11SessionPackInfoEnum.EMPTY_END_PACKAGE.getType().equals(sessionPackInfo)) {
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private void saveToRedis(Voice voice) {
        VoiceCache voiceCache = new VoiceCache();
        BeanUtil.copyProperties(voice, voiceCache);
        RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
        String key = RedisConstant.VOICE_LIST + voiceCache.getImei();
        Long listSize = redisService.voiceListSize(key);
        // list长度只保留40
        if (listSize > 40) {
            RedisSerializer<String> keySerializer = (RedisSerializer<String>) template.getKeySerializer();
            RedisSerializer<String> valueSerializer = (RedisSerializer<String>) template.getValueSerializer();
            template.executePipelined((RedisCallback<?>) connection -> {
                byte[] serialize = keySerializer.serialize(key);
                connection.lTrim(serialize, 0, 38);
                connection.lPush(serialize, valueSerializer.serialize(JSON.toJSONString(voiceCache)));
                return null;
            });
        } else if (listSize == 0) {
            // list为空时，添加list的过期时间为1天
            RedisSerializer<String> keySerializer = (RedisSerializer<String>) template.getKeySerializer();
            RedisSerializer<String> valueSerializer = (RedisSerializer<String>) template.getValueSerializer();
            template.executePipelined((RedisCallback<?>) connection -> {
                byte[] serialize = keySerializer.serialize(key);
                connection.lPush(serialize, valueSerializer.serialize(JSON.toJSONString(voiceCache)));
                connection.expire(serialize, 86400);
                return null;
            });
        } else {
            redisService.leftPushVoice(key, JSON.toJSONString(voiceCache));
        }
    }

    /**
     * 检查录音文件是否是wav格式
     *
     * @param voice
     * @param voiceContent
     * @return
     */
    @Nullable
    private static Boolean checkFileFormat(Voice voice, byte[] voiceContent) {
        if (voiceContent == null || voiceContent.length <= 0) {
            log.warn("录音合并设备：{} -录音内容为空,", voice.getImei(), voice.getVoiceId());
            return false;
        }
        //处理WAV格式，帧头固定
        byte[] videoHeader = ByteUtil.getByteRange(voice.getVoiceContent(), 0, 4);
        String fileFormat = getFileFormat(videoHeader);
        if (StringUtil.isEmpty(fileFormat)) {
            return false;
        }
        //数据太少，非有效音频数据
        if (voiceContent.length <= VoiceConstant.WAV_MIN_LENGTH) {
            return false;
        }
        return true;
    }

    /**
     * 获取文件格式，非wav，ogg返回为null
     *
     * @param videoHeader
     * @return
     */
    private static String getFileFormat(byte[] videoHeader) {
        boolean isWav = new String(videoHeader).equals(new String(VoiceConstant.WAV_HEADER));
        if (isWav) {
            return VoiceConstant.WAV_SUFFIX;
        }
        boolean isOgg = new String(videoHeader).equals(new String(VoiceConstant.OGG_HEADER));
        if (isOgg) {
            return VoiceConstant.OGG_SUFFIX;
        }
        return null;
    }

    /**
     * 上传录音文件到oss
     *
     * @param voiceInfoParams
     * @param voice
     * @param flacFilePath
     * @return
     */
    private void uploadVoiceOss(MergeVoiceFileInfoParams voiceInfoParams, Voice voice, String flacFilePath) {
        String date = voiceInfoParams.getDate();
        String hour = voiceInfoParams.getHour();
        String outputFormat = voiceInfoParams.getOutputFormat();
        //保存到OSS文件服务系统
        StringJoiner objectName = new StringJoiner("/")
                .add(AliOSSUtil.MERGE_VOICE)
                .add(date)
                .add(hour)
                .add(voiceInfoParams.getMergeVoiceFileName() + "." + outputFormat);
        try {
            String url = AliOSSUtil.upload(flacFilePath, objectName.toString());
            String ossUrl = objectName.toString();
            voice.setUrl(url);
            voice.setOssUrl(ossUrl);
            log.info("录音合并设备：{} AliOSSUtil.putObject上传文件成功，voiceId:{},url:{}", voiceInfoParams.getImei(), voice.getVoiceId(), url);
        } catch (Exception e) {
            log.error("录音合并设备：{} AliOSSUtil.putObject上传文件出错,e={}", voiceInfoParams.getImei(), e.getMessage());
        }
    }

    /**
     * 保存录音文件且缓存文件路径，更新录音合并时间
     *
     * @param voiceInfoParams
     * @param voice
     */
    private void saveVoiceFileAndCacheVoiceList(MergeVoiceFileInfoParams voiceInfoParams, Voice voice) {

        String imei = voiceInfoParams.getImei();
        Tr11VoiceAttachInfo voiceAttachInfo = voiceInfoParams.getVoiceAttachInfo();
        String mergeVoiceListKey = getMergeVoiceSessionListKey(voice.getImei(), voiceInfoParams.getVoiceAttachInfo().getSessionId());
        String inputDir = voiceInfoParams.getInputDir();
        String inputFileName = voiceInfoParams.getOutputFileName() + "." + voiceInfoParams.getInputFormat();
        if (TR11SessionPackInfoEnum.EMPTY_END_PACKAGE.getType().equals(voiceInfoParams.getVoiceAttachInfo().getSessionPackInfo())) {
            File file = new File(inputDir + inputFileName);
            try {
                if (file.createNewFile()) {
                    log.info("录音合并设备：{} 0KB OGG 文件已生成:{} ", imei, file.getAbsolutePath());
                } else {
                    log.error("录音合并设备：{} 文件创建失败，可能文件已存在: {}", imei, file.getAbsolutePath());
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            FileUtil.byteToFile(voice.getVoiceContent(), inputDir, inputFileName);
        }

        Boolean isSave = redisService.executeBatchSaveVoiceInfo(mergeVoiceListKey, inputDir + inputFileName,
                getMergeVoiceSessionCollectionKey(imei),
                voiceAttachInfo.getSessionId(),
                getMergeVoiceSessionInfoKey(imei, voiceAttachInfo.getSessionId()),
                JSONObject.toJSONString(voiceAttachInfo));
        if (isSave) {
            log.info("录音合并设备：{} 录音文件缓存信息保存成功，文件名：{}, voiceInfo：{}", voiceInfoParams.getImei(), inputFileName, voice.getVoiceId());
        } else {
            log.error("录音合并设备：{} 录音文件缓存信息保存失败！！文件名：{}, voiceInfo：{}", voiceInfoParams.getImei(), inputFileName, voice.getVoiceId());
        }
    }

    private String getMergeVoiceSessionCollectionKey(String imei) {
        return String.format(MERGE_VOICE_SESSION_COLLECTION_PREFIX, imei);
    }

    private String getMergeVoiceSessionInfoKey(String imei, String sessionId) {
        return String.format(MERGE_VOICE_SESSION_INFO_PREFIX, imei, sessionId);
    }

    /**
     * 更新录音过期 合并时间
     *
     * @param voice
     */
    private void updateMergeVoiceEvenTime(Voice voice) {
        String imei = voice.getImei();
        long voiceTime = DateUtil.parse(voice.getRecTime()).getTime();
        long mergeTime = voiceTime + VoiceConstant.AUTO_MERGE_VOICE_TIME * 60 * 1000;
        //更新录音合并时间
        redisService.zadd(RedisConstant.VOICE_MERGE_ZSET, imei, mergeTime);
        log.info("录音合并设备：{} 【更新】合并触发时间，voiceTime：{}，mergeTime：{}", imei, voiceTime, mergeTime);
    }

    /**
     * 合并录音文件并转换文件格式
     *
     * @param voiceInfoParams
     * @param voice
     * @return
     */
    private String mergeVoiceAndConvertFlac(MergeVoiceFileInfoParams voiceInfoParams, Voice voice, List<String> mergeVoiceList) {
        if (mergeVoiceList == null) return null;


        // 如果只有一个文件，则不做录音合并处理，直接返回该文件
        File mergeFile = null;
        if (mergeVoiceList.size() == 1) {
            // 触发合并将当前MergeVoiceFileInfoParams对象录音开始时间改成第一个 使用第一个包的 开始录音时间
            setMergeVoiceInfo(voiceInfoParams, mergeVoiceList);
            mergeFile = new File(mergeVoiceList.get(0));
        }

        if (mergeVoiceList.size() > 1) {
            // 触发合并将当前MergeVoiceFileInfoParams对象录音开始时间改成第一个 使用第一个包的 开始录音时间
            setMergeVoiceInfo(voiceInfoParams, mergeVoiceList);
            // 合并录音文件，返回合并后的文件
            mergeFile = doMergeVoice(mergeVoiceList, voiceInfoParams);
            if (!Objects.isNull(mergeFile)) {
                // 放入列表中，转码后后面删除该列表内文件
                mergeVoiceList.add(mergeFile.getAbsolutePath());
            }
        }

        // 校验合并录音文件是否成功
        if (Objects.isNull(mergeFile)) {
            log.error("录音合并设备：{} ，录音包合并 {} 文件失败！", voice.getImei(), voiceInfoParams.getInputFormat());
            return null;
        }
        // 格式转换 wav 转 flac
        File flacFile = doAudioConvert(voiceInfoParams, mergeFile);
        if (Objects.isNull(flacFile)) {
            log.error("录音合并设备：{} ，录音包 {} -> flac 文件失败！", voice.getImei(), voiceInfoParams.getInputFormat());
            return null;
        }

        String absolutePath = flacFile.getAbsolutePath();
        // 音频时长
        MultimediaInfo info = JaveUtils.getInfo(absolutePath);
        if (Objects.nonNull(info) && info.getDuration() > 0) {
            voice.setDuration(info.getDuration());
        }
        log.info("录音合并设备：{} ，录音触发合并条件，录音包合并成功！", voice.getImei());
        return absolutePath;
    }

    @Nullable
    private List<String> getMergeVoiceList(MergeVoiceFileInfoParams voiceFileInfoParams) {
        String mergeVoiceListKey = voiceFileInfoParams.getMergeVoiceListKey();
        String mergeVoiceSessionCollectionKey = getMergeVoiceSessionCollectionKey(voiceFileInfoParams.getImei());
        String sessionId = voiceFileInfoParams.getVoiceAttachInfo().getSessionId();
        String mergeVoiceSessionInfoKey = getMergeVoiceSessionInfoKey(voiceFileInfoParams.getImei(), sessionId);
        log.info("录音合并设备：{},获取并删除录音文件列表，会话集合删除次会话id：{}", voiceFileInfoParams.getImei(), sessionId);
        return redisService.getAndRemoveAll(mergeVoiceListKey, mergeVoiceSessionCollectionKey, mergeVoiceSessionInfoKey, sessionId);
    }

    /**
     * 设置合并录音信息
     * 合并事件填充录音开始时间和文件后缀格式
     *
     * @param voice
     * @param mergeVoiceList
     */
    private void setMergeVoiceInfo(MergeVoiceFileInfoParams voice, List<String> mergeVoiceList) {
        String firstVoicePath = mergeVoiceList.get(0);
        String firstVoiceName = getFileName(firstVoicePath);
        String inputFormat = getFileExtension(firstVoiceName);
        String[] firstVoiceNameArr = firstVoiceName.split("_");

        int voiceCount = mergeVoiceList.size();

        // 合并录音文件名
        // 文件命名格式  867696067327632_mode3_year_date_sessionId_voiceCount
        StringJoiner mergeVoiceFileNameJoiner = new StringJoiner("_");
        mergeVoiceFileNameJoiner.add(firstVoiceNameArr[0])
                .add(firstVoiceNameArr[1])
                .add(firstVoiceNameArr[2])
                .add(firstVoiceNameArr[3])
                .add(firstVoiceNameArr[4])
                .add(voiceCount + "");
        // 合并事件需 填充录音开始时间和文件后缀格式
        voice.setMergeVoiceFileName(mergeVoiceFileNameJoiner.toString());
        voice.setInputFormat(inputFormat);
    }

    /**
     * wav格式文件转flac格式
     *
     * @param voiceInfoParams
     * @param mergeFile
     * @return
     */
    private static File doAudioConvert(MergeVoiceFileInfoParams voiceInfoParams, File mergeFile) {
        String inputDir = voiceInfoParams.getInputDir();
        String outputFormat = voiceInfoParams.getOutputFormat();
        String flacFileName = voiceInfoParams.getMergeVoiceFileName() + "." + outputFormat;
        File flacFile = new File(inputDir + flacFileName);
        boolean convertRes = JaveUtils.audioFormatConvert(mergeFile, flacFile, voiceInfoParams.getInputFormat(), voiceInfoParams.getOutputFormat());
        return Optional.ofNullable(convertRes)
                .filter(Boolean::booleanValue)
                .map(b -> flacFile)
                .orElse(null);
    }

    /**
     * 合并录音文件
     *
     * @param mergeVoiceList
     * @param voiceInfoParams
     * @return
     */
    private File doMergeVoice(List<String> mergeVoiceList, MergeVoiceFileInfoParams voiceInfoParams) {
        String inputFormat = voiceInfoParams.getInputFormat();
        String inputDir = voiceInfoParams.getInputDir();

        // 如果只有一个文件，则不做处理，直接返回这个文件
        if (mergeVoiceList.size() == 1) {
            return new File(mergeVoiceList.get(0));
        }

        // 合并文件名
        String mergeFileName = voiceInfoParams.getMergeVoiceFileName() + "." + inputFormat;
        File mergeFile = new File(inputDir + mergeFileName);
        if (!mergeFile.getParentFile().exists()) {
            mergeFile.getParentFile().mkdirs();
        }

        List<File> mergeVoiceFileList = mergeVoiceList.stream()
                .map(filePath -> new File(filePath))
                .collect(Collectors.toList());
        Boolean doMergeRes = false;
        if (inputFormat.equals(VoiceConstant.OGG_SUFFIX)) {
            String tempFilePath = inputDir + voiceInfoParams.getOutputFileName() + ".txt";
            doMergeRes = JaveUtils.mergeOggFiles(mergeVoiceFileList, mergeFile, tempFilePath);
        } else {
            doMergeRes = WavMergeUtil.mergeWav(mergeVoiceFileList, mergeFile);
        }

        return Optional.ofNullable(doMergeRes)
                .filter(Boolean::booleanValue)
                .map(b -> mergeFile)
                .orElse(null); // 否则返回空字符串
    }

    /**
     * 检查录音文件个数
     *
     * @param voiceInfoParams
     * @param voice
     * @return
     */
    private List<String> checkMergeVoiceCount(MergeVoiceFileInfoParams voiceInfoParams, Voice voice) {
        Long mergeVoiceConfigSize = getMergeVoiceConfigSize(voice);
        log.info("录音合并设备：{} ，合包配置大小：{}", voice.getImei(), mergeVoiceConfigSize);
        // 如果是合包事件，则取出所有包进行合并
        if (voiceInfoParams.getIsMergeEvent()) {
            Long allVoiceFileSize = redisService.listSize(voiceInfoParams.getMergeVoiceListKey());
            if (allVoiceFileSize < mergeVoiceConfigSize) {
                mergeVoiceConfigSize = allVoiceFileSize;
            }
        }
        // 元素个数如果足够就弹出指定个数元素，使用lua脚本保证原子性
        List<String> mergeVoiceList = redisService.popElementsIfEnough(voiceInfoParams.getMergeVoiceListKey(), mergeVoiceConfigSize);
        return mergeVoiceList;
    }

    /**
     * 获取合并录音文件大小配置
     *
     * @param voice
     * @return
     */
    @NotNull
    private Long getMergeVoiceConfigSize(Voice voice) {
        String mergeVoiceConfig = redisService.get(MERGE_VOICE_CONFIG_PREFIX + voice.getImei());
        // 此处需要转成分钟 代表1分钟，与设备段约定为最小1分钟一个包，判断是否需要合并录音包
        return Optional.ofNullable(mergeVoiceConfig)
                .filter(StringUtil::isNotEmpty)
                .map(Long::valueOf)
                .map(item -> item / 60)
                .filter(size -> size >= 1L)
                .orElse(1L);
    }

    /**
     * 获取输入文件路径
     *
     * @param date
     * @param hour
     * @return
     */
    @NotNull
    private String getVoiceInputDir(String date, String hour) {
        String separator = System.getProperty("file.separator");
        String inputDir = filePathConfig.getMergeVoiceFile() + date + separator + hour + separator;
        return inputDir;
    }


    /**
     * 将输入的时间字符串转换为 yyyyMMdd_HHmmss 格式
     *
     * @param dateTime 输入的时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     * @return 转换后的时间字符串，格式为 yyyyMMdd_HHmmss
     * @throws ParseException 如果输入的时间字符串格式不正确
     */
    public String convertToDateFormat(String dateTime) {
        // 输入格式
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 输出格式
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
        try {
            // 解析输入时间字符串
            Date date = inputFormat.parse(dateTime);
            // 返回转换后的字符串
            return outputFormat.format(date);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }


    public String getFileNameWithoutExtension(String filePath) {
        // 找到最后一个路径分隔符的位置
        int lastIndex = filePath.lastIndexOf(File.separator);
        // 截取文件名
        String fileName = filePath.substring(lastIndex + 1);
        // 找到最后一个 '.' 的位置，表示文件后缀的开始位置
        int dotIndex = fileName.lastIndexOf('.');
        // 如果存在后缀，截取并返回没有后缀的文件名；否则直接返回文件名
        return (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
    }

    /**
     * 获取合并录音队列键
     *
     * @param imei
     * @return
     */
    public static String getMergeVoiceSessionListKey(String imei, String sessionId) {
        return String.format(MERGE_VOICE_LIST_SESSION_ID_PREFIX, imei, sessionId);
    }

    /**
     * 获取文件名
     *
     * @param filePath
     * @return
     */
    public static String getFileName(String filePath) {
        // 使用正则表达式按分隔符 / 或 \ 切割路径
        String[] parts = filePath.split("[/\\\\]");
        // 获取最后一部分，即文件名
        return parts.length > 0 ? parts[parts.length - 1] : null;
    }

    /**
     * 获取文件名后缀
     *
     * @param fileName
     * @return
     */
    public static String getFileExtension(String fileName) {
        // 找到最后一个点的位置
        int lastIndexOfDot = fileName.lastIndexOf(".");
        // 提取扩展名
        return (lastIndexOfDot != -1) ? fileName.substring(lastIndexOfDot + 1) : "";
    }

    public static String getVoiceStartTime(String filePath) {
        String fileName = getFileName(filePath);

        // 按 '_' 分割文件名，提取日期和时间
        String[] fileNameParts = fileName.split("_");
        String datePart = fileNameParts[2];  // 20241011
        String timePart = fileNameParts[3];  // 132807

        // 拼接日期和时间
        String dateTimeString = datePart + timePart;  // "20241011132807"

        // 解析并格式化日期时间
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, inputFormatter);

        // 输出所需的格式
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(outputFormatter);
    }

    /**
     * 删除多个指定的文件
     *
     * @param filePaths 要删除的文件路径数组
     */
    public static void deleteFiles(String[] filePaths, String imei) {
        for (String filePath : filePaths) {
            File file = new File(filePath);
            if (file.exists()) {
                if (file.delete()) {
                    log.info("录音合并设备：" + imei + "删除成功。文件：" + filePath + " 已成功删除。");
                } else {
                    log.error("录音合并设备：" + imei + "删除文件失败！无法删除文件： " + filePath + "。");
                }
            } else {
                LogUtil.error("录音合并设备：" + imei + "删除文件失败！文件： " + filePath + " 不存在。");
            }
        }
    }

    @Override
    public void addSubVoiceConfig(MergeVoiceAddConfigDTO mergeVoiceConfig) {
        CarDto car = carService.getCarDtoByCarId(mergeVoiceConfig.getCarId());
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String timeConfigKey = MERGE_VOICE_CONFIG_PREFIX + car.getImei();
        // 默认1分钟，存的是s为单位（最小一分钟）
        Long time = mergeVoiceConfig.getMergeVoiceTimeConfig() > 60 ? mergeVoiceConfig.getMergeVoiceTimeConfig() : 60;
        redisService.add(timeConfigKey, String.valueOf(time));
    }

    @Override
    public MergeVoiceAddConfigVo getSubVoiceConfig(Long carId) {
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String timeConfigKey = MERGE_VOICE_CONFIG_PREFIX + car.getImei();
        String timeStr = redisService.get(timeConfigKey);
        Long time = StringUtil.isEmpty(timeStr) ? 60L : Long.valueOf(timeStr);
        return MergeVoiceAddConfigVo.builder()
                .carId(carId)
                .mergeVoiceTimeConfig(time).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delMergeVoice(MergeVoiceDelDTO mergeVoiceDelDTO) {
        CarDto car = carService.getCarDtoByCarId(mergeVoiceDelDTO.getCarId());
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        if (org.apache.commons.collections.CollectionUtils.isEmpty(mergeVoiceDelDTO.getVoiceIds())) {
            return;
        }
        List<VoicePo> voiceListByVoiceIds = voiceService.getVoiceListByVoiceIds(mergeVoiceDelDTO.getVoiceIds(), car.getImei());
        if (org.apache.commons.collections.CollectionUtils.isEmpty(voiceListByVoiceIds)) {
            return;
        }
        // 删除文件
        List<String> ossUrlCollect = voiceListByVoiceIds.stream().map(VoicePo::getOssUrl)
                .filter(StringUtil::isNotBlank)
                .collect(Collectors.toList());
        if (org.apache.commons.collections.CollectionUtils.isEmpty(ossUrlCollect)) {
            String splitStr = "mergeVoice";
            ossUrlCollect = voiceListByVoiceIds.stream()
                    .map(VoicePo::getUrl)
                    .map(item -> {
                        String[] split = item.split(splitStr);
                        if (split.length > 1) {
                            return splitStr + split[1];
                        }
                        return null;
                    }).collect(Collectors.toList());
        }
        AliOSSUtil.deleteFiles(ossUrlCollect);
        // 删除录音记录
        voiceService.updateDelBatch(voiceListByVoiceIds.stream().map(VoicePo::getVoiceId).collect(Collectors.toList()));
    }

    @Override
    public void downloadBatch(MergeVoiceDelDTO mergeVoiceDelDTO, HttpServletResponse response) {
        CarDto car = carService.getCarDtoByCarId(mergeVoiceDelDTO.getCarId());
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (org.apache.commons.collections.CollectionUtils.isEmpty(mergeVoiceDelDTO.getVoiceIds())) {
            return;
        }
        List<VoicePo> voiceListByVoiceIds = voiceService.getVoiceListByVoiceIds(mergeVoiceDelDTO.getVoiceIds(), car.getImei());
        if (org.apache.commons.collections.CollectionUtils.isEmpty(voiceListByVoiceIds)) {
            return;
        }
        List<String> ossUrlCollect = voiceListByVoiceIds.stream().map(VoicePo::getOssUrl)
                .filter(StringUtil::isNotBlank)
                .collect(Collectors.toList());
        String zipFileName = "data" + DateTimeUtil.getNowTimeyyyyMMdd() + ".zip";
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=" + zipFileName);
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(response.getOutputStream())) {
            AliOSSUtil.downloadAndZipFiles(ossUrlCollect, zipOutputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
