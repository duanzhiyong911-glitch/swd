package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceUploadDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.multimedia.config.CplusConfig;
import com.swd.ljdw.multimedia.config.FilePathConfig;
import com.swd.ljdw.multimedia.config.MinioConfig;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.Terminal;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.VoiceCountDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDeletedDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceExistDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceMessageOverviewDto;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceReqDto;
import com.swd.ljdw.multimedia.entity.po.VoiceCache;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.CplusResponse;
import com.swd.ljdw.multimedia.entity.pojo.VoiceShareVo;
import com.swd.ljdw.multimedia.enums.AmrDecodeEnum;
import com.swd.ljdw.multimedia.mapper.core.VoiceMessageDao;
import com.swd.ljdw.multimedia.mapper.sharding.VoiceDao;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.TerminalCacheService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.mq.MQProducerService;
import com.swd.ljdw.multimedia.util.AliOSSUtil;
import com.swd.ljdw.multimedia.util.BitOperator;
import com.swd.ljdw.multimedia.util.ByteUtil;
import com.swd.ljdw.multimedia.util.FileUtil;
import com.swd.ljdw.multimedia.util.JaveUtils;
import com.swd.ljdw.multimedia.util.LogUtil;
import com.swd.ljdw.multimedia.util.RedisUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import ws.schild.jave.info.MultimediaInfo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service("voiceService")
@Slf4j
public class VoiceServiceImpl implements VoiceService {
	@Autowired
    private VoiceDao voiceDao;
	@Autowired
	private RedisService redisService;
	@Autowired
	private CarService carService;
	@Autowired
	private MQProducerService mqProducerService;
	@Autowired
	private CplusConfig config;
	@Autowired
	private FilePathConfig filePathConfig;
	@Autowired
	private RedisTemplate<String, String> redisTemplate;
	@Autowired(required = false)
	@Qualifier("voiceRedisTemplate")
	private RedisTemplate<String, String> voiceRedisTemplate;
	@Autowired
	private MinioConfig minoConfig;
	@Autowired
	private TerminalCacheService terminalCacheService;

	@Value("${voice.convert.switch}")
	private String isConvert;

	@Autowired
	private VoiceMessageDao voiceMessageDao;

	@Autowired
	private RemoteMinioServiceFeign minioServiceFeign;

	private static final String SORT_ASC = "asc";

	private static final String SORT_DESC = "desc";

	// true 转mp3  其他不转
	private static final String convertMp3 = "true";

	private static final String VOICE_CONVET = "/voice/convertBatch";
	private static final int TIME_OUT = 10000;
	private static final String PREX = "http";

	@Override
	public List<VoicePo> getByRecTimeAndState(String imei, String startTime, String endTime, Integer state) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("state", state);

		return voiceDao.getByRecTimeAndState(params);
	}

	@Override
	public VoicePo getVoice(String voiceId) {
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		VoicePo voicePo = voiceDao.getVoice(stringObjectMap);
		this.getCalcDuration(voicePo);
		if(StrUtil.isNotBlank(voicePo.getOssUrl())){
			String ossUrl = voicePo.getOssUrl();
//			InputStream input = MinIoUtils.getObject(ossUrl);
			InputStream input = AliOSSUtil.downloadFile(ossUrl);
			try {
				byte[] bytes = toByteArray(input);
				voicePo.setVoiceContent(bytes);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return voicePo;
	}


	private byte[] toByteArray(InputStream input) throws IOException {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		byte[] buffer = new byte[1024*4];
		int n = 0;
		while (-1 != (n = input.read(buffer))) {
			output.write(buffer, 0, n);
		}
		return output.toByteArray();
	}

	@Override
	public void updateState(String voiceId, Integer state) {
		if (StringUtil.isEmpty(voiceId)){
			return;
		}
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		stringObjectMap.put("state", state);
		voiceDao.updateState(stringObjectMap);
	}

	@Override
	public void del(String voiceId) {
		if (StringUtil.isEmpty(voiceId)){
			return;
		}
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		voiceDao.del(stringObjectMap);
	}

	@Override
	public Integer queryPageCount(String imei, String startTime, String endTime, Integer state) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("state", state);

		return voiceDao.queryPageCount(params);
	}

	@Override
	public Integer queryPageCount(String imei, String startTime, String endTime, Integer state, Integer deletedState) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("state", state);
		params.put("deleted", deletedState);
		return voiceDao.queryPageCount(params);
	}

	@Override
	public List<VoicePo> queryPage(String imei, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("state", state);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));

		return voiceDao.queryPage(params);
	}
	@Override
	public List<VoicePo> queryPage(String imei, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO, Integer deletedState) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("state", state);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		params.put("deleted", deletedState);
		return voiceDao.queryPage(params);
	}
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delByImei(String imei) {
		if (StringUtil.isBlank(imei)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		/**删除录音消息*/
		voiceMessageDao.deleteByImei(imei);
		voiceDao.delByImei(imei);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delByImeis(List<String> imeis) {
        if (CollectionUtils.isEmpty(imeis)) {
            return;
        }
		/**删除录音消息*/
		voiceMessageDao.deleteByImeis(imeis);
		voiceDao.delByImeis(imeis);
	}

	@Override
    public void deleteBatch(List<String> voiceIds) {
		if (voiceIds == null || voiceIds.size() == 0){
			return;
		}

		for (String voiceId : voiceIds){
			Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
			voiceDao.del(stringObjectMap);
		}
    }

    @Override
    public int getUnReadCountByImei(String imei) {
        return voiceDao.getUnReadCountByImei(imei);
    }

	@Override
	public Integer updateReadAll(List<String> imeiArray) {
		if(imeiArray==null || imeiArray.size()<=0){
			return ResponseCode.FAIL;
		}
		 int rn=voiceDao.getVoiceCountImei(imeiArray);
		 if(rn>0){
			 voiceDao.updateReadAll(imeiArray);
			 return ResponseCode.SUCC;
		 }else{
			 return ResponseCode.FAIL;
		 }

	}

	@Override
	public List<VoiceCountDto> getUnReadGroupByImeiCount(VoiceMessageOverviewDto overview) {
		String imeis = overview.getImeis().stream().map(v -> "'"+v+"'").collect(Collectors.joining(","));
		return voiceDao.getUnReadGroupByImeiCount(imeis);
	}

	@Override
	public VoicePo getBaseVoiceById(String voiceId) {
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		return voiceDao.getBaseVoiceById(stringObjectMap);
	}

	@Override
	public List<VoicePo> getBaseVoiceByMap(VoiceReqDto voiceReqDto) {
		HashMap map = JSONObject.parseObject(JSONObject.toJSONString(voiceReqDto), HashMap.class);
		return voiceDao.getBaseVoiceByMap(map);
	}

    @Override
    public Integer getBaseVoiceByMapCount(VoiceReqDto voiceReqDto) {
		HashMap map = JSONObject.parseObject(JSONObject.toJSONString(voiceReqDto), HashMap.class);
		return voiceDao.getBaseVoiceByMapCount(map);
    }
	@Override
	public String getBaseVoiceByUpdateTime(VoiceReqDto voiceReqDto) {
		HashMap map = JSONObject.parseObject(JSONObject.toJSONString(voiceReqDto), HashMap.class);
		return voiceDao.getBaseVoiceByUpdateTime(map);
	}

	@Override
	public List<VoicePo> getTopByByMap(VoiceReqDto voiceReqDto) {
		if (StringUtil.isBlank(voiceReqDto.getImei())) {
			return Collections.emptyList();
		}
		if (voiceReqDto.getPageSize() == null) {
			voiceReqDto.setPageSize(3);
		}
		HashMap map = JSONObject.parseObject(JSONObject.toJSONString(voiceReqDto), HashMap.class);
		List<VoicePo> voicePoList = voiceDao.getTopByByMap(map);
		// 获取录音时长
		getAllCarcDuration(voicePoList);
		return voicePoList;
	}

	@Override
	public List<VoiceExistDto> getVoiceExistVoDays(VoiceDto voiceDto, Integer millisecond) {
		Long carId = voiceDto.getCarId();
		String startTime = voiceDto.getStartTime();
		String endTime = voiceDto.getEndTime();
		Integer voiceQuality = Objects.isNull(voiceDto.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : voiceDto.getVoiceQuality();

		/* 获取startTime-endTime之间的所有日期(相对用户所在时区)，格式yyyy-MM-dd */
		List<String> daysList;
		try {
			long userStartZoneMillisTime = DateTimeUtil.getMillisTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), startTime) + millisecond * 1000;
			long userEndZoneMillisTime = DateTimeUtil.getMillisTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), endTime) + millisecond * 1000;
			daysList = DateTimeUtil.getDaysByTimeInterval(DateTimeUtil.DateTimeToString(new Date(userStartZoneMillisTime)), DateTimeUtil.DateTimeToString(new Date(userEndZoneMillisTime)));
		} catch (ParseException e) {
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		if (CollectionUtils.isEmpty(daysList)) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		CarDto carDtoByCarId = carService.getCarDtoByCarId(carId);
		if (Objects.isNull(carDtoByCarId)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		String imei = carDtoByCarId.getImei();

		List<VoiceExistDto> existVoList = Collections.synchronizedList(new ArrayList<>(daysList.size()));
		//Executors创建线程池new固定的10个线程
		ExecutorService taskExecutor  = Executors.newCachedThreadPool();
		final CountDownLatch latch = new CountDownLatch(daysList.size());//用于判断所有的线程是否结束
		for (String perDay : daysList) {
			// 将时间转化为用户当前登录的时区
			long startMillisecond = DateTimeUtil.getMillisTime(new SimpleDateFormat("yyyy-MM-dd"), perDay) - millisecond * 1000;
			long endMillisecond = startMillisecond + 24 * 60 * 60 * 1000 - 1000;
			String convertStartTime = DateTimeUtil.DateTimeToString(new Date(startMillisecond));
			String convertEndTime = DateTimeUtil.DateTimeToString(new Date(endMillisecond));
			// 多线程执行
			Runnable run = () -> {
                try {
                    // 判断是否存在录音，时间区间左闭右闭，如果存在，返回当天存在的第一条录音id
                    String voiceId = voiceDao.getFirstVoiceId(imei, convertStartTime, convertEndTime, voiceQuality);
                    if (StringUtil.isNotBlank(voiceId)) {
                        VoiceExistDto voiceExistDto = new VoiceExistDto(perDay, voiceId);
                        existVoList.add(voiceExistDto);
                    }
                }finally {
                    latch.countDown(); //每次调用CountDown()，计数减1
                }
            };
			taskExecutor.execute(run);//开启线程执行池中的任务
		}
		try {
			//等待所有线程执行完毕
			latch.await();//主程序执行到await()函数会阻塞等待线程的执行，直到计数为0
		} catch (InterruptedException e) {
			log.error("thread interrupted", e);
		}
		taskExecutor.shutdown();//关闭线程池

		return existVoList;
	}

	@Override
	public List<VoicePo> queryVoiceListByVoiceDto(VoiceDto voiceDto) {
		CarDto car = carService.getCarDtoByCarId(voiceDto.getCarId());
		voiceDto.setImei(car == null ? "" :car.getImei());
		String voiceId = voiceDto.getVoiceId();
		Integer queryDirection = voiceDto.getQueryDirection();
		Boolean ascFlag = voiceDto.getAsc() == null ? Boolean.FALSE : voiceDto.getAsc();

		List<VoicePo> voicePoList = new ArrayList<>();
		String imei = voiceDto.getImei();
		Boolean isTr11 = checkMachineTypeTr11(imei);
		if (isTr11){
			if (ascFlag) {
				voiceDto.setAscString(SORT_ASC);
			} else {
				voiceDto.setAscString(SORT_DESC);
			}
			if (StringUtil.isEmpty(voiceDto.getRequestId())){
				return voicePoList;
			}
			voicePoList = getTr11VoiceList(voiceDto, voiceId, queryDirection, voicePoList);
			// 获取录音时长
			getAllCarcDuration(voicePoList);
			return voicePoList;
		}
		// 非tr11置空
		voiceDto.setRequestId(null);


		/* 查询startTime-endTime区间内最新的pageSize条数据 */
		if (voiceId == null && queryDirection == null) {
			if (ascFlag) {
				voiceDto.setAscString(SORT_ASC);
				voicePoList = voiceDao.getTopListByImeiTime(voiceDto);
			} else {
				voiceDto.setAscString(SORT_DESC);
				voicePoList = voiceDao.getTopListByImeiTime(voiceDto);
			}
		}

		/* 查询voiceId对应的recTime以前的pageSize条数据 */
		if (voiceId != null && queryDirection == 0) {
			voicePoList = voiceDao.getListBeforeVoiceId(voiceDto);
		}

		/* 查询voiceId对应的recTime以后的pageSize条数据 */
		if (voiceId != null && queryDirection == 1) {
			voicePoList = voiceDao.getListAfterVoiceId(voiceDto);
		}

		/* 查询voiceId对应的recTime以后的pageSize条数据，包括voiceId本身这条数据 */
		if (voiceId != null && queryDirection == 2) {
			voicePoList = voiceDao.getListAfterVoiceIdContainSelf(voiceDto);
		}
		// 获取录音时长
		getAllCarcDuration(voicePoList);
		return voicePoList;
	}

	@Override
	public void getCalcDuration(VoicePo voicePo) {
		Integer duration = voicePo.getDuration();
		if (Objects.isNull(duration)) {
			return;
		}
		BigDecimal bd = new BigDecimal( duration / 1000F);
		duration = bd.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
		voicePo.setDuration(duration);
	}

	public void getAllCarcDuration(List<VoicePo> voicePoList) {
		for (VoicePo voicePo : voicePoList) {
			this.getCalcDuration(voicePo);
		}
	}

	@Override
	public void delByImeiAndQuality(String imei, Integer voiceQuality) {
		if (StringUtil.isBlank(imei) || Objects.isNull(voiceQuality)) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		voiceDao.delByImeiAndQuality(imei, voiceQuality);
	}

	@Override
	public List<Voice> getByImeiAndQuality(String imei, Integer voiceQuality) {
		if (StringUtil.isBlank(imei) || Objects.isNull(voiceQuality)) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		return voiceDao.getByImeiAndQuality(imei, voiceQuality);
	}

	@Override
	public void logicalDelete(String voiceId) {
		if (StringUtil.isEmpty(voiceId)){
			return;
		}
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		voiceDao.logicalDelete(stringObjectMap);
	}

	@Override
	public List<Voice> getDeletedVoiceList(VoiceDeletedDto voiceDeletedDto) {
		return voiceDao.getDeletedVoiceList(voiceDeletedDto);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateDeleted(Long carId, Integer deleted) {
		CarDto car = carService.getCarDtoByCarId(carId);
		if (Objects.isNull(car)) {
			LogUtil.info("设备更新逻辑删除，但设备不存在");
			return;
		}
		voiceDao.updateDeleted(car.getImei(), deleted);
		LogUtil.info("设备更新逻辑删除，imei={}，deleted={}", car.getImei(), deleted);
	}

	@Override
	public List<VoiceShareVo> voiceShare(List<String> voices) {
		List<VoiceShareVo> voiceShareVos =  voices.stream()
				.map(VoiceShareVo::new) // 使用 VoiceShareVo 的新构造函数创建对象
				.collect(Collectors.toList());
		HttpResponse response = null;
		try {
			String params = String.join(",", voices);

			String param = "urls=" + params;
			String requestUrl = HttpUtil.urlWithForm(config.getUrl() + VOICE_CONVET, param, Charset.defaultCharset(), false);

			HttpRequest httpRequest = HttpUtil.createGet(requestUrl)
					.timeout(TIME_OUT) // 设置请求超时时间，单位为毫秒
					.setConnectionTimeout(TIME_OUT); // 设置连接超时时间，单位为毫秒

			response = httpRequest.execute();

			String ossurl = CplusResponse.getResult(response, "url");
			if(StringUtil.isEmpty(ossurl) || !ossurl.contains(PREX)){
				return null;
			}
			List<String> list = Arrays.asList(ossurl.split(","));
			int size =  list.size();
			for(int i = 0; i<size; i++){
				voiceShareVos.get(i).setVoiceConvertUrl(list.get(i));
			}
		}catch (Exception e){
			log.error("voiceshare convet Exception", e);
			return null;
		}finally {
			if(response != null){
				response.close();
			}
		}
		return voiceShareVos;
	}

	@Override
	public VoicePo getVoiceOneByMap(Map<String, Object> temp) {
		return voiceDao.getVoiceOneByMap(temp);
	}

	@Override
	public void gatewayVoiceInsert(Voice voice) {
		String key = RedisConstant.GATEWAY_VOICE+voice.getImei()+"."+voice.getVoiceId();
		Pair<Boolean, String> pair = redisService.getVoice(key);
		byte[] voiceContent = JSONObject.parseObject(pair.getValue(), byte[].class);
		if(voiceContent==null||voiceContent.length==0) {
			log.warn("录音消息redis已过期,imei={},voiceId=[{}]", voice.getImei(), voice.getVoiceId());
			return;
		}
		voice.setVoiceContent(voiceContent);
        voice.setOriFileName(voice.getVoiceId());
		voiceInsert(voice);

		redisService.delVoice(key, pair.getKey());
	}

	private void voiceInsert(Voice voice) {
		byte[] voiceContent = voice.getVoiceContent();
		String oriFileSuffix = cn.hutool.core.io.FileUtil.getSuffix(voice.getOriFileName());
		log.info("录音消息，imei={}，voiceId={}", voice.getImei(), voice.getVoiceId());
		//录音标识默认默认值
		voice.setVoiceIdentification(Objects.isNull(voice.getVoiceIdentification()) ? VoiceConstant.VOICE_IDENTIFICATION_DEFAULT : voice.getVoiceIdentification());
		//录音音质默认普通录音
		voice.setVoiceQuality(Objects.isNull(voice.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : voice.getVoiceQuality());

		//不是高清录音处理两种模式
		if (!VoiceConstant.HD_QUALITY_VOICE.equals(voice.getVoiceQuality())){
			//只要是MachineTypeID.voiceMachineIds中的类型的设备，handleAmrVideo方法会遍历消息体寻找AMR请求头，并丢弃寻找到请求头之前的
			//所有内容，所以wav录音如果进入该方法会被擦除掉内容。
			Boolean saveAsWav = handleWavVideo(voice);
			if (!saveAsWav) {
				//ARM编码的录音文件特殊处理，剔除坏帧
				handleAmrVideo(voice);
			}
		} else {
			handleWavVideo(voice);
		}

		//modify by hugc 2022-11-09 如果不能转换成mp3，将二进制流写入到oss文件系统中
		if(StringUtil.isEmpty(voice.getUrl())){
			log.info("voice url is null , imei_{}", voice.getImei());
			String date = DateTimeUtil.getNowTimeyyyyMMdd();
			String hour = DateTimeUtil.getNowTimeHour();
			//保存到OSS文件服务系统
			StringJoiner objectName = new StringJoiner("/")
					.add(AliOSSUtil.VOICE)
					.add(date)
					.add(hour)
					.add(voice.getVoiceId() + ".amr");
			String url = null;
			String inputDir = filePathConfig.getVoiceInput() + date + File.separator + hour + File.separator;
			String inputFileName = voice.getVoiceId();
			try {
				String ossUrl = objectName.toString();
				InputStream input = new ByteArrayInputStream(voiceContent);
				String uploadURL = AliOSSUtil.upload(input, ossUrl);
				log.info("AliOSSUtil.putObject上传文件成功，voiceId:{},url:{}", voice.getVoiceId(), url);
				// 获取 录音时长
				FileUtil.byteToFile(voiceContent, inputDir, inputFileName);
				MultimediaInfo info = JaveUtils.getInfo(inputDir + inputFileName);

				voice.setDuration(info.getDuration());
				voice.setOssUrl(ossUrl);
				voice.setUrl(uploadURL);
			} catch (Exception e) {
				log.error("AliOSSUtil.putObject上传文件出错,e={}", e.getMessage());
				//抛出异常
				throw new RuntimeException(e);
			} finally {
				FileUtil.delFile(inputDir + inputFileName);
			}
		}
		CarDto car = carService.getByImei(voice.getImei());
		//是否属于C端设备，C端v1.3改由tCar表clientServiceStatus字段判断
		if (Objects.nonNull(car) && !Objects.equals(car.getClientServiceStatus(), 0)) {
			Integer voiceQuality = voice.getVoiceQuality();
			if (VoiceConstant.GENERAL_QUALITY_VOICE.equals(voiceQuality)) {
				//发送普通录音时长消息
				mqProducerService.sendVoiceMsg(voice);
			} else if (VoiceConstant.HD_QUALITY_VOICE.equals(voiceQuality)) {
				//发送高清录音时长消息
				mqProducerService.sendHDVoiceMsg(voice);
			}
		}
		String voiceId = ShardingIdHandlerUtil.genVoiceId(voice.getImei());
		voice.setVoiceId(voiceId);
		// 默认逻辑不删除
		voice.setDeleted(0);
		voiceDao.insert(voice);
		// 保留热点数据到redis，处理C端录音轮询页面
		saveToRedis(voice);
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

	@Override
	public boolean handleWavVideo(Voice voice) {
		byte[] voiceContent = voice.getVoiceContent();
		if (voiceContent == null || voiceContent.length <= 0) {
			log.warn("imei:{}-录音内容为空,",voice.getImei(), voice.getVoiceId());
			return false;
		}
		//处理WAV格式，帧头固定
		byte[] videoHeader = ByteUtil.getByteRange(voice.getVoiceContent(), 0, 4);
		if (!new String(videoHeader).equals(new String(VoiceConstant.WAV_HEADER))) {
			return false;
		}

		//数据太少，非有效音频数据
		if (voiceContent.length <= VoiceConstant.WAV_MIN_LENGTH) {
			return false;
		}

		if(convertMp3.equals(isConvert)){
			saveVoice("wav", "mp3", voice, voiceContent);
		}else {
			saveVoice("wav",voice,voiceContent);
		}
		return true;
	}

	@Override
	public void handleAmrVideo(Voice voice) {
		byte[] voiceContent = voice.getVoiceContent();
		if (voiceContent == null || voiceContent.length <= 0) {
			return;
		}
		//只处理AMR格式，帧头固定
		byte[] videoHeader = ByteUtil.getByteRange(voice.getVoiceContent(), 0, 6);
		Terminal ter = terminalCacheService.getTypeByImei(voice.getImei());

		boolean handleS16LFlag = false;
		if (!new String(videoHeader).equals(new String(VoiceConstant.AMR_HEADER))) {
			if (!MachineTypeID.voiceMachineIds.contains(ter.getMachineTypeId())) {
				return;
			}
			handleS16LFlag = true;
		}

		//数据太少，非有效音频数据
		if (voiceContent.length <= VoiceConstant.ARM_MIN_LENGTH) {
			return;
		}
		byte[] videoBody = ByteUtil.getByteRange(voiceContent, 6, voiceContent.length - 6);
		if (MachineTypeID.voiceMachineIds.contains(ter.getMachineTypeId()) && handleS16LFlag) {
			int index = 0;
			for (int i = 0; i < voiceContent.length; i++) {
				if (AmrDecodeEnum.AMR_DECODE_04.getHeader() == voiceContent[i]) {
					index = i;
					break;
				}
			}
			LogUtil.debug("imei:{},S16L录音包不包含AMR包头，找到的第一个0x04下标为：", voice.getImei(), index);
			if (index >= voiceContent.length - 1) {
				return;
			}
			videoBody = new byte[videoBody.length - index];
			System.arraycopy(voiceContent, index, videoBody, 0, videoBody.length - index);
		}
		AmrDecodeEnum amrDecodeEnum = AmrDecodeEnum.getByHeader(ByteUtil.parseIntFromBytes(videoBody, 0, 1));
		if (amrDecodeEnum == null) {
			return;
		}
		byte[] validVideoContent = new byte[videoBody.length];
		int j = 0;
		for (int i = 0; i < videoBody.length; i += amrDecodeEnum.getLength()) {
			//去掉坏帧
			if (amrDecodeEnum.getHeader() != ByteUtil.parseIntFromBytes(videoBody, i, 1)) {
				LogUtil.info("异常数据帧，下标为：" + i);
				byte[] data = new byte[videoBody.length - i];
				System.arraycopy(videoBody, i, data, 0, videoBody.length - i);
				int index = findValidDataIndex(data, amrDecodeEnum);
				i += index;
				continue;
			}

			//长度完整的音频帧才有效
			if (videoBody.length - i >= amrDecodeEnum.getLength()) {
				System.arraycopy(videoBody, i, validVideoContent, j, amrDecodeEnum.getLength());
				j += amrDecodeEnum.getLength();
			}
		}

		if (MachineTypeID.filterVoiceFrameMachineIds.contains(ter.getMachineTypeId())) {
			validVideoContent = processFrame(validVideoContent);
		}

		byte[] video = BitOperator.concatAll(videoHeader, validVideoContent);
		voice.setVoiceContent(video);

		if(convertMp3.equals(isConvert)){
			saveVoice("amr", "mp3", voice, video);
		}else {
			saveVoice("amr",voice,video);
		}
	}

	/**
	 * 因部分型号设备头几帧有"咚"一声，软件逻辑把前25帧去掉
	 */
	private byte[] processFrame(byte[] voiceContent) {
		int count = 0;
		int amrFrameBodyLen = 0;
		for (int i = 0; i < voiceContent.length;) {
			int index = (voiceContent[i] & 0x78) >> 3;
			int bodyLen = VoiceConstant.AMR_FRAME_LEN[index];
			// 下一帧的索引
			i += bodyLen + 1;
			amrFrameBodyLen += bodyLen + 1;
			if (++count >= 25) {
				break;
			}
		}
		return ByteUtil.getByteRange(voiceContent, amrFrameBodyLen, voiceContent.length - amrFrameBodyLen);
	}


	private int findValidDataIndex(byte[] data, AmrDecodeEnum amrDecodeEnum) {
		if (data.length <= 0) {
			return 0;
		}
		int i = 0;
		while (i < data.length) {
			if (data[i] == amrDecodeEnum.getHeader()) {
				return i;
			}
			i++;
		}
		return i;
	}

	/**
	 * 报错录音，不做转换处理
	 * @param inputFormat
	 * @param voice
	 * @param voiceContent
	 */
	private void saveVoice(String inputFormat, Voice voice, byte[] voiceContent) {
		String date = DateTimeUtil.getNowTimeyyyyMMdd();
		String hour = DateTimeUtil.getNowTimeHour();
		String inputDir = filePathConfig.getVoiceInput() + date + File.separator + hour + File.separator;
		String inputFileName = voice.getVoiceId() + "." + inputFormat;

		//保存到OSS文件服务系统
		StringJoiner objectName = new StringJoiner("/")
				.add(AliOSSUtil.VOICE)
				.add(date)
				.add(hour)
				.add(voice.getVoiceId() + "." + inputFormat);
		try {
			FileUtil.byteToFile(voiceContent, inputDir, inputFileName);

			String url = null;
			try {
				url = AliOSSUtil.upload(inputDir + inputFileName,objectName.toString());
				log.info("AliOSSUtil.putObject上传文件成功，voiceId:{},url:{}", voice.getVoiceId(), url);
			} catch (Exception e) {
				log.error("AliOSSUtil.putObject上传文件出错,e={}", e.getMessage());
			}
			//DB保存mp3文件链接
			if (StringUtil.isNotBlank(url)) {
				voice.setUrl(url);
				voice.setVoiceContent(new byte[0]);
			}

			MultimediaInfo info = JaveUtils.getInfo(inputDir + inputFileName);
			if (Objects.nonNull(info) && info.getDuration() > 0) {
				voice.setDuration(info.getDuration());
			}
		} finally {
			FileUtil.delFile(inputDir + inputFileName);
		}
	}

	@Override
	public int updateUrl(String url, String voiceId) {
		Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
		stringObjectMap.put("url",url);
		return voiceDao.updateUrl(stringObjectMap);
	}

	private void saveVoice(String inputFormat, String outputFormat, Voice voice, byte[] voiceContent) {
		//二进制字节转成ARM格式的文件，并保存到本地
		String date = DateTimeUtil.getNowTimeyyyyMMdd();
		String hour = DateTimeUtil.getNowTimeHour();

		String inputDir = filePathConfig.getVoiceInput() + date + File.separator + hour + File.separator;
		String inputFileName = voice.getVoiceId() + "." + inputFormat;

		//amr格式转成mp3
		String outputDir = filePathConfig.getVoiceOutput() + date + File.separator + hour + File.separator;
		String outputPathName = voice.getVoiceId() + "." + outputFormat;

		try {
			FileUtil.byteToFile(voiceContent, inputDir, inputFileName);
			boolean convertResult = false;
			try {
				convertResult = JaveUtils.convert(inputDir + inputFileName, outputDir + outputPathName);
			} catch (Exception e) {
				log.error("JaveUtils.convert转换格式出错", e.getMessage());
			}

			MultimediaInfo info;
			if (convertResult) {
				log.info("JaveUtils.convert转换录音为MP3格式成功，voiceId:{}", voice.getVoiceId());

				info = JaveUtils.getInfo(outputDir + outputPathName);

				//保存到OSS文件服务系统
				StringJoiner objectName = new StringJoiner("/")
						.add(AliOSSUtil.VOICE)
						.add(date)
						.add(hour)
						.add(voice.getVoiceId() + "." + outputFormat);
				String url = null;
				try {
					url = AliOSSUtil.upload(outputDir + outputPathName,objectName.toString());
					log.info("AliOSSUtil.putObject上传文件成功，voiceId:{},url:{}", voice.getVoiceId(), url);

				} catch (Exception e) {
					log.error("AliOSSUtil.putObject上传文件出错,e={}", e.getMessage());
				}

				//DB保存mp3文件链接
				if (StringUtil.isNotBlank(url)) {
					voice.setUrl(url);
					voice.setVoiceContent(new byte[0]);
				}
			} else {
				info = JaveUtils.getInfo(inputDir + inputFileName);
			}
			if (Objects.nonNull(info) && info.getDuration() > 0) {
				voice.setDuration(info.getDuration());
			}
		} finally {
			FileUtil.delFile(inputDir + inputFileName);
			FileUtil.delFile(outputDir + outputPathName);
		}
	}

	@Override
	public void saveVoiceChunk(Voice voice) {
		String fileName = voice.getVoiceId().substring(0,  voice.getVoiceId().indexOf("."));
		byte[] fileData = voice.getVoiceContent();
		DecimalFormat df = new DecimalFormat("0000");
		String totalFilePath = getTotalFilePath(minoConfig.getPath(), fileName);
		String totalFileName = totalFilePath +fileName+ FileUtil.FILE_EXT_DELIMITER+ df.format(voice.getVoiceSeqId());
		JsonResult<Boolean> res = minioServiceFeign.putObject(
				RemoteVoiceUploadDto.builder()
						.fileData(fileData)
						.bucketName(minoConfig.getBuckName())
						.fileName(totalFileName).build());
		if(!res.getData()){
			// todo 失败处理流程 mq 重试 or protocal 那个重试机制
			log.error("mino save voice exception,voiceId:{}", voice.getVoiceId());
		}
		//FileUtil.writeChunkFile(filePathConfig.getAttachFile(), fileName, chunkStr, fileData);
	}

	private String getTotalFilePath(String path, String fileName) {
		return path+fileName+FileUtil.SEPARATOR;
	}


	@Override
	public void gatewayVoiceChunkInsert(Voice voice) {
		// 合并 文件
		String fileName = voice.getVoiceId().substring(0,  voice.getVoiceId().indexOf("."));
		String totalPath = getTotalFilePath(minoConfig.getPath(), fileName);
		String totalFileName = totalPath + fileName;
		JsonResult<Boolean> res = minioServiceFeign.composeFiles(minoConfig.getBuckName(), totalPath, totalFileName, true);
		if(!res.getData()){
			log.error("composeFiles error voiveid——{}", fileName);
			return;
		}
		//byte[] voiceContent = FileUtil.getChunkFileByteArray(filePathConfig.getAttachFile(), voice.getVoiceId(), voice.getPackageCount());
		// 获取 没转码前的文件流
		JsonResult<byte[]> voiceFile = minioServiceFeign.getObjectByte(totalFileName, minoConfig.getBuckName());
		byte[] voiceContent = voiceFile == null ? null :voiceFile.getData();
		if(Objects.isNull(voiceContent)){
			return;
		}
		voice.setVoiceContent(voiceContent);
		String redisKey = RedisConstant.ATTACH_FILE_SET_KEY_PREFIX + voice.getVoiceId();
		// 重新生成录音id，protocol传过来的实际是文件名
		voice.setVoiceId(StringUtil.getUUID());
		voiceInsert(voice);
		redisService.del(redisKey);

	}

	@Override
	public List<Voice> getGeneralVoiceUrl(String imei, LocalDateTime startTime, LocalDateTime endTime) {
		return voiceDao.getGeneralVoiceUrl(imei, startTime, endTime);
	}

	@Override
	public void deleteVoiceByImeis(List<String> imeis, Date startTime) {
		voiceDao.deleteVoiceByImeis(imeis, startTime);
	}

	@Override
	public void insert(Voice voice) {
		voiceDao.insert(voice);
	}
	@Override
	public List<VoicePo> getVoiceListByVoiceIds(List<String> voiceIds,String imei) {
		HashMap hashMap = new HashMap();
		hashMap.put("voiceIds",voiceIds);
		hashMap.put("imei",imei);
		return voiceDao.getVoiceListByVoiceIds(hashMap);
	}
	@Override
	public void updateDelBatch(List<String> voiceIds){
		if (voiceIds == null || voiceIds.size() == 0){
			return;
		}

		for (String voiceId : voiceIds){
			Map<String, Object> stringObjectMap = ShardingIdHandlerUtil.voiceIdShardingHandler(voiceId);
			voiceDao.updateDel(stringObjectMap);
		}
	}


	/**
	 * 检查是否是tr11型号设备
	 * @param imei
	 * @return
	 */
	private Boolean checkMachineTypeTr11(String imei) {
		String machinetype = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_TYPE);
		if (!StringUtil.isEmpty(machinetype)){
			String[] split = machinetype.split(",");
			Integer machineTypeId = Integer.valueOf(split[0]);
			return machineTypeId.equals(MachineTypeID.TR11);
		}
		return false;
	}

	private List<VoicePo> getTr11VoiceList(VoiceDto voiceDto, String voiceId, Integer queryDirection, List<VoicePo> voiceList) {
		if (voiceId == null && queryDirection == null) {
			voiceList = voiceDao.getVoiceListByImeiAndRequestId(voiceDto);
		}

		/* 查询voiceId对应的recTime以前的pageSize条数据 */
		if (voiceId != null && queryDirection == 0) {
			String recTime = voiceDao.recTimeByVoiceIdAndImei(voiceDto.getVoiceId(), voiceDto.getImei());
			voiceDto.setEndTime(recTime);
			voiceList = voiceDao.getListBeforeVoiceId(voiceDto);
		}
		/* 查询voiceId对应的recTime以后的pageSize条数据 */
		if (voiceId != null && queryDirection == 1) {
			String recTime = voiceDao.recTimeByVoiceIdAndImei(voiceDto.getVoiceId(), voiceDto.getImei());
			voiceDto.setStartTime(recTime);
			voiceList = voiceDao.getListAfterVoiceId(voiceDto);
		}

		/* 查询voiceId对应的recTime以后的pageSize条数据，包括voiceId本身这条数据 */
		if (voiceId != null && queryDirection == 2) {
			String recTime = voiceDao.recTimeByVoiceIdAndImei(voiceDto.getVoiceId(), voiceDto.getImei());
			voiceDto.setStartTime(recTime);
			voiceList = voiceDao.getListAfterVoiceIdContainSelf(voiceDto);
		}
		return voiceList;
	}
}