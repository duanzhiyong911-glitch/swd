package com.swd.ljdw.user.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.user.convertor.HistoryShareConvertor;
import com.swd.ljdw.user.entity.dto.HistoryTrajectoryDTO;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.GetHistoryShareListDto;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.HistoryShareResDto;
import com.swd.ljdw.user.entity.dto.res.ShareHistoryTrajectoryResDto;
import com.swd.ljdw.user.entity.pojo.HistoryShare;
import com.swd.ljdw.user.mapper.core.HistoryShareDao;
import com.swd.ljdw.user.service.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service("historyShareService")
@RefreshScope
public class HistoryShareServiceImpl implements HistoryShareService {
	@Autowired 
    private HistoryShareDao historyShareDao;

	@Autowired
	private RedisService redisService;

	@Autowired
	private RemotePositionService positionService;

	@Autowired
	private UserService userService;
	@Autowired
	private CarService carService;
	@Autowired
	private ExcelHeaderBuilderService excelHeaderBuilderService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private AuthService authService;
	@Autowired
	private SaasUserService saasUserService;

	@Autowired
	private DomainResolverService domainResolverService;

	private static final Integer EXPORT_BATCH_SIZE = 500;

	@Override
	public void insert(HistoryShare historyShare) {
		if (Objects.isNull(historyShare.getShareType())) {
			historyShare.setShareType(1);
		}

		//过期时间
		if (historyShare.getShareUrl() != null && Objects.equals(historyShare.getShareType(), 2)){
			redisService.add(RedisConstant.getShareNoKey(historyShare.getShareNO()), historyShare.getShareNO(), historyShare.getHours() * 60 * 60);
		}
		historyShareDao.insert(historyShare);
	}

	@Override
	public HistoryShare getByShareNO(String shareNO) {
		return historyShareDao.getByShareNO(shareNO);
	}

	@Override
	public List<HistoryShare> getByUserIdPage(Long userId, Integer rowCount, Integer pageNO) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("userId", userId);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		return historyShareDao.getByUserIdPage(params);
	}

	@Override
	public void updateShareState(String shareNO,Integer shareState) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("shareNO", shareNO);
		params.put("shareState", shareState);
		historyShareDao.updateShareState(params);
		
	}

	@Override
	public Integer queryCountByUseId(Long userId) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("userId", userId);
		return historyShareDao.queryCountByUserId(params);
	}

	@Override
	public Integer queryByCarId(Long carId, String startTime, String endTime) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("carId", carId);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		return historyShareDao.queryCountByCarId(params);
	}

	@Override
	public List<HistoryShare> getByCarIdPage(Long carId, Integer rowCount, Integer pageNO, String startTime,
			String endTime) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("carId", carId);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		return historyShareDao.queryByCarIdPage(params);
	}

	@Override
	public ShareHistoryTrajectoryResDto getHistoryTrajectory(HistoryTrajectoryDTO historyTrajectoryDTO) {
		String shareNO = historyTrajectoryDTO.getShareNO();
		Integer mapType = historyTrajectoryDTO.getMapType();
		/* 校验 */
		Assert.hasLength(shareNO, DetailedErrorType.PARAM_IS_NULL);

		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}

		HistoryShare historyShare = getByShareNO(shareNO);
		String shareUrl = "";
		shareUrl = historyShare.getShareUrl();
		if(historyShare==null || shareUrl == null){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		//拿到url的参数
		Map<String, String> urlPramNameAndValue = getUrlPramNameAndValue(shareUrl);

		String startTime = urlPramNameAndValue.get("startTime");
		String endTime = urlPramNameAndValue.get("endTime");

		/**有效期判断*/
		String s = redisService.get(RedisConstant.getShareNoKey(shareNO));
		if (s == null || !s.equals(shareNO)){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}

		endTime = DateTimeUtil.getCorrectTime(endTime);
		startTime = DateTimeUtil.getCorrectTime(startTime);

		Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if (diffDays < 0 || diffDays > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		//获取当前用户并生成sharedToken
		String sharedToken = saasUserService.generateShareToken(historyShare.getFkIdType(), historyShare.getFkId());
		PositionHistoryReqDto reqDto = new PositionHistoryReqDto();
		reqDto.setCarId(historyShare.getCarId());
		reqDto.setStartTime(startTime);
		reqDto.setEndTime(endTime);
		reqDto.setMapType(mapType);
		JsonResult<List<PositionDto>> listJsonResult = positionService.queryHistoryForShare(reqDto);
		List<PositionDto> positionDtos = Optional.ofNullable(listJsonResult)
				.map(JsonResult::getData)
				.orElse(Collections.emptyList());
		return new ShareHistoryTrajectoryResDto(positionDtos, sharedToken);
	}

	@Override
	public String addNews(TokenUser tokenUser, AddNewsHistoryShareReqDto reqDto) {
		authService.checkDeviceAuth(tokenUser, reqDto.getCarId());
		Pair<Integer, Long> fkId = userService.getResourceFkId(tokenUser);
		HistoryShare historyShare = HistoryShareConvertor.INSTANCE.fromAddNewsHistoryShareReqDto(reqDto);

		String shareNo = UUID.randomUUID().toString().replace("-", "").toLowerCase();
		historyShare.setShareNO(shareNo);
		historyShare.setHours(DateTimeUtil.getTime(reqDto.getStartTime(), reqDto.getEndTime()));
		historyShare.setShareState(1);
		historyShare.setFkIdType(fkId.getFirst());
		historyShare.setFkId(fkId.getSecond());
		historyShare.setCreateTime(DateTimeUtil.getUTCNowTime());
		insert(historyShare);
		return shareNo;
	}

	@Override
	public IPage<HistoryShareResDto> getList(TokenUser tokenUser, GetHistoryShareListReqDto reqDto) {
		GetHistoryShareListDto dto = HistoryShareConvertor.INSTANCE.getHistoryShareListReqDtoToGetHistoryShareListDto(reqDto);
		Pair<Integer, Long> fkId = userService.getResourceFkId(tokenUser);
		dto.setFkIdType(fkId.getFirst());
		dto.setFkId(Objects.nonNull(reqDto.getFkId()) ? reqDto.getFkId() : fkId.getSecond());
		Map<Integer/* 翻译编码 */, String/* 翻译文本 */> translate = languageTransService.translate(ExpiredEnum.TRANS_TYPE, ExpiredEnum.TRANS_CODE_LIST, tokenUser.getLang());

		Page<HistoryShare> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
		IPage<HistoryShare> resPage = historyShareDao.getList(page, dto);
		List<HistoryShare> records = resPage.getRecords();
		if (CollectionUtils.isEmpty(records)) {
			return resPage.convert(HistoryShareConvertor.INSTANCE::toHistoryShareResDto);
		}
		List<Long> carIds = records.stream()
				.map(HistoryShare::getCarId)
				.collect(Collectors.toList());
		List<CarDto> cars = carService.getBaseByCarIds(carIds);
		Map<Long/* carId */, String/* imei */> imeiMap = cars.stream()
				.collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei));
		List<Long> fkIdList = records.stream()
				.map(HistoryShare::getFkId)
				.collect(Collectors.toList());
		Map<Long/* fkId */, String/* fkName */> fkNameMap = CollectionUtils.isEmpty(fkIdList) ? Collections.emptyMap() : userService.getFkNameMap(dto.getFkIdType(), fkIdList);
		String utcNowTime = DateTimeUtil.getUTCNowTime();
		return resPage.convert(historyShare -> getHistoryShareResDto(historyShare, fkNameMap, imeiMap, utcNowTime, translate, null, null));
	}

	@Override
	public void listExport(TokenUser tokenUser, GetHistoryShareListReqDto reqDto, HttpServletResponse response) {
		ServletOutputStream outputStream;
		try {
			EasyExcelUtils.prepareExcelResponse(response);
			outputStream = response.getOutputStream();
		} catch (IOException e) {
			throw new BaseException(SourceErrorType.SERVICE);
		}

		GetHistoryShareListDto dto = HistoryShareConvertor.INSTANCE.getHistoryShareListReqDtoToGetHistoryShareListDto(reqDto);
		Pair<Integer, Long> fkId = userService.getResourceFkId(tokenUser);
		dto.setFkIdType(fkId.getFirst());
		dto.setFkId(Objects.nonNull(reqDto.getFkId()) ? reqDto.getFkId() : fkId.getSecond());
		String utcNowTime = DateTimeUtil.getUTCNowTime();

		Map<Integer/* 翻译编码 */, String/* 翻译文本 */> translate = languageTransService.translate(ExpiredEnum.TRANS_TYPE, ExpiredEnum.TRANS_CODE_LIST, tokenUser.getLang());

		long current = 1;
		long maxPage = 0;
		Page<HistoryShare> page = Page.of(1, EXPORT_BATCH_SIZE);
		IPage<HistoryShareResDto> resPage;
		Map<Long/* carId */, String/* imei */> imeiMap = new HashMap<>();
		ExcelWriter excelWriter = null;
		try {
			excelWriter = EasyExcel.write(outputStream)
					.head(excelHeaderBuilderService.getHistoryShareTableHeaders(tokenUser))
					.build();
			WriteSheet writeSheet = EasyExcel.writerSheet().build();
			do {
				page = page.setCurrent(current++);
				IPage<HistoryShare> historySharePage = historyShareDao.getList(page, dto);
				List<HistoryShare> records = historySharePage.getRecords();
				List<Long> carIds = records
						.stream()
						.map(HistoryShare::getCarId)
						.filter(carId -> !imeiMap.containsKey(carId))
						.collect(Collectors.toList());
				if (!CollectionUtils.isEmpty(carIds)) {
					List<CarDto> cars = carService.getBaseByCarIds(carIds);
					imeiMap.putAll(cars.stream()
							.collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei)));
				}
				List<Long> fkIdList = records.stream()
						.map(HistoryShare::getFkId)
						.collect(Collectors.toList());
				Map<Long/* fkId */, String/* fkName */> fkNameMap = CollectionUtils.isEmpty(fkIdList) ? Collections.emptyMap() : userService.getFkNameMap(dto.getFkIdType(), fkIdList);
				resPage = historySharePage.convert(historyShare -> getHistoryShareResDto(historyShare, fkNameMap, imeiMap, utcNowTime, translate, tokenUser.getTimeZone(), tokenUser.getTimeScale()));
				if (org.apache.commons.collections.CollectionUtils.isNotEmpty(resPage.getRecords())) {
					excelWriter.write(resPage.getRecords(), writeSheet);
				}
				if (maxPage == 0) {
					maxPage = PageUtils.getMaxPage(resPage.getTotal(), EXPORT_BATCH_SIZE);
					page.setSearchCount(false);
				}
			} while (current <= maxPage);
		} finally {
			if (Objects.nonNull(excelWriter)) {
				excelWriter.finish();
			}
		}
	}

    @Override
    public String add(TokenUser tokenUser, AddHistoryShareReqDto reqDto) {
		HistoryShare historyShare = HistoryShareConvertor.INSTANCE.fromAddHistoryShareReqDto(reqDto);
		return add(tokenUser, historyShare);
    }

    @Override
    public String addForTrack(TokenUser tokenUser, AddForTrackReqDto reqDto) {
		String webTrackUrl = domainResolverService.resolveTrackDomain(tokenUser.getEntId(), reqDto.getAppId());
		Integer clientMapType = reqDto.getMapType();
		WebMapType webMapType = ClientMapType.toWebMapType(clientMapType);
		if (Objects.isNull(webMapType)) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		HistoryShare historyShare = HistoryShareConvertor.INSTANCE.fromAddForTrackReqDto(reqDto);
		String shareNo = add(tokenUser, historyShare);
		// http://192.168.100.87:9080/gpstrack/test/index/#/track?maptype=1&lang=cn&shareId=f23e6666698c4723b3e35a367a6e3517&carId=1832314612247166976
		return String.format(webTrackUrl, webMapType.getCode(), reqDto.getLang(), shareNo, reqDto.getCarId());
	}

	@Override
	public String addForTrackShare(TokenUser tokenUser, AddForTrackShareReqDto reqDto) {

		String webTrackShareUrl = domainResolverService.resolveTrackShareDomain(tokenUser.getEntId(), reqDto.getAppId());
		Integer clientMapType = reqDto.getMapType();
		WebMapType webMapType = ClientMapType.toWebMapType(clientMapType);
		if (Objects.isNull(webMapType)) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		CarDto carDto = carService.getByCarId(reqDto.getCarId());
		if (Objects.isNull(carDto)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}

		HistoryShare historyShare = HistoryShareConvertor.INSTANCE.fromAddForTrackShareReqDto(reqDto);
		String baseUrl = String.format(webTrackShareUrl, webMapType.getCode(), reqDto.getLang(), reqDto.getCarId(), carDto.getMachineName(), reqDto.getPointType(), reqDto.getInterval(), reqDto.getTimeFormat());
		String insertUrl = baseUrl + "&startTime=" + reqDto.getStartTime() + "&endTime=" + reqDto.getEndTime();
		historyShare.setShareType(2);
		historyShare.setShareUrl(insertUrl);

		String shareNo = add(tokenUser, historyShare);
		// http://192.168.100.87:9080/gpstrack/test/index/#/trackShare?maptype=1&lang=cn&carId=1832314612247166976&machineName=S5L-000033&pointType=0&interval=3&timeFormat=0&shareId=8965829c4e824692ac48a63150eca471
        return baseUrl + "&shareId=" + shareNo;
	}

	private String add(TokenUser tokenUser, HistoryShare historyShare) {
		authService.checkDeviceAuth(tokenUser, historyShare.getCarId());
		Pair<Integer, Long> fkId = userService.getResourceFkId(tokenUser);

		String utcNowTime = DateTimeUtil.getUTCNowTime();
		String shareNo = UUID.randomUUID().toString().replace("-", "").toLowerCase();
		historyShare.setShareNO(shareNo);
		historyShare.setStartTime(utcNowTime);
		historyShare.setEndTime(DateTimeUtil.addHours(utcNowTime, historyShare.getHours()));
		historyShare.setShareState(1);
		historyShare.setFkIdType(fkId.getFirst());
		historyShare.setFkId(fkId.getSecond());
		historyShare.setCreateTime(utcNowTime);
		insert(historyShare);
		return shareNo;
	}

    private static @NotNull HistoryShareResDto getHistoryShareResDto(HistoryShare historyShare, Map<Long, String> fkNameMap,
																	 Map<Long, String> imeiMap, String utcNowTime,
																	 Map<Integer, String> translate, Integer timeZone, String timeScale) {
		HistoryShareResDto resDto = HistoryShareConvertor.INSTANCE.toHistoryShareResDto(historyShare);
		resDto.setOwnerName(fkNameMap.get(resDto.getFkId()));
		resDto.setImei(imeiMap.get(resDto.getCarId()));
		resDto.setIsExpired(!DateTimeUtil.compare_date(utcNowTime, resDto.getEndTime()));
		resDto.setIsExpiredStr(translate.get(resDto.getIsExpired() ? ExpiredEnum.EXPIRED.getTransCode() : ExpiredEnum.NOT_EXPIRED.getTransCode()));
		if (Objects.nonNull(timeZone)) {
			resDto.setStartTime(com.swd.ljdw.commons.util.DateTimeUtil.convertUtc0ToLocalTime(resDto.getStartTime(), timeZone, timeScale));
			resDto.setEndTime(com.swd.ljdw.commons.util.DateTimeUtil.convertUtc0ToLocalTime(resDto.getEndTime(), timeZone, timeScale));
			resDto.setCreateTime(com.swd.ljdw.commons.util.DateTimeUtil.convertUtc0ToLocalTime(resDto.getCreateTime(), timeZone, timeScale));
		}
		return resDto;
	}

	private Map<String, String> getUrlPramNameAndValue(String url){
		String regEx="(\\?|&+)(.+?)=([^&]*)";//匹配参数名和参数值的正则表达式
		Pattern p = Pattern.compile(regEx);
		Matcher m = p.matcher(url);
		Map<String, String> paramMap = new LinkedHashMap<String, String>();
		while(m.find()){
			String paramName = m.group(2);//获取参数名
			String paramVal=m.group(3);//获取参数值
			paramMap.put(paramName, paramVal);
		}
		return paramMap;
	}

}