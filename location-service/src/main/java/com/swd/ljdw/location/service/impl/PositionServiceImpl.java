package com.swd.ljdw.location.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.AtomicDouble;
import com.swd.ljdw.api.feign.alarm.RemoteStealIntervalsService;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.helper.BluetoothHelper;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;
import com.swd.ljdw.api.pojo.alarm.StealIntervalsReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.general.ExportHandleResult;
import com.swd.ljdw.api.pojo.general.ExportResult;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.api.pojo.general.qimen.RemoteTrail;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarDTO;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarVO;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.business.StopDetailResDto;
import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.ExDataDTO;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemoteMileageAnalysisResp;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.VoltageAnalysisReqDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.PointTypeTranslate;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.pojo.translate.AccStatusTableTras;
import com.swd.ljdw.commons.pojo.translate.DistanceStaTableHeaders;
import com.swd.ljdw.commons.pojo.translate.StaOilExportTableHeaders;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.location.constant.ExportTraceParamEnum;
import com.swd.ljdw.location.constant.FuelTankTypeEnum;
import com.swd.ljdw.location.constant.OilCalibrationStatusEnum;
import com.swd.ljdw.location.convertor.BluetoothPositionConvertor;
import com.swd.ljdw.location.convertor.PositionConvertor;
import com.swd.ljdw.location.entity.dto.business.AuxiliaryTank;
import com.swd.ljdw.location.entity.dto.business.BussinessDaySta;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsDto;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;
import com.swd.ljdw.location.entity.dto.business.DrivingAnalysisDto;
import com.swd.ljdw.location.entity.dto.business.DrivingAnalysisVo;
import com.swd.ljdw.location.entity.dto.business.OilOverViewDto;
import com.swd.ljdw.location.entity.dto.business.OilOverViewVo;
import com.swd.ljdw.location.entity.dto.business.OilSta;
import com.swd.ljdw.location.entity.dto.business.OilStaBo;
import com.swd.ljdw.location.entity.dto.business.OilStaReq;
import com.swd.ljdw.location.entity.dto.business.OilVolumeRes;
import com.swd.ljdw.location.entity.dto.business.OverSpeedDetails;
import com.swd.ljdw.location.entity.dto.business.OverSpeedStaV2VO;
import com.swd.ljdw.location.entity.dto.business.RefuelSta;
import com.swd.ljdw.location.entity.dto.business.SingleCarAlarmStaDto;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;
import com.swd.ljdw.location.entity.dto.mileage.*;
import com.swd.ljdw.location.entity.dto.position.HistoricalTrackSegmentDTO;
import com.swd.ljdw.location.entity.dto.position.HistoryTraceReq;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.dto.position.PositionTempVO;
import com.swd.ljdw.location.entity.dto.position.PositionView;
import com.swd.ljdw.location.entity.dto.third.CarReq;
import com.swd.ljdw.location.entity.dto.third.Coordinate;
import com.swd.ljdw.location.entity.dto.third.ExcelBaseDto;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.dto.third.OilDTO;
import com.swd.ljdw.location.entity.dto.third.PagableVO;
import com.swd.ljdw.location.entity.fleet.FleetTrackSharingReq;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisVO;
import com.swd.ljdw.location.feign.dto.AlarmCarStaDto;
import com.swd.ljdw.location.feign.dto.AlarmDrivingSta;
import com.swd.ljdw.location.feign.dto.CarAlarmSwitchDto;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import com.swd.ljdw.location.feign.dto.CarStatusDto;
import com.swd.ljdw.location.feign.service.CarAlarmSwitchService;
import com.swd.ljdw.location.feign.service.CarOilService;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.CarStatusService;
import com.swd.ljdw.location.feign.service.DeviceService;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import com.swd.ljdw.location.feign.service.MachineAlarmService;
import com.swd.ljdw.location.feign.service.SpeedDetailsRecordService;
import com.swd.ljdw.location.feign.service.UserService;
import com.swd.ljdw.location.mapper.loc.DrivingAnalysisArchiveDao;
import com.swd.ljdw.location.mapper.tdengine.BluetoothPositionTdengineDao;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.CarPowerStatisticsService;
import com.swd.ljdw.location.service.ExcelHeaderBuilderService;
import com.swd.ljdw.location.service.LanguageTransService;
import com.swd.ljdw.location.service.MapService;
import com.swd.ljdw.location.service.MileageConvertService;
import com.swd.ljdw.location.service.MileageService;
import com.swd.ljdw.location.service.OilVolumeAnalysisService;
import com.swd.ljdw.location.service.OilVolumeService;
import com.swd.ljdw.location.service.PositionArchiveService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.VersionService;
import com.swd.ljdw.location.service.fleet.impl.HistoryFilterWebUtil;
import com.swd.ljdw.location.service.tree.AuthService;
import com.swd.ljdw.location.util.ACCUtil;
import com.swd.ljdw.location.util.DirectionUtil;
import com.swd.ljdw.location.util.DistanceStaUtil;
import com.swd.ljdw.location.util.ExDataUtil;
import com.swd.ljdw.location.util.ExportPDFUtils;
import com.swd.ljdw.location.util.HistoryFilterUtil;
import com.swd.ljdw.location.util.ListUtils;
import com.swd.ljdw.location.util.LogUtil;
import com.swd.ljdw.location.util.MapUtils;
import com.swd.ljdw.location.util.NumberUtils;
import com.swd.ljdw.location.util.OilStatisticsHandler;
import com.swd.ljdw.location.util.OilStatisticsUtils;
import com.swd.ljdw.location.util.PositionBusinessUtil;
import com.swd.ljdw.location.util.RefectUtils;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.ValidatorUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("positionService")
@Slf4j
public class PositionServiceImpl implements PositionService {

	@Autowired
	private PositionTdengineDao positionTdengineDao;
	@Autowired
	private TdenginePositionServiceImpl tdenginePositionService;
	@Autowired
	private CarService carService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private CarAlarmSwitchService carAlarmSwitchService;
	@Autowired
	private CarStatusService carStatusService;
	@Autowired
	private CarOilService carOilService;
	@Autowired
	private ExcelHeaderBuilderService excelHeaderBuilderService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private DrivingAnalysisArchiveDao drivingAnalysisArchiveDao;
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private HistoryFilterWebUtil historyFilterWebUtil;
	@Autowired
	private UserService userService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private PositionArchiveService positionArchiveService;
	@Autowired
	private MapService mapService;
	@Autowired
	private MachineAlarmService machineAlarmService;
	@Value("${findPos.count}")
	private Integer findPosCount;
	@Value("${findPos.timeRange}")
	private Integer findPosTimeRange;
	@Value("${geokey.tencentKey}")
	private String tencentKey;
	@Autowired
	private CarPowerStatisticsService carPowerStatisticsService;
	@Autowired
	private RedisTemplate redisTemplate;
	@Autowired
	private MileageConvertService mileageConvertService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private AuthService authService;
	@Autowired
	private OilVolumeAnalysisService oilVolumeAnalysisService;
	@Autowired
	private OilStatisticsUtils oilStatisticsUtils;
	@Autowired
	private RemoteStealIntervalsService remoteStealIntervalsService;
	@Autowired
	private RemoteCarFunctionService carFunctionService;
	@Value("${oil.refuelingRate}")
	private String defaultRate;
	@Value("${oil.refuelingTotal}")
	private String defaultTotal;
	@Autowired
	private OilStatisticsHandler oilStatisticsHandler;
	@Qualifier("locationThreadPool")
	@Resource
	private ThreadPoolTaskExecutor threadPoolTaskExecutor;
	@Autowired
	private PositionTotalArchiveService positionTotalArchiveService;
	@Autowired
	private SpeedDetailsRecordService speedDetailsRecordService;
	@Autowired
	private RemoteEnterpriseService remoteEnterpriseService;
	@Autowired
	private VersionService versionService;
	@Autowired
	private BluetoothPositionTdengineDao bluetoothPositionTdengineDao;
	@Autowired
	private RemoteCarBluetoothService remoteCarBluetoothService;
	@Autowired
	private OilVolumeService oilVolumeService;

	@Autowired
	private MileageService mileageService;
	@Value("${tdengine.pos.filterDay:180}")
	private Integer posFilterDay;
	@Autowired
	private BluetoothHelper bluetoothHelper;

	/**
	 * 构造字符串
	 */
	private String getArrayListString(List<String> paramList) {
		StringBuffer result = new StringBuffer();
		for (int i = 0, length = paramList.size(); i < length; i++) {
			result.append("'" + "imei_" +paramList.get(i) + "'");
			if (i != (length - 1)) {
				result.append(",");
			}
		}
		return result.toString();
	}

	/**
	 * 构造字符串
	 */
	private String getArrayListMacString(List<String> paramList) {
		StringBuffer result = new StringBuffer();
		for (int i = 0, length = paramList.size(); i < length; i++) {
			result.append("'" + "mac_bluetooth_" +paramList.get(i).toLowerCase() + "'");
			if (i != (length - 1)) {
				result.append(",");
			}
		}
		return result.toString();
	}

	@Override
	public List<PositionView> queryOilByImei(String imei, String startTime, String endTime) {
		List<PositionView> statisDataList = new ArrayList<PositionView>();
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("like", "'%ov=%'");
		Long startTimeLong = System.currentTimeMillis();
		List<Position> positionsOri = Collections.emptyList();
		try {
			positionsOri= positionTdengineDao.getExDataByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		Long endTimeLong = System.currentTimeMillis();
		log.info("queryOilByImei查询油量统计数量"+positionsOri.size()+";查询耗时"+(endTimeLong-startTimeLong));
		if(positionsOri==null||positionsOri.size()==0) {
			return statisDataList;
		}
		//一条或者2条数据直接转换返回
		if(positionsOri.size()<=2) {
			for(Position curPos:positionsOri) {
				PositionView statisData = ExDataUtil.exDataParse(curPos);
				statisData = statisData==null?new PositionView():statisData;

				if(statisData.getOil()!=null||statisData.getOil1()!=null) {
					statisDataList.add(statisData);
				}
			}
			return statisDataList;
		}
		//多条数据的过滤处理
		List<Position> dataFilterList = new ArrayList<Position>(positionsOri.size());
		for(int i=0;i<positionsOri.size();i++) {
			PositionView statisData = new PositionView();
			Position curPos = positionsOri.get(i);
			//第一条有效数据；最后一条数据直接保留
			if(statisDataList.size()==0||i==positionsOri.size()-1) {
				statisData = ExDataUtil.exDataParse(curPos);
				if(statisData==null) {
					continue;
				}
				if(statisData.getOil()!=null||statisData.getOil1()!=null) {
					statisDataList.add(statisData);
					dataFilterList.add(curPos);
				}
				continue;
			}
			//中间数据，连续相同的值（±3）保留最后一条数据
			Position prePos = dataFilterList.get(dataFilterList.size()-1);
			PositionView prePosView = ExDataUtil.exDataParse(prePos);
			prePosView = prePosView==null?new PositionView():prePosView;
			PositionView curPosView = ExDataUtil.exDataParse(curPos);
			curPosView = curPosView==null?new PositionView():curPosView;

			Integer preValue = prePosView.getOil();
			Integer curValue = curPosView.getOil();
			if(preValue!=null&&curValue!=null&&Math.abs(curValue-preValue)>3) {
				statisData.setOil(curValue);
			}
			Integer preValue1 = prePosView.getOil1();
			Integer curValue1 = curPosView.getOil1();
			if(preValue1!=null&&curValue1!=null&&Math.abs(curValue1-preValue1)>3) {
				statisData.setOil1(curValue1);
			}
			if(statisData.getOil()!=null||statisData.getOil1()!=null) {
				BeanUtils.copyProperties(curPos, statisData);
				statisDataList.add(statisData);
				dataFilterList.add(curPos);
			}
		}
		log.info("原始数据量"+positionsOri.size()+";过滤后的数据量"+statisDataList.size());
		return statisDataList;
	}

	/**
	 * 旧版再用， 字段变更导致！app端不更新不能用
	 * @author: saiuna
	 * @Date: 2020/9/18  14:07
	 */
	@Override
	public List<PositionView> queryTempByImei(String imei, String startTime, String endTime) {
		List<PositionView> statisDataList = new ArrayList<PositionView>();
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("like", "'%t=%'");
		params.put("notLike", "'%;st=%'");
		Long startTimeLong = System.currentTimeMillis();
		List<Position> positionsOri = Collections.emptyList();
		try {
			positionsOri= positionTdengineDao.getExDataByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		Long endTimeLong = System.currentTimeMillis();
		log.info("queryTempByImei查询温度统计数量"+positionsOri.size()+";查询耗时"+(endTimeLong-startTimeLong));
		if(positionsOri==null||positionsOri.size()==0) {
			return statisDataList;
		}
		//一条或者2条数据直接转换返回
		if(positionsOri.size()<=2) {
			for(Position curPos:positionsOri) {
				PositionView statisData = ExDataUtil.exDataParse(curPos);
				statisData = statisData==null?new PositionView():statisData;

				if(statisData.getTemperature()!=null) {
					statisDataList.add(statisData);
				}
			}
			return statisDataList;
		}
		//多条数据的过滤处理
		List<Position> dataFilterList = new ArrayList<Position>(positionsOri.size());
		for(int i=0;i<positionsOri.size();i++) {
			Position curPos = positionsOri.get(i);
			PositionView statisData = new PositionView();
			//第一条有效数据；最后一条数据直接保留
			if(dataFilterList.size()==0||i==positionsOri.size()-1) {
				statisData = ExDataUtil.exDataParse(curPos);
				statisData = statisData==null?new PositionView():statisData;
				if(statisData.getTemperature()!=null) {
					statisDataList.add(statisData);
					dataFilterList.add(curPos);
				}
				continue;
			}
			//中间数据，连续相同的值保留最后一条数据
			Position prePos = dataFilterList.get(dataFilterList.size()-1);
			PositionView prePosView = ExDataUtil.exDataParse(prePos);
			prePosView = prePosView==null?new PositionView():prePosView;
			PositionView curPosView = ExDataUtil.exDataParse(curPos);
			curPosView = curPosView==null?new PositionView():curPosView;
			Integer preValue = prePosView.getTemperature();
			Integer curValue = curPosView.getTemperature();
			if(preValue!=null&&curValue!=null&&Math.abs(curValue-preValue)>0) {
				statisData.setTemperature(curValue);
			}
			if(statisData.getTemperature()!=null) {
				BeanUtils.copyProperties(curPos, statisData);
				statisDataList.add(statisData);
				dataFilterList.add(curPos);
			}
		}
		log.info("原始数据量"+positionsOri.size()+";过滤后的数据量"+statisDataList.size());
		return statisDataList;
	}

	@Override
	public List<PositionTempVO> queryTempByImeiFour(String imei, String startTime, String endTime) {
		List<PositionTempVO> statisDataList = new ArrayList<>();
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("like", "'%t=%'");
		params.put("notLike", "'%;st=%'");
		Long startTimeLong = System.currentTimeMillis();
		List<Position> positionsOri = Collections.emptyList();
		try {
			positionsOri = positionTdengineDao.getExDataByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		Long endTimeLong = System.currentTimeMillis();
		log.info("queryTempByImei查询温度统计数量" + positionsOri.size() + ";查询耗时" + (endTimeLong - startTimeLong));
		if (positionsOri == null || positionsOri.size() == 0) {
			return statisDataList;
		}
		//一条或者2条数据直接转换返回
		if (positionsOri.size() <= 2) {
			for (Position curPos : positionsOri) {
				PositionTempVO statisData = ExDataUtil.autoParseExDataPosition(curPos);
				statisData = statisData == null ? new PositionTempVO() : statisData;
				if (statisData.getTemperature() != null) {
					statisDataList.add(statisData);
				}
			}
			return statisDataList;
		}
		//多条数据的过滤处理
		Integer preVal = 0;
		Integer currentVal = 0;
		int repeat = 0;
		boolean filter = true;
		// use dp please !!
		for (int i = 0; i < positionsOri.size(); i++) {
			Position curPos = positionsOri.get(i);
			PositionTempVO statisData = ExDataUtil.autoParseExDataPosition(curPos);
			//第一条有效数据；最后一条数据直接保留
			if (i == 0 || i == positionsOri.size() - 1) {
				preVal = getTempSum(statisData);
				statisDataList.add(statisData);
				continue;
			}
			//中间数据，连续相同的值保留最后一条数据
			currentVal = getTempSum(statisData);
			//默认去除连续的的20条， 间隔20条后再比较
			if (currentVal.equals(preVal) && filter){
				filter = (repeat++ == 20) ? !filter : filter;
				continue;
			}
			if (!filter) {
				filter = (repeat++ == 40) ? !filter : filter;
				if (filter) {
					repeat = 0;
				}
			}
			preVal = currentVal;
			statisDataList.add(statisData);
		}
		log.info("原始数据量" + positionsOri.size() + ";过滤后的数据量" + statisDataList.size());
		return statisDataList;
	}

	public Integer getTempSum(PositionTempVO positionTempVO) {
		Integer sumTemp = 0;
		if (Objects.isNull(positionTempVO)){
			return sumTemp;
		}
		int tempCount = positionTempVO.getTempCount();
		for (int i = 0; i < tempCount; i++) {
			Integer temp = RefectUtils.dynamicGet(positionTempVO, "temperature" + i);
			if (temp != null) {
				sumTemp += temp;
			}
		}
		return sumTemp;
	}

	@Override
	public List<PositionView> getHistoryPosition(String imei, String startTime, String endTime, Integer mapType, Boolean filter, CarDto car) {
		List<PositionView> positionsView = new ArrayList<PositionView>();
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> positionsOri = Collections.emptyList();
		try {
			positionsOri= tdenginePositionService.getByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		List<Position> positions = positionsOri;
		/**轨迹过滤*/
		if(filter){
			positions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positionsOri, 180L, false);
		}
		if(positions==null||positions.size()==0) {
			return positionsView;
		}
		String[][] mappers = {{"v","voltage"},
				{"power","power"},
				{"t","temperature"},
				{"ob","oilPercent"},
				{"ov","oil"},
				{"ob1","oil1Percent"},
				{"ov1","oil1"},
				{"s","accStatus"},
				{"st","statusTime"},
				{"res","resistance"}};
		for(Position position:positions) {
			PositionView positionView = new PositionView();
			//解析扩展字段
			Map<String,Object> exDataMap = new HashMap<>();
			String exData = position.getExData();
			if(CharSequenceUtil.isBlank(exData)) {
				continue;
			}
			String[] exDataArray = exData.split(";");
			for(String exDataPair:exDataArray) {
				String[] pair = exDataPair.split("=");
				if("st".equals(pair[0])) {
					exDataMap.put(pair[0], DateTimeUtil.getUTCNowTime(Long.parseLong(pair[1])));
				}else {
					exDataMap.put(pair[0], pair[1]);
				}
			}
			//转换字段名称
			JSONObject exDataJO = new JSONObject();
			for(String[] mapper:mappers) {
				if(exDataMap.get(mapper[0])!=null) {
					exDataJO.put(mapper[1], exDataMap.get(mapper[0]));
				}
			}
			BeanUtils.copyProperties(position, positionView);
			PositionView source = JSONObject.toJavaObject(exDataJO, PositionView.class);
			BeanUtil.copyProperties(source,positionView);
			positionsView.add(positionView);
		}
		if(!mapType.equals(MapConstant.MAP_ORI)) {
			calibrateService.calPosition(positions, mapType);
		}
		return positionsView;
	}

	@Override
	public List<Position> queryHistory(TrackParamDto trackParamDto,CarDto car) {
		String startTime = trackParamDto.getStartTime();
		String endTime = trackParamDto.getEndTime();
		Integer mapType = trackParamDto.getMapType();
		endTime = DateTimeUtil.getCorrectTime(endTime);
		startTime = DateTimeUtil.getCorrectTime(startTime);
//		Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
//		if (diffDays < 0 || diffDays > 31) {
//			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
//		}
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		if (trackParamDto.getContainStopPoint()==null){
			trackParamDto.setContainStopPoint(false);
		}
//		String imei = trackParamDto.getImei();
//		Integer machineType = trackParamDto.getMachineType();
//		List<Position> positions = getByImeiAndTime(imei, startTime, endTime, mapType); //查询轨迹
//		positions = HistoryFilterUtil.filterPositionByPointType(positions, trackParamDto.getPointType());
//		List<Position> trackPositions = HistoryFilterUtil.filterPosition(trackParamDto.getFilter(), machineType, positions, trackParamDto.getInterval(), false);

		List<Position> trackPositions = mileageService.getRealTimePositionData(startTime, endTime, car, mapType,
				trackParamDto.getFilter(), trackParamDto.getPointType(), trackParamDto.getInterval(), trackParamDto.getContainStopPoint());
		return trackPositions;
	}

	@Override
	public List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> positions = Collections.emptyList();
		try {
			positions = tdenginePositionService.getByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine getByImeiAndTime error params:{}", JSON.toJSONString(params), ex);
		}
		if(CollectionUtils.isNotEmpty(positions) && Objects.nonNull(mapType)){
			//轨迹校准
			calibrateService.calPosition(positions, mapType);
		}
		return positions;
	}

	@Override
	public List<Position> queryTemperature(String imei, String startTime, String endTime, Integer mapType) {
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("position", true);
		List<Position> positions= new ArrayList<>();
		try {
			positions= tdenginePositionService.getByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		if(positions.size()>0&&mapType!=null){
			calibrateService.calPosition(positions, mapType);
		}
		return positions;
	}

	@Override
	public List<Position> queryTemperature(PositionHistoryReqDto reqDto, TokenUser userDtoToken){
		String startTime = reqDto.getStartTime();
		String endTime = reqDto.getEndTime();
		Integer mapType = reqDto.getMapType() == null?MapConstant.MAP_BAIDU:reqDto.getMapType();
		//校验
		reqDto.setCarId(UserUtils.singleDevice(userDtoToken)?userDtoToken.getUserId():reqDto.getCarId());
		Assert.notNull(reqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		CarDto car = carService.getByCarId(reqDto.getCarId());
		Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
		endTime = DateTimeUtil.getCorrectTime(endTime);
		startTime = DateTimeUtil.getCorrectTime(startTime);
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
		List<Position> statisDataList = this.queryTemperature(car.getImei(), startTime, endTime, mapType);
		//时间间隔为秒
		if (reqDto.getInterval() != null && reqDto.getInterval() > 0) {
			statisDataList = timeIntervalFilterFast(statisDataList, reqDto.getInterval());
		}
		//校验经纬度
		for (Position pos : statisDataList) {
			if (pos.getLat() != null && pos.getLon() != null) {
				Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
				pos.setLatc(coor.getLatc());
				pos.setLonc(coor.getLonc());
			}
		}
		if (statisDataList == null || statisDataList.isEmpty()) {
			return new ArrayList<>(0);
		}
		//S13-B需要把GPS定位显示为北斗定位
		PositionBusinessUtil.pointTypeCustom(statisDataList, car.getMachineType());
		//S116-B过滤连续速度为0的定位点，只保留第一个
		PositionBusinessUtil.filterStillPosition(statisDataList, car.getMachineType());
		return statisDataList;
	}

	@Override
	public List<MileageDaySta> overSpeedCountStaByDay(String imei, String startTime, String endTime, Integer timeZoneSecond) {
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("timeZoneSecond", timeZoneSecond * 1000);
		List<MileageDaySta> mileageDayStas = Collections.emptyList();
		try {
			mileageDayStas = positionTdengineDao.overSpeedCountStaByDay(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}

		return mileageDayStas;
	}



	@Override
	public List<MileageDaySta> overSpeedStaByDayAndTimeZone(List<String> imeis, String startTime, String endTime, Integer timeZoneSecond) {
		Map<String,Object> params= new HashMap<>();
		params.put("imeis", getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("timeZoneSecond", timeZoneSecond * 1000);
		List<MileageDaySta> mileageDayStas = Collections.emptyList();
		try {
			mileageDayStas = positionTdengineDao.overSpeedStaByDayAndTimeZone(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		if(CollUtil.isEmpty(mileageDayStas)){
			return Collections.emptyList();
		}
		Map<String,Integer> map = new HashMap<>();
		for(MileageDaySta sta:mileageDayStas){
			String day = sta.getDay();
			Integer integer = map.get(day);
			if(integer == null){
				map.put(day,1);
			}else {
				integer ++;
				map.put(day,integer);
			}
		}
		List<MileageDaySta> result = new ArrayList<>();
		for(Map.Entry<String, Integer> entry : map.entrySet()){
			MileageDaySta sta = new MileageDaySta();
			sta.setDay(entry.getKey());
			sta.setOverSpeedCount(entry.getValue());
			result.add(sta);
		}
		return CollUtil.sort(result, Comparator.comparing(MileageDaySta::getDay));
	}



	@Override
	public List<Position> getOverSpeedDetail(String imei, String startTime, String endTime,Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		return positionTdengineDao.getOverSpeedDetail(params);
	}

	@Override
	public List<StopDetail> getStopDetail(String imei, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopTime) {
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("acc", acc);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		params.put("stopTime", stopTime);
		return positionTdengineDao.getStopDetail(params);
	}

	@Override
	public List<Position> getOverSpeedDetail(Long carId, String startTime, String endTime,Integer pageSize, Integer pageIndex) {
		String imei=carService.getImei(carId);
		return getOverSpeedDetail(imei,startTime,endTime,pageSize,pageIndex);
	}

    @Override
    public List<MileageDaySta> mileageStaByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        CarDto car = carService.getByCarId(carId);
        if (null == car) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }

        /** 加载超速告警开关和值 */
        CarAlarmSwitchDto carAlarmSwitchDto = carAlarmSwitchService.getByCarIdAndType(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        if (carAlarmSwitchDto == null) {
            car.setOverSpeedSwitch(false);
            car.setOverSpeedValue(120.0);
        } else {
            car.setOverSpeedSwitch(carAlarmSwitchDto.getIsOpen());
            /** 判断是否是数字 */
            if (NumberUtils.isNumericzidai(carAlarmSwitchDto.getValue())) {
                car.setOverSpeedValue(Double.parseDouble(carAlarmSwitchDto.getValue()));
            } else {
                car.setOverSpeedValue(120.0);
            }
        }
        Double overSpeedValue = car.getOverSpeedValue() == null ? 0.0 : car.getOverSpeedValue();
        List<MileageDayStaFullInfoDto> mileageDayStaFullInfos;
        if (MachineTypeID.oilStatisticMachineType.contains(car.getMachineType())) {
            // 归档油量
//            mileageDayStaFullInfos = mileageService.staMileageFullInfoByDayExceptOil(car.getCarId(), startTime, endTime, timeZoneSecond);
			mileageDayStaFullInfos = mileageService.getSingleCarDataOverviewByDay(car.getImei(), startTime, endTime, null, timeZoneSecond,true);
			Map<String, Double> dailyFuelConsumption = oilVolumeService.getDailyFuelConsumption(car.getCarId(), startTime, endTime, timeZoneSecond);
			mileageDayStaFullInfos.forEach(v -> {
				double fuel = Objects.isNull(dailyFuelConsumption.get(v.getDay())) ? 0D : dailyFuelConsumption.get(v.getDay());
				v.setFuelConsumptionSum(fuel);
			});
        } else {
//            mileageDayStaFullInfos = mileageService.staMileageFullInfoByDay(car.getCarId(), startTime, endTime, timeZoneSecond);
			mileageDayStaFullInfos = mileageService.getSingleCarDataOverviewByDay(car.getImei(), startTime, endTime, null, timeZoneSecond,true);
			List<Position> mileagePositions = mileageService.getRealTimePositionData(startTime, endTime, car);
			// 沿用之前的油量统计
			Double fuelConsumption = car.getFuelConsumption();
			MileageDto mileageDto = new MileageDto(car.getImei(), fuelConsumption, null, null, timeZoneSecond);
			Map<String, Double> dailyFuelConsumption = oilVolumeService.getOldVersionDailyFuelConsumption(mileagePositions, mileageDto, mileageDayStaFullInfos);
			mileageDayStaFullInfos.forEach(v -> {
				double fuel = Objects.isNull(dailyFuelConsumption.get(v.getDay())) ? 0D : dailyFuelConsumption.get(v.getDay());
				v.setFuelConsumptionSum(fuel);
			});
		}
        return mileageDayStaFullInfos.stream()
                .map(v -> {
                    MileageDaySta mileageDaySta = new MileageDaySta();
                    mileageDaySta.setCarId(car.getCarId());
                    mileageDaySta.setDay(v.getDay());
                    mileageDaySta.setMachineName(car.getMachineName());
                    mileageDaySta.setMachineType(car.getMachineType());
                    mileageDaySta.setImei(car.getImei());
                    mileageDaySta.setMileage(v.getMileage());
                    mileageDaySta.setOverSpeedCount(v.getOverSpeedCount());
                    mileageDaySta.setStopCount(v.getStopCount());
                    mileageDaySta.setFuelConsumptionSum(v.getFuelConsumptionSum());
                    mileageDaySta.setOverSpeedValue(overSpeedValue);
                    return mileageDaySta;
                }).collect(Collectors.toList());
    }

	private Map<String, Double> getOilV3(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
		Map<String, Double> oils = new HashMap<>();
		// 查询油量统计归档表
		LambdaQueryWrapper<OilVolumeAnalysis> queryWrapper = Wrappers.lambdaQuery(OilVolumeAnalysis.class);
		queryWrapper.eq(OilVolumeAnalysis::getCarId,carId)
				.ge(OilVolumeAnalysis::getPointDt, startTime)
				.le(OilVolumeAnalysis::getPointDt, endTime)
				.orderByAsc(OilVolumeAnalysis::getPointDt);
		List<OilVolumeAnalysis> list = oilVolumeAnalysisService.list(queryWrapper);
		// 过滤油量为 0 的统计记录
		List<OilVolumeAnalysis> volumeAnalyses = list.stream()
				.filter(item -> !Objects.isNull(item.getOil()) && item.getOil() != 0)
				.collect(Collectors.toList());

		Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = volumeAnalyses.stream()
				.collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));

		// 主油箱数据异步任务
		CompletableFuture<OilVolumeRes> mainFuelTankFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);
		});

		// 副油箱数据异步任务
		CompletableFuture<OilVolumeRes> dropTanksFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);
		});

		// 等待所有异步任务完成
		CompletableFuture<?> allOf = CompletableFuture.allOf(mainFuelTankFuture, dropTanksFuture);

		List<List<OilVolumeAnalysis>> stealOilSection = new ArrayList<>();
		try {
			// 等待所有异步任务完成
			allOf.get();
			// 获取主油箱结果
			OilVolumeRes oilStatisticsRes = mainFuelTankFuture.get();
			// 获取副油箱结果（如果副油箱任务存在）
			OilVolumeRes dropTanksStatisticsRes = dropTanksFuture.get();
			// 合并主副油箱减油区间
			stealOilSection.addAll(oilStatisticsRes.getStealOilSection());
			stealOilSection.addAll(dropTanksStatisticsRes.getStealOilSection());
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException("Error while processing oil volume analysis", e);
		}
		// 主油箱统计分析数据
		//List<OilVolumeAnalysis> oilEfficientPointSta = oilStatisticsRes.getOilEfficientPointSta();
		stealOilSection.forEach(stealOil->{
			for(int i = 0; i< stealOil.size(); i++){
				try {
					if(i == 0 ){
						continue;
					}
					OilVolumeAnalysis lastOilVolumeAnalysis = stealOil.get(i);
					OilVolumeAnalysis nextOilVolumeAnalysis = stealOil.get(i-1);
					double oilDiff = 0.0;
					if (lastOilVolumeAnalysis.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
						// 获取两者之前的油量差
						oilDiff = nextOilVolumeAnalysis.getOil() - lastOilVolumeAnalysis.getOil();
					} else {
						oilDiff = nextOilVolumeAnalysis.getOil1() - lastOilVolumeAnalysis.getOil1();
					}
					final String date = DateTimeUtil.converUtC0ToLoaclTime(lastOilVolumeAnalysis.getPointDt(), timeZoneSecond).substring(0, 10);
					if(oils.get(date) == null){
						oils.put(date, oilDiff);
					}else {
						final Double lastOil = oils.get(date);
						oils.put(date, oilDiff+lastOil);
					}
				}catch (Exception e){
					log.error("calculate oil Exception", e);
				}
			}
		});
		return oils;
	}

	/**
	 *  获取油量统计
	 *  2021-12-06 modify by zzc 与里程回放逻辑保持一致
	 * @param
	 * @return
	 * @Author: saiuna
	 * @date 2020/11/5 17:43
	 */
	private List<MileageDaySta> getMileageDaySta(MileageDto mileageDto, CarDto car) {
		Map<String,Object> params = new HashMap<>();
		params.put("imei", mileageDto.getImei());
		params.put("startTime", mileageDto.getStartTime());
		params.put("endTime", mileageDto.getEndTime());
		List<Position> positionDB = Collections.emptyList();
		try {
			positionDB = tdenginePositionService.getByImeiAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		positionDB = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positionDB, 180L, false);
		return DistanceStaUtil.getMileageDaySta(positionDB, mileageDto);
	}

	/**
	 * 不含油量统计
	 * @author saiuna
	 * @Date: 2021/3/2  14:32
	 */
	private List<MileageDaySta> getMileageByDay(MileageDto mileageDto, List<CarDto> cars) {
		if (CollUtil.isEmpty(mileageDto.getImeis())) {
			return Collections.emptyList();
		}
		Map<String,Object> params = new HashMap<>();
		params.put("imeis", getArrayListString(mileageDto.getImeis()));
		params.put("startTime", mileageDto.getStartTime());
		params.put("endTime", mileageDto.getEndTime());
		List<Position> positionsDB = Collections.emptyList();
		try {
			positionsDB = positionTdengineDao.getByImeisAndTime(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		/** 按imei分组 */
		Map<String, List<Position>> imeiMap = new HashMap<>();
		List<Position> subPos;
		for (Position position : positionsDB) {
			if (imeiMap.get(position.getImei()) == null){
				subPos = new ArrayList<>();
				imeiMap.put(position.getImei(), subPos);
			}else {
				subPos = imeiMap.get(position.getImei());
			}
			subPos.add(position);
		}
		/**按imei过滤*/
		Map<String, CarDto> carMap = cars.stream().collect(Collectors.toMap(CarDto::getImei, car -> car, (v1, v2) -> v1));
		Map<String, MileageDaySta> allImeiMileageByDayMap = new HashMap<>();
		List<MileageDaySta> mileageDayStaList;
		for (String imei : imeiMap.keySet()) {
			subPos = HistoryFilterUtil.filterPositionByPointType(imeiMap.get(imei), PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
			subPos = HistoryFilterUtil.filterPosition(Boolean.TRUE, carMap.get(imei).getMachineType(), subPos, 180L, false);
			mileageDayStaList = DistanceStaUtil.mileageAndStopCountDaySta(subPos, mileageDto.getTimeZoneSecond());
			for (MileageDaySta mileageDaySta : mileageDayStaList) {
				MileageDaySta sta = allImeiMileageByDayMap.get(mileageDaySta.getDay());
				if(sta == null){
					allImeiMileageByDayMap.put(mileageDaySta.getDay(), mileageDaySta);
				}else {
					sta.setMileage(mileageDaySta.getMileage() + sta.getMileage());
					sta.setStopCount(mileageDaySta.getStopCount());
				}
			}
		}
		return new ArrayList<>(allImeiMileageByDayMap.values());
	}


	@Override
	public List<GroupByCarSta> getOverSpeedGroupByImei(List<String> imeis, String startTime, String endTime) {
		if (CollectionUtils.isEmpty(imeis)) {
			return Collections.emptyList();
		}
		Map<String,Object> params=new HashMap<>();
		params.put("imeis", getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		return positionTdengineDao.getOverSpeedGroupByImei(params);
	}

	@Override
	public Integer getOverSpeedCountByImei(List<String> imeis, String startTime, String endTime) {
		Map<String,Object> params=new HashMap<>();
		params.put("imeis", getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		return positionTdengineDao.getOverSpeedCountByImei(params);
	}


	/**
	 *使用原始数据过滤后进行统计
	 */
	@Override
	public List<GroupByCarSta> getMileageImeiSta(List<String> imeis, String startTime, String endTime) {
		Map<String,Object> params = new HashMap<>();
		params.put("imeis", getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> positionsDB = Lists.newArrayList();
//		for (String imei : imeis) {
			try {
//				String tbName = buildTbName((String) params.get("imeis"));
//				params.put("imeis", tbName);
//				params.put("imei", imei);
				List<Position> positionsDBTemp = positionTdengineDao.getByImeisAndTime(params);
				if (CollectionUtils.isNotEmpty(positionsDBTemp)){
					positionsDB.addAll(positionsDBTemp);
				}
			} catch (Exception ex) {
				log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex);
			}
//		}
		List<GroupByCarSta> mileageImeiStaList = DistanceStaUtil.mileageImeiSta(positionsDB);
		return mileageImeiStaList;
	}



	@Override
	public List<StatusStaOverview> getStaOverview(List<CarDto> cars, String startTime, String endTime) {
		List<StatusStaOverview> statusStaOverviews= new ArrayList<>();
		/**获取用户车辆列表*/
		Map<Long,String> carIdImeiMap= new HashMap<>();
		List<String> imeis= new ArrayList<>();
		Map<Long, Object> carIdFuelMap=new HashMap<>();
		if(cars.size() == 0){
			return statusStaOverviews;
		}
		for(CarDto car:cars){
			carIdImeiMap.put( car.getCarId(),car.getImei());
			imeis.add(car.getImei());
			carIdFuelMap.put(car.getCarId(), car.getFuelConsumption());
			statusStaOverviews.add(new StatusStaOverview(car.getCarId(),car.getMachineName(),0,0,0,0D));
		}
		/**里程、停车统计*/
		List<GroupByCarSta> mileageGroupByCarStas = getMileageImeiSta(imeis, startTime, endTime);
		Map<String, Integer> imeiMileageMap = new HashMap<>();
		Map<String, Integer> imeiStopMap = new HashMap<>();
		for (GroupByCarSta groupByCarSta : mileageGroupByCarStas) {
			imeiMileageMap.put(groupByCarSta.getImei(), groupByCarSta.getMileage());
			imeiStopMap.put(groupByCarSta.getImei(), groupByCarSta.getStopCount());
		}
//		/**停车统计*/
//		List<GroupByCarSta> stopGroupByCarStas=getStopGroupByImei(imeis,startTime,endTime);
//		Map<String,Integer> imeiStopMap=new HashMap<String,Integer>();
//		for(GroupByCarSta groupByCarSta:stopGroupByCarStas){
//			imeiStopMap.put(groupByCarSta.getImei(), groupByCarSta.getMileage());
//		}
		/**超速统计*/
		List<GroupByCarSta> overSpeedGroupByCarStas=getOverSpeedGroupByImei(imeis,startTime,endTime);
		Map<String,Integer> imeiOverSpeedMap=new HashMap<String,Integer>();
		for(GroupByCarSta groupByCarSta:overSpeedGroupByCarStas){
			imeiOverSpeedMap.put(groupByCarSta.getImei(), groupByCarSta.getMileage());
		}
		/**组装数据*/
		for(StatusStaOverview statusStaOverview:statusStaOverviews){
			String imei=carIdImeiMap.get(statusStaOverview.getCarId());
			Integer mileageCount=imeiMileageMap.get(imei);
			Integer stopCount=imeiStopMap.get(imei);
			Integer overSpeedCount=imeiOverSpeedMap.get(imei);
			Double fuelComsumptioin = (Double)carIdFuelMap.get(statusStaOverview.getCarId());
			if(mileageCount!=null){
				statusStaOverview.setMileage(mileageCount);
			}
			if(mileageCount!=null&&fuelComsumptioin!=null){
				statusStaOverview.setFuelConsumptionSum((mileageCount*fuelComsumptioin)/1000D);
			}
			if(stopCount!=null){
				statusStaOverview.setStopCount(stopCount);
			}
			if(overSpeedCount!=null){
				statusStaOverview.setOverSpeedCount(overSpeedCount);
			}
		}
		return statusStaOverviews;
	}

	/**
	 * 新 运行总览 5 秒超时
	 * 09.22 所有用户走tPositionArchive归档表获取数据
	 * @author: saiuna
	 * @Date: 2021/1/7  18:09
	 */
	@Override
	public List<StatusStaOverview> getStaOverviewData(List<CarDto> cars, String startTime, String endTime, Long diffDays) {
		List<StatusStaOverview> statusStaOverviews = new ArrayList<>();
		if(CollectionUtils.isEmpty(cars)){
			return statusStaOverviews;
		}
		/**获取用户车辆列表*/
		Map<Long,String> carIdImeiMap= new HashMap<>();
		Map<String,CarDto> imeiCarMap= new HashMap<>();
		List<String> imeis= new ArrayList<>();
		Map<Long, Object> carIdFuelMap = new HashMap<>();

		//根据cars获取对应的userIds，获取对应的直属账号名称，作为一个Map
		List<CarDto> carUserByCarIds = carService.getCarUserByCarIds(cars.stream().map(CarDto::getCarId).collect(Collectors.toList()));
		Map<Long, String> userNameMap = new HashMap<>();
		carUserByCarIds.forEach(item -> userNameMap.put(item.getCarId(), item.getUserName()));

		for(CarDto car:cars){
			if (car.getActiveTime() != null) {
				carIdImeiMap.put( car.getCarId(),car.getImei());
				imeis.add(car.getImei());
				carIdFuelMap.put(car.getCarId(), car.getFuelConsumption());
			}
			String userName = userNameMap.get(car.getCarId());
			car.setUserName(userName);
			statusStaOverviews.add(new StatusStaOverview(car.getCarId(),car.getMachineName(),0,0,0,0D, userName));
			imeiCarMap.put(car.getImei(), car);
		}
		if (imeis.size() == 0) {
			return statusStaOverviews;
		}
		//开始日期是否大大于归档日期
		String archiveDate = DateTimeUtil.addAndInitLastTime(DateTimeUtil.getUTCNowTime(), -1, Calendar.DATE);
		Boolean isGreaterArchiveDate = DateTimeUtil.compare_date(archiveDate, DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, startTime));
		if (!isGreaterArchiveDate) {
			// 走tPositionArchive归档数据
			return getArchiveOverviewData(cars, startTime, endTime);
		}

		Map<String,Object> params= new HashMap<>();
		params.put("imeis", StringUtil.getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> positionsDB = this.getByMapWithTimeOut5Batch(params);
//			positionsDBTemp = positionTdengineDao.getByMapWithTimeOut5(params);
		if (CollUtil.isEmpty(positionsDB)) {
			return statusStaOverviews;
		}

		/**里程、停车统计*/
		List<GroupByCarSta> mileageGroupByCarStas = DistanceStaUtil.mileageImeiSta(positionsDB);
		Map<String, Integer> imeiMileageMap = new HashMap<>();
		Map<String, Integer> imeiStopMap = new HashMap<>();
		for (GroupByCarSta groupByCarSta : mileageGroupByCarStas) {
			imeiMileageMap.put(groupByCarSta.getImei(), groupByCarSta.getMileage());
			imeiStopMap.put(groupByCarSta.getImei(), groupByCarSta.getStopCount());
		}
//		/**停车统计*/
//		List<GroupByCarSta> stopGroupByCarStas=getStopGroupByImei(imeis,startTime,endTime);
//		Map<String,Integer> imeiStopMap=new HashMap<String,Integer>();
//		for(GroupByCarSta groupByCarSta:stopGroupByCarStas){
//			imeiStopMap.put(groupByCarSta.getImei(), groupByCarSta.getCount());
//		}
		/**超速统计*/
		List<GroupByCarSta> overSpeedGroupByCarStas = getOverSpeedGroupByImei(imeis,startTime,endTime);
		Map<String,Integer> imeiOverSpeedMap= new HashMap<>();
		for(GroupByCarSta groupByCarSta:overSpeedGroupByCarStas){
			imeiOverSpeedMap.put(groupByCarSta.getImei(), groupByCarSta.getOverSpeedCount());
		}
		/**组装数据*/
		for(StatusStaOverview statusStaOverview:statusStaOverviews){
			String imei=carIdImeiMap.get(statusStaOverview.getCarId());
			if (imei == null) {
				continue;
			}
			Integer mileageCount=imeiMileageMap.get(imei);
			Integer stopCount=imeiStopMap.get(imei);
			Integer overSpeedCount=imeiOverSpeedMap.get(imei);
			Double fuelComsumptioin = (Double)carIdFuelMap.get(statusStaOverview.getCarId());

			if(mileageCount!=null){
				statusStaOverview.setMileage(mileageCount);
			}
			if(mileageCount!=null && fuelComsumptioin!=null){
				statusStaOverview.setFuelConsumptionSum((mileageCount*fuelComsumptioin)/1000D);
			}
			if(stopCount!=null){
				statusStaOverview.setStopCount(stopCount);
			}
			if(overSpeedCount!=null){
				statusStaOverview.setOverSpeedCount(overSpeedCount);
			}
		}
		return statusStaOverviews;
	}

	@Override
	public List<StatusStaOverview> getStaOverviewDataV2(TokenUser tokenUser,List<CarDto> cars, String startTime, String endTime, Long diffDays) {
		List<StatusStaOverview> statusStaOverviews = new ArrayList<>();
		if(CollectionUtils.isEmpty(cars)){
			return statusStaOverviews;
		}
		/**获取用户车辆列表*/
		Map<Long,String> carIdImeiMap= new HashMap<>();
		List<String> imeis= new ArrayList<>();
		Map<Long, Object> carIdFuelMap = new HashMap<>();

		for(CarDto car:cars){
			if (car.getActiveTime() != null) {
				carIdImeiMap.put( car.getCarId(),car.getImei());
				imeis.add(car.getImei());
				carIdFuelMap.put(car.getCarId(), car.getFuelConsumption());
			}
			statusStaOverviews.add(new StatusStaOverview(car.getCarId(),car.getMachineName(),0,0,0,0D));
		}
		if (imeis.size() == 0) {
			return statusStaOverviews;
		}
		Integer timeZoneSecond = 28800;
		timeZoneSecond = tokenUser.getTimeZone();
		List<GroupByCarSta> multiCarDataOverview = mileageService.getMultiCarDataOverview(imeis, startTime, endTime, timeZoneSecond);
		Map<String, GroupByCarSta> carDataMap = multiCarDataOverview.stream()
				.collect(Collectors.toMap(GroupByCarSta::getImei, Function.identity(),
						(existing, replacement) -> existing  // 如果键重复，保留已有的值
				));

		/**组装数据*/
		for(StatusStaOverview statusStaOverview:statusStaOverviews){
			String imei=carIdImeiMap.get(statusStaOverview.getCarId());
			if (imei == null) {
				continue;
			}
			GroupByCarSta groupByCarSta = carDataMap.get(imei);

			if (Objects.isNull(groupByCarSta)){
				groupByCarSta = GroupByCarSta.builder().imei(imei)
						.stopCount(0).overSpeedCount(0).mileage(0).build();
			}

			Integer mileageCount=groupByCarSta.getMileage();
			Integer stopCount=groupByCarSta.getStopCount();
			Integer overSpeedCount=groupByCarSta.getOverSpeedCount();
			Double fuelComsumptioin = (Double)carIdFuelMap.get(statusStaOverview.getCarId());


			if(mileageCount!=null){
				statusStaOverview.setMileage(mileageCount);
			}
			if(mileageCount!=null && fuelComsumptioin!=null){
				statusStaOverview.setFuelConsumptionSum((mileageCount*fuelComsumptioin)/1000D);
			}
			if(stopCount!=null){
				statusStaOverview.setStopCount(stopCount);
			}
			if(overSpeedCount!=null){
				statusStaOverview.setOverSpeedCount(overSpeedCount);
			}
		}
		return statusStaOverviews;
	}


	@Override
	public List<Position> getByMapWithTimeOut5Batch(Map<String, Object> params) {
		List<Position> result = new ArrayList<>();
		try {
			String tbName = buildTbName((String) params.get("imeis"));
			params.put("imeis", tbName);
			result = positionTdengineDao.getByMapWithTimeOut5Batch(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		return result;
	}

	private String buildTbName(String imeiListStr) {
		String tmp = imeiListStr.replaceAll("'", "");
		String[] split = tmp.split(",");
		StringBuilder tbName = new StringBuilder();
		for (String imei : split) {
			tbName.append("'").append("imei_").append(imei).append("'").append(",");
		}
		return tbName.substring(0, tbName.length() - 1);
	}


	// 用户查询归档数据 + 实时数据
	@Override
	public List<StatusStaOverview> getArchiveOverviewData(List<CarDto> cars, String startTime, String endTime) {
		List<StatusStaOverview> statusStaOverviews = new ArrayList<>();
		if (CollUtil.isEmpty(cars)) {
			return statusStaOverviews;
		}
		/**获取用户车辆列表*/
		Map<Long,String> carIdImeiMap = new HashMap<>();
		List<String> imeis = new ArrayList<>();
		Map<Long, Object> carIdFuelMap = new HashMap<>();
		for(CarDto car:cars){
			carIdImeiMap.put( car.getCarId(),car.getImei());
			imeis.add(car.getImei());
			carIdFuelMap.put(car.getCarId(), car.getFuelConsumption());
			statusStaOverviews.add(new StatusStaOverview(car.getCarId(),car.getMachineName(),0,0,0,0D));
		}
		ArchiveTimeDto timeDto = com.swd.ljdw.location.util.DateTimeUtil.getSegmentArchiveTime(startTime, endTime);
		/**停车统计*/
		List<GroupByCarSta> stopGroupByCarStas = new ArrayList<>();
		/**里程统计*/
		List<GroupByCarSta> mileageGroupByCarStas= new ArrayList<>();
		/**超速统计*/
		List<GroupByCarSta> overSpeedGroupByCarStas = new ArrayList<>();
		//1.2 归档前
//		if (StringUtil.isNotBlank(timeDto.getBeforArchiveStart())) {
//			String beforArchiveStart = timeDto.getBeforArchiveStart();
//			String beforArchiveEnd = timeDto.getBeforArchiveEnd();
//			mileageGroupByCarStas.addAll(getMileageImeiSta(imeis, beforArchiveStart, beforArchiveEnd));
//			stopGroupByCarStas.addAll(getStopGroupByImei(imeis, beforArchiveStart, beforArchiveEnd));
//			overSpeedGroupByCarStas.addAll(getOverSpeedGroupByImei(imeis, beforArchiveStart, beforArchiveEnd));
//		}
		//1.2 归档后
		if (CharSequenceUtil.isNotBlank(timeDto.getAfterArchiveStart())) {
			String afterArchiveStart = timeDto.getAfterArchiveStart();
			String afterArchiveEnd = timeDto.getAfterArchiveEnd();
			List<GroupByCarSta> mileageAndStopCountSta = getMileageImeiSta(imeis, afterArchiveStart, afterArchiveEnd);
			mileageGroupByCarStas.addAll(mileageAndStopCountSta);
			stopGroupByCarStas.addAll(mileageAndStopCountSta);
			overSpeedGroupByCarStas.addAll(getOverSpeedGroupByImei(imeis, afterArchiveStart, afterArchiveEnd));
		}
		int size = cars.size();
		int initialCapacity = (int) (size / 0.75) + 1;
		Map<String, Integer> imeiMileageMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta mileage: mileageGroupByCarStas) {
			String key = mileage.getImei();
			if (imeiMileageMap.containsKey(key)) {
				imeiMileageMap.put(key, imeiMileageMap.get(key) + mileage.getMileage());

			} else {
				imeiMileageMap.put(key, mileage.getMileage());
			}
		}

		Map<String, Integer> imeiStopMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta stop : stopGroupByCarStas) {
			String key = stop.getImei();
			if (imeiStopMap.containsKey(key)) {
				imeiStopMap.put(key, imeiStopMap.get(key) + stop.getStopCount());
			} else {
				imeiStopMap.put(key, stop.getStopCount());
			}
		}

		Map<String, Integer> imeiOverSpeedMap = new HashMap<>(initialCapacity);
		for (GroupByCarSta speed : overSpeedGroupByCarStas) {
			String key = speed.getImei();
			if (imeiOverSpeedMap.containsKey(key)) {
				imeiOverSpeedMap.put(key, imeiOverSpeedMap.get(key) + speed.getOverSpeedCount());
			} else {
				imeiOverSpeedMap.put(key, speed.getOverSpeedCount());
			}
		}

		//2. In the interval
		Map<Long, PositionArchive> archiveMap = new HashMap<>(initialCapacity);
		String archiveStartTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveStartTime());
		String archiveEndTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, timeDto.getArchiveEndTime());
		List<PositionArchive> positionArchives = positionArchiveService.getByImeis(archiveStartTime, archiveEndTime, imeis);
		for (PositionArchive archive : positionArchives) {
			Long key = archive.getCarId();
			if (archiveMap.containsKey(key)) {
				PositionArchive positionArchive = archiveMap.get(key);
				positionArchive.setMileages(archive.getMileages() + positionArchive.getMileages());
				positionArchive.setStops(archive.getStops() + positionArchive.getStops());
				positionArchive.setSpeeds(archive.getSpeeds() + positionArchive.getSpeeds());
			} else {
				archiveMap.put(key, archive);
			}
		}

		boolean isExistReal = imeiMileageMap.size() > 0;

		/**组装数据*/
		for(StatusStaOverview overview:statusStaOverviews){
			Long carId = overview.getCarId();
			//archive data
			PositionArchive archive = archiveMap.get(carId);
			if (archive != null) {
				overview.setStopCount(overview.getStopCount() + archive.getStops());
				overview.setOverSpeedCount(overview.getOverSpeedCount() + archive.getSpeeds());
				overview.setMileage(overview.getMileage() + archive.getMileages());
			}

			if (isExistReal) {
				String imei=carIdImeiMap.get(carId);
				Integer mileageCount = imeiMileageMap.get(imei);
				Integer stopCount = imeiStopMap.get(imei);
				Integer overSpeedCount = imeiOverSpeedMap.get(imei);
				if (mileageCount != null) {
					overview.setMileage(overview.getMileage() + mileageCount);
				}
				if (stopCount != null) {
					overview.setStopCount(overview.getStopCount() + stopCount);
				}
				if (overSpeedCount != null) {
					overview.setOverSpeedCount(overview.getOverSpeedCount() + overSpeedCount);
				}
			}
		}

		return statusStaOverviews;
	}

	@Override
	public SingleCarAlarmStaDto getMileageOverViewByCarId(CarReq req) {
		//获取里程
		Integer mileage = 0;
		List<GroupByCarSta> mileageImeiSta = this.getMileageImeiSta(Arrays.asList(req.getImei()), req.getStartTime(), req.getEndTime());
		if (!mileageImeiSta.isEmpty()) {
			mileage = mileageImeiSta.get(0).getMileage();
		}

		List<Long> carIds = new ArrayList<>();
		carIds.add(req.getCarId());

		//获取报警数量
		Integer alarmCount = machineAlarmService.getAlarmCountByCarIds(carIds, req.getStartTime(), req.getEndTime());
		SingleCarAlarmStaDto staDto = new SingleCarAlarmStaDto();
		staDto.setAlarmCount(alarmCount);
		staDto.setMileage(mileage/1000D);
		return staDto;
	}

	@Override
	public List<MileageDaySta> getStaOverViewByDay(List<CarDto> subCars, String startTime, String endTime, Long diffDays, Integer timeZoneSecond, Long days) {
		if (CollUtil.isEmpty(subCars)) {
			return Collections.emptyList();
		}

		List<String> imeis = new ArrayList<>(subCars.size());
		for (CarDto car : subCars) {
			imeis.add(car.getImei());
		}
		int initialCapacity = (int) (subCars.size() * days);
		/**里程统计*/
		List<MileageDaySta> mileageGroupByCarStas = new ArrayList<>(initialCapacity);
		/**停车统计*/
		List<MileageDaySta> stopDayStaDBs = new ArrayList<>(initialCapacity);
		/**超速统计*/
		List<MileageDaySta> overSpeedDayStaDBs = new ArrayList<>(initialCapacity);
		ArchiveTimeDto timeDto = com.swd.ljdw.location.util.DateTimeUtil.getSegmentArchiveTime(startTime, endTime);

		//1.2 归档前- 实时
//		if (StringUtil.isNotBlank(timeDto.getBeforArchiveStart())) {
//			String beforArchiveStart = timeDto.getBeforArchiveStart();
//			String beforArchiveEnd = timeDto.getBeforArchiveEnd();
//			MileageDto mileageDto = new MileageDto(imeis, beforArchiveStart, beforArchiveEnd, timeZoneSecond);
//			mileageGroupByCarStas.addAll(getMileageByDay(mileageDto, subCars));
//			stopDayStaDBs.addAll(this.stopCountStaByDayAndTimeZone(imeis, beforArchiveStart, beforArchiveEnd, timeZoneSecond));
//			overSpeedDayStaDBs.addAll(this.overSpeedStaByDayAndTimeZone(imeis, beforArchiveStart, beforArchiveEnd, timeZoneSecond));
//		}

		//1.2 归档后- 实时
		if (CharSequenceUtil.isNotBlank(timeDto.getAfterArchiveStart())) {
			String afterArchiveStart = timeDto.getAfterArchiveStart();
			String afterArchiveEnd = timeDto.getAfterArchiveEnd();
			MileageDto mileageDto = new MileageDto(imeis, afterArchiveStart, afterArchiveEnd, timeZoneSecond);
			List<MileageDaySta> mileageByDay = getMileageByDay(mileageDto, subCars);
			mileageGroupByCarStas.addAll(mileageByDay);
			stopDayStaDBs.addAll(mileageByDay);
			overSpeedDayStaDBs.addAll(this.overSpeedStaByDayAndTimeZone(imeis, afterArchiveStart, afterArchiveEnd, timeZoneSecond));
		}

		//2. 归档区间-数据
		List<MileageDaySta> archivesMileageDaySta = new ArrayList<>();
		String archiveStartTime = DateTimeUtil.getUTCTimeByTimeZone(-timeZoneSecond, timeDto.getArchiveStartTime());
		String archiveEndTime = DateTimeUtil.getUTCTimeByTimeZone(-timeZoneSecond, timeDto.getArchiveEndTime());
		if (CharSequenceUtil.isNotBlank(timeDto.getArchiveStartTime())) {
			archivesMileageDaySta = positionArchiveService.getSumByDayAndTimeZone(imeis, archiveStartTime, archiveEndTime);
		}

		int allCount = overSpeedDayStaDBs.size() + stopDayStaDBs.size() + archivesMileageDaySta.size();
		List<MileageDaySta> result = new ArrayList<>(allCount);
		result.addAll(archivesMileageDaySta);
		result.addAll(mileageGroupByCarStas);
		result.addAll(stopDayStaDBs);
		result.addAll(overSpeedDayStaDBs);
		return result;
	}


	/**停车统计*/
	private Map<String,Integer> getStopGroupByImei(List<Position> positoinsDB) {
		if (CollUtil.isEmpty(positoinsDB)) {
			return Collections.EMPTY_MAP;
		}
		Map<String,Integer> imeiStopMap= new HashMap<>();
		for (Position position : positoinsDB) {
			if (position.getStopTime() <= 180) {
				continue;
			}
			String imei = position.getImei();
			if (imeiStopMap.containsKey(imei)) {
				imeiStopMap.put(imei, imeiStopMap.get(imei) + 1);
			} else {
				imeiStopMap.put(imei, 1);
			}
		}
		return imeiStopMap;
	}

	@Override
	public Integer getOverSpeedDetailCount(Long carId, String startTime, String endTime) {
		String imei=carService.getImei(carId);
		Map<String,Object> params=new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		return positionTdengineDao.getOverSpeedDetailCount(params);
	}



	@Override
	public void deleteByImei(String imei) {
		try {
			positionTdengineDao.deleteByImei(imei);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", imei, ex.getMessage());
		}
	}

	@Override
	public void statisticDriveSapn(Long carId, List<CarMileageStaMore> staMoreList, Long intervalTime){
		CarDto car = carService.getByCarId(carId);
		String imei=car.getImei();
		for(int i=0;i<staMoreList.size();i++) {
			CarMileageStaMore staMore = staMoreList.get(i);
			List<Position> positions = getByImeiAndTime(imei, staMore.getStartTime(), staMore.getEndTime(), null);
			positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
			List<Position> filterPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positions, 180L, false);

			List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, intervalTime);
			List<DistanceStaResDto> driveSpanStaList = DistanceStaUtil.getDriveSpanStatisticAll(carId, driveSpanList);
			if(driveSpanStaList==null||driveSpanStaList.size()==0) {
				continue;
			}
			long driveSecond = 0;
			long driveMeter = CollUtil.isEmpty(filterPositions) ? 0L : filterPositions.get(filterPositions.size() - 1).getMileage()==null?0L:filterPositions.get(filterPositions.size() - 1).getMileage();
			for(int j=0;j<driveSpanStaList.size();j++) {
				DistanceStaResDto distanceStaResDto = driveSpanStaList.get(j);
				Long spanSecond = (DateTimeUtil.stringToDateTime(distanceStaResDto.getEndTime()).getTime()
						-DateTimeUtil.stringToDateTime(distanceStaResDto.getStartTime()).getTime())/1000;
				driveSecond = driveSecond + spanSecond;
			}
			staMore.setDriveCount(driveSpanStaList.size());
			staMore.setDriveSecond(driveSecond);
			staMore.setDriveMeter(driveMeter);
		}
	}

	@Override
	public List<CarMileageStaMore> statisticDriveSpanFeign(Long carId, String timeSpans, Long intervalTime) {
		CarDto car = carService.getByCarId(carId);
		String imei = car.getImei();
		List<CarMileageStaMore> staMoreList = JSON.parseArray(timeSpans, CarMileageStaMore.class);
		if (CollUtil.isEmpty(staMoreList)) {
			return new ArrayList<>();
		}
		for (CarMileageStaMore staMore : staMoreList) {
			List<Position> positions = getByImeiAndTime(imei, staMore.getStartTime(), staMore.getEndTime(), null);
			positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
			List<Position> filterPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positions, 180L, false);

			List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, intervalTime);
			List<DistanceStaResDto> driveSpanStaList = DistanceStaUtil.getDriveSpanStatisticAll(carId, driveSpanList);
			if (CollUtil.isEmpty(driveSpanStaList)) {
				continue;
			}

			long driveSecond = 0;
			long driveMeter = CollUtil.isEmpty(filterPositions) ? 0L : filterPositions.get(filterPositions.size() - 1).getMileage() == null ? 0L : filterPositions.get(filterPositions.size() - 1).getMileage();
			for (DistanceStaResDto distanceStaResDto : driveSpanStaList) {
				Long spanSecond = (DateTimeUtil.stringToDateTime(distanceStaResDto.getEndTime()).getTime()
						- DateTimeUtil.stringToDateTime(distanceStaResDto.getStartTime()).getTime()) / 1000;
				driveSecond = driveSecond + spanSecond;
			}
			staMore.setDriveCount(driveSpanStaList.size());
			staMore.setDriveSecond(driveSecond);
			staMore.setDriveMeter(driveMeter);
		}
		return staMoreList;
	}

	@Override
	public Position getLastHourPositionByImei(String imei) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		try {
			return positionTdengineDao.getLastHourPositionByImei(params);
		} catch (Exception e){
			log.error("getLastHourPositionByImei error,imei:{}", imei, e);
		}
		return null;
	}

	@Override
	public List<Position> getCertainTimePosition(String imei, String endTime, Integer pageSize) {
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("endTime", endTime);
		params.put("pageSize", pageSize);
		try {
			return positionTdengineDao.getCertainTimePosition(params);
		} catch (Exception e){
			log.error("getLastHourPositionByImei error,imei:{}", imei, e);
		}
		return null;
	}

	public List<Position> getTimesPosition(String imei, List<String> times) {
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("times", times);
		try {
			return positionTdengineDao.getTimesPosition(params);
		} catch (Exception e){
			log.error("getLastHourPositionByImei error,imei:{}", imei, e);
		}
		return null;
	}

	/** 探测方式为电阻式 最大速率 300L/min = 5L/S */
	private static final float RESISTANCE_MAX_RATE = 5F;
	/** 探测方式为超声波时 最大速率 30000L/min = 500L/S */
	private static final float ULTRASOUND_MAX_RATE = 500F;
	/** 最小速率 18L/分  18L/60S = 0.3L/S */
	private static final float MIN_RATE = 0.30F;
	/** 探测方式为电阻式 加油时-行使速度默认 20km/h 以下*/
	private static final int RESISTANCE_RERULE_MIN_SPEED = 20;

	/** 探测方式为超声波时 加油时-行使速度默认 50km/h 以下*/
	private static final int ULTRASOUND_RERULE_MIN_SPEED = 50;

	/** (普通的)抽油速率（被偷油....）40L/minute = 0.67L/S */
	private static final float MIN_PUMPING_RATE = 0.67F;
	/** (超强)抽油速率（被偷油....）700L/minute _取500L/Mintue = 8L/S */
	private static final float MAX_PUMPING_RATE = 8F;
	private static float SECOND = 1000F;

	/**
	 * 合并加减油区间，并按开始时间倒序
	 *
	 * @param resultRefule
	 * @param resultSteals
	 * @return
	 */
	private List<RefuelSta> mergeIntervals(List<RefuelSta> resultRefule, List<RefuelSta> resultSteals) {
		List<RefuelSta> resultSta = new ArrayList<>();
		if (CollectionUtil.isEmpty(resultRefule) && CollectionUtil.isEmpty(resultSteals)) {
			return resultSta;
		}
		resultRefule.forEach(refuelSta -> refuelSta.setStatus(1));
		resultSteals.forEach(resultSteal -> resultSteal.setStatus(2));
		resultSta.addAll(resultRefule);
		resultSta.addAll(resultSteals);
		resultSta.sort((o1, o2) -> DateTimeUtil.compare_date(o1.getStartTime(), o2.getStartTime()) ? -1 : 1);
		return resultSta;
	}

	/**
	 *
	 * @param refuelingInterval 加油区间集合
	 * @param oilStas   原始数据
	 * @param oilStaBo  返回结果集
	 * @param totalRefuelTimes 总加油时间
	 * @param totalRefuel 总加油量
	 * @param stealPointDts 偷油集合
	 */
	private void filterReufelIntervals(List<RefuelSta> refuelingInterval, List<OilSta> oilStas, OilStaBo oilStaBo, long totalRefuelTimes, Double totalRefuel, Set<String> stealPointDts) {
		BigDecimal oilRate = new BigDecimal(StringUtil.isBlank(defaultRate) ? "10" : defaultRate);
		Double oilTotal = Double.parseDouble(StringUtil.isBlank(defaultTotal) ? "15" : defaultTotal);

		// 过滤掉的加油区间
		List<RefuelSta> filterRefuelSta = new ArrayList<>();

		// 过滤列表
		List<RefuelSta> intervals = refuelingInterval.stream().filter(interval -> {
			// 平均1分钟的加油量低于10升  2. 加油总量少于50升  同时满足以上两个条件的加油阶段需被过滤掉
			return isFilterRefuleSta(interval, oilRate, oilTotal, filterRefuelSta);
		}).collect(Collectors.toList());

		List<OilSta> filteredList = oilStas;
		// 如果过滤掉的加油区间不为空。 则把原始数据 一起过滤（图）
		if(CollectionUtils.isNotEmpty(filterRefuelSta)){
			// 将字符串时间转换为 LocalDateTime 对象
			AtomicBoolean lastFilterOil = new AtomicBoolean(false);
			AtomicDouble lastOil = new AtomicDouble();
			filteredList = oilStas.stream()
					.filter(oilSta -> {
						// 过滤掉 之前 过滤出 加油区间 的 数据
						return isFilterOilSta(oilSta, filterRefuelSta, lastFilterOil, lastOil, intervals)
								|| stealPointDts.contains(oilSta.getPointDt());
					}).collect(Collectors.toList());
			Long filterRefuel = 0L;
			Long filterRefuelTimes = 0L;

			// 有过滤掉的 区间， 那么总加油量，和总加油总时间，总加油次数 相应减少
			for (RefuelSta refuelSta : filterRefuelSta) {
				filterRefuel = filterRefuel + refuelSta.getVolume().longValue();
				filterRefuelTimes = refuelSta.getTotalRefuelTimes();
			}
			oilStaBo.setTotalRefuel(totalRefuel - filterRefuel);
			oilStaBo.setTotalRefuelTimes(totalRefuelTimes - filterRefuelTimes);
			oilStaBo.setRefuelCount(oilStaBo.getRefuelCount() - filterRefuelSta.size());
		}
		filteredList.sort(Comparator.comparing(OilSta::getPointDt));
		oilStaBo.setOilStas(filteredList);
		oilStaBo.setRefuelIntervals(intervals);

	}


	private boolean isFilterOilSta(OilSta oilSta, List<RefuelSta> filterRefuelSta, AtomicBoolean lastFilterOil, AtomicDouble lastOil, List<RefuelSta> filterIntervals) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		// 当前点位是否被过滤
		AtomicBoolean res = new AtomicBoolean(true);

		// 将 pointDt 字符串时间转换为 LocalDateTime 对象
		LocalDateTime pointDateTime = LocalDateTime.parse(oilSta.getPointDt(), formatter);
		filterRefuelSta.stream().forEach(refuelSta -> {
			// 获取当前时间区间的 startTime 和 endTime
			LocalDateTime startDateTime = LocalDateTime.parse(refuelSta.getStartTime(), formatter);
			LocalDateTime endDateTime = LocalDateTime.parse(refuelSta.getEndTime(), formatter);
			//   检查 pointDateTime 是否在当前时间区间之内 在 需要过滤掉当前点位 并设置状态
			if ((pointDateTime.isAfter(startDateTime) && pointDateTime.isBefore(endDateTime)) || pointDateTime.isEqual(endDateTime) || pointDateTime.isEqual(startDateTime)) {
				res.set(false);
				lastFilterOil.set(true);
				lastOil.set(refuelSta.getStartOil());
			}else {
				//1. 如果前一个是过滤掉的加油点 那么后续的减油点也需要重新过滤
				if (lastFilterOil.get() && Double.compare(lastOil.get(), oilSta.getOil()) < 0 && pointDateTime.isAfter(endDateTime)) {
					res.set(false);
					lastFilterOil.set(true);
				}
			}
		});
		// 如果 不再加油区间内 则上一个点位恢复正常点位
		if (res.get()) {
			lastFilterOil.set(false);
		} else {
			// 如果过滤点 在任意一个存在的加油点区间内  则恢复正常点位
			filterIntervals.stream().forEach(e -> {
				LocalDateTime startDateTime = LocalDateTime.parse(e.getStartTime(), formatter);
				LocalDateTime endDateTime = LocalDateTime.parse(e.getEndTime(), formatter);
				if ((pointDateTime.isAfter(startDateTime) && pointDateTime.isBefore(endDateTime)) || pointDateTime.isEqual(endDateTime) || pointDateTime.isEqual(startDateTime)) {
					res.set(true);
					lastFilterOil.set(false);
				}
			});
		}
		return res.get();
	}

	private boolean isFilterRefuleSta(RefuelSta interval, BigDecimal oilRate, Double oilTotal, List<RefuelSta> filterRefuelSta) {
		try {
			long second = DateTimeUtil.getSeconds(interval.getStartTime(), interval.getEndTime());
			// 计算每分钟的加油速率
			BigDecimal avgOil = oilStatisticsHandler.calculateAverageOil(new BigDecimal(Double.toString(interval.getVolume())), second);
//			log.info("Actual calculation ---rate:{}---total:{}", avgOil.doubleValue(), interval.getVolume());

			//1. 平均1分钟的加油量低于10升  2. 加油总量少于50升  同时满足以上两个条件的加油阶段需被过滤掉
			if (avgOil.compareTo(oilRate) < 0 && Double.compare(interval.getVolume(), oilTotal) < 0) {
//				log.error("filter current interval --- avgoil--{}, totalOil---{}", avgOil, interval.getVolume());
				filterRefuelSta.add(interval);
				return false;
			}
		} catch (Exception e) {
//			log.error("filterIntervals Exception", e);
			filterRefuelSta.add(interval);
			return false;
		}
		return true;
	}

	@NotNull
	private List<OilSta> getOilStas(OilStaReq req, int size, List<OilVolumeAnalysis> oilEfficientPointSta, Set<String> stealPointDts, Integer mapType) {
		List<OilSta> oilStas = new ArrayList<>(size);

		if (oilEfficientPointSta.isEmpty()) {
			return oilStas;
		}

		// 获取搜索天数
		long diffDays = DateTimeUtil.diffDays(oilEfficientPointSta.get(oilEfficientPointSta.size() - 1).getPointDt()
				, oilEfficientPointSta.get(0).getPointDt());
		Boolean filterRepeat = req.getFilterRepeat();
		OilDTO preOilDto = new OilDTO();
		OilDTO curOilDto;
		String preDt = "";
		String curDt;

		for (int i = 0; i < oilEfficientPointSta.size(); i++) {
			OilVolumeAnalysis item = oilEfficientPointSta.get(i);
			// 直接加入第一个
			if (i == 0) {
				preOilDto = new OilDTO(item.getOil(), item.getOil1());
				preDt = item.getPointDt();
				OilSta oilSta = new OilSta(item.getOil(), item.getOil1(), item.getSpeed(), item.getPointDt());
				oilSta.setAccStatus(item.getAccStatus() == 1);
				this.fillOilSta(oilStas, oilSta, item.getLat(), item.getLon(), mapType);
				// 检查是否校准
				checkStaCalibrationStatus(item,oilSta);
				oilStas.add(oilSta);
				continue;
			}

			curDt = item.getPointDt();
			curOilDto = new OilDTO(item.getOil(), item.getOil1());
			// 去重
			boolean isRepeat = Objects.nonNull(item.getFuelTankType()) && filterRepeat && this.parseRepeat(curOilDto, preOilDto, curDt, preDt, stealPointDts, diffDays);

			if (!isRepeat) {
				OilSta oilSta = new OilSta(item.getOil(), item.getOil1(), item.getSpeed(), item.getPointDt());
				oilSta.setAccStatus(item.getAccStatus() == 1);
				this.fillOilSta(oilStas, oilSta, item.getLat(), item.getLon(), mapType);
				// 检查是否校准
				checkStaCalibrationStatus(item,oilSta);
				oilStas.add(oilSta);
				// 交换选手
				preOilDto = curOilDto;
				preDt = curDt;
			}

		}
		return oilStas;
	}

	/**
	 * 检查是否校准
	 * @param item
	 * @param oilSta
	 */
	private void checkStaCalibrationStatus(OilVolumeAnalysis item, OilSta oilSta) {
		if (Objects.nonNull(item.getFuelTankType())){
			oilSta.setOilCalibration(OilCalibrationStatusEnum.CALIBRATED.getStatus());
		}else {
			oilSta.setOilCalibration(OilCalibrationStatusEnum.NOT_CALIBRATED.getStatus());
		}
	}

	private boolean parseRepeat(OilDTO curOilDto, OilDTO preOilDto, String curTimes, String preTimes, Set<String> stealPointDts, long diffDays) {
		// 去重标准：时间间隔毫秒值 小于搜索 天数 * 60 * 1000 （即搜索几天就对应几分钟）
		return curOilDto.equals(preOilDto) && !stealPointDts.contains(curTimes) && DateTimeUtil.getTime(preTimes, curTimes) < diffDays * 60;
	}

	/**
	 * 填充油量坐标
	 *
	 * @param oilStas
	 * @param oilSta
	 * @param lat
	 * @param lon
	 * @param mapType
	 */
	private void fillOilSta(List<OilSta> oilStas, OilSta oilSta, Double lat, Double lon, Integer mapType) {
		if (lat != null && lon != null) {
			oilSta.setLat(lat);
			oilSta.setLon(lon);
			// 校准地址
			Coordinate coordinate = calibrateService.calCoordinate(lat, lon, mapType);
			oilSta.setLatc(coordinate.getLatc());
			oilSta.setLonc(coordinate.getLonc());
		}
		if (oilStas.isEmpty()) {
			return;
		}
		OilSta preOilSta = oilStas.get(oilStas.size() - 1);
		// 计算加油速率
		double preOil = preOilSta.getOil() == null ? 0 : preOilSta.getOil();
		double preOil1 = preOilSta.getOil1() == null ? 0 : preOilSta.getOil1();
		double curOil = oilSta.getOil() == null ? 0 : oilSta.getOil();
		double curOil1 = oilSta.getOil1() == null ? 0 : oilSta.getOil1();
		int duration = Math.max(DateTimeUtil.getTime(preOilSta.getPointDt(), oilSta.getPointDt()), 1);
		oilSta.setOilRate(BigDecimal.valueOf((curOil + curOil1 - preOil - preOil1)).multiply(BigDecimal.valueOf(60)).divide(new BigDecimal(duration), 2, RoundingMode.HALF_UP).doubleValue());
	}

	/**
	 * 检查偷油点是否在过滤后的点位中
	 *
	 * @param list
	 * @param resultSteals
	 * @param positions
	 * @return
	 */
	private <K> Set<String> checkStealPoint(List<K> list, List<RefuelSta> resultSteals, List<Position> positions, Function<K, String> getPointDt) {
		if (CollUtil.isEmpty(positions) || CollUtil.isEmpty(list)) {
			LogUtil.info("未查到点位记录");
			return Collections.emptySet();
		}
		if (CollUtil.isEmpty(resultSteals)) {
			LogUtil.info("未查到偷油记录");
			return Collections.emptySet();
		}
		List<String> filterPointDts = list.stream().map(getPointDt).collect(Collectors.toList());
		// 将positions根据pointDt转化为map
		Map<String, Position> positionMap = positions.stream().collect(Collectors.toMap(Position::getPointDt, position -> position,
				(existingValue, newValue) -> newValue ));
		try {
			Set<String> stealPointDts = new HashSet<>();
			resultSteals.forEach(refuelSta -> {
				String startTime = refuelSta.getStartTime();
				String endTime = refuelSta.getEndTime();
				if (DateTimeUtil.compare_date(startTime, positions.get(0).getPointDt()) ||
						DateTimeUtil.compare_date(positions.get(positions.size() - 1).getPointDt(), endTime)) {
					// 偷油起始点或终点不在点位记录中，直接跳过
					return;
				}
				this.addStealPointIfNX(list, positionMap, startTime, filterPointDts, refuelSta.getOilNum());
				this.addStealPointIfNX(list, positionMap, endTime, filterPointDts, refuelSta.getOilNum());
				stealPointDts.add(startTime);
				stealPointDts.add(endTime);
			});
			// 对list按时间升序排序
			list.sort((o1, o2) -> DateTimeUtil.getTime(getPointDt.apply(o2), getPointDt.apply(o1)));

			return stealPointDts;
		} catch (Exception e) {
			LogUtil.error("处理偷油点位异常", e);
		}
		return Collections.emptySet();
	}


	/**
	 * 添加偷油点位
	 * @param list
	 * @param positionMap
	 * @param time
	 */
	private <T> void addStealPointIfNX(List<T> list, Map<String, Position> positionMap, String time, List<String> filterPointDts, Integer oilNum) {
		// 检查过滤后集合是否含有点位，若有则退出
		if (filterPointDts.contains(time)) {
			return;
		}
		// 检查原集合是否含有点位，若有，则添加入过滤后集合
		Position stealPoint = positionMap.get(time);
		if (stealPoint != null) {
			filterPointDts.add(time);
			if (list.get(0) instanceof OilVolumeAnalysis) {
				String exData = stealPoint.getExData();
				Map<String, String> exDataMap = StringUtil.string2Map(exData);

				OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis();
				oilVolumeAnalysis.setOil(StringUtil.isBlank(exDataMap.get(PositionEumDef.Ext_Oil_Volum)) ? 0.0 : Double.parseDouble(exDataMap.get(PositionEumDef.Ext_Oil_Volum)));
				oilVolumeAnalysis.setOil1(StringUtil.isBlank(exDataMap.get(PositionEumDef.Ext_Oil_Volum1)) ? 0.0 : Double.parseDouble(exDataMap.get(PositionEumDef.Ext_Oil_Volum1)));
				oilVolumeAnalysis.setSpeed(stealPoint.getSpeed());
				oilVolumeAnalysis.setPointDt(time);
				oilVolumeAnalysis.setLat(stealPoint.getLat());
				oilVolumeAnalysis.setLatc(stealPoint.getLatc());
				oilVolumeAnalysis.setLon(stealPoint.getLon());
				oilVolumeAnalysis.setLonc(stealPoint.getLonc());
				Integer fuelTankType = oilNum == 2 ? FuelTankTypeEnum.DROP_TANKS.getType() : FuelTankTypeEnum.MAIN_FUEL_TANK.getType();
				oilVolumeAnalysis.setFuelTankType(fuelTankType);
				Integer accStatus = Objects.isNull(exDataMap.get(PositionEumDef.Ext_Acc_Status)) ? PositionEumDef.Ext_Acc_Off : Integer.parseInt(exDataMap.get(PositionEumDef.Ext_Acc_Status));
				oilVolumeAnalysis.setAccStatus(accStatus);
				list.add((T)oilVolumeAnalysis);
				return;
			}
			if (list.get(0) instanceof Position) {
				list.add((T)stealPoint);
			}
		}
	}

	/**
	 * 从数据库获取偷油数据
	 *
	 * @param req
	 * @param mapType
	 * @param position
	 * @return
	 */
	private List<RefuelSta> getStealIntervals(OilStaReq req, Integer mapType, Position position, String imei) {
		// 在归档数据库查询偷油归档数据
		List<RemoteStealIntervals> stealIntervals = remoteStealIntervalsService
				.getStealIntervalsByImeiFeign(new StealIntervalsReqDto(imei, req.getStartTime(), req.getEndTime()))
				.getData();
		if (CollectionUtil.isEmpty(stealIntervals)) {
			return new ArrayList<>();
		}
		List<RefuelSta> refuelStas = stealIntervals.stream().map(stealInterval -> {
			RefuelSta refuelSta = BeanUtil.copyProperties(stealInterval, RefuelSta.class);
			Coordinate coordinate = calibrateService.calCoordinate(refuelSta.getLat(), refuelSta.getLon(), mapType);
			refuelSta.setLatc(coordinate.getLatc());
			refuelSta.setLonc(coordinate.getLonc());
			refuelSta.setStartTime(refuelSta.getStartTime().substring(0, 19));
			refuelSta.setEndTime(refuelSta.getEndTime() == null ? null : refuelSta.getEndTime().substring(0, 19));
			return refuelSta;
		}).collect(Collectors.toList());

		// 如果最后一个点位还未回写结束信息，则证明正在偷油中，要添加一个结束信息
		RefuelSta lastRefuelSta = refuelStas.get(refuelStas.size() - 1);
		if (StringUtil.isBlank(lastRefuelSta.getEndTime())) {
			if (DateTimeUtil.getTime(lastRefuelSta.getStartTime(), DateTimeUtil.getUTCNowTime()) <= 3600) {
				// 如果为距离开始时间未超过一小时，则补充结束信息
				lastRefuelSta.setEndTime(position.getPointDt().substring(0, 19));
				lastRefuelSta.setEndOil(Double.parseDouble(position.getExDataMap().get("ov")) + Double.parseDouble(position.getExDataMap().get("ob")));
				lastRefuelSta.setTotalRefuelTimes((long) DateTimeUtil.getTime(lastRefuelSta.getEndTime(), lastRefuelSta.getStartTime()));
				lastRefuelSta.setVolume(lastRefuelSta.getEndOil() - lastRefuelSta.getStartOil());
			} else {
				// 如果超过，则属于无效未删除记录
				refuelStas.remove(refuelStas.size() - 1);
			}
		}
		refuelStas = refuelStas.stream()
				.sorted(Comparator.comparing(RefuelSta::getStartTime)
						.thenComparing(RefuelSta::getEndTime))
				.collect(Collectors.toList());
		return refuelStas;
	}


	@Override
	public OilStaBo getStaOil(OilStaReq req, TokenUser userDto) {
		//油耗=第一个点的油量-最后一个点的油量+加油总量
		CarDto car = carService.getByCarId(req.getCarId());
		if (car == null) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		return getStaOil(req, userDto, car);
	}

	@Override
	public OilStaBo getStaOil(OilStaReq req, TokenUser userDto, CarDto car) {
		// 油量探测方式
		CarOilDto carOilDto = carOilService.getByCarId(car.getCarId());
		int detectMethod = 0;
		if(carOilDto != null && carOilDto.getDetectMethod() != null){
			detectMethod = carOilDto.getDetectMethod();
		}
		int reruleMinSpeed = detectMethod == 0 ? RESISTANCE_RERULE_MIN_SPEED : ULTRASOUND_RERULE_MIN_SPEED;
		// 超声波式 minRate读取前端参数 maxRate后端固定
		float minRate = MIN_RATE;
		float maxRate = detectMethod == 0 ? RESISTANCE_MAX_RATE : ULTRASOUND_MAX_RATE;
		if (req.getMinRate() != null && req.getMaxRate() != null) {
			if (req.getMinRate() > req.getMaxRate() || req.getMinRate() <= 0 || req.getMaxRate() <= 0) {
				throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
			}
			minRate = req.getMinRate().floatValue();
			maxRate = detectMethod == 0 ? req.getMaxRate().floatValue() : ULTRASOUND_MAX_RATE;
		}
		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();

		String imei = car.getImei();
		//查询轨迹
		List<Position> positions = this.getByImeiAndTime(imei, req.getStartTime(), req.getEndTime(), mapType);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		// 获取数据库偷油点位
		List<RefuelSta> resultSteals = new ArrayList<>();
		if (CollUtil.isNotEmpty(positions)) {
			resultSteals = this.getStealIntervals(req, mapType, positions.get(positions.size() - 1), car.getImei());
		}
		List<Position> trackPositions = HistoryFilterUtil.filterPosition(req.getFilter(), car.getMachineType(), positions, req.getInterval(), true);
		// 检查过滤后的点位是否含有偷油起始点
		Set<String> stealPointDts = this.checkStealPoint(trackPositions, resultSteals, positions, Position::getPointDt);
		// 20231103 修改  油量的里程统计 直接调用里程统计的接口计算
		MileageData mileageData = mileageStaData(car.getCarId(), req.getStartTime(), req.getEndTime(), userDto);
		OilStaBo oilStaBo = new OilStaBo(car.getCarId(), imei);

		// 过滤为零的数据
		trackPositions = trackPositions.stream().filter(position ->
					Objects.requireNonNull(ExDataUtil.autoParseToBean(new JSONObject(), position, OilDTO.class, false)).getTotalOil() != 0
				).collect(Collectors.toList());
		
		//记录必须大于3
		if (CollUtil.isEmpty(trackPositions) || trackPositions.size() < 3) {
			oilStaBo.setOilStas(Collections.emptyList());
			oilStaBo.setRefuelIntervals(Collections.emptyList());
			oilStaBo.setStealIntervals(Collections.emptyList());
			return oilStaBo;
		}
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		JSONObject jsonObject = new JSONObject();
		List<OilSta> oilStas = new ArrayList<>(trackPositions.size());

		//下标 n-1
		Position prePos = trackPositions.get(0);
		Position curPos = new Position();

		//第一个点的油量
		OilDTO preOilDto = ExDataUtil.autoParseToBean(jsonObject, prePos, OilDTO.class, false);
		OilDTO curOilDto = new OilDTO();
		Boolean haveAcc = ACCUtil.isHaveAcc(prePos.getExData()) || ACCUtil.isHaveAcc(trackPositions.get(trackPositions.size() - 1).getExData());
		OilSta firstOilSta= new OilSta(preOilDto.getOil(), preOilDto.getOil1(), prePos.getSpeed(), prePos.getPointDt());
		if (haveAcc) {
			firstOilSta.setAccStatus(ACCUtil.getSimpleAcc(prePos.getExData()));
		}
		this.fillOilSta(oilStas, firstOilSta, prePos.getLat(), prePos.getLon(), mapType);
		oilStas.add(firstOilSta);

		/**加油区间 两两一组*/
		List<List<RefuelSta>> refuelIntervals = new ArrayList<>();
		//加油区间
		List<RefuelSta> sectionReful = new ArrayList<>();
		double firstOilValue = preOilDto.getOil();

//		//上一个加油区间的最终节点
//		RefuleSta preRefulsta;
//		//当前加油区间的最终节点
//		RefuleSta curRefulsta;
		long preTimes;
		long curTimes;
		boolean isRefule = false;
		int totalMileage = 0;

		//忽略点
		boolean isIgnorePoint = false;
		/**是否偷油点*/
		boolean isSteal = false;
		long sportTime = 0;
		int unchangeCount = 0;

		//优化思路1 ： 以百公里油耗稳步推进， 2： 加油速率稳步推进， 硬件不够软件来凑
		//偷油区间-- Buddha bless  modified by saiuna 2021-08-06 区分主副邮箱加油
		List<List<RefuelSta> > stealIntervals = new ArrayList<>();
		List<RefuelSta> sectionSteal = new ArrayList<>();

		//是否有副油箱
		boolean haveAuxiliaryOil = false;

		try {
			preTimes = sdf.parse(prePos.getPointDt()).getTime();
			Boolean filterRepeat = req.getFilterRepeat();

			// 获取搜索天数
			long diffDays = DateTimeUtil.diffDays(trackPositions.get(trackPositions.size() - 1).getPointDt()
					, trackPositions.get(0).getPointDt());
			//目前仅考虑 主油箱 ，尚未有副油箱
			for (int i = 1; i < trackPositions.size(); i++) {
				curPos = trackPositions.get(i);
				curOilDto = ExDataUtil.autoParseToBean(jsonObject, curPos, OilDTO.class, false);
				curTimes = sdf.parse(curPos.getPointDt()).getTime();

				// 去重
				boolean isRepeat = false;
				if (curOilDto != null && filterRepeat) {
					isRepeat = this.parseRepeat(curOilDto, preOilDto, curPos.getPointDt(), prePos.getPointDt(), stealPointDts, diffDays);
				}
				if (curPos.getSpeed() >= 10 && isRepeat) {
					continue;
				}

				OilSta oilSta = new OilSta(curOilDto.getOil(), curOilDto.getOil1(), curPos.getSpeed(), curPos.getPointDt());
				if (!haveAuxiliaryOil && oilSta.getOil1() > 0) {
					haveAuxiliaryOil = true;
				}
				if (haveAcc) {
					oilSta.setAccStatus(ACCUtil.getSimpleAcc(curPos.getExData()));
				}
				this.fillOilSta(oilStas, oilSta, curPos.getLat(), curPos.getLon(), mapType);
				oilStas.add(oilSta);
				if (curPos.getSignalMile() != -1) {
					totalMileage += curPos.getSignalMile().intValue();
				}
				if (curPos.getSpeed() > 10) {
					//异常-忽略点
					if (isIgnorePoint) {
						sportTime += curTimes - sdf.parse(prePos.getPointDt()).getTime();
					} else {
						sportTime += curTimes - preTimes;
					}
				}

				//考虑波动值, 加油时 是否会出现波动值，尽量减少波动区间
				double diffOil = curOilDto.getOil() - preOilDto.getOil();
//				long diffTimes = curTimes - preTimes;  //是否会出现两者时间一致~ 而导致 ArithmeticException: / by zero
				//加油速率默认 21 ~ 60 区间 （ 20L/minute or 60/minute）
				if (diffOil > 0) {
					float curRate = (float) (diffOil) / ((curTimes - preTimes) / SECOND);
					//是否在正常速率内 （默认速率 待大量数据做校准，调试））
					boolean curIsRefule = curRate >= minRate && curRate <= maxRate && curPos.getSpeed() < reruleMinSpeed;
//					if (isRefule) {
//						//连续加油__加油时期瞬间波动值
//					}
					if (curIsRefule) {
						isRefule = true;
						RefuelSta curRefuelSta = new RefuelSta(curOilDto.getOil(), curPos.getPointDt(), curTimes,
								curPos.getLon(), curPos.getLat(), curPos.getLonc(), curPos.getLatc());
						//前一个点仅在第一次添加
						if (sectionReful.size() == 0) {
							RefuelSta preRefuelSta = new RefuelSta(preOilDto.getOil(), prePos.getPointDt(), preTimes,
									prePos.getLon(), prePos.getLat(), prePos.getLonc(), prePos.getLatc());
							sectionReful.add(preRefuelSta);
						}
						sectionReful.add(curRefuelSta);
					}

					//上一个点是否 误判为 偷油点
					if (isSteal) {
						double diffOilWithSteal = sectionSteal.get(0).getVolume() - curOilDto.getOil();
						//暂定 波动值为 6
						if (Math.abs(diffOilWithSteal) < 6) {
							isSteal = false;
							sectionSteal = new ArrayList<>();
						}
					}
					unchangeCount = 0;
					prePos = curPos;
					preOilDto = curOilDto;
					preTimes = curTimes;
					isIgnorePoint = false;
					continue;
				}

				//区间结算
				//上一个点还在加油时， 突然中断为0, 或者波动过大时，
				if (isRefule) {
					//为0时 ------- 应该可以直接判断为异常~抛弃掉- 待测试及优化
					if (curOilDto.getOil() == 0) {
						unchangeCount = 0;
						//加油异常点（加油中是否出现波动，油量值为0 或 油量差 <= 0.....）
						float curRate = (float) (-diffOil) / ((curTimes - preTimes) /  SECOND);
						//异常速率-继续视为加油, 抛弃该点 油量点
						if (curRate > maxRate) {
							//仅更新定位点
							prePos = curPos;
							isIgnorePoint = true;
							continue;
						}
					} else if (diffOil == 0) {
						//终止或结束
						unchangeCount++;
						//连续三次 变化为0 || 存在断续加油情况， 此处微调 但结果变动大, modified by saiuna 2021-08-09，待更多数据完善
						if (unchangeCount >= 3 || (curTimes - preTimes)  > 60 * SECOND) {
							refuelIntervals.add(sectionReful);
							isRefule = false;
							preTimes = curTimes;
							sectionReful = new ArrayList<>();
							unchangeCount = 0;
						}

//						else if (curTimes - preTimes > 60 * SECOND) {
//							//存在断续加油情况， 此处微调 但结果变动大, modified by saiuna 2021-08-09，待更多数据完善
//							preTimes = curTimes;
//						}
						//跳过该时间
						prePos = curPos;
						preOilDto = curOilDto;
//						preTimes = curTimes;
						isIgnorePoint = false;
						continue;
					}
					//正常 -- 加油结束点， 油量不在变化（主要） 甚至减少时（次要，驾驶一段时间才会减少） 在正常情况下
					if (diffOil < 0) {
						/**若是加油过程中波动造成油量比上一个点少的话，此处逻辑则行不通*/
						refuelIntervals.add(sectionReful);
						unchangeCount = 0;
//						if (refuelIntervals.size() == 1) {
//							//上一个加油结束点  //可作为优化点，以上一次清算的加油结束点，并记录下该下标，可以补充数据
//							preRefulsta = sectionReful.get(sectionReful.size() - 1);
//						}
						isRefule = false;
						sectionReful = new ArrayList<>();
					}
					prePos = curPos;
					preOilDto = curOilDto;
					preTimes = curTimes;
					isIgnorePoint = false;
					continue;
				}

				//非加油状态时- 是否为偷油点--待实际数据支持
				if(isSteal || (diffOil < 0 && curPos.getSpeed() == 0 && prePos.getSpeed() == 0)) {
					float curRate = (float) (-diffOil) / ((curTimes - preTimes) /  SECOND);
					//偷油时可能存在的油量波动
					if (curRate > MIN_PUMPING_RATE  && curRate < MAX_PUMPING_RATE) {
//						stealOilList.add()
						isSteal = true;
						RefuelSta curSteal = new RefuelSta(curOilDto.getOil(), curPos.getPointDt(), curTimes,
								curPos.getLon(), curPos.getLat(), curPos.getLonc(), curPos.getLatc());
						curSteal.setStatus(1);
						//前一个点仅在第一次添加
						if (sectionSteal.size() == 0) {
							RefuelSta preSteal = new RefuelSta(preOilDto.getOil(), prePos.getPointDt(), preTimes,
									prePos.getLon(), prePos.getLat(), prePos.getLonc(), prePos.getLatc());
							preSteal.setStatus(0);
							sectionSteal.add(preSteal);
						}
						sectionSteal.add(curSteal);
					} else if (Math.abs(diffOil) < 6 && !sectionSteal.isEmpty()) {
						//Thief are very very happy
						stealIntervals.add(sectionSteal);
						isSteal = false;
						sectionSteal = new ArrayList<>();
					}

					prePos = curPos;
					preOilDto = curOilDto;
					preTimes = curTimes;
					isIgnorePoint = false;
					continue;
				}

				//last 选手交接
				prePos = curPos;
				preOilDto = curOilDto;
				preTimes = curTimes;
				isIgnorePoint = false;
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
//		hanldeAuxiliaryOil();

		Double totalRefuel = 0D;
		long totalRefuelTimes = 0;
		List<RefuelSta> resultRefule = new ArrayList<>(refuelIntervals.size());
		//默认 60s
		long changeTime = 60 * 1000;
		boolean isCheckChangeTime = false;
		if (req.getChangeSecondTime() != null && req.getChangeSecondTime() > 0) {
			isCheckChangeTime = true;
			changeTime = req.getChangeSecondTime() * 1000;
		}

		for (List<RefuelSta> subReful : refuelIntervals) {
			RefuelSta firstRefule = subReful.get(0);
			RefuelSta lastRefule = subReful.get(subReful.size() - 1);
			double tempRefuleCount = lastRefule.getVolume() - firstRefule.getVolume();
			//单次加油太低则去除，暂定 15
			if (tempRefuleCount < 15) {
				continue;
			}
			long tempRefuleTimeStamp = lastRefule.getRefuleTimeStamp() - firstRefule.getRefuleTimeStamp();
			//暂定60s内 不计算在内。
			if (isCheckChangeTime && tempRefuleTimeStamp <= changeTime) {
				continue;
			}
			float curRate = (float) (tempRefuleCount) / (tempRefuleTimeStamp /  SECOND);
			//仪表盘波动太大
			if (curRate < minRate || curRate > maxRate) {
				continue;
			}

			totalRefuel += tempRefuleCount;
			totalRefuelTimes += tempRefuleTimeStamp;

//			firstRefule.setStartTime(DateTimeUtil.convertUtc0ToLocalTime(firstRefule.getRefuleTime(), 28800) );
//			firstRefule.setEndTime(DateTimeUtil.convertUtc0ToLocalTime(lastRefule.getRefuleTime(), 28800));
			firstRefule.setStartTime(firstRefule.getRefuleTime());
			firstRefule.setEndTime(lastRefule.getRefuleTime());
			firstRefule.setVolume(tempRefuleCount);
			firstRefule.setOilNum(1);
			resultRefule.add(firstRefule);
		}

		Double totalStealOil = 0D;
		totalStealOil = resultSteals.stream().mapToDouble(RefuelSta::getVolume).sum();

		//总油耗
		double oilConsumption = firstOilValue - curOilDto.getOil() + totalRefuel + totalStealOil;

		if (oilConsumption < 0) {
			oilConsumption = 0;
		}

		//获取副油箱
		if (haveAuxiliaryOil) {
			//副油箱1号
			AuxiliaryTank auxiliaryTank = PositionBusinessUtil.hanldeAuxiliaryTank(trackPositions, minRate, maxRate, req.getChangeSecondTime(), 2);
			oilConsumption += auxiliaryTank.getOilConsumption();
			resultRefule.addAll(auxiliaryTank.getRefuleStas());
			resultSteals.addAll(auxiliaryTank.getResultSteals());
			totalRefuelTimes += auxiliaryTank.getTotalRefuelTimes();
		}
		double mileage = mileageData.getTotalMileage();

		if (sportTime > 0) {
			BigDecimal bdSpeed = new BigDecimal(totalMileage * 3600D / sportTime);
			double speedAvg = bdSpeed.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			oilStaBo.setSpeedAvg(speedAvg > 300 ? 0 : speedAvg);
		} else {
			oilStaBo.setSpeedAvg(0D);
		}

		if(mileage < 1){
			oilStaBo.setFuelAvg(0D);
		}else if (mileage > 0 && oilConsumption > 0) {
			LogUtil.info("=======>>> 里程为{},油量为：{}", mileage, oilConsumption);
			BigDecimal bdtFuelAvg = new BigDecimal(oilConsumption * 100 / mileage);
			double fuelAvg = bdtFuelAvg.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			//上千油耗emmmm......加油区间产生的异常公里数
			oilStaBo.setFuelAvg(fuelAvg < 0 || fuelAvg > 1000 ? 0D : fuelAvg);
		} else {
			oilStaBo.setFuelAvg(0D);
		}

		if (haveAuxiliaryOil && resultRefule.size() > 0) {
			Collections.sort(resultRefule, (o1, o2) -> DateTimeUtil.compare_date(sdf, o1.getStartTime(), o2.getStartTime()) ? -1 : 1);
		}

		// 合并加减油区间，并按开始时间倒序
		List<RefuelSta> resultSta = this.mergeIntervals(resultRefule, resultSteals);
		oilStaBo.setMachineName(car.getMachineName());
		oilStaBo.setRefuelCount(resultRefule.size());
		oilStaBo.setStealCount(resultSteals.size());
		oilStaBo.setOilStas(oilStas);
		oilStaBo.setRefuelIntervals(resultSta);
		oilStaBo.setTotalRefuelTimes(totalRefuelTimes);
		oilStaBo.setMileage(mileageData.getTotalMileage());
		oilStaBo.setMileageMeter(mileageData.getTotalMileageMeter().intValue());
		oilStaBo.setHaveAcc(haveAcc);
		oilStaBo.setOilConsumption(oilConsumption);
		// 保留两位小数
		oilStaBo.setTotalRefuel(BigDecimal.valueOf(totalRefuel).setScale(2, RoundingMode.HALF_UP).doubleValue());
		oilStaBo.setTotalSteal(BigDecimal.valueOf(totalStealOil).setScale(2, RoundingMode.HALF_UP).doubleValue());
		return oilStaBo;

	}

	@Override
	public void getStaOilExport(TokenUser userDto, OilStaReq req, HttpServletResponse response){
		OilStaBo staOil = getStaOilStatistics(req,userDto, carService.getByCarId(req.getCarId()));
		if(CollUtil.isEmpty(staOil.getRefuelIntervals())){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		// 获取表头
		String tableHeaders = excelHeaderBuilderService.getOilStaTableHeaders(userDto, carService.getByCarId(staOil.getCarId()), req, staOil);

		// 表格数据行
		List<List<String>> result = new ArrayList<>();

		RefuelSta refuelSta;
		List<String> items;

		List<Integer> transCodeList = StaOilExportTableHeaders.TRANS_CODE_LIST;

		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transCodeList, userDto.getLang());

		// 地址校正
		Integer mapType = req.getMapType() == null ? 1 : req.getMapType();

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (int i = 0; i < staOil.getRefuelIntervals().size(); i++) {
            refuelSta = staOil.getRefuelIntervals().get(i);
            items = new ArrayList<>();
            items.add(i + 1 + "");
            String oilType;
			if (Objects.equals(refuelSta.getOilNum(), 1) || Objects.equals(refuelSta.getOilNum(), 0)) {
				oilType = translate.get(StaOilExportTableHeaders.MAIN_FUEL_TANK.getTransCode());
			} else if (Objects.equals(refuelSta.getOilNum(), 2)) {
				oilType = translate.get(StaOilExportTableHeaders.AUXILIARY_TANK.getTransCode());
			} else {
				oilType = "Unknown";
			}
            items.add(oilType);
			items.add(refuelSta.getStatus() == 2 ? translate.get(StaOilExportTableHeaders.FUEL_THEFT.getTransCode()) : translate.get(StaOilExportTableHeaders.FUEL_UP.getTransCode()));
            String startTime = DateTimeUtil.convertUtc0ToLocalTime(format, refuelSta.getStartTime(), userDto.getTimeZone());
            String endTime = DateTimeUtil.convertUtc0ToLocalTime(format, refuelSta.getEndTime(), userDto.getTimeZone());
            items.add(String.format("%s ~ %s", startTime, endTime));
            items.add(String.format("%.2f", refuelSta.getVolume()));
			items.add(DateTimeUtil.getSeconds(startTime, endTime)+"");
			String address = "-";
			if (refuelSta.getLat() != null && refuelSta.getLon() != null) {
				Coordinate coordinate = calibrateService.calCoordinate(refuelSta.getLat(), refuelSta.getLon(), mapType);
				address = MapUtils.GetURL(userDto.getLang(), coordinate.getLonc(), coordinate.getLatc());
			}
			items.add(address);
			result.add(items);
        }
		if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	@Override
	public List<BussinessDaySta> getBussinessSta(UserDto userDto, Long userId, CarDto treeCar, String startTime, String endTime, Integer timeZoneSecond, Integer mapType) {
		List<BussinessDaySta> bussinessDayStaList = new ArrayList<>();
		if (treeCar == null) {
			return bussinessDayStaList;
		}
		if (timeZoneSecond == null) {
			//默认东八
			timeZoneSecond = 28800;
		}

		String loaclStart =DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond);
		String loaclEnd =DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond);
		List<String> dates = DateTimeUtil.getBetweenDates(loaclStart,loaclEnd);
		String imei = treeCar.getImei();

		Map<String,Object> params= new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("timeZoneSecond", timeZoneSecond * 1000);

		Map<String, BussinessDaySta> dateMap= new TreeMap<>();
		dates.forEach(day -> dateMap.put(day, new BussinessDaySta(day, treeCar.getCarId(), treeCar.getUserId(), imei, treeCar.getMachineName())));
		CarDto car = BeanUtil.copyProperties(treeCar, CarDto.class);

		List<Position> positoinsDB = Collections.emptyList();
		try {
			positoinsDB = positionTdengineDao.getByImeiTimeAndZone(params);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex.getMessage());
		}
		positoinsDB = HistoryFilterUtil.filterPositionByPointType(positoinsDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> positionsList = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positoinsDB, 180L, false);
		if (positionsList.size() < 2) {
			for (Map.Entry<String, BussinessDaySta> staEntry : dateMap.entrySet()) {
				bussinessDayStaList.add(staEntry.getValue());
			}
			return bussinessDayStaList;
		}

		//简单做.....先切割日期
		List<List<Position>> positionByDay = SpiltPositionByDay(positionsList);
		Integer stopTime = 180;
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		for (List<Position> positions : positionByDay) {
			if (positions.size() < 2) {
				continue;
			}
			Position prePos = positions.get(0);
			String preDay = prePos.getPointDt().substring(0, 10);
			long loaclStartTimes = DateTimeUtil.getMillisTime(sdf, preDay + " 00:00:00");
			long preTime = DateTimeUtil.getMillisTime(sdf, prePos.getPointDt());

			Position curPos;
			long curTime;

			int totalMileage = 0;
			long stopMillisTimes = 0;
			long drivingMillisTimes = 0;

			//起始时间及位置
			BussinessDaySta daySta = dateMap.get(preDay);
			if (daySta != null) {
				Position endPos = positions.get(positions.size() - 1);
				daySta.setStartTime(prePos.getPointDt());
				daySta.setEndTime(endPos.getPointDt());
				daySta.setEndAddress(mapService.getAddress(endPos.getLon(), endPos.getLat()));
				daySta.setStartAddress(mapService.getAddress(prePos.getLon(), endPos.getLat()));
			}
			//停留时间
			if (prePos.getStopTime() > stopTime) {
				stopMillisTimes += DistanceStaUtil.getStopMillisTime(sdf, loaclStartTimes, prePos);
			}

			//驾驶时长
			List<List<Long>> driveSpanList = new ArrayList<>();
			List<Long> driveSpan = new ArrayList<>();
			for (int i = 1; i < positions.size(); i++) {
				curPos = positions.get(i);
				curTime = DateTimeUtil.getMillisTime(sdf, prePos.getPointDt());

				//计算停留时长
				if (curPos.getStopTime() > stopTime) {
					stopMillisTimes += DistanceStaUtil.getStopMillisTime(sdf, loaclStartTimes, curPos);
				}
				if (curPos.getSignalMile() > 0) {
					totalMileage += curPos.getSignalMile().intValue();
				}

				//驾驶时长++
				if (curPos.getStopTime() < 0 || curPos.getSignalMile() <= 0) {
					prePos = curPos;
					preTime = curTime;
					continue;
				}

				//运动结束的定位点
				if (curPos.getSpeed().equals(0)) {
					//只有运动结束的定位点，没有统计意义
					if (driveSpan.size() == 0) {
						prePos = curPos;
						preTime = curTime;
						continue;
					}

					//大于20分钟
					if (curTime - preTime > DistanceStaUtil.getDriveSpanTime()) {
						prePos = curPos;
						preTime = curTime;
						//结束
						if (driveSpan.size() > 1) {
							driveSpanList.add(driveSpan);
						}
						driveSpan = new ArrayList<>();
						continue;
					}

					driveSpanList.add(driveSpan);
					driveSpan = new ArrayList<>();
					prePos = curPos;
					preTime = curTime;
					continue;
				}

				//连续驾驶大于20分钟
				if (curTime - preTime > DistanceStaUtil.getDriveSpanTime()) {
					if (driveSpan.size() > 1) {
						driveSpanList.add(driveSpan);
					}
					driveSpan = new ArrayList<>();
				} else {
					driveSpan.add(curTime);
				}
				prePos = curPos;
				preTime = curTime;
			}

			daySta.setStopTime(stopMillisTimes);

			if (totalMileage > 0) {
				BigDecimal bd = new BigDecimal(totalMileage/1000F);
				daySta.setMileage(bd.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
			}
			//驾驶时长 ms
			for (List<Long> driveTimes : driveSpanList) {
				if (driveTimes.size() < 2) {
					continue;
				}
				Long tempDriveTime = driveTimes.get(driveTimes.size() - 1) - driveTimes.get(0);
				drivingMillisTimes += tempDriveTime;
			}
			daySta.setDrivingTime(drivingMillisTimes);
		}

		for (Map.Entry<String, BussinessDaySta> staEntry : dateMap.entrySet()) {
			bussinessDayStaList.add(staEntry.getValue());
		}
		return bussinessDayStaList;
	}

	@Resource
	private ThreadPoolTaskExecutor takeAddressThreadPool;
	@Override
	public Map<String, String> getAddress(List<Position> positions, String lang, Boolean customUser) {
		ConcurrentHashMap<String, String> result = new ConcurrentHashMap<>(positions.size());
		//先获取geoKey，避免重复获取
		String geoKey = tencentKey;
		//先分组
		int gap = 50;
		int group = positions.size() % gap == 0 ? positions.size() / gap : positions.size() / gap + 1;
		long start = System.currentTimeMillis();
		AtomicInteger one = new AtomicInteger();
		AtomicInteger two = new AtomicInteger();
		AtomicInteger three = new AtomicInteger();
		CountDownLatch latch = new CountDownLatch(group);
		Vector<Long> speed = new Vector<>(positions.size());
		for (int i = 0; i < group; i++) {
			List<Position> partition;
			if(i == group-1){
				partition = positions.subList(i * gap, positions.size());
			}else {
				partition = positions.subList(i * gap, (i + 1) * gap);
			}
			takeAddressThreadPool.execute(() -> {
				String address;
				for (Position position : partition) {
					Double lon = position.getLonc();
					Double lat = position.getLatc();
					String key = lon + "_" + lat;

					if(result.containsKey(key)){
						continue;
					}
					// 定制用户才需要解析具体地址信息,都是国内用户
					if(customUser){
						/**1.优先去自有的地址解析服务拿地址*/
						Long s = System.currentTimeMillis();
						address = mapService.getAddress(lon, lat);
						speed.add(System.currentTimeMillis() - s);
						if (address!=null&&!address.equals("位置描述失败")) {
							one.incrementAndGet();
							result.put(key, address);
							continue;
						}
						/**2.使用腾讯接口获取地址*/
						address = getAddressByTencent(lat, lon, geoKey);
						if(CharSequenceUtil.isNotBlank(address)){
							two.incrementAndGet();
							result.put(key, address);
							continue;
						}
						/**3.请求OSM接口*/
						address = getAddressByOSM(lat, lon);
						if(CharSequenceUtil.isNotBlank(address)){
							three.incrementAndGet();
							result.put(key, address);
							continue;
						}
					}
					/**4。手动拼接*/
					address = getAddressByManualSpell(lat, lon, lang);
					result.put(key, address);
				}
				latch.countDown();
			});
		}
		try {
			latch.await();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		Long collect = speed.stream().collect(Collectors.summingLong(s -> s));
		if(customUser){
			log.info("每个请求平均耗时" + collect/speed.size()+";查询地址耗时=" + (System.currentTimeMillis() - start)+";one=" + one.incrementAndGet()+";two=" + two.incrementAndGet()+";three=" + three.incrementAndGet());
		}else{
			log.info("查询地址耗时=" + (System.currentTimeMillis() - start));
		}
		return result;
	}

	@Override
	public void queryHistoryExport(HistoryTraceReq historyTraceReq, TokenUser userDtoToken, HttpServletResponse response){
		List<String[]> result=new ArrayList<>();
		String tableHeads = queryHistoryData(result, historyTraceReq, userDtoToken);
		ExportExcelUtils.exportPosHisToExcel(response, tableHeads, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	@Override
	public Boolean exportNeedAddress(TokenUser userDtoToken){
		return userService.customUserCheck(userDtoToken);
	}

	/**
	 * 获取历史回放数据
	 * @param result 回放数据结果
	 * @Return 表头
	 */
	@Override
	public String queryHistoryData(List<String[]> result, HistoryTraceReq historyTraceReq, TokenUser userDtoToken){
		historyTraceReq.setNeedAddress(Objects.isNull(historyTraceReq.getNeedAddress())?true:false);
		String startTime = historyTraceReq.getStartTime();
		String endTime = historyTraceReq.getEndTime();
		Long interval = historyTraceReq.getTimeInterval();
		String stateParams = historyTraceReq.getStateParams();
		String lang= userDtoToken.getLang().toUpperCase();
		Integer timeZoneSecond = userDtoToken.getTimeZone();

		CarDto car = carService.getByCarId(historyTraceReq.getCarId());

		PositionHistoryReqDto positionHistoryReqDto = new PositionHistoryReqDto();
		BeanUtils.copyProperties(historyTraceReq, positionHistoryReqDto);
		List<Position> normalPositions = queryHistory(positionHistoryReqDto);
		//S13-B需要把GPS定位显示为北斗定位
		PositionBusinessUtil.pointTypeCustom(normalPositions, car.getMachineType());
		//S116-B过滤连续速度为0的定位点，只保留第一个
		PositionBusinessUtil.filterStillPosition(normalPositions, car.getMachineType());

//		PositionStatistic posStatistic = new PositionStatistic(0L,0L);
//		List<Position> positions = HistoryFilterUtil.filterTrackPosition(normalPositions,posStatistic, false);
		Long drivingDuration = HistoryFilterUtil.calculateTotalDriveTime(normalPositions);
		//时间间隔为秒
		if(interval!=null&&interval>0) {
			normalPositions = timeIntervalFilter(normalPositions,interval);
		}
		// 获取用户速度单位 公里每小时km/h 或 英里每小时mph
		// todo 优化，获取用户偏好，可以添加本地缓存
		String speedUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
		Integer mileage = 0;
        if (normalPositions.size()>0){
            mileage = normalPositions.get(normalPositions.size() - 1).getMileage();
        }
		// 表头顺序固定
		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, PointTypeTranslate.TRANS_CODE_LIST, userDtoToken.getLang());
		if(CollectionUtils.isNotEmpty(normalPositions)){
			List<List<Position>> pageLists = ListUtils.subList(normalPositions, 1000);
			for (List<Position> pageList : pageLists) {
				// 多线程获取地址信息 避免大对象产生
				Map<String, String> addressMap = Maps.newHashMap();
				if (historyTraceReq.getNeedAddress()){
					addressMap = getAddress(pageList, lang, exportNeedAddress(userDtoToken));
				}

				for(int i=0; i < pageList.size();i++){
					Position position = pageList.get(i);
					int size=i+1;
					String gpsTime=DateTimeUtil.convertUtc0ToLocalTime(position.getPointDt(), timeZoneSecond, userDtoToken.getTimeScale());
					String direction= DirectionUtil.getDirection(position.getDir(), lang);
					String acc="";
					String location= addressMap.containsKey(position.getLonc()+"_"+position.getLatc())?addressMap.get(position.getLonc()+"_"+position.getLatc()):"-";
					if(lang.contains("CN")){ //国内
						acc=ACCUtil.getAccStatus(position.getStatus())?"开":"关";
					} else {
						acc=ACCUtil.getAccStatus(position.getStatus())?"ON":"OFF";
					}
					String speed = MileageUtil.getSpeedByPerfence(position.getSpeed().toString(), userDtoToken.getMileageUnit()).getSpeed2String();
					//构建参数
					List<String> paramList = buildParamList(position, size, gpsTime, speed, direction, acc, stateParams, location,translate);
					String[] paramArray = paramList.toArray(new String[0]);
					result.add(paramArray);
				}
			}
		}
		mileage = Objects.isNull(mileage)?0:mileage;
		//导出标题,国际化
		return excelHeaderBuilderService.getQueryHistoryTableHeaders(userDtoToken, car.getCarNO(), timeZoneSecond, startTime, endTime, mileage, drivingDuration, speedUnit, stateParams);
	}

	@NotNull
	private static List<String> buildParamList(Position position, int size, String gpsTime, String speed, String direction,
											   String acc, String stateParams, String location,Map<Integer, String> translate) {
		// 获取扩展字段
		String exData = position.getExData();

		List<String> paramList = new ArrayList<>();
		Map<String, String> dataMap = ExDataUtil.getDataMap(exData);
		List<Long> stateParamIds = ListUtils.getNonRepeatLongList(stateParams);
		stateParamIds.forEach(index->{
			if (index.equals(Long.valueOf(ExportTraceParamEnum.SERIAL_NUMBER.getIndex()))){
				paramList.add(String.valueOf(size));
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.POSITIONING_TIME.getIndex()))){
				paramList.add(gpsTime);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.LONGITUDE.getIndex()))){
				paramList.add(String.valueOf(position.getLonc()));
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.LATITUDE.getIndex()))){
				paramList.add(String.valueOf(position.getLatc()));
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.SPEED.getIndex()))){
				paramList.add(speed);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.DIRECTION.getIndex()))){
				paramList.add(direction);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.ACC.getIndex()))){
				paramList.add(acc);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.MAIN_FUEL_TANK.getIndex()))){
				String startOv = Optional.ofNullable(dataMap.get("ov")).filter(value -> !value.isEmpty()).orElse("--");
				paramList.add(startOv);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.SUB_FUEL_TANK.getIndex()))){
				String startOv1 = Optional.ofNullable(dataMap.get("ov1")).filter(value -> !value.isEmpty()).orElse("--");
				paramList.add(startOv1);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.TEMPERATURE.getIndex()))){
				String temperature = Optional.ofNullable(dataMap.get("t")).filter(value -> !value.isEmpty()).orElse("--");
				paramList.add(temperature);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.HUMIDITY.getIndex()))){
				String temperature = Optional.ofNullable(dataMap.get("t")).filter(value -> !value.isEmpty()).orElse("--");
				paramList.add(temperature);
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.POSITIONING_MODE.getIndex()))){
				Integer transCode = PointTypeTranslate.getTransCodeByType(position.getPointType());
				paramList.add(translate.get(transCode));
			}
			if (index.equals(Long.valueOf(ExportTraceParamEnum.LOCATION.getIndex()))){
				paramList.add(location);
			}
		});
		return paramList;
	}

	@Override
	public PagableVO<StopDetail> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType) {

		Integer totalCount = 0;
		List<StopDetail> stopDetails = new ArrayList<>();
		Integer stopTime = 180;
		if (stopInterval != null && stopInterval > 0) {
			stopTime = stopInterval;
		}

		String imei = carService.getImei(carId);
		List<CarStatusDto> carStatusDtoList = carStatusService.getStatusByCarIds(Lists.newArrayList(carId), mapType);
//		if (CollectionUtils.isEmpty(carStatusDtoList)) {
//			return JsonResponseUtil.succ(Collections.emptyList());
//		}

		PagableVO<StopDetail> pagableVO = new PagableVO<>();

		Boolean isAddLast = false;  //判断是否添加最后一条数据
		StopDetail lastStop = new StopDetail();

		if (CollUtil.isNotEmpty(carStatusDtoList) && acc != null) {
//			CarStatusDto carStatus = carStatusDtoList.get(0);
			Boolean isAcc = ACCUtil.isHaveAcc(carStatusDtoList.get(0).getExData());
			// zhidan said that retrun emtylis  if have'nt key 's' from eData
			if (!isAcc) {
				pagableVO.setTotal(totalCount);
				pagableVO.setData(stopDetails);
				return pagableVO;
			}
		}

		List<Position> positions = getByImeiAndTime(imei, startTime, endTime, null);
		if (acc == null) {
			totalCount = DistanceStaUtil.getStopDetailByPage(positions,carId,stopTime,pageNO,rowCount,stopDetails);
		} else {
			totalCount = DistanceStaUtil.getStopDetailAndAccByPage(positions, carId, acc, stopTime, pageNO, rowCount, stopDetails);
		}

		//小于分页才加上
		if (carStatusDtoList.size() > 0){
			CarStatusDto carStatusDto = carStatusDtoList.get(0);
			String endTime1=DateTimeUtil.getUTCNowTime(carStatusDto.getStaticTime());
			if(stopDetails.size()>0){
				StopDetail stopDetail=stopDetails.get(stopDetails.size()-1);
				if(stopDetail!=null){
					endTime1=stopDetail.getEndTime();
				}
			}
//			if (DateTimeUtil.compare_date2(DateTimeUtil.getUTCNowTime(), endTime) ) {//1.传过来的结束时间<=当前时间  用当前时间作为结束时间
//				lastStop.setLat(carStatusDto.getLat());
//				lastStop.setLatc(carStatusDto.getLatc());
//				lastStop.setLon(carStatusDto.getLon());
//				lastStop.setLonc(carStatusDto.getLonc());
//				lastStop.setStartTime(endTime1);
//				lastStop.setEndTime(DateTimeUtil.getUTCNowTime());
//				lastStop.setCarId(carStatusDto.getCarId());
//				//计算停留时间
//				Integer time = DateTimeUtil.getSeconds(lastStop.getStartTime(), lastStop.getEndTime());
//				if (time >= stopTime) {
//					lastStop.setStopTime(time);
//					isAddLast = true;
//				}
//
//			} else if (DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(carStatusDto.getStaticTime()), endTime) &&
//					DateTimeUtil.compare_date(endTime, DateTimeUtil.getUTCNowTime())) { //2  最后的停止时间<.传过来的结束时间 < 当前时间
//
//				lastStop.setLat(carStatusDto.getLat());
//				lastStop.setLatc(carStatusDto.getLatc());
//				lastStop.setLon(carStatusDto.getLon());
//				lastStop.setLonc(carStatusDto.getLonc());
//				lastStop.setStartTime(endTime1);
//				lastStop.setEndTime(endTime);
//				lastStop.setCarId(carStatusDto.getCarId());
//				//计算停留时间
//				Integer time = DateTimeUtil.getSeconds(lastStop.getStartTime(), lastStop.getEndTime());
//				if (time >= stopTime) {
//					lastStop.setStopTime(time);
//					isAddLast = true;
//				}
//
//			}
		}

		/**校验经纬度*/
		for (StopDetail detail : stopDetails) {
			if (detail.getLat() != null && detail.getLon() != null) {
				Coordinate coordinate = calibrateService.calCoordinate(detail.getLat(), detail.getLon(), mapType);
				detail.setLatc(coordinate.getLatc());
				detail.setLonc(coordinate.getLonc());
			}
		}
		/**补录最后一条数据*/
//		if (isAddLast) {
//			totalCount++;
//			//最后一条数据才添加
//			if (stopDetails.size() < rowCount) {
//				stopDetails.add(lastStop);
//			}
//		}
		pagableVO.setTotal(totalCount);
		pagableVO.setData(stopDetails);
		return pagableVO;
	}

	@Override
	public StopDetailResDto getStopDetailFeign(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType) {

		Integer totalCount = 0;
		List<StopDetail> stopDetails = new ArrayList<>();
		Integer stopTime = 180;
		if (stopInterval != null && stopInterval > 0) {
			stopTime = stopInterval;
		}

		String imei = carService.getImei(carId);
		List<CarStatusDto> carStatusDtoList = carStatusService.getStatusByCarIds(Lists.newArrayList(carId), mapType);
//		if (CollectionUtils.isEmpty(carStatusDtoList)) {
//			return JsonResponseUtil.succ(Collections.emptyList());
//		}

		StopDetailResDto feignVo = new StopDetailResDto();

		Boolean isAddLast = false;  //判断是否添加最后一条数据
		StopDetail lastStop = new StopDetail();

		if (CollUtil.isNotEmpty(carStatusDtoList) && acc != null) {
//			CarStatusDto carStatus = carStatusDtoList.get(0);
			Boolean isAcc = ACCUtil.isHaveAcc(carStatusDtoList.get(0).getExData());
			// zhidan said that retrun emtylis  if have'nt key 's' from eData
			if (!isAcc) {
				feignVo.setCount(totalCount);
				feignVo.setStopDetails(stopDetails);
				return feignVo;
			}
		}

		List<Position> positions = getByImeiAndTime(imei, startTime, endTime, null);
		if (acc == null) {
			totalCount = DistanceStaUtil.getStopDetailByPage(positions,carId,stopTime,pageNO,rowCount,stopDetails);
		} else {
			totalCount = DistanceStaUtil.getStopDetailAndAccByPage(positions, carId, acc, stopTime, pageNO, rowCount, stopDetails);
		}

		//小于分页才加上
		if (carStatusDtoList.size() > 0){
			CarStatusDto carStatusDto = carStatusDtoList.get(0);
			String endTime1=DateTimeUtil.getUTCNowTime(carStatusDto.getStaticTime());
			if(stopDetails.size()>0){
				StopDetail stopDetail=stopDetails.get(stopDetails.size()-1);
				if(stopDetail!=null){
					endTime1=stopDetail.getEndTime();
				}
			}
			if (DateTimeUtil.compare_date2(DateTimeUtil.getUTCNowTime(), endTime) ) {//1.传过来的结束时间<=当前时间  用当前时间作为结束时间
				lastStop.setLat(carStatusDto.getLat());
				lastStop.setLatc(carStatusDto.getLatc());
				lastStop.setLon(carStatusDto.getLon());
				lastStop.setLonc(carStatusDto.getLonc());
				lastStop.setStartTime(endTime1);
				lastStop.setEndTime(DateTimeUtil.getUTCNowTime());
				lastStop.setCarId(carStatusDto.getCarId());
				//计算停留时间
				Integer time = DateTimeUtil.getSeconds(lastStop.getStartTime(), lastStop.getEndTime());
				if (time >= stopTime) {
					lastStop.setStopTime(time);
					isAddLast = true;
				}

			} else if (DateTimeUtil.compare_date(DateTimeUtil.getUTCNowTime(carStatusDto.getStaticTime()), endTime) &&
					DateTimeUtil.compare_date(endTime, DateTimeUtil.getUTCNowTime())) { //2  最后的停止时间<.传过来的结束时间 < 当前时间

				lastStop.setLat(carStatusDto.getLat());
				lastStop.setLatc(carStatusDto.getLatc());
				lastStop.setLon(carStatusDto.getLon());
				lastStop.setLonc(carStatusDto.getLonc());
				lastStop.setStartTime(endTime1);
				lastStop.setEndTime(endTime);
				lastStop.setCarId(carStatusDto.getCarId());
				//计算停留时间
				Integer time = DateTimeUtil.getSeconds(lastStop.getStartTime(), lastStop.getEndTime());
				if (time >= stopTime) {
					lastStop.setStopTime(time);
					isAddLast = true;
				}

			}
		}

		/**校验经纬度*/
		for (StopDetail detail : stopDetails) {
			if (detail.getLat() != null && detail.getLon() != null) {
				Coordinate coordinate = calibrateService.calCoordinate(detail.getLat(), detail.getLon(), mapType);
				detail.setLatc(coordinate.getLatc());
				detail.setLonc(coordinate.getLonc());
			}
		}
		/**补录最后一条数据*/
		if (isAddLast) {
			totalCount++;
			//最后一条数据才添加
			if (stopDetails.size() < rowCount) {
				stopDetails.add(lastStop);
			}
		}
		feignVo.setCount(totalCount);
		feignVo.setStopDetails(stopDetails);
		return feignVo;
	}

	@Override
	public List<String> existsByTime(Long carId, String times, TokenUser userDtoToken) {
		if(CharSequenceUtil.isEmpty(times)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		String[] timeArr = times.split(",");
		// 暂只支持连续查询两个月的数据
		if(timeArr.length > 2){
			throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
		}
		CarDto car = carService.getByCarId(carId);
		Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
		for (String time : timeArr) {
			if(!DateTimeUtil.isValidDate(time, "yyyy-MM")){
				throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
			}
		}
		List<String> result = new ArrayList<>();
		Integer timeZoneSecond = userDtoToken.getTimeZone();
		String startTime;
		String endTime;
		List<String> imeis = Collections.singletonList(car.getImei());
		for (String time : timeArr) {
			// 客户端时间转UTC
			startTime = DateTimeUtil.convertLocalTimeToUTC0(time + "-01 00:00:00", timeZoneSecond);
			endTime = DateTimeUtil.getLastDayOfMonth(time);
			endTime = DateTimeUtil.convertLocalTimeToUTC0(endTime + " 23:59:59", timeZoneSecond);
			List<PositionArchive> positionArchiveList = positionArchiveService.getByImeis(startTime, endTime, imeis);
			// UTC 转客户端时间后获取有数据的天数
			List<String> collect = positionArchiveList.stream()
					.map(v -> {
						String createTime = DateTimeUtil.convertUtc0ToLocalTime(v.getCreateTime(), timeZoneSecond);
						return createTime.substring(0, 10);
					}).distinct()
					.collect(Collectors.toList());
			result.addAll(collect);
			// 当天数据还未归档，需单独查询
			String localNowTime = DateTimeUtil.getLocalNowTime(timeZoneSecond);
			if(timeZoneSecond <= 0 && time.equals(localNowTime.substring(0, 7))){
				String utcTimeAtLocalZeroTime = DateTimeUtil.getLocalZeroTime(timeZoneSecond);
				List<Position> byImeiAndTime = getByImeiAndTime(car.getImei(), utcTimeAtLocalZeroTime, DateTimeUtil.getUTCNowTime(), null);
				if(CollUtil.isNotEmpty(byImeiAndTime)){
					result.add(localNowTime.substring(0, 10));
				}
			}
		}
		return result;
	}

	@Override
	public PageVO<DistanceStaResDto> distanceSta(DistanceStaReqDto reqDto, Integer diffDay) {
		// 里程前端传米，转换成公里km
		if (Objects.nonNull(reqDto.getMileage())){
			BigDecimal mileage = NumberUtil.div(reqDto.getMileage(), 1000, 2);
			reqDto.setMileage(mileage);
		}
		BigDecimal mileageDec = reqDto.getMileage();
		Integer mileage = null;
		if (null != mileageDec) {
			mileage = mileageDec.intValue();
		}
		TokenUser user = UserContextHolder.getCurrentUser().get();
		String startTime = reqDto.getStartTime();
		String endTime = reqDto.getEndTime();
		Integer driveTime = reqDto.getDriveTime();
		if (UserUtils.singleDevice(user)){
			reqDto.setCarId(user.getUserId());
		}
		Long carId = reqDto.getCarId();
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, diffDay);
		PageVO<DistanceStaResDto> pageVO = new PageVO<>();
		CarDto car = carService.getByCarId(carId);
		int count = 0;
		List<DistanceStaResDto> distanceStaResDtos = new ArrayList<>();
		List<Position> positions = getByImeiAndTime(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
		List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, reqDto.getIntervalTime());
		if (driveSpanList.size() > 0) {
			Map<String, Object> map = DistanceStaUtil.getDriveSpanStatisticByPage(carId, driveSpanList, mileage, driveTime, reqDto.getPageIndex(), reqDto.getPageSize());
			distanceStaResDtos = (List<DistanceStaResDto>) map.get("list");
			count = (Integer) map.get("count");
		}
		pageVO.setTotal(count);
		// 校准经纬度
		int mapType = reqDto.getMapType() == null ? MapConstant.MAP_BAIDU : reqDto.getMapType();
		Point p;
		for (DistanceStaResDto distanceStaResDto : distanceStaResDtos) {
			//pc端使用米
			distanceStaResDto.setMaxSpeedPc(distanceStaResDto.getMaxSpeed()*1000);
			distanceStaResDto.setAverageSpeedPc(distanceStaResDto.getAverageSpeed()*1000);
			//无需做公里英里转换，前端完成
			distanceStaResDto.setMachineName(car.getMachineName());
			p = calibrateService.calibrateOffSet(distanceStaResDto.getStartLon(), distanceStaResDto.getStartLat(), mapType);
			distanceStaResDto.setStartLonC(p.getX());
			distanceStaResDto.setStartLatC(p.getY());
			p = calibrateService.calibrateOffSet(distanceStaResDto.getEndLon(), distanceStaResDto.getEndLat(), mapType);
			distanceStaResDto.setEndLonC(p.getX());
			distanceStaResDto.setEndLatC(p.getY());
		}
		pageVO.setData(distanceStaResDtos);
		return pageVO;
	}

	@Override
	public Page<DistanceStaResV2Dto> distanceStaV2(DistanceStaReqV2Dto reqDto, Integer diffDay){
		String startTime = reqDto.getStartTime();
		String endTime = reqDto.getEndTime();
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		endTime = DateTimeUtil.getCorrectTime(endTime);
		startTime = DateTimeUtil.getCorrectTime(startTime);
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
		Integer mapType = reqDto.getMapType();
		mapType = mapType == null?MapConstant.MAP_BAIDU:mapType;
		Long carId = reqDto.getCarId();
		if (Objects.isNull(carId)) {
			TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
			if (UserUtils.singleDevice(tokenUser)) {
				carId = tokenUser.getUserId();
			}
		}
		if (carId == null) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		TrackParamDto dto = new TrackParamDto();
		CarDto car = carService.getByCarId(carId);
		// 是否是三年待机设备,三年待机设备直接返回
		if (car.getMachineType() != null && CarConstant.treeYearMachineTypeMap.containsKey(car.getMachineType())) {
			return new Page<>(reqDto.getPageIndex(), 0);
		}
		// stopInterval:-1 闹钟模式下的直接返回
		if (reqDto.getIntervalTime() == -1) {
			return new Page<>(reqDto.getPageIndex(), 0);
		}
		dto.setImei(car.getImei());
		dto.setMachineType(car.getMachineType());
		dto.setFilter(reqDto.getFilter());
		dto.setInterval(reqDto.getIntervalTime());
		dto.setEndTime(endTime);
		dto.setStartTime(startTime);
		dto.setMapType(mapType);
		dto.setPointType(reqDto.getPointType());
		if(reqDto.getIntervalTime()==null){
			reqDto.setIntervalTime(180L);
			dto.setInterval(180L);
		}
		dto.setContainStopPoint(true);
		List<Position> trackPositions = this.queryHistory(dto,car);
		if (CollectionUtils.isEmpty(trackPositions)) {
			return new Page<>(reqDto.getPageIndex(), 0);
		}

		//S13-B需要把GPS定位显示为北斗定位
		PositionBusinessUtil.pointTypeCustom(trackPositions, car.getMachineType());
		//S116-B过滤连续速度为0的定位点，只保留第一个
		PositionBusinessUtil.filterStillPosition(trackPositions, car.getMachineType());
		List<DistanceStaResV2Dto> trackSegments = TrackSegmentService.segmentTrack(trackPositions, car);
		//导出统计等情况无需进行分页

		return TrackSegmentService.queryPage(trackSegments, reqDto.getStatus(),
				reqDto.getDriveTime(),
				reqDto.getMileage(), reqDto.getPageIndex(), reqDto.getPageSize());

	}

	@Override
	public Integer distanceStaCountFeign(DistanceStaReqDto distanceStaReqDto) {
		Long carId = distanceStaReqDto.getCarId();
		String startTime = distanceStaReqDto.getStartTime();
		String endTime = distanceStaReqDto.getEndTime();
		BigDecimal mileageDec = distanceStaReqDto.getMileage();
		Integer mileage = null;
		if (null != mileageDec) {
			mileage = mileageDec.intValue();
		}
		Integer driveTime = distanceStaReqDto.getDriveTime();
		String lang = distanceStaReqDto.getLang();

		/* 校验 */
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);

		long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if (diffDays < 0 || diffDays > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		CarDto car = carService.getByCarId(carId);

		int count = 0;

		List<Position> positions = getByImeiAndTime(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
		List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, distanceStaReqDto.getIntervalTime());
		if (driveSpanList.size() > 0) {
			Map<String, Object> map = DistanceStaUtil.getDriveSpanStatisticByPage(carId, driveSpanList, mileage, driveTime, distanceStaReqDto.getPageIndex(), distanceStaReqDto.getPageSize());
			count = (Integer) map.get("count");
		}

		return count;
	}

	@Override
	public List<DistanceStaResDto> distanceStaFeign(DistanceStaReqDto distanceStaReqDto) {
		Long carId = distanceStaReqDto.getCarId();
		String startTime = distanceStaReqDto.getStartTime();
		String endTime = distanceStaReqDto.getEndTime();
		BigDecimal mileageDec = distanceStaReqDto.getMileage();
		Integer mileage = null;
		if (null != mileageDec) {
			mileage = mileageDec.intValue();
		}
		Integer driveTime = distanceStaReqDto.getDriveTime();
		String lang = distanceStaReqDto.getLang();

		/* 校验 */
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);

		long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if (diffDays < 0 || diffDays > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		CarDto car = carService.getByCarId(carId);

		List<DistanceStaResDto> distanceStaResDtos = new ArrayList<>();

		List<Position> positions = getByImeiAndTime(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
		List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, distanceStaReqDto.getIntervalTime());
		if (driveSpanList.size() > 0) {
			Map<String, Object> map = DistanceStaUtil.getDriveSpanStatisticByPage(carId, driveSpanList, mileage, driveTime, distanceStaReqDto.getPageIndex(), distanceStaReqDto.getPageSize());
			distanceStaResDtos = (List<DistanceStaResDto>) map.get("list");
		}

		// 校准经纬度
		int mapType = distanceStaReqDto.getMapType() == null ? MapConstant.MAP_BAIDU : distanceStaReqDto.getMapType();
		Point p;
		for (DistanceStaResDto distanceStaResDto : distanceStaResDtos) {
			p = calibrateService.calibrateOffSet(distanceStaResDto.getStartLon(), distanceStaResDto.getStartLat(), mapType);
			distanceStaResDto.setStartLonC(p.getX());
			distanceStaResDto.setStartLatC(p.getY());
			p = calibrateService.calibrateOffSet(distanceStaResDto.getEndLon(), distanceStaResDto.getEndLat(), mapType);
			distanceStaResDto.setEndLonC(p.getX());
			distanceStaResDto.setEndLatC(p.getY());
		}
		return distanceStaResDtos;
	}

	@Override
	public void distanceStaExport(TokenUser userDto, Long carId, String startTime, String endTime, Long intervalTime,
								  Integer mileage, Integer driveTime, HttpServletResponse response) {
		if (UserUtils.singleDevice(userDto)){
			carId = userDto.getUserId();
		}
		ExcelBaseDto excelBaseDto = createDistanceStaExportData(userDto, carId, startTime, endTime, intervalTime, mileage, driveTime);
		if (CollectionUtils.isNotEmpty(excelBaseDto.getRows()) && excelBaseDto.getRows().size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response,excelBaseDto.getTableHeaders(), DateTimeUtil.getNowTimeyyyyMMdd(), excelBaseDto.getRows());
	}

	@Override
	public void distanceStaExportV2(TokenUser userDto, DistanceStaReqV2Dto req, HttpServletResponse response) {
		if (UserUtils.singleDevice(userDto)){
			req.setCarId(userDto.getUserId());
		}
		ExcelBaseDto excelBaseDto = createDistanceStaExportDataV2(userDto, req);
		if (CollectionUtils.isNotEmpty(excelBaseDto.getRows()) && excelBaseDto.getRows().size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response,excelBaseDto.getTableHeaders(), DateTimeUtil.getNowTimeyyyyMMdd(), excelBaseDto.getRows());
	}

	@Override
	public MileageData mileageStaData(Long carId, String startTime, String endTime, TokenUser userDto) {
		MileageData data = new MileageData();
		Double totalMileage = 0.0;
		Double totalMileageMeter=0.0;
		Double fuelConsumptionSum = 0.0;
		Integer overSpeeds = 0;
		Integer stops = 0;
		CarDto car = carService.getByCarId(carId);
		if (null == car) {
			throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
		}
		List<MileageDaySta> mileageDayStas = mileageStaByDay(carId, startTime, endTime, userDto.getTimeZone());
		for (MileageDaySta mileageDaySta : mileageDayStas) {
			totalMileage += (mileageDaySta.getMileage() / 1000D);
			totalMileageMeter += (mileageDaySta.getMileage());
			//can't be null
			Double tempFuelConsumptionSum = Optional.ofNullable(mileageDaySta.getFuelConsumptionSum()).orElse(0D);
			fuelConsumptionSum +=  tempFuelConsumptionSum  > 0 ? tempFuelConsumptionSum : 0;
			overSpeeds += mileageDaySta.getOverSpeedCount();
			stops += mileageDaySta.getStopCount();
		}

		// 不支持油量统计的设备，返回-1
//		if (!MachineTypeID.supportOilStatisticMachineType.contains(car.getMachineType())) {
//			fuelConsumptionSum = -1.0;
//		}

		BigDecimal bd = new BigDecimal(totalMileage);
		BigDecimal bdt = new BigDecimal(fuelConsumptionSum);
		BigDecimal bdmeter = new BigDecimal(totalMileageMeter);
		data.setFuelConsumptionSum(bdt.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		data.setOverSpeeds(overSpeeds);
		data.setStops(stops);
		data.setTotalMileage(bd.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		data.setTotalMileageMeter(bdmeter.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		return data;
	}

	@Override
	public OverSpeedStaResDto getOverSpeed(Long carId, String startTime, String endTime, Integer pageSize, Integer pageIndex, Integer mapType) {
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		OverSpeedStaResDto overSpeedStaResDto = new OverSpeedStaResDto();
		List<Position> speedPositions = new ArrayList<>();
		String imei = carService.getImei(carId);
		List<Position> positions = getByImeiAndTime(imei, startTime, endTime, null);
		Integer count = DistanceStaUtil.getSpeedDetail(positions, carId, pageIndex, pageSize, speedPositions);
		for (Position position :speedPositions) {
			if (position.getLat() == null || position.getLon() == null) {
				continue;
			}
			Coordinate coordinate = calibrateService.calCoordinate(position.getLat(), position.getLon(), mapType);
			Coordinate scoordinate = calibrateService.calCoordinate(position.getSlat(), position.getSlon(), mapType);
			position.setLatc(coordinate.getLatc());
			position.setLonc(coordinate.getLonc());
			position.setSlatc(scoordinate.getLatc());
			position.setSlonc(scoordinate.getLonc());
		}
		List<PositionDto> positionDtos = PositionConvertor.INSTANCE.toDtoList(speedPositions);
		overSpeedStaResDto.setSpeedPositions(positionDtos);
		overSpeedStaResDto.setCount(count);
		return overSpeedStaResDto;
	}

    @Override
    public OverSpeedStaV2VO getOverSpeedV2(SpeedingDetailsReqDto speedingDetailsReqDto) {

        Integer mapType = speedingDetailsReqDto.getMapType();
        Integer overSpeedCount = speedDetailsRecordService.getOverSpeedCount(speedingDetailsReqDto);
        List<SpeedingDetailsRecord> overSpeed = speedDetailsRecordService.getOverSpeed(speedingDetailsReqDto);

        List<OverSpeedDetails> speedPositions = overSpeed.stream().map(v -> {
            OverSpeedDetails overSpeedDetails = new OverSpeedDetails();
            BeanUtils.copyProperties(v, overSpeedDetails);
            if (v.getStartLat() != null && v.getStartLon() != null) {
                Coordinate coordinate = calibrateService.calCoordinate(v.getStartLat(), v.getStartLon(), mapType);
                overSpeedDetails.setLatc(coordinate.getLatc());
                overSpeedDetails.setLonc(coordinate.getLonc());
            }
            overSpeedDetails.setLat(v.getStartLat());
            overSpeedDetails.setLon(v.getStartLon());
            overSpeedDetails.setPointDt(DateTimeUtil.DateTimeToString(v.getStartTime()));
            overSpeedDetails.setStartTime(DateTimeUtil.DateTimeToString(v.getStartTime()));
            overSpeedDetails.setEndTime(DateTimeUtil.DateTimeToString(v.getEndTime()));
            return overSpeedDetails;
        }).collect(Collectors.toList());

        return OverSpeedStaV2VO.builder().speedPositions(speedPositions).count(overSpeedCount).build();
    }

	public ExcelBaseDto createDistanceStaExportData(TokenUser userDtoToken, Long carId, String startTime, String endTime, Long intervalTime, Integer mileage, Integer driveTime){
		/* 校验 */
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if(diffDays<0||diffDays>31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		CarDto car = carService.getByCarId(carId);
		List<Position> positions = getByImeiAndTime(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
		List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
		List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, intervalTime);
		List<DistanceStaResDto> distanceStaResDtos =new ArrayList<>();
		List<DistanceStaResDto> resultStas = new ArrayList<>();
		// 获取用户里程偏好设置
		String mileagePerfence = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
		if(CollectionUtils.isNotEmpty(driveSpanList)) {
			distanceStaResDtos = DistanceStaUtil.getDriveSpanStatisticAll(carId, driveSpanList);
			// 根据里程和行驶时长筛选数据
			distanceStaResDtos.stream().map(distanceSta -> {
				distanceSta.setMachineName(car.getMachineName());
				if (mileage == null && driveTime == null) {
					resultStas.add(distanceSta);
				}
				Integer dbMileage = distanceSta.getMileage();
				if (mileage != null && dbMileage > (mileage * 1000)) {
					resultStas.add(distanceSta);
				}
				if (driveTime != null && DateTimeUtil.getSeconds(distanceSta.getStartTime(), distanceSta.getEndTime()) > (driveTime * 60)) {
					resultStas.add(distanceSta);
				}
				return resultStas;
			}).collect(Collectors.toList());
		}

		String tableHeaders = excelHeaderBuilderService.getDistanceStaTableHeaders(userDtoToken, car, startTime, endTime, distanceStaResDtos, mileagePerfence);

		/*导出标题,国际化*/
		List<List<String>> result=new ArrayList<>();
		String lang= userDtoToken.getLang();

		List<String> items;
		int xh = 1;
		for(DistanceStaResDto distanceStaResDto : distanceStaResDtos){
			items = new ArrayList<>();
			items.add(String.valueOf(xh++));
			items.add(distanceStaResDto.getMachineName());
			items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceStaResDto.getStartTime(), userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceStaResDto.getEndTime(), userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
			items.add(MileageUtil.getMileageByPerfence(Double.toString(distanceStaResDto.getMileage()/1000D), userDtoToken.getMileageUnit()).getMileage2String());
			items.add(languageTransService.getDateTimeString(DateTimeUtil.getTime(distanceStaResDto.getStartTime(), distanceStaResDto.getEndTime()), lang));
			if (mileagePerfence.equals(MileageConstant.MILE)){
				//公里转英里
				items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceStaResDto.getAverageSpeed())).getSpeedStr());
				items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceStaResDto.getMaxSpeed())).getSpeedStr());
			}else {
				items.add(BigDecimal.valueOf(distanceStaResDto.getAverageSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
				items.add(BigDecimal.valueOf(distanceStaResDto.getMaxSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
			}
			String startP=PlatformConstant.foreignURL+ distanceStaResDto.getStartLat()+","+ distanceStaResDto.getStartLon();
			String endP=PlatformConstant.foreignURL+ distanceStaResDto.getEndLat()+","+ distanceStaResDto.getEndLon();
			if (lang.contains("CN")) { //国内
				startP = PlatformConstant.interiorURL+PlatformConstant.latStr+ distanceStaResDto.getStartLat()+"&"+PlatformConstant.lngStr+ distanceStaResDto.getStartLon();
				endP = PlatformConstant.interiorURL+PlatformConstant.latStr+ distanceStaResDto.getEndLat()+"&"+PlatformConstant.lngStr+ distanceStaResDto.getEndLon();
			}
			items.add(startP);
			items.add(endP);
			result.add(items);
		}
		return new ExcelBaseDto(tableHeaders, result);
	}

	public ExcelBaseDto createDistanceStaExportDataV2(TokenUser userDtoToken, DistanceStaReqV2Dto req){

		// 获取用户里程偏好设置
		String mileagePerfence = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
		Page<DistanceStaResV2Dto> distanceStaResV2DtoPage = distanceStaV2(req, 31);
		List<DistanceStaResV2Dto> records = distanceStaResV2DtoPage.getRecords();
		DistanceStaStatisticsV2Vo distanceStaStatisticsV2Vo = TrackSegmentService.calculateStatistics(records);
		CarDto car = carService.getByCarId(req.getCarId());
		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, DistanceStaTableHeaders.TRANS_CODE_LIST, userDtoToken.getLang());
		String tableHeaders = excelHeaderBuilderService.getDistanceStaTableHeadersV2(userDtoToken, car, req.getStartTime(), req.getEndTime(), records,distanceStaStatisticsV2Vo, mileagePerfence);

		/*导出标题,国际化*/
		List<List<String>> result=new ArrayList<>();
		String lang= userDtoToken.getLang();

		List<String> items;
		int xh = 1;
		for(DistanceStaResV2Dto distanceStaResDto : records){
			items = new ArrayList<>();
			items.add(String.valueOf(xh++));
			items.add(distanceStaResDto.getMachineName());
			if (distanceStaResDto.getStatus() == TrackSegmentStatus.DRIVE){
				items.add(translate.get(DistanceStaTableHeaders.DRIVING.getTransCode()));
			}else if (distanceStaResDto.getStatus() == TrackSegmentStatus.STOP){
				items.add(translate.get(DistanceStaTableHeaders.STAYING.getTransCode()));
			}else {
				items.add("");
			}
			items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceStaResDto.getStartTime(), userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceStaResDto.getEndTime(), userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
			items.add(MileageUtil.getMileageByPerfence(Double.toString(distanceStaResDto.getMileage()/1000D), userDtoToken.getMileageUnit()).getMileage2String());
			items.add(languageTransService.getDateTimeString(DateTimeUtil.getTime(distanceStaResDto.getStartTime(), distanceStaResDto.getEndTime()), lang));
			if (mileagePerfence.equals(MileageConstant.MILE)){
				//公里转英里
				items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceStaResDto.getAverageSpeed())).getSpeedStr());
				items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceStaResDto.getMaxSpeed())).getSpeedStr());
			}else {
				items.add(BigDecimal.valueOf(distanceStaResDto.getAverageSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
				items.add(BigDecimal.valueOf(distanceStaResDto.getMaxSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
			}
			String startP=PlatformConstant.foreignURL+ distanceStaResDto.getStartLat()+","+ distanceStaResDto.getStartLon();
			String endP=PlatformConstant.foreignURL+ distanceStaResDto.getEndLat()+","+ distanceStaResDto.getEndLon();
			if (lang.contains("CN")) { //国内
				startP = PlatformConstant.interiorURL+PlatformConstant.latStr+ distanceStaResDto.getStartLat()+"&"+PlatformConstant.lngStr+ distanceStaResDto.getStartLon();
				endP = PlatformConstant.interiorURL+PlatformConstant.latStr+ distanceStaResDto.getEndLat()+"&"+PlatformConstant.lngStr+ distanceStaResDto.getEndLon();
			}
			items.add(startP);
			items.add(endP);
			result.add(items);
		}
		return new ExcelBaseDto(tableHeaders, result);
	}

	@Override
	public Integer getCountByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
		Integer positions = 0;
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		try {
			positions = positionTdengineDao.getCountByImeiAndTime(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		return positions;
	}

	/**
	 * tdengine滚动分页查询
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param mapType
	 * @return
	 */
	@Override
	public List<PositionDistance> getByImeiAndTimeForDistanceSta(String imei, String startTime, String endTime, Integer mapType, Integer columnType) {
		final int BATCH_SIZE = 10000;      // 每页1万条
		List<PositionDistance> allPositions = new ArrayList<>();
		String currentStart = startTime;
		boolean firstBatch = true;

		Map<String, Object> baseParams = new HashMap<>();
		baseParams.put("imei", imei);
		baseParams.put("endTime", endTime);
		baseParams.put("limit", BATCH_SIZE);
		baseParams.put("columnType", columnType);

		try {
			while (true) {
				Map<String, Object> params = new HashMap<>(baseParams);
				params.put("startTime", currentStart);
				params.put("startTimeOperator", firstBatch ? ">=" : ">");
				List<PositionDistance> batch = tdenginePositionService.getByImeiAndTimePaged(params);
				if (CollectionUtils.isEmpty(batch)) {
					break;
				}
				allPositions.addAll(batch);
				// 不足一页 或者 达到上限，停止
				if (batch.size() < BATCH_SIZE) {
					break;
				}
				// 获取最后一条的时间戳，作为下一批起点
				PositionDistance last = batch.get(batch.size() - 1);
				currentStart = last.getPointDt();
				firstBatch = false;
			}


		} catch (Exception ex) {
			log.warn("TDengine getByImeiAndTime error: imei={}, start={}, end={}", imei, startTime, endTime, ex);
		}

		return allPositions;
	}

	/**
	 * BeanUtils大数据复制太慢，先按业务区分定义接口，后续再优化
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param mapType
	 * @param columnType
	 * @return
	 */
	@Override
	public List<Position> getByImeiAndTimePagedForMil(String imei, String startTime, String endTime, Integer mapType, Integer columnType) {
		final int BATCH_SIZE = 10000;      // 每页1万条
		List<Position> allPositions = new ArrayList<>();
		String currentStart = startTime;
		boolean firstBatch = true;

		Map<String, Object> baseParams = new HashMap<>();
		baseParams.put("imei", imei);
		baseParams.put("endTime", endTime);
		baseParams.put("limit", BATCH_SIZE);
		baseParams.put("columnType", columnType);

		try {
			while (true) {
				Map<String, Object> params = new HashMap<>(baseParams);
				params.put("startTime", currentStart);
				params.put("startTimeOperator", firstBatch ? ">=" : ">");
				List<Position> batch = tdenginePositionService.getByImeiAndTimePagedForMil(params);
				if (CollectionUtils.isEmpty(batch)) {
					break;
				}
				allPositions.addAll(batch);
				// 不足一页 或者 达到上限，停止
				if (batch.size() < BATCH_SIZE) {
					break;
				}
				// 获取最后一条的时间戳，作为下一批起点
				Position last = batch.get(batch.size() - 1);
				currentStart = last.getPointDt();
				firstBatch = false;
			}
			if(CollectionUtils.isNotEmpty(allPositions) && Objects.nonNull(mapType)){
				//轨迹校准
				calibrateService.calPosition(allPositions, mapType);
			}
		} catch (Exception ex) {
			log.warn("TDengine getByImeiAndTime error: imei={}, start={}, end={}", imei, startTime, endTime, ex);
		}

		return allPositions;
	}

	private List<Position> timeIntervalFilter(List<Position> positions,Long interval){
		if(positions==null||positions.size()==0||
				interval==null||interval.equals(0L)) {
			return positions;
		}
		//查询数据开始结束时间
		long startTimeQuery = DateTimeUtil.stringToDateTime(positions.get(0).getPointDt()).getTime()/1000;
		long endTimeQuery = DateTimeUtil.stringToDateTime(positions.get(positions.size()-1).getPointDt()).getTime()/1000;
		long initialCapacity = (endTimeQuery-startTimeQuery)/interval+2;
		List<Long> timeSpans = new ArrayList<>((int)initialCapacity);
		for(long i=startTimeQuery;i<endTimeQuery;i=i+interval) {
			timeSpans.add(i);
		}

		// 数据集中在interval内，直接返回
		if(timeSpans.isEmpty()){
			return positions;
		}

		//按时间间隔进行数据的过滤
		List<Position> filterPositions = new ArrayList<>((int)initialCapacity);
		int i = 0;
		int dataIndex = 0;
		long spanStart;
		long spanEnd;
		long dataTime;
		for(;i<timeSpans.size()-1;i++) {
			spanStart = timeSpans.get(i);
			spanEnd = timeSpans.get(i+1);
			for(int j=dataIndex;j<positions.size();j++) {
                dataTime = DateTimeUtil.stringToDateTime(positions.get(j).getPointDt()).getTime()/1000;
                // 找到进入spanStart的点
                if(dataTime < spanStart){
                    dataIndex++;
                    continue;
                }
				if(dataTime>=spanStart&&dataTime<spanEnd) {
                    dataIndex++;
					filterPositions.add(positions.get(j));
					break;
				}
                // 找一个时间段
                if(dataTime > spanEnd){
                    break;
                }
			}
		}
		//最后一个加入集合
		Position lastFilterPos = filterPositions.get(filterPositions.size() - 1);
		Position lastPos = positions.get(positions.size() - 1);
		if(!lastFilterPos.getPointDt().equals(lastPos.getPointDt())){
			filterPositions.add(lastPos);
		}
		return filterPositions;
	}

	/**
	 * 根据腾讯接口获取详细地址
	 */
	public String getAddressByTencent(Double lat, Double lon, String geoKey){
		String address = "";
		if(CharSequenceUtil.isNotEmpty(geoKey)){
			//该接口的最大qps为5，在单线程下调用有效
			long intervalTime = 200;
			String url = String.format("%s?location=%s,%s&key=%s&output=json",PlatformConstant.tencentTakeAddressURL, lat, lon, geoKey);
			long start = System.currentTimeMillis();
			String result = HttpUtil.get(url);
			long speedTime = System.currentTimeMillis() - start;
			if(speedTime < intervalTime){
				try {
					Thread.sleep(intervalTime - speedTime);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			if(CharSequenceUtil.isNotBlank(result)){
				JSONObject jsonObject = JSON.parseObject(result);
				address = jsonObject.getJSONObject("result") == null ? "" : jsonObject.getJSONObject("result").getString("address");
			}
		}
		return address;
	}

	/**
	 * 根据OSM接口获取详细地址
	 */
	@Override
	public String getAddressByOSM(Double lat, Double lon){
		String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", PlatformConstant.osmTakeAddressURL, lat, lon);
		try{
			String result = HttpUtil.get(url, 3000);
			JSONObject jsonObject = JSON.parseObject(result);
			String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
			List<String> addr = Arrays.asList(label.split(","));
			Collections.reverse(addr);
			return addr.stream().map(v -> v.trim()).collect(Collectors.joining());
		}catch (Exception e){
			log.error("请求osm接口失败！lat:{}, lon:{}", lat, lon, e);
		}
		return "";
	}


	public String getAddressByManualSpell(Double lat, Double lon, String lang){
		String location= PlatformConstant.foreignURL+lat+","+lon;

		if(lang.contains("CN")){ //国内
			//国内
			location = PlatformConstant.interiorURL+PlatformConstant.latStr+lat+"&"+PlatformConstant.lngStr+lon;
		}
		return location;
	}

	/**
	 * 按天切割
	 * @author saiuna
	 * @Date: 2021/4/15  14:33
	 */
	private List<List<Position>> SpiltPositionByDay(List<Position> positions) {
		List<List<Position>> positionList = new ArrayList<>();
		List<Position> positionByDay = new ArrayList<>();
		String currDay = positions.get(0).getPointDt().substring(0, 10);
		for (Position position : positions) {
			String tempDay = position.getPointDt().substring(0, 10);
			if (currDay.equals(tempDay)) {
				positionByDay.add(position);
			} else {
				positionList.add(positionByDay);
				positionByDay = Lists.newArrayList(position);
				currDay = tempDay;
			}
		}
		//补最后一个
		if (positionByDay.size() > 0) {
			positionList.add(positionByDay);
		}
		return positionList;
	}

	@Override
	public JsonResult<List<CarPowerStatisticsVo>> getChargingSta(CarPowerStatisticsDto carPowerStatisticsDto, TokenUser userDto) {
		JsonResult<List<CarPowerStatisticsVo>> jsonResult = JsonResponseUtil.succ();
//		Long userId = Optional.ofNullable(carPowerStatisticsDto.getUserId()).orElse(userDto.getUserId());
//		Integer userType = userDto.getUserType();
		Integer mapType = Optional.ofNullable(carPowerStatisticsDto.getMapType()).orElse(MapConstant.MAP_BAIDU);
		Long carId = carPowerStatisticsDto.getCarId();
		Integer subFlag = Objects.nonNull(carPowerStatisticsDto.getSubFlag()) ? carPowerStatisticsDto.getSubFlag() : 0;

		List<String> imeis = new ArrayList<>();
		List<RemoteCarResDto>cars = new ArrayList<>();
		if (Objects.nonNull(carId)) {
//			cars.add(Optional.ofNullable().orElse(null));
			CarDto carDto = carService.getByCarId(carId);
			if(carDto!=null){
				RemoteCarResDto dto = new RemoteCarResDto();
				BeanUtils.copyProperties(carDto,dto);
				cars.add(dto);
			}
//			imeis.add(carDto.getImei());
		} else{
			//最大限制3000
			if(Objects.equals(subFlag, 1)){
				//包含下级
				cars =carService.getAllDeviceByEntId(carPowerStatisticsDto.getEntId(),1,3000);
			}else{
				cars = carService.queryAllImeisByEntIdAndGroupId(carPowerStatisticsDto.getEntId(),0L,1,3000).getData();
			}
		}

		for(RemoteCarResDto dto :cars){
			imeis.add(dto.getImei());
		}

		if (CollUtil.isEmpty(imeis)) {
			jsonResult.setData(new ArrayList<>());
			jsonResult.setTotal(0);
			return jsonResult;
		}

		Map<String, String> map = cars.stream()
				.filter(car -> Objects.equals(car.getMachineType(), MachineTypeID.S711L)
						|| Objects.equals(car.getMachineType(), MachineTypeID.S722L))
				.collect(Collectors.toMap(RemoteCarResDto::getImei, RemoteCarResDto::getMachineName));
//		if (map.isEmpty()) {
//			jsonResult.setData(new ArrayList<>());
//			jsonResult.setTotal(0);
//			return jsonResult;
//		}
//		carPowerStatisticsDto.setImeis(new ArrayList<>(map.keySet()));

		Integer count = carPowerStatisticsService.getListCount(imeis,carPowerStatisticsDto.getStartTime(),carPowerStatisticsDto.getEndTime());
		if (count == 0) {
			jsonResult.setData(new ArrayList<>());
			jsonResult.setTotal(0);
			return jsonResult;
		}
		List<CarPowerStatisticsVo> carPowerStatisticsVos = carPowerStatisticsService.getList(imeis,carPowerStatisticsDto.getStartTime(),carPowerStatisticsDto.getEndTime(),carPowerStatisticsDto.getPageIndex(),carPowerStatisticsDto.getPageSize());
		// 补充设备在充电中的结束时间和结束点
		suppleChargingEnd(carPowerStatisticsVos);
		// 计算累计充电电量和充电时间
		calcAccumCharging(carPowerStatisticsVos, map, mapType);
		jsonResult.setData(carPowerStatisticsVos);
		jsonResult.setTotal(count);
		return jsonResult;
	}

	private void suppleChargingEnd(List<CarPowerStatisticsVo> carPowerStatisticsVos) {
		Date suppleChargingEndTime = DateTimeUtil.getUTCDate();
		carPowerStatisticsVos.stream()
				.filter(val -> Objects.isNull(val.getEndPowerPercent()))
				.forEach(vo -> {
					String terHashId = String.format("%s.%s", RedisConstant.REDIS_TER_HASH_ID_HEAD, vo.getImei());
					HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
					String positionString = hashOperations.get(terHashId, RedisConstant.REDIS_TER_LAST_POS);
					String heartTimeString = hashOperations.get(terHashId, RedisConstant.REDIS_TER_LAST_PKGDT);
					if (CharSequenceUtil.isNotBlank(positionString) && CharSequenceUtil.isNotBlank(heartTimeString)) {
						Position position = JSONUtil.toBean(positionString,Position.class);
						if (Objects.nonNull(position) && position.getExDataMap().containsKey(PositionEumDef.EXT_VEHICLE_POWER_PERCENT)) {
							String vehiclePowerPercent = position.getExDataMap().get(PositionEumDef.EXT_VEHICLE_POWER_PERCENT);
							vo.setEndPowerPercent(CharSequenceUtil.isNotBlank(vehiclePowerPercent) ? Integer.parseInt(vehiclePowerPercent) : 0);
							vo.setChargingEndTime(suppleChargingEndTime);
							vo.setLon(position.getLon());
							vo.setLat(position.getLat());
						}
					}
				});
	}

	private void calcAccumCharging(List<CarPowerStatisticsVo> carPowerStatisticsVos, Map<String, String> map, Integer mapType) {
		for (CarPowerStatisticsVo vo : carPowerStatisticsVos) {
			vo.setMachineName(map.get(vo.getImei()));
			Integer accumPowerPercent = vo.getEndPowerPercent() - vo.getStartPowerPercent();
			vo.setAccumPowerPercent(accumPowerPercent >= 0 ? accumPowerPercent : 0);
			long between = DateUtil.between(vo.getChargingStartTime(), vo.getChargingEndTime(), DateUnit.MINUTE);
			vo.setAccumChargingTime((int) between);
			//经纬度校准
			Coordinate coordinate = calibrateService.calCoordinate(vo.getLat(), vo.getLon(), mapType);
			vo.setLonc(coordinate.getLonc());
			vo.setLatc(coordinate.getLatc());
		}
	}

	@Override
	public void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, TokenUser userDto, HttpServletResponse response) {
		JsonResult<List<CarPowerStatisticsVo>> jsonResult = getChargingSta(carPowerStatisticsDto, userDto);
		List<CarPowerStatisticsVo> carPowerStatisticsVos = jsonResult.getData();
//		Long userId = Optional.ofNullable(carPowerStatisticsDto.getUserId()).orElse(userDto.getUserId());
//        Integer userType = userDto.getUserType();
        Long carId = carPowerStatisticsDto.getCarId();
        Integer subFlag = Objects.nonNull(carPowerStatisticsDto.getSubFlag()) ? carPowerStatisticsDto.getSubFlag() : 0;

        List<CarDto> cars = new ArrayList<>();
//        if (Objects.nonNull(carId)) {
//            cars.add(Optional.ofNullable(carService.getByCarId(carId)).orElse(null));
//        } else if (Objects.equals(userType, UserConstant.ACCOUNT_CAR)) {
//            cars.add(Optional.ofNullable(carService.getByCarId(userId)).orElse(null));
//        } else if (Objects.equals(subFlag, 1)) {
//            //包含下级的设备
//            List<UserDto> childUserDtos = userService.getByParentLink(userId);
//            List<Long> childUserIds = childUserDtos.stream().map(UserDto::getUserId).collect(Collectors.toList());
//            cars = carService.getByObjectIds(childUserIds);
//        } else {
//            cars = carService.getByUserId(userId);
//        }

//        Map<String, String> map = cars.stream()
//                .filter(car -> Objects.equals(car.getMachineType(), MachineTypeID.S711L)
//                        || Objects.equals(car.getMachineType(), MachineTypeID.S722L))
//                .collect(Collectors.toMap(CarDto::getImei, CarDto::getMachineName));
//        carPowerStatisticsDto.setImeis(new ArrayList<>(map.keySet()));

        //导出表头
		String tableHeaders = excelHeaderBuilderService.getCarChargingStaTableHeaders(userDto.getLang());

		//导出标题,国际化
		List<List<String>> result = new ArrayList<>();
		String lang = userDto.getLang().toUpperCase();

        List<String> items;
        int xh = 1;
        for (CarPowerStatisticsVo vo : carPowerStatisticsVos) {
            String imei = vo.getImei();
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(vo.getMachineName());
            items.add(imei);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(vo.getChargingStartTime()), userDto.getTimeZone()));
            items.add(String.valueOf(vo.getStartPowerPercent()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(vo.getChargingEndTime()), userDto.getTimeZone()));
            items.add(String.valueOf(vo.getEndPowerPercent()));
            items.add(String.valueOf(vo.getAccumPowerPercent()));
            items.add(String.valueOf(vo.getAccumChargingTime()));
            String lonLat = PlatformConstant.foreignURL + vo.getLat() + "," + vo.getLon();
            if (lang.contains("CN")) { //国内
                lonLat = PlatformConstant.interiorURL + PlatformConstant.latStr + vo.getLat() + "&" + PlatformConstant.lngStr + vo.getLon();
            }
            items.add(lonLat);
            result.add(items);
        }
		ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	@Override
	public List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType) {
		mapType = Optional.ofNullable(mapType).orElse(MapConstant.MAP_BAIDU);
		CarDto car = carService.getByCarId(carId);
		if (Objects.isNull(car)
				|| (!Objects.equals(car.getMachineType(), MachineTypeID.S711L)
				&& !Objects.equals(car.getMachineType(), MachineTypeID.S722L)
                && !Objects.equals(car.getMachineType(), MachineTypeID.R58L))) {
			return Collections.emptyList();
		}
		String imei = car.getImei();
		Map<String, String> map = new HashMap<>();
		map.put(imei, car.getMachineName());
		List<CarPowerStatisticsVo> carPowerStatisticsVos = carPowerStatisticsService.getByImei(imei, startTime, endTime);
		// 补充设备在充电中的结束时间和结束点
		suppleChargingEnd(carPowerStatisticsVos);
		// 计算累计充电电量和充电时间
		calcAccumCharging(carPowerStatisticsVos, map, mapType);
		return carPowerStatisticsVos;
	}

	@Override
	public PageVO<DistanceStaResDto> drivingAnalysisSta(DrivingAnalysisDto drivingAnalysisDto,TokenUser user) {
		Long carId = drivingAnalysisDto.getCarId();
		String startTime = drivingAnalysisDto.getStartTime();
		String endTime = drivingAnalysisDto.getEndTime();
		//查询传过来的部门所属的部门
		String enterpriseName = "";
		if (UserUtils.singleDevice(user)){
			carId = user.getUserId();
		} else {
			if (Objects.isNull(drivingAnalysisDto.getEntId())){
				drivingAnalysisDto.setEntId(user.getEntId());
			}
			RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(drivingAnalysisDto.getEntId());
			if(enterprise!=null){
				enterpriseName = enterprise.getEntName();
			}
		}
		/* 校验 */
		String lang = user.getLang();
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if (diffDays < 0 || diffDays > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		PageVO<DistanceStaResDto> pageVO = new PageVO<>();
		int count = 0;
		List<DistanceStaResDto> distanceStaResDtos = new ArrayList<>();
//		UserDto userDto;
		//  查询时间是否包含今天 且 判断carId是否为空
		if (startTime.compareTo(DateTimeUtil.getLocalZeroTime(0)) >= 0 || endTime.compareTo(DateTimeUtil.getLocalZeroTime(0)) >= 0){
			return getDistanceStaResDtoPageVO(drivingAnalysisDto, user, carId, startTime, endTime, distanceStaResDtos, count, pageVO);
		}else {
			return getDistanceStaResDtoPageVO(drivingAnalysisDto, user, carId, startTime, endTime, pageVO);
		}
	}


	@Nullable
	private PageVO<DistanceStaResDto> getDistanceStaResDtoPageVO(DrivingAnalysisDto drivingAnalysisDto, TokenUser user, Long carId, String startTime, String endTime, List<DistanceStaResDto> distanceStaResDtos, int count, PageVO<DistanceStaResDto> pageVO) {
		List<CarDto> carList = new ArrayList<>();
		//实时获取数据
		if (carId == null){
			List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_ANALYSIS);
			//获取该用户的所有设备的驾驶分析记录
			JsonResult<List<RemoteCarResDto>> result= deviceService.queryByEntIdAndGroupIdPage(drivingAnalysisDto.getEntId(), drivingAnalysisDto.getGroupId(), drivingAnalysisDto.getPageSize(), drivingAnalysisDto.getPageIndex(), versionIdList);
			List<RemoteCarResDto> remoteCars = result.getData();
			// 版本校验
			if (CollectionUtils.isEmpty(remoteCars)) {
				throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
			}
			carList = BeanUtil.copyToList(remoteCars, CarDto.class);
			Map<String, String> machineNameMap = machineNameMap(remoteCars);
			List<String> imeiList = remoteCars.stream().map(RemoteCarResDto::getImei).collect(Collectors.toList());
			if (CollectionUtils.isEmpty(imeiList)){
				return null;
			}
			Map<String/* imei */, String/* entName */> entNameMap = entNameMap(remoteCars);
			List<List<Position>> driveSpanList = new ArrayList<>();
			for (String imei : imeiList){
				List<Position> p = getByImeiAndTime(imei, startTime, endTime, MapConstant.MAP_BAIDU);
				p = HistoryFilterUtil.filterPositionByPointType(p, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
				List<Position> filterPositions = HistoryFilterUtil.filterPosition(p);
				List<List<Position>> listPosition = DistanceStaUtil.getDriveSpanPosition(filterPositions, null);
				driveSpanList.addAll(listPosition);
			}
			if (driveSpanList.size() > 0) {
				Map<String, Object> map = DistanceStaUtil.getDriveSpanAnalysisByPageParallel(null, driveSpanList, null, null, drivingAnalysisDto.getPageIndex(), drivingAnalysisDto.getPageSize());
				distanceStaResDtos = (List<DistanceStaResDto>) map.get("list");
				count = (Integer) map.get("count");
			}
			pageVO.setTotal(count);
			// 校准经纬度
			int mapType = drivingAnalysisDto.getMapType() == null ? MapConstant.MAP_BAIDU : drivingAnalysisDto.getMapType();
			Point p;
			for (DistanceStaResDto distanceStaResDto : distanceStaResDtos) {
				p = calibrateService.calibrateOffSet(distanceStaResDto.getStartLon(), distanceStaResDto.getStartLat(), mapType);
				distanceStaResDto.setStartLonC(p.getX());
				distanceStaResDto.setStartLatC(p.getY());
				p = calibrateService.calibrateOffSet(distanceStaResDto.getEndLon(), distanceStaResDto.getEndLat(), mapType);
				distanceStaResDto.setEndLonC(p.getX());
				distanceStaResDto.setEndLatC(p.getY());
				//归属客户
				distanceStaResDto.setCustormName(entNameMap.get(distanceStaResDto.getImei()));
				//设备名称
				distanceStaResDto.setMachineName(machineNameMap.get(distanceStaResDto.getImei()));
				distanceStaResDto.setDrivingTime(languageTransService.getDateTimeString(DateTimeUtil.getTime(distanceStaResDto.getStartTime(), distanceStaResDto.getEndTime()), user.getLang()));
			}
		}else {
			//有carId 那就查询单个设备
			CarDto car = carService.getByCarId(carId);
			if (Objects.isNull(car)) {
				return null;
			}
			// 版本检查
			if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_ANALYSIS)) {
				InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
						user.getEntId(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
						ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
				).getData();
				throw new BaseException("10070", "40005", "版本管控", informationCard);
			}
			carList.add(car);
			String customerName = getEntName(car.getEntId());
			List<Position> positions = getByImeiAndTime(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
			positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
			List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
			List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, null);
			if (driveSpanList.size() > 0) {
				Map<String, Object> map = DistanceStaUtil.getDriveSpanAnalysisByPageParallel(carId, driveSpanList, null, null, drivingAnalysisDto.getPageIndex(), drivingAnalysisDto.getPageSize());
				distanceStaResDtos = (List<DistanceStaResDto>) map.get("list");
				count = (Integer) map.get("count");
			}
			pageVO.setTotal(count);
			// 校准经纬度
			int mapType = drivingAnalysisDto.getMapType() == null ? MapConstant.MAP_BAIDU : drivingAnalysisDto.getMapType();
			Point p;
			for (DistanceStaResDto distanceStaResDto : distanceStaResDtos) {
				p = calibrateService.calibrateOffSet(distanceStaResDto.getStartLon(), distanceStaResDto.getStartLat(), mapType);
				distanceStaResDto.setStartLonC(p.getX());
				distanceStaResDto.setStartLatC(p.getY());
				p = calibrateService.calibrateOffSet(distanceStaResDto.getEndLon(), distanceStaResDto.getEndLat(), mapType);
				distanceStaResDto.setEndLonC(p.getX());
				distanceStaResDto.setEndLatC(p.getY());
				distanceStaResDto.setMachineName(car.getMachineName());
				distanceStaResDto.setCustormName(customerName);
				distanceStaResDto.setDrivingTime(languageTransService.getDateTimeString(DateTimeUtil.getTime(distanceStaResDto.getStartTime(), distanceStaResDto.getEndTime()), user.getLang()));
			}
		}
		getDriveSta(carList, startTime, endTime, distanceStaResDtos);
		pageVO.setData(distanceStaResDtos);
		return pageVO;
	}

	@Nullable
	private PageVO<DistanceStaResDto> getDistanceStaResDtoPageVO(DrivingAnalysisDto drivingAnalysisDto, TokenUser user, Long carId, String startTime, String endTime, PageVO<DistanceStaResDto> pageVO) {
		//获取历史数据
		Integer offset = (drivingAnalysisDto.getPageIndex()-1)* drivingAnalysisDto.getPageSize();
		if (carId == null){
			List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_ANALYSIS);
			//获取该用户的所有设备的驾驶分析记录
			JsonResult<List<RemoteCarResDto>> jsonResult= deviceService.queryByEntIdAndGroupIdPage(drivingAnalysisDto.getEntId(), drivingAnalysisDto.getGroupId(), drivingAnalysisDto.getPageSize(), drivingAnalysisDto.getPageIndex(), versionIdList);
			List<RemoteCarResDto> remoteCars = jsonResult.getData();
			// 版本校验
			if (CollectionUtils.isEmpty(remoteCars)) {
				throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
			}
			List<String> imeiList = remoteCars.stream().map(RemoteCarResDto::getImei).collect(Collectors.toList());
			if (CollectionUtils.isEmpty(imeiList)){
				return null;
			}
			Map<String/* imei */, String/* entName */> entNameMap = entNameMap(remoteCars);
			int count1 = drivingAnalysisArchiveDao.count(imeiList, startTime, endTime);
			if (count1 == 0){
				return null;
			}
			List<DrivingAnalysisVo> select = drivingAnalysisArchiveDao.select(imeiList, startTime, endTime,offset, drivingAnalysisDto.getPageSize(), drivingAnalysisDto.getPageIndex());
			List<DistanceStaResDto> result = objectConvert(select, user.getLang());
			if (CollectionUtils.isEmpty(result)){
				return null;
			}
			//归属客户的名称
			for (DistanceStaResDto d : result){
				d.setCustormName(entNameMap.get(d.getImei()));
			}
			pageVO.setData(result);
			pageVO.setTotal(count1);
			return pageVO;
		}
		CarDto byCarId = carService.getByCarId(carId);
		if (Objects.isNull(byCarId)) {
			return null;
		}
		// 版本检查
		if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_ANALYSIS)) {
			InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
					user.getEntId(),
					ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
					ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
			).getData();
			throw new BaseException("10070", "40005", "版本管控", informationCard);
		}
		List<String> imeiList = new ArrayList<>();
		imeiList.add(byCarId.getImei());
		String customerName = getEntName(byCarId.getDeptId());
		int count1 = drivingAnalysisArchiveDao.count(imeiList, startTime, endTime);
		List<DrivingAnalysisVo> select = drivingAnalysisArchiveDao.select(imeiList, startTime, endTime,offset, drivingAnalysisDto.getPageSize(), drivingAnalysisDto.getPageIndex());
		List<DistanceStaResDto> result = objectConvert(select, user.getLang());
		if (result.isEmpty()){
			return null;
		}
		//归属客户的名称
		for (DistanceStaResDto d : result){
			d.setCustormName(customerName);
		}
		pageVO.setData(result);
		pageVO.setTotal(count1);
		return pageVO;
	}

	private String getEntName(Long entId) {
		Map<Long, String> deptNameMap = userService.getEntNameMap(Collections.singleton(entId));
		return deptNameMap.get(entId);
	}

	private Map<String, String> entNameMap(List<RemoteCarResDto> carResDtoList) {
		List<Long> entList = carResDtoList.stream()
				.map(RemoteCarResDto::getEntId)
				.distinct()
				.collect(Collectors.toList());
		Map<Long, String> entNameMap = userService.getEntNameMap(new HashSet<>(entList));
		return carResDtoList.stream()
				.collect(Collectors.toMap(RemoteCarResDto::getImei, remoteCarResDto -> entNameMap.get(remoteCarResDto.getEntId()), (v1, v2) -> v1));
	}


	private void getDriveSta(List<CarDto> carList, String startTime, String endTime, List<DistanceStaResDto> distanceStaResDtos) {
		Map<String, Long> carMap = carList.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getCarId));
		List<Long> carIds = new ArrayList<>(carMap.values());
		if (carIds.isEmpty()) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}

		//分组获取设备的驾驶行为报警数量
		List<List<Long>> subCarList = ListUtils.subList(carIds, 100);
		List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
		List<MachineAlarmVo> alarmCarStas = new ArrayList<>(carIds.size());
		for (List<Long> cars : subCarList) {
			alarmCarStas.addAll(machineAlarmService.staMachineAlarmByCarsAndType(alarmTypes, cars, startTime, endTime));
		}
		if (CollectionUtils.isEmpty(alarmCarStas)) {
			return;
		}
		Map<Long, List<DistanceStaResDto>> drivingStaMap = distanceStaResDtos.stream().peek(d -> d.setCarId(carMap.get(d.getImei()))).collect(Collectors.groupingBy(DistanceStaResDto::getCarId));
		alarmCarStas.forEach(alarmCarSta -> {
			Long carId = alarmCarSta.getCarId();
			if (drivingStaMap.containsKey(carId)) {
				handleAlarmCount(drivingStaMap.get(carId), alarmCarSta);
			}
		});
	}

	private void handleAlarmCount(List<DistanceStaResDto> distanceStaResDtos, MachineAlarmVo alarmCarSta) {
        for (DistanceStaResDto d : distanceStaResDtos) {
            if (ObjectUtil.isAllEmpty(d.getEndTime(), alarmCarSta.getAlarmTime(), alarmCarSta.getAlarmType())) {
                continue;
            }
            // distanceStaResDtos是倒序，找寻alarmCarSta在哪个位置填充，找到第一个startTime在其alarmTime之前的即可
            if (d.getStartTime().compareTo(DateTimeUtil.dateTimeToString(alarmCarSta.getAlarmTime())) <= 0) {
				if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(alarmCarSta.getAlarmType())) {
					d.setAccelerationCount(d.getAccelerationCount() + 1);
				} else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(alarmCarSta.getAlarmType())) {
					d.setSlowdownCount(d.getSlowdownCount() + 1);
				} else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(alarmCarSta.getAlarmType())) {
					d.setSharpturnCount(d.getSharpturnCount() + 1);
				}
				break;
            }
        }
    }

	private void handleAlarmCount(AlarmDrivingSta sta, AlarmCarStaDto alarmCarSta) {
		if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(alarmCarSta.getAlarmType())) {
			sta.setAccelerationCount(sta.getAccelerationCount() + alarmCarSta.getAlarmCount());
		}else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(alarmCarSta.getAlarmType())) {
			sta.setSharpturnCount(sta.getSharpturnCount() + alarmCarSta.getAlarmCount());
		}else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(alarmCarSta.getAlarmType())) {
			sta.setSlowdownCount(sta.getSlowdownCount() + alarmCarSta.getAlarmCount());
		}
	}
	private List<DistanceStaResDto> objectConvert(List<DrivingAnalysisVo> select, String lang) {
		if (select == null || select.size() <= 0){
			return Collections.emptyList();
		}
		List<DistanceStaResDto> distanceStaResDtoList = new ArrayList<>();
		for (DrivingAnalysisVo d : select){
			DistanceStaResDto distanceStaResDto = new DistanceStaResDto();
			distanceStaResDto.setMachineName(d.getMachineName());
			distanceStaResDto.setImei(d.getImei());
			distanceStaResDto.setMileage(d.getMileage());
			distanceStaResDto.setDrivingTime(languageTransService.getDateTimeString(d.getDrivingTime(),lang));
			distanceStaResDto.setAccelerationCount(d.getAccelerationCount());
			distanceStaResDto.setSlowdownCount(d.getSlowdownCount());
			distanceStaResDto.setSharpturnCount(d.getSharpturnCount());
			distanceStaResDto.setStartTime(d.getStartTime());
			distanceStaResDto.setStartLon(d.getStartLon());
			distanceStaResDto.setStartLat(d.getStartLat());
			distanceStaResDto.setEndTime(d.getEndTime());
			distanceStaResDto.setEndLat(d.getEndLat());
			distanceStaResDto.setEndLon(d.getEndLon());
			distanceStaResDtoList.add(distanceStaResDto);
		}
		return distanceStaResDtoList;
	}

	private void mateData(List<AlarmDrivingSta> driveSta, List<DistanceStaResDto> distanceStaResDtos) {
		//用imei匹配
		for (DistanceStaResDto d : distanceStaResDtos){
			for (AlarmDrivingSta a : driveSta){
				if (d.getImei().equals(a.getImei())){
					d.setAccelerationCount(a.getAccelerationCount());
					d.setSlowdownCount(a.getSlowdownCount());
					d.setSharpturnCount(a.getSharpturnCount());
				}
			}
		}
	}
	private Map<String,String> machineNameMap(List<RemoteCarResDto> list) {
		Map<String,String> map = new HashMap<>();
		for (RemoteCarResDto c : list){
			map.put(c.getImei(),c.getMachineName());
		}
		return map;
	}

	@Override
	@Transactional
	public void insertBatch(List<Position> positions) {
		Date utcDate = DateTimeUtil.getUTCDate();
		List<Position> filterPositions = new ArrayList<>();
		for (Position position : positions) {
			// 定位时间和当前时间相差180天的不作入库处理
			long betweenMonth = DateUtil.betweenDay(utcDate, DateTimeUtil.StringToDateTime(position.getPointDt()), false);
			if (StringUtil.isBlank(position.getPointDt()) || betweenMonth > posFilterDay) {
				log.info("imei={},定位时间={},该设备数据和当前时间相差180天以上,不作入库处理", position.getImei(), position.getPointDt());
			} else {
				filterPositions.add(position);
			}
		}
		if (CollUtil.isEmpty(filterPositions)) {
			return;
		}
		Map<String, Object> params = new HashMap<>();
		filterPositions = filterPositions.stream().sorted(Comparator.comparing(Position::getImei)).collect(Collectors.toList());
		params.put("list", filterPositions);
		positionTdengineDao.insertBatch(params);
	}

	@Override
	public void insertBluetoothBatch(List<BluetoothPosition> positions) {
		Date utcDate = DateTimeUtil.getUTCDate();
		List<BluetoothPosition> filterPositions = new ArrayList<>();
		for (BluetoothPosition position : positions) {
			// 定位时间和当前时间相差180天的不作入库处理
			long betweenMonth = DateUtil.betweenDay(utcDate, DateTimeUtil.StringToDateTime(position.getPointDt()), false);
			if (StringUtil.isBlank(position.getPointDt()) || betweenMonth > posFilterDay) {
				log.info("imei={},定位时间={},该设备数据和当前时间相差180天以上,不作入库处理", position.getImei(), position.getPointDt());
			} else {
				filterPositions.add(position);
			}
		}
		if (CollUtil.isEmpty(filterPositions)) {
			return;
		}
		setMac(filterPositions);
		Map<String, Object> params = new HashMap<>();
		params.put("list", filterPositions);
		bluetoothPositionTdengineDao.insertBluetoothBatch(params);
	}

	@Override
	public DistanceStaStatisticsVo distanceStaStatistics(DistanceStaReqDto distanceStaDto) {
		PageVO<DistanceStaResDto> pageVO = distanceSta(distanceStaDto, 31);
		DistanceStaStatisticsVo distanceStaStatisticsVo = new DistanceStaStatisticsVo();
		distanceStaStatisticsVo.setRunCount(pageVO.getTotal());
		long runTime = 0;
		double totalMileage =0;
		List<DistanceStaResDto> data = pageVO.getData();
		for (DistanceStaResDto distanceSta : data){
			//产品需求，需要把列表的数据（米）进行四舍五入之后再相加.无语
			double v = (Math.round((double) distanceSta.getMileage() / 1000 * 100) / 100.0) * 1000;
			totalMileage = totalMileage + v;
			int time = DateTimeUtil.getTime(distanceSta.getStartTime(), distanceSta.getEndTime());
			runTime = runTime + time;
		}
		distanceStaStatisticsVo.setRunTime(runTime);
		distanceStaStatisticsVo.setTotalMileage(totalMileage);
		return distanceStaStatisticsVo;
	}

	@Override
	public DistanceStaStatisticsV2Vo distanceStaStatisticsV2(DistanceStaReqV2Dto distanceStaDto) {

		Page<DistanceStaResV2Dto> distanceStaResV2DtoPage = distanceStaV2(distanceStaDto, 31);
		return TrackSegmentService.calculateStatistics(distanceStaResV2DtoPage.getRecords());

	}


	@Override
	public void queryFleetHistoryAndExport(FleetTrackSharingReq req, TokenUser userToken, HttpServletResponse response) {
		List<String[]> result = new ArrayList<>();
		// 获取用户速度单位 公里每小时km/h 或 英里每小时mph
		String speedUnit = mileageConvertService.getSpeedUnit(userToken.getMileageUnit());
		String tableHeaders = queryFleetHistoryData(result, req, userToken, speedUnit);
		if (ExportTypeConstant.PDF_TYPE.equals(req.getExportType())) {
			List<List<String>> listOfLists = result.stream()
					.map(Arrays::asList)
					.collect(Collectors.toList());
			ExportPDFUtils.exprotPDFByList2(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, listOfLists, false);
		} else {
			ExportExcelUtils.exportPosHisToExcel(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
		}
	}

	@Override
	public List<Position> gainFilterPosition(String startTime, String endTime, CarDto car) {
		// 一次性统计昨天的定位
		Map<String, Object> dbParams = new HashMap<>();
		dbParams.put("imei", car.getImei());
		// 转换为tPosition用的UTC时间
		dbParams.put("startTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, startTime));
		dbParams.put("endTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, endTime));
		//先查询设备最新定位是否大于开始时间, 否则返回空（减少查询数据库次数）
		try {
			String positionStr = redisService.get(RedisConstant.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_LAST_POS);
			if (CharSequenceUtil.isEmpty(positionStr)) {
				return Collections.emptyList();
			}
			Position lastPosition = JSONUtil.toBean(positionStr, Position.class);
			if (lastPosition.getLongTime() != null) {
				Date date = new Date(lastPosition.getLongTime());
				if (DateUtil.compare(date, DateUtil.parseDateTime(String.valueOf(dbParams.get("startTime")))) < 0) {
					return Collections.emptyList();
				}
			}
		} catch (Exception e) {
			log.error("里程统计-优化查询数据库出现异常：", e.getMessage());
		}
		List<Position> positions = tdenginePositionService.getByImeiAndTime(dbParams);
		positions = compensateRunPoint(positions);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> trackPositions = historyFilterWebUtil.filterPosition(Boolean.TRUE, car, positions, 180L, false);
		return trackPositions;
	}

	@Override
	public List<Position> compensateRunPoint(List<Position> positions) {
		if (CollectionUtils.isEmpty(positions)) {
			return positions;
		}
		Position firstPoint = positions.get(0);
		boolean isStop = HistoryFilterUtil.checkIsStop(firstPoint);
		if (!isStop) {
			return positions;
		}
		List<Position> findPositions = getCertainTimePosition(firstPoint.getImei(), firstPoint.getPointDt(), findPosCount);
		if (org.springframework.util.CollectionUtils.isEmpty(findPositions)) {
			return positions;
		}
		Position previousRunPoint = recursionFindPreviousRunPoint(findPositions);
		if (Objects.isNull(previousRunPoint)) {
			return positions;
		}
		int time = DateTimeUtil.getTime(previousRunPoint.getPointDt(), positions.get(0).getPointDt());
		if (time > findPosTimeRange) {
			return positions;
		}
		positions.add(0, previousRunPoint);
		return positions;
	}

	@Override
	public List<Position> queryHistory(PositionHistoryReqDto reqDto) {
		String startTime = reqDto.getStartTime();
		String endTime = reqDto.getEndTime();
		//校验 切面已经做了校验了
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		endTime = DateTimeUtil.getCorrectTime(endTime);
		startTime = DateTimeUtil.getCorrectTime(startTime);
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
		Integer mapType = reqDto.getMapType();
		mapType = mapType == null?MapConstant.MAP_BAIDU:mapType;
		Long carId = reqDto.getCarId();
		if (Objects.isNull(carId)) {
			TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
			if (UserUtils.singleDevice(tokenUser)) {
				carId = tokenUser.getUserId();
			}
		}
		if (carId == null) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		TrackParamDto dto = new TrackParamDto();
		CarDto car = carService.getByCarId(carId);
		dto.setImei(car.getImei());
		dto.setMachineType(car.getMachineType());
//		else {
//			DeviceDto deviceDto = deviceService.selectById(deviceId);
//			Optional.ofNullable(deviceDto).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//			dto.setImei(deviceDto.getImei());
//			dto.setMachineType(deviceDto.getMachineType());
//		}
		dto.setFilter(reqDto.getFilter());
		dto.setInterval(reqDto.getInterval());
		dto.setEndTime(endTime);
		dto.setStartTime(startTime);
		dto.setThreshold(reqDto.getThreshold());
		dto.setMapType(mapType);
		dto.setPointType(reqDto.getPointType());
		List<Position> trackPositions = this.queryHistory(dto,car);
		if (CollectionUtils.isEmpty(trackPositions)) {
			return Collections.emptyList();
		}
		//S13-B需要把GPS定位显示为北斗定位
		PositionBusinessUtil.pointTypeCustom(trackPositions, car.getMachineType());
		//S116-B过滤连续速度为0的定位点，只保留第一个
		PositionBusinessUtil.filterStillPosition(trackPositions, car.getMachineType());
		return trackPositions;
	}

	@Override
	public List<Position> voltageAnalysis(VoltageAnalysisReqDto reqDto) {
		PositionHistoryReqDto positionHistoryReqDto = BeanUtil.copyProperties(reqDto, PositionHistoryReqDto.class);
		return this.queryHistory(positionHistoryReqDto);
	}

	@Override
	public void getIdlingDetailExport(Long carId, String startTime, String endTime, HttpServletResponse response, Integer stopInterval, TokenUser userDtoToken){
		//校验
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
		if (diffDays < 0 || diffDays > 31) {
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		/** 判断是否单车用户 */
		if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
			carId = userDtoToken.getUserId();
		} else {
			Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		}
		//权限判断
		authService.checkDeviceAuth(userDtoToken, carId);
		List<StopDetail> stopDetails = new ArrayList<>();
		Integer stopTime = 180;
		if (stopInterval != null && stopInterval > 0) {
			stopTime = stopInterval;
		}
		CarDto carDto = carService.getByCarId(carId);
		if (carDto == null) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		String imei = carDto.getImei();
		List<Position> positions = this.getByImeiAndTime(imei, startTime, endTime, null);

//		boolean isFilter = IdlingFilterBuffer.getInstance().containsKey(carDto.getUserId().toString());
//		if (isFilter) {
//			DistanceStaUtil.getIdlingDetailByPageFilter(positions, carId, stopTime, 1, 1000, stopDetails);
//		} else {
			DistanceStaUtil.getIdlingDetailByPage(positions, carId, stopTime, 1, 1000, stopDetails);
//		}
		String tableHeaders = excelHeaderBuilderService.getIdlingDetailTableHeaders(userDtoToken, carDto, startTime, endTime, stopDetails);
		/*导出标题,国际化*/
		List<List<String>> result = new ArrayList<>();
		String lang = userDtoToken.getLang();
		//是否国内
		boolean isLocal = false;
		if (lang.toUpperCase().contains("CN")) {
			isLocal = true;
		}
		Integer timeZoneSecond = userDtoToken.getTimeZone();
		SimpleDateFormat format = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		List<String> items;
		int xh = 1;
		for (StopDetail stopDetail : stopDetails) {
			items = new ArrayList<>();
			items.add(String.valueOf(xh++));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getStartTime(), timeZoneSecond));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getEndTime(), timeZoneSecond));
			items.add(languageTransService.getDateTimeString(stopDetail.getStopTime(), lang));
			//地理位置
			String location;
			if (isLocal) {
				location = getLocalPositionUrl(stopDetail.getLat(), stopDetail.getLon());
			} else {
				location = getForeignPositionUrl(stopDetail.getLat(), stopDetail.getLon());
			}
			items.add(location);
			result.add(items);
		}
		if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	/**
	 * 获取油量详情导出
	 *
	 * @param user
	 * @param oilStaBo
	 * @param req
	 * @param response
	 */
	@Override
	public void getOilDetailExport(TokenUser user, OilStaBo oilStaBo, OilStaReq req, HttpServletResponse response) {
		List<OilSta> oilStas = oilStaBo.getOilStas();
		String tableHeaders = excelHeaderBuilderService.getOilDetailExportTableHeaders(user, req.getStartTime(), req.getEndTime(), oilStaBo.getMachineName());

		//导出标题,国际化
		List<List<String>> result = new ArrayList<>();
		String lang = user.getLang().toUpperCase();
		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, AccStatusTableTras.TRANS_CODE_LIST, lang);

		Integer mapType = req.getMapType() == null ? WebMapType.BAIDU.getCode() : req.getMapType();

		List<String> items;
		int xh = 1;
		for (OilSta oilSta : oilStas) {
			items = new ArrayList<>();
			items.add(String.valueOf(xh++));
			items.add(oilSta.getOil() != null ? String.format("%.2f", oilSta.getOil()) : "-");
			items.add(oilSta.getOil1() != null ? String.format("%.2f", oilSta.getOil1()) : "-");
			items.add(MileageUtil.getSpeedByPerfence(oilSta.getSpeed().toString(), user.getMileageUnit()).getSpeed2String());
			items.add(oilSta.getAccStatus() != null && oilSta.getAccStatus() ? translate.get(AccStatusTableTras.ON.getTransCode()) : translate.get(AccStatusTableTras.OFF.getTransCode()));
			items.add(oilSta.getOilRate() != null ? String.format("%.2f", oilSta.getOilRate() / 60.0) : "-");
			items.add(DateTimeUtil.convertUtc0ToLocalTime(oilSta.getPointDt(), user.getTimeZone(), user.getTimeScale()));
			String address = "-";
			if (oilSta.getLat() != null && oilSta.getLon() != null) {
				Coordinate coordinate = calibrateService.calCoordinate(oilSta.getLat(), oilSta.getLon(), mapType);
				address = MapUtils.GetURL(user.getLang(), coordinate.getLonc(), coordinate.getLatc());
			}
			items.add(address);
			result.add(items);
		}
		ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	@Override
	public OilOverViewVo getOilOverView(OilOverViewDto reqDto, TokenUser user) {
		LogUtil.info("油量总览整理后参数为:{}", reqDto);
		ObjectDto objectDto = UserUtils.getObjectDto(user);
		// 根据查询条件和用户权限获取所有车辆
		objectDto.setObjectId(reqDto.getEntId() != null ? reqDto.getEntId() : objectDto.getObjectId());
		// 版本校验
		List<CarDto> validCars = new ArrayList<>();
		if (UserUtils.singleDevice(user) || Objects.nonNull(reqDto.getCarId())){
			Long carId = Objects.nonNull(reqDto.getCarId()) ? reqDto.getCarId() : user.getUserId();
            if (carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_OIL_STATISTICS)) {
				CarDto carDto = carService.getByCarId(carId);
				validCars.add(carDto);
            }
		}else {
			// 版本校验
			validCars = carFunctionService.listCarByVersionByMachineTypes(SaasFunctionIdConstant.SAAS_FUNCTION_OIL_STATISTICS,
					objectDto.getObjectId(),
					0,
					reqDto.getGroupId().longValue(),
					true,
					MachineTypeID.supportOilStatisticMachineType,
					null,
					null,
					null
			).getData();
		}
		if (CollUtil.isEmpty(validCars)) {
			throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
		}
		return getOilOverViewVo(reqDto, user, validCars);
	}

	@Override
	public void getOilOverViewExport(OilOverViewDto reqDto, TokenUser user, HttpServletResponse response) {
		// 获取基础数据
		OilOverViewVo oilOverView = this.getOilOverView(reqDto, user);

		ExportHandleResult oilOverViewExport = this.getOilOverViewExport(oilOverView, reqDto.getStartTime(), reqDto.getEndTime(), user);
		if (CollectionUtils.isNotEmpty(oilOverViewExport.getDataList()) && oilOverViewExport.getDataList().size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		// 导出
		ExportExcelUtils.exportExcelByList(response, oilOverViewExport.getTableHeaders(), DateTimeUtil.getNowTimeyyyyMMdd(), oilOverViewExport.getDataList());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public List<RemoteZiSonCarVO> getMileageStaByZiSon(RemoteZiSonCarDTO ziSonCarDTO){
		List<RemoteZiSonCarVO> ziSonCarVos = new ArrayList<>();
		List<List<String>> lists = ListUtils.subList(ziSonCarDTO.getImeis(), BatchLimitConstant.MAX_COUNT_50);
		for (List<String> sub : lists) {
			Future<List<RemoteZiSonCarVO>> submit = threadPoolTaskExecutor.submit(() ->
					calcTotalMileages(sub, ziSonCarDTO)
			);
			try {
				List<RemoteZiSonCarVO> subVos = submit.get(3, TimeUnit.SECONDS);
				ziSonCarVos.addAll(subVos);
			} catch (Exception e){
				log.error("getMileageStaByZiSon 查询批量异常,sub:{}", sub, e);
			}
		}
		return ziSonCarVos;
	}

	@Override
	public List<RemoteImeiTrail> batchGetImeiTrail(Set<String> imeiList, String startTime, String endTime, Integer mapType, Boolean filter) {
		List<RemoteImeiTrail> imeiTrailList = new ArrayList<>();

		//获取定位数据
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imeiList", imeiList);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> dbPositions = positionTdengineDao.queryByParam(params);

		if (CollectionUtils.isEmpty(dbPositions)) {
			return imeiTrailList;
		}

		List<Position> positions = dbPositions;

		//轨迹过滤
		if (filter) {
			positions = historyFilterWebUtil.filterPosition(positions);
		}

		//经纬度校准
		if (!mapType.equals(MapConstant.MAP_ORI)) {
			calibrateService.calPosition(positions, mapType);
		}

		//根据imei号归集数据，key:imei,value:imei对应的位置列表
		Map<String, List<Position>> positionMap = new HashMap<>();
		List<Position> list;
		for (Position position : positions) {
			if (positionMap.get(position.getImei()) != null) {
				positionMap.get(position.getImei()).add(position);
			} else {
				list = new ArrayList<>();
				list.add(position);
				positionMap.put(position.getImei(), list);
			}
		}

		//组装出参
		RemoteImeiTrail imeiTrail = null;
		for (Map.Entry<String, List<Position>> entry : positionMap.entrySet()) {
			imeiTrail = new RemoteImeiTrail();
			imeiTrail.setImei(entry.getKey());
			imeiTrail.setTrails(formatTrailData(entry.getValue()));
			imeiTrailList.add(imeiTrail);
		}

		return imeiTrailList;
	}

    @Override
    public List<PositionDto> getTaoBaoPosition(String imei, String startTime, String endTime) {
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);

		List<Position> byImeiAndTime = tdenginePositionService.getByImeiAndTime(params);

		return Optional.ofNullable(byImeiAndTime)
				.map(var -> BeanUtil.copyToList(var, PositionDto.class))
				.orElse(new ArrayList<>());
    }
	@Deprecated
	@Override
	public OilStaBo getStaOilV3(OilStaReq req, TokenUser userDto, CarDto car) {
		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
		String imei = car.getImei();
		String startTime = req.getStartTime();
		String endTime = req.getEndTime();
		// 判断是否是蓝牙设备
		boolean isbluetooth = isbluetoothDevices(car);
		//查询轨迹
		List<Position> positions = this.getByImeiAndTime(imei, startTime, endTime, mapType);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> trackPositions = historyFilterWebUtil.filterPosition(req.getFilter(), car, positions, req.getInterval(), true);

		// 20231103 修改  油量的里程统计 直接调用里程统计的接口计算
		MileageData mileageData = mileageStaData(car.getCarId(), startTime, endTime, userDto);
		// 运动时长
		long sportTime = 0;
		sportTime = getSportTime(trackPositions, sportTime);

		// 蓝牙设备数据查询
		if(isbluetooth){
			List<CarBluetoothDTO> enableBluetoothListByCarIdAndBizTypes = remoteCarBluetoothService.getEnableBluetoothListByCarIdAndBizTypes(car.getCarId(),
					Arrays.asList(BluetoothBizType.AUXILIARY_FUEL_TANK.getType(), BluetoothBizType.MAIN_FUEL_TANK.getType()));
			List<String> macs = enableBluetoothListByCarIdAndBizTypes.stream().map(CarBluetoothDTO::getMac).collect(Collectors.toList());
			Map<Integer, String> bizTypeMacMap = enableBluetoothListByCarIdAndBizTypes.stream().collect(Collectors.toMap(CarBluetoothDTO::getBizType, CarBluetoothDTO::getMac));
			String auxMac = bizTypeMacMap.get(BluetoothBizType.AUXILIARY_FUEL_TANK.getType());
			String mainMac = bizTypeMacMap.get(BluetoothBizType.MAIN_FUEL_TANK.getType());
			if (CollectionUtils.isNotEmpty(macs)){
				HashMap<String, Object> params = new HashMap<>();
				params.put("macs", getArrayListMacString(macs));
				params.put("startTime", startTime);
				params.put("endTime", endTime);
				params.put("mapType", mapType);
				params.put("imei", car.getImei());
				List<BluetoothPosition> byMacsAndTime = bluetoothPositionTdengineDao.getByMacsAndTime(params);
				Map<String, List<BluetoothPosition>> posList = byMacsAndTime.stream()
						.peek(bluetoothPosition -> {
					if (bluetoothPosition.getMac().equals(mainMac)){
						bluetoothPosition.setFuelTankType(FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
					}else {
						bluetoothPosition.setFuelTankType(FuelTankTypeEnum.DROP_TANKS.getType());
					}
				}).collect(Collectors.groupingBy(BluetoothPosition::getMac));
				List<BluetoothPosition> auxPositions = posList.get(auxMac);
				List<BluetoothPosition> mainPositions = posList.get(mainMac);
				// 蓝牙设备主副油箱数据互补,去重
				List<BluetoothPosition> mainAndAuxiliaryTanksAreCombined = oilStatisticsHandler.bluetoothMainAndAuxiliaryTanksAreCombined(mainPositions,auxPositions);
				positions = BluetoothPositionConvertor.INSTANCE.toPositionList(mainAndAuxiliaryTanksAreCombined);
				trackPositions = positions;
			}
		}

		// 偷油记录
		List<RefuelSta> resultSteals = new ArrayList<>();
		if (CollUtil.isNotEmpty(positions)) {
			resultSteals = this.getStealIntervals(req, mapType, positions.get(positions.size() - 1), imei);
		}
		// 油量归档数据
		LambdaQueryWrapper<OilVolumeAnalysis> queryWrapper = Wrappers.lambdaQuery(OilVolumeAnalysis.class);
		queryWrapper.eq(OilVolumeAnalysis::getCarId, car.getCarId())
				.ge(OilVolumeAnalysis::getPointDt, startTime)
				.le(OilVolumeAnalysis::getPointDt, endTime)
				.orderByAsc(OilVolumeAnalysis::getPointDt);
		List<OilVolumeAnalysis> list = oilVolumeAnalysisService.list(queryWrapper);


		String lastVolumeDt = !list.isEmpty() ? list.get(list.size() - 1).getPointDt() : startTime;
		// 校准当前油量，最新上传点位时间晚于归档最后的时间
		if (CollUtil.isNotEmpty(trackPositions)
				&& DateTimeUtil.compare_date(lastVolumeDt, trackPositions.get(trackPositions.size() - 1).getPointDt())) {
			log.info("查询时间晚于归档时间, 需从tdengine库中寻找剩余点位拼接");
			// 过滤出超出归档时间点的部分
			List<Position> newTrackPositions = trackPositions.stream()
					.filter(item -> DateTimeUtil.compare_date(lastVolumeDt, item.getPointDt()))
					.collect(Collectors.toList());

			OilVolumeAnalysisRes oilVolumeAnalyses = oilStatisticsHandler.getOilVolumeAnalyses(newTrackPositions, car);
			List<OilVolumeAnalysis> curCollect = oilVolumeAnalyses.getCurCollect();
			if (curCollect != null && !curCollect.isEmpty()) {
				list.addAll(curCollect);
			}
		}
		// 过滤油量为 0 的统计记录
		List<OilVolumeAnalysis> volumeAnalyses = list.stream()
				.filter(item -> !Objects.isNull(item.getOil()) && !Objects.isNull(item.getOil1()) && (item.getOil() != 0 || item.getOil1() != 0))
				.distinct()
				.map(item -> {
					// 转换日期格式
					String convertedDate = DateTimeUtil.formatStringDate("yyyy-MM-dd HH:mm:ss.S", "yyyy-MM-dd HH:mm:ss", item.getPointDt());
					// 创建新的 OilVolumeAnalysis 对象并设置转换后的日期
					OilVolumeAnalysis newItem = new OilVolumeAnalysis();
					BeanUtils.copyProperties(item, newItem);
					newItem.setPointDt(convertedDate);
					return newItem;
				})
				.collect(Collectors.toList());

		Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = volumeAnalyses.stream()
				.collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));

		// 主油箱数据异步任务
		CompletableFuture<OilVolumeRes> mainFuelTankFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);
		});

		// 副油箱数据异步任务
		CompletableFuture<OilVolumeRes> dropTanksFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);
		});

		// 等待所有异步任务完成
		CompletableFuture<?> allOf = CompletableFuture.allOf(mainFuelTankFuture, dropTanksFuture);

		List<List<OilVolumeAnalysis>> refuelingInterval = new ArrayList<>();
		List<List<OilVolumeAnalysis>> stealOilSection = new ArrayList<>();

		try {
			// 等待所有异步任务完成
			allOf.get();
			// 获取主油箱结果
			OilVolumeRes oilStatisticsRes = mainFuelTankFuture.get();
			// 获取副油箱结果（如果副油箱任务存在）
			OilVolumeRes dropTanksStatisticsRes = dropTanksFuture.get();
			// 合并主副油箱加油区间
			refuelingInterval.addAll(oilStatisticsRes.getRefuelSection());
			refuelingInterval.addAll(dropTanksStatisticsRes.getRefuelSection());
			// 合并主副油箱减油区间
			stealOilSection.addAll(oilStatisticsRes.getStealOilSection());
			stealOilSection.addAll(dropTanksStatisticsRes.getStealOilSection());
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException("Error while processing oil volume analysis", e);
		}



		// 主副油箱点位处理去重
		List<OilVolumeAnalysis> oilEfficientPointSta = oilStatisticsHandler.getOilVolumeAnalyses(volumeAnalyses);
		OilStaBo oilStaBo = new OilStaBo(car.getCarId(), imei);
		//记录必须大于3
		if (CollectionUtils.isEmpty(oilEfficientPointSta) || oilEfficientPointSta.size() < 3) {
			oilStaBo.setOilStas(Collections.emptyList());
			oilStaBo.setRefuelIntervals(Collections.emptyList());
			oilStaBo.setStealIntervals(Collections.emptyList());
			return oilStaBo;
		}

		// 实时油量
		String newlastVolumeDt = Objects.nonNull(list.get(list.size() - 1)) ? list.get(list.size() - 1).getPointDt() : null;
		if (CollUtil.isNotEmpty(trackPositions) && Objects.nonNull(newlastVolumeDt)
				&& DateTimeUtil.compare_date(lastVolumeDt, trackPositions.get(trackPositions.size() - 1).getPointDt())) {
			// 过滤出超出归档时间点的部分
			List<Position> newTrackPositions = trackPositions.stream()
					.filter(item -> DateTimeUtil.compare_date(newlastVolumeDt, item.getPointDt()))
					.collect(Collectors.toList());
			List<OilVolumeAnalysis> curOilVolumeAnalysis = oilStatisticsHandler.posToOilVolumeAnalysis(newTrackPositions, car);
			oilEfficientPointSta.addAll(curOilVolumeAnalysis);
		}
		// 检查偷油点是否被过滤，如果被过滤则重新补齐
		Set<String> stealPointDts = this.checkStealPoint(oilEfficientPointSta, resultSteals, positions, OilVolumeAnalysis::getPointDt);
		oilStaBo.setMachineName(car.getMachineName());
		// 最后acc状态
		Boolean haveAcc = false;
		if (!CollectionUtils.isEmpty(trackPositions) && trackPositions.size() > 3) {
			// 最后acc状态
			haveAcc = ACCUtil.isHaveAcc(trackPositions.get(trackPositions.size() - 2).getExData()) ||
					ACCUtil.isHaveAcc(trackPositions.get(trackPositions.size() - 1).getExData());
		}
		oilStaBo.setMileage(mileageData.getTotalMileage());
		oilStaBo.setMileageMeter(mileageData.getTotalMileageMeter().intValue());
		oilStaBo.setHaveAcc(haveAcc);

		// 计算减油量
		Double totalStealOil = 0D;
		totalStealOil = resultSteals.stream().mapToDouble(RefuelSta::getVolume).sum();
		oilStaBo.setStealCount(resultSteals.size());
		oilStaBo.setTotalSteal(BigDecimal.valueOf(totalStealOil).setScale(2, RoundingMode.HALF_UP).doubleValue());

		// 计算加油量
		Double totalRefuel = 0D;
		long totalRefuelTimes = 0;
		List<RefuelSta> resultRefule = new ArrayList<>(refuelingInterval.size());
		for (List<OilVolumeAnalysis> subReful : refuelingInterval) {
			if (subReful.size() < 2){
				continue;
			}
			OilVolumeAnalysis firstRefule = subReful.get(0);
			OilVolumeAnalysis lastRefule = subReful.get(subReful.size() - 1);
			// 是否是关闭副油箱后，重新打开副油箱导致油量升高，是则跳过，使用下一个非关闭副油箱的点为起始点
			if (firstRefule.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())
					&& PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(firstRefule.getAuxSwitch())) {
				List<OilVolumeAnalysis> collect = subReful.stream()
						.filter(item -> !PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(item.getAuxSwitch()))
						.collect(Collectors.toList());
				if (collect.size() > 2) {
					firstRefule = collect.get(0);
					lastRefule = collect.get(collect.size() - 1);
				} else {
					continue;
				}
			}

			Integer oilNum = firstRefule.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
			double tempRefuleCount = 0.0;
			if (oilNum == 1) {
				tempRefuleCount = lastRefule.getOil() - firstRefule.getOil();
			} else {
				tempRefuleCount = lastRefule.getOil1() - firstRefule.getOil1();
			}
			long tempRefuleTimeStamp = lastRefule.getRefuleTimeStamp() - firstRefule.getRefuleTimeStamp();
			totalRefuel += tempRefuleCount;
			totalRefuelTimes += tempRefuleTimeStamp;
			RefuelSta refuelSta = new RefuelSta();
			refuelSta.setTotalRefuelTimes(totalRefuelTimes);
			refuelSta.setStartTime(firstRefule.getPointDt());
			refuelSta.setEndTime(lastRefule.getPointDt());
			refuelSta.setStartOil(firstRefule.getOil());
			refuelSta.setEndOil(lastRefule.getOil());
			refuelSta.setLat(firstRefule.getLat());
			refuelSta.setLon(firstRefule.getLon());
			refuelSta.setLatc(firstRefule.getLatc());
			refuelSta.setLonc(firstRefule.getLonc());
			refuelSta.setRefuleTimeStamp(firstRefule.getRefuleTimeStamp());
			refuelSta.setVolume(tempRefuleCount);
			refuelSta.setOilNum(oilNum);
			resultRefule.add(refuelSta);
		}

		List<OilSta> oilStas = getOilStas(req, trackPositions.size(), oilEfficientPointSta, stealPointDts, mapType);
		oilStaBo.setRefuelCount(resultRefule.size());
		oilStaBo.setTotalRefuel(BigDecimal.valueOf(totalRefuel).setScale(2, RoundingMode.HALF_UP).doubleValue());

		// 20240523 fix: 1. 平均1分钟的加油量低于10升  2. 加油总量少于50升  同时满足以上两个条件的加油阶段需被过滤掉
		filterReufelIntervals(resultRefule, oilStas, oilStaBo, totalRefuelTimes, totalRefuel, stealPointDts);


		//总油耗 = 最后油量 - 起始油量+ 加油量 - 偷油量
		// double oilConsumption = firstOilValue - endOilValue + totalRefuel - totalStealOil;
		double oilConsumption = 0L;
		for (List<OilVolumeAnalysis> subSteal : stealOilSection) {
			OilVolumeAnalysis firstSteal = subSteal.get(0);
			OilVolumeAnalysis lastSteal = subSteal.get(subSteal.size() - 1);

			// 是否是关闭副油箱后，导致油量骤减，如果是则过滤关闭副油箱的骤减数据
			if (lastSteal.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())
					&& PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(lastSteal.getAuxSwitch())) {
				List<OilVolumeAnalysis> collect = subSteal.stream()
						.filter(item -> !PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(item.getAuxSwitch()))
						.collect(Collectors.toList());
				if (collect.size() > 2) {
					firstSteal = collect.get(0);
					lastSteal = collect.get(collect.size() - 1);
				} else {
					continue;
				}
			}

			Integer oilNum = firstSteal.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
			Double tempStealCount = 0.0;
			if (oilNum == 1) {
				tempStealCount = firstSteal.getOil() - lastSteal.getOil();
			} else {
				tempStealCount = firstSteal.getOil1() - lastSteal.getOil1();
			}
			oilConsumption += tempStealCount;
		}

		if (oilConsumption < 0) {
			oilConsumption = 0;
		}

		double mileage = mileageData.getTotalMileage();
		// 计算平均速度
		if (sportTime > 0) {
			BigDecimal bdSpeed = new BigDecimal(mileage * 3600D / (sportTime / 1000));
			double speedAvg = bdSpeed.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			oilStaBo.setSpeedAvg(speedAvg > 300 ? 0 : speedAvg);
		} else {
			oilStaBo.setSpeedAvg(0D);
		}
		// 计算平均油耗
		if (mileage < 1) {
			oilStaBo.setFuelAvg(0D);
		} else if (mileage > 0 && oilConsumption > 0) {
			LogUtil.info("=======>>> 里程为{},油量为：{}", mileage, oilConsumption);
			BigDecimal bdtFuelAvg = new BigDecimal(oilConsumption * 100 / mileage);
			double fuelAvg = bdtFuelAvg.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			//上千油耗emmmm......加油区间产生的异常公里数
			oilStaBo.setFuelAvg(fuelAvg < 0 || fuelAvg > 1000 ? 0D : fuelAvg);
		} else {
			oilStaBo.setFuelAvg(0D);
		}

		List<RefuelSta> refuelStas = this.mergeIntervals(oilStaBo.getRefuelIntervals(), resultSteals);
		oilStaBo.setRefuelIntervals(refuelStas);
		oilStaBo.setOilConsumption(Math.round(oilConsumption * 100.0) / 100.0);
		return oilStaBo;
	}

	private boolean isbluetoothDevices(CarDto car) {
		return MachineTypeID.BLUETOOTH_MACHINE_TYPE.contains(car.getMachineType())
				&& (bluetoothHelper.isEnable(car.getImei(), BluetoothBizType.AUXILIARY_FUEL_TANK)
				|| bluetoothHelper.isEnable(car.getImei(), BluetoothBizType.MAIN_FUEL_TANK));
	}


	@Override
	public OilStaBo getStaOilStatistics(OilStaReq req, TokenUser userDto, CarDto car) {
		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
		String imei = car.getImei();
		String startTime = req.getStartTime();
		String endTime = req.getEndTime();

//		MileageStaBaseInfoDto mileageDayStaBaseInfoDtos = mileageService.staMileageBaseInfoByDayAndSportTime(car.getCarId(), startTime, endTime, req.getTimeZoneSecond());
//		Integer totalMileage = mileageDayStaBaseInfoDtos.getDayStaBaseInfos().stream()
//				.mapToInt(MileageDayStaBaseInfoDto::getMileage)
//				.sum();
//		long sportTime = mileageDayStaBaseInfoDtos.getSportTime();

		MileageSportTimeSta mileageDataAndSportTime = mileageService.getSingleCarMileageDataAndSportTime(car, startTime, endTime, req.getTimeZoneSecond());
		Integer totalMileage =mileageDataAndSportTime.getMileage();
		long sportTime =mileageDataAndSportTime.getSportTime();
				// 最后acc状态
		Boolean haveAcc = false;
		// 查询最后一个点
		List<Position> findPositions = this.getCertainTimePosition(imei, req.getEndTime(), 1);
		Position position = findPositions.get(0);
		// 最后acc状态
		haveAcc = ACCUtil.isHaveAcc(position.getExData());
		// 获取偷油点
		List<RefuelSta> resultSteals = this.getStealIntervals(req, mapType, position,imei);
		List<String> tims = resultSteals.stream().map(RefuelSta::getStartTime).collect(Collectors.toList());
		List<String> endTimes = resultSteals.stream().map(RefuelSta::getEndTime).collect(Collectors.toList());
		tims.addAll(endTimes);
		List<Position> resultStealPositions = new ArrayList<>();
		if (CollectionUtils.isNotEmpty(tims)){
			resultStealPositions = this.getTimesPosition(imei, tims);
		}

		// 查询油量归档数据
		LambdaQueryWrapper<OilVolumeAnalysis> queryWrapper = Wrappers.lambdaQuery(OilVolumeAnalysis.class);
		queryWrapper.eq(OilVolumeAnalysis::getCarId, car.getCarId())
				.ge(OilVolumeAnalysis::getPointDt, startTime)
				.le(OilVolumeAnalysis::getPointDt, endTime)
				.orderByAsc(OilVolumeAnalysis::getPointDt);
		List<OilVolumeAnalysis> list = oilVolumeAnalysisService.list(queryWrapper);
		String lastVolumeDt = !list.isEmpty() ? list.get(list.size() - 1).getPointDt() : startTime;

		// 校准当前油量，最新上传点位时间晚于归档最后的时间
		if (DateTimeUtil.compare_date(lastVolumeDt, position.getPointDt())) {
			log.info("查询时间晚于归档时间, 需从tdengine库中寻找剩余点位拼接");
			// 判断是否是蓝牙设备
			boolean isbluetooth = isbluetoothDevices(car);
			// 蓝牙设备数据查询
			if(isbluetooth){
				List<CarBluetoothDTO> enableBluetoothListByCarIdAndBizTypes = remoteCarBluetoothService.getEnableBluetoothListByCarIdAndBizTypes(car.getCarId(),
						Arrays.asList(BluetoothBizType.AUXILIARY_FUEL_TANK.getType(), BluetoothBizType.MAIN_FUEL_TANK.getType()));
				List<String> macs = enableBluetoothListByCarIdAndBizTypes.stream().map(CarBluetoothDTO::getMac).collect(Collectors.toList());
				Map<Integer, String> bizTypeMacMap = enableBluetoothListByCarIdAndBizTypes.stream().collect(Collectors.toMap(CarBluetoothDTO::getBizType, CarBluetoothDTO::getMac));
				String auxMac = bizTypeMacMap.get(BluetoothBizType.AUXILIARY_FUEL_TANK.getType());
				String mainMac = bizTypeMacMap.get(BluetoothBizType.MAIN_FUEL_TANK.getType());
				if (CollectionUtils.isNotEmpty(macs)){
					HashMap<String, Object> params = new HashMap<>();
					params.put("macs", getArrayListMacString(macs));
					params.put("startTime", lastVolumeDt);
					params.put("endTime", endTime);
					params.put("mapType", mapType);
					params.put("imei", car.getImei());
					List<BluetoothPosition> byMacsAndTime = bluetoothPositionTdengineDao.getByMacsAndTime(params);
					Map<String, List<BluetoothPosition>> posList = byMacsAndTime.stream()
							.peek(bluetoothPosition -> {
								if (bluetoothPosition.getMac().equals(mainMac)){
									bluetoothPosition.setFuelTankType(FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
								}else {
									bluetoothPosition.setFuelTankType(FuelTankTypeEnum.DROP_TANKS.getType());
								}
							}).collect(Collectors.groupingBy(BluetoothPosition::getMac));
					List<BluetoothPosition> auxPositions = posList.get(auxMac);
					List<BluetoothPosition> mainPositions = posList.get(mainMac);
					// 蓝牙设备主副油箱数据互补,去重
					List<BluetoothPosition> mainAndAuxiliaryTanksAreCombined = oilStatisticsHandler.bluetoothMainAndAuxiliaryTanksAreCombined(mainPositions,auxPositions);
					List<Position> newTrackPositions = BluetoothPositionConvertor.INSTANCE.toPositionList(mainAndAuxiliaryTanksAreCombined);
					OilVolumeAnalysisRes oilVolumeAnalyses = oilStatisticsHandler.getOilVolumeAnalyses(newTrackPositions, car);
					List<OilVolumeAnalysis> curCollect = oilVolumeAnalyses.getCurCollect();
					if (curCollect != null && !curCollect.isEmpty()) {
						list.addAll(curCollect);
					}
				}
			}else {
				List<Position> newTrackPositions = this.getByImeiAndTime(imei, lastVolumeDt, endTime, mapType);
				OilVolumeAnalysisRes oilVolumeAnalyses = oilStatisticsHandler.getOilVolumeAnalyses(newTrackPositions, car);
				List<OilVolumeAnalysis> curCollect = oilVolumeAnalyses.getCurCollect();
				if (curCollect != null && !curCollect.isEmpty()) {
					list.addAll(curCollect);
				}
			}
		}

		// 过滤油量为 0 的统计记录
		List<OilVolumeAnalysis> volumeAnalyses = list.stream()
				.filter(item -> !Objects.isNull(item.getOil()) && item.getOil() != 0)
				.distinct()
				.map(item -> {
					// 创建新的 OilVolumeAnalysis 对象并设置转换后的日期
					OilVolumeAnalysis newItem = new OilVolumeAnalysis();
					BeanUtils.copyProperties(item, newItem);
					return newItem;
				})
				.collect(Collectors.toList());

		Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = volumeAnalyses.stream()
				.collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));

		// 主油箱数据异步任务
		CompletableFuture<OilVolumeRes> mainFuelTankFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);
		});

		// 副油箱数据异步任务
		CompletableFuture<OilVolumeRes> dropTanksFuture = CompletableFuture.supplyAsync(() -> {
			List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
					.getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
			return oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);
		});

		// 等待所有异步任务完成
		CompletableFuture<?> allOf = CompletableFuture.allOf(mainFuelTankFuture, dropTanksFuture);

		List<List<OilVolumeAnalysis>> refuelingInterval = new ArrayList<>();
		List<List<OilVolumeAnalysis>> stealOilSection = new ArrayList<>();

		try {
			// 等待所有异步任务完成
			allOf.get();
			// 获取主油箱结果
			OilVolumeRes oilStatisticsRes = mainFuelTankFuture.get();
			// 获取副油箱结果（如果副油箱任务存在）
			OilVolumeRes dropTanksStatisticsRes = dropTanksFuture.get();
			// 合并主副油箱加油区间
			refuelingInterval.addAll(oilStatisticsRes.getRefuelSection());
			refuelingInterval.addAll(dropTanksStatisticsRes.getRefuelSection());
			// 合并主副油箱减油区间
			stealOilSection.addAll(oilStatisticsRes.getStealOilSection());
			stealOilSection.addAll(dropTanksStatisticsRes.getStealOilSection());
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException("Error while processing oil volume analysis", e);
		}


		// 主副油箱点位处理去重
		List<OilVolumeAnalysis> oilEfficientPointSta = oilStatisticsHandler.getOilVolumeAnalyses(volumeAnalyses);
		OilStaBo oilStaBo = new OilStaBo(car.getCarId(), imei);
		oilStaBo.setMachineName(car.getMachineName());
		oilStaBo.setHaveAcc(haveAcc);
		BigDecimal totalMileageResult = BigDecimal.valueOf(totalMileage)
				.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);

		oilStaBo.setMileage(totalMileageResult.doubleValue());
		oilStaBo.setMileageMeter(totalMileage);
		//记录必须大于3
		if (CollectionUtils.isEmpty(oilEfficientPointSta) || oilEfficientPointSta.size() < 3) {
			oilStaBo.setOilStas(Collections.emptyList());
			oilStaBo.setRefuelIntervals(Collections.emptyList());
			oilStaBo.setStealIntervals(Collections.emptyList());
			return oilStaBo;
		}
		// 检查偷油点是否被过滤，如果被过滤则重新补齐
		Set<String> stealPointDts = this.checkStealPoint(oilEfficientPointSta, resultSteals, resultStealPositions, OilVolumeAnalysis::getPointDt);

		// 计算减油量
		Double totalStealOil = 0D;
		totalStealOil = resultSteals.stream().mapToDouble(RefuelSta::getVolume).sum();
		oilStaBo.setStealCount(resultSteals.size());
		oilStaBo.setTotalSteal(BigDecimal.valueOf(totalStealOil).setScale(2, RoundingMode.HALF_UP).doubleValue());

		// 计算加油量
		Double totalRefuel = 0D;
		long totalRefuelTimes = 0;
		List<RefuelSta> resultRefule = new ArrayList<>(refuelingInterval.size());
		for (List<OilVolumeAnalysis> subReful : refuelingInterval) {
			OilVolumeAnalysis firstRefule = subReful.get(0);
			OilVolumeAnalysis lastRefule = subReful.get(subReful.size() - 1);
			// 是否是关闭副油箱后，重新打开副油箱导致油量升高，是则跳过，使用下一个非关闭副油箱的点为起始点
			if (firstRefule.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())
					&& PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(firstRefule.getAuxSwitch())) {
				List<OilVolumeAnalysis> collect = subReful.stream()
						.filter(item -> !PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(item.getAuxSwitch()))
						.collect(Collectors.toList());
				if (collect.size() > 2) {
					firstRefule = collect.get(0);
					lastRefule = collect.get(collect.size() - 1);
				} else {
					continue;
				}
			}

			Integer oilNum = firstRefule.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
			double tempRefuleCount = 0.0;
			if (oilNum == 1) {
				tempRefuleCount = lastRefule.getOil() - firstRefule.getOil();
			} else {
				tempRefuleCount = lastRefule.getOil1() - firstRefule.getOil1();
			}
			long tempRefuleTimeStamp = lastRefule.getRefuleTimeStamp() - firstRefule.getRefuleTimeStamp();
			totalRefuel += tempRefuleCount;
			totalRefuelTimes += tempRefuleTimeStamp;
			RefuelSta refuelSta = new RefuelSta();
			refuelSta.setTotalRefuelTimes(totalRefuelTimes);
			refuelSta.setStartTime(firstRefule.getPointDt());
			refuelSta.setEndTime(lastRefule.getPointDt());
			refuelSta.setStartOil(firstRefule.getOil());
			refuelSta.setEndOil(lastRefule.getOil());
			refuelSta.setLat(firstRefule.getLat());
			refuelSta.setLon(firstRefule.getLon());
			refuelSta.setLatc(firstRefule.getLatc());
			refuelSta.setLonc(firstRefule.getLonc());
			refuelSta.setRefuleTimeStamp(firstRefule.getRefuleTimeStamp());
			refuelSta.setVolume(tempRefuleCount);
			refuelSta.setOilNum(oilNum);
			resultRefule.add(refuelSta);
		}

		List<OilSta> oilStas = getOilStas(req, oilEfficientPointSta.size(),oilEfficientPointSta, stealPointDts, mapType);
		oilStaBo.setRefuelCount(resultRefule.size());
		oilStaBo.setTotalRefuel(BigDecimal.valueOf(totalRefuel).setScale(2, RoundingMode.HALF_UP).doubleValue());

		// 20240523 fix: 1. 平均1分钟的加油量低于10升  2. 加油总量少于50升  同时满足以上两个条件的加油阶段需被过滤掉
		filterReufelIntervals(resultRefule, oilStas, oilStaBo, totalRefuelTimes, totalRefuel, stealPointDts);


		//总油耗 = 最后油量 - 起始油量+ 加油量 - 偷油量
		// double oilConsumption = firstOilValue - endOilValue + totalRefuel - totalStealOil;
		// 获取总油耗
		double oilConsumption = oilStatisticsHandler.getOilConsumption(stealOilSection);

		double mileage = oilStaBo.getMileage();
		// 计算平均速度
		if (sportTime > 0) {
			BigDecimal bdSpeed = new BigDecimal(mileage * 3600D / (sportTime / 1000));
			double speedAvg = bdSpeed.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			oilStaBo.setSpeedAvg(speedAvg > 300 ? 0 : speedAvg);
		} else {
			oilStaBo.setSpeedAvg(0D);
		}
		// 计算平均油耗
		if (mileage < 1) {
			oilStaBo.setFuelAvg(0D);
		} else if (mileage > 0 && oilConsumption > 0) {
			LogUtil.info("=======>>> 里程为{},油量为：{}", mileage, oilConsumption);
			BigDecimal bdtFuelAvg = new BigDecimal(oilConsumption * 100 / mileage);
			double fuelAvg = bdtFuelAvg.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
			//上千油耗emmmm......加油区间产生的异常公里数
			oilStaBo.setFuelAvg(fuelAvg < 0 || fuelAvg > 1000 ? 0D : fuelAvg);
		} else {
			oilStaBo.setFuelAvg(0D);
		}

		List<RefuelSta> refuelStas = this.mergeIntervals(oilStaBo.getRefuelIntervals(), resultSteals);
		oilStaBo.setRefuelIntervals(refuelStas);
		oilStaBo.setOilConsumption(Math.round(oilConsumption * 100.0) / 100.0);
		return oilStaBo;
	}

	@Override
	public OilVolumeAnalysisRes getCalibrateTheOilLevel(OilStaReq req, CarDto car) {
		//油耗=第一个点的油量-最后一个点的油量+加油总量
		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
		String imei = car.getImei();
		String startTime = req.getStartTime();
		String endTime = req.getEndTime();
		//查询轨迹
		List<Position> positions = this.getByImeiAndTime(imei, startTime, endTime, mapType);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> trackPositions = historyFilterWebUtil.filterPosition(req.getFilter(), car, positions, req.getInterval(), true);
		// 主油箱
		List<OilVolumeAnalysisVO> oilEfficientPointSta = oilStatisticsHandler.getRefuelingIntervalV3(trackPositions, car,FuelTankTypeEnum.MAIN_FUEL_TANK.getType()).getOilEfficientPointSta();
		// 副油箱
		List<OilVolumeAnalysisVO> oilEfficientPointSta1 = oilStatisticsHandler.getRefuelingIntervalV3(trackPositions, car,FuelTankTypeEnum.DROP_TANKS.getType()).getOilEfficientPointSta();
		// 主副油箱合并，主副油箱油量互补
		List<OilVolumeAnalysis> list = oilStatisticsHandler.mainAndAuxiliaryTanksAreCombined(oilEfficientPointSta, oilEfficientPointSta1);
		// 主副油箱合并后去重
		List<OilVolumeAnalysis> resList = oilStatisticsHandler.getOilVolumeAnalyses(list);
		OilVolumeAnalysisRes res = oilStatisticsHandler.getOilVolumeAnalyses(trackPositions,car);

		res.setCurCollect(resList);

		//        oilVolumeAnalysisService.saveBatch(list);



		Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = list.stream()
				.collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));

		List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
				.getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
		OilVolumeRes mainFuelIntervalRes = oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);

		List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
				.getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
		OilVolumeRes dropTanksIntervalRes = oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);


		return res;
	}

    @Override
    public void updateAuxiliaryFuelTankStatus() {
		Integer count = carService.getActiveImeisCount();
		if (count < UserConstant.MAX_COUNT && count > 0) {
			Map<String, Object> page = QueryPageUtil.getQueryPage(1, count);
			List<String> activeCarIdsByPage = carService.getActiveImeisByPage(page);
			updateStatus(activeCarIdsByPage);
		} else {
			int times = count / UserConstant.MAX_COUNT + 1;
			for (int i = 1; i <= times; i++) {
				Map<String, Object> page = QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT);
				List<String> activeCarIdsByPage = carService.getActiveImeisByPage(page);
				updateStatus(activeCarIdsByPage);
			}
		}
    }

	/**
	 * 插入点位数据
	 * @param positions 点位
	 * @param isBluetooth 是否是蓝牙包
	 */
	private void insertBatchByType(List<Position> positions, boolean isBluetooth) {
		Date utcDate = DateTimeUtil.getUTCDate();
		List<Position> filterPositions = new ArrayList<>();
		for (Position position : positions) {
			// 定位时间和当前时间相差180天的不作入库处理
			long betweenMonth = DateUtil.betweenDay(utcDate, DateTimeUtil.StringToDateTime(position.getPointDt()), false);
			if (StringUtil.isBlank(position.getPointDt()) || betweenMonth > posFilterDay) {
				log.info("imei={},定位时间={},该设备数据和当前时间相差180天以上,不作入库处理", position.getImei(), position.getPointDt());
			} else {
				filterPositions.add(position);
			}
		}
		if (CollUtil.isEmpty(filterPositions)) {
			return;
		}
		Map<String,Object> params = new HashMap<>();
		params.put("list", filterPositions);
		if (isBluetooth) {
			bluetoothPositionTdengineDao.insertBluetoothBatch(params);
		} else {
			positionTdengineDao.insertBatch(params);
		}
	}

	private void updateStatus(List<String> activeCarIdsByPage) {
		List<String> collect = activeCarIdsByPage.stream()
				.map(imei -> RedisConstant.TERMINAL_IMEI_HEAD + imei)
				.collect(Collectors.toList());
		Map<String, String> oilMaps = redisService.hGetKeysPipeline(collect, "oil1");
		Set<String> setImeis = oilMaps.keySet();
		ArrayList<String> list = new ArrayList<>(setImeis);
		redisService.hSetPipeline(list, RedisConstant.AUXILIARY_TANK_SWITCH, PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString());
	}

    /**
	 * 获取运动时间
	 * @param trackPositions
	 * @param sportTime
	 * @return
	 */
	private static long getSportTime(List<Position> trackPositions, long sportTime) {
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		for (int i = 1; i < trackPositions.size(); i++) {
			Position curPosition = trackPositions.get(i);
			try {
				if (curPosition.getSpeed() > 5){
					Position prePosition = trackPositions.get(i-1);
					long curTime = sdf.parse(curPosition.getPointDt()).getTime();
					long preTime = sdf.parse(prePosition.getPointDt()).getTime();
					sportTime += curTime - preTime;
				}
			} catch (ParseException e) {
				throw new RuntimeException(e);
			}
		}
		return sportTime;
	}

	@Override
	public Integer getByImeiAndTimeCount(String imei, String startTime, String endTime, Integer mapType) {
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		Integer count = 0;
		try {
			count = tdenginePositionService.getByImeiAndTimeCount(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		if (Objects.isNull(count)) {
			return 0;
		}
		return count;
	}

	@Override
	public List<Position> getSeqPageByImeiAndTime(Map<String, Object> params) {
		List<Position> result = new ArrayList<>();
		try {
			result = positionTdengineDao.getSeqPageByImeiAndTime(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		return result;
	}

	private List<RemoteTrail> formatTrailData(List<Position> positionList) {
		if (CollectionUtils.isEmpty(positionList)) {
			return null;
		}
		List<RemoteTrail> trailList = new ArrayList<>();
		RemoteTrail trail;
		for (Position position : positionList) {
			trail = new RemoteTrail();

			trail.setTime(DateTimeUtil.DateTimeToString(DateTimeUtil.UTCStringToDateTime(position.getPointDt())));
			trail.setLat(position.getLatc() == null ? position.getLat().toString() : position.getLatc().toString());
			trail.setLon(position.getLonc() == null ? position.getLon().toString() : position.getLonc().toString());
			trail.setSpeed(position.getSpeed() + "km/h");
			trail.setLocation(mapService.getAddress(position.getLonc(), position.getLatc()));
			trailList.add(trail);
		}
		return trailList;
	}

	private List<RemoteZiSonCarVO> calcTotalMileages(List<String> imeis, RemoteZiSonCarDTO ziSonCarDTO) {
		List<RemoteZiSonCarVO> ziSonCarVos = new ArrayList<>();
		List<CarDto> cars = carService.getByImeis(imeis);
		if (org.springframework.util.CollectionUtils.isEmpty(cars)) {
			throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
		}
		for (CarDto car : cars) {
			Long carId = car.getCarId();
			RemoteZiSonCarVO ziSonCarVo = new RemoteZiSonCarVO();
			ziSonCarVo.setImei(car.getImei());
			// 今日里程
			int todayMileages = mileageService.getTodayMileage(carId, ziSonCarDTO.getTimeZoneSecond());
			ziSonCarVo.setTodayMileages(todayMileages);
			// 总里程
			PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
			int totalMileages = positionTotalArchive == null ? todayMileages : (todayMileages + positionTotalArchive.getMileages());
			ziSonCarVo.setTotalMileages(totalMileages);
			ziSonCarVos.add(ziSonCarVo);
		}
		return ziSonCarVos;
	}

	/**
	 * 获取油量总览导出的基础数据
	 *
	 * @param oilOverView
	 * @param user
	 * @return
	 */
	@Override
	public ExportHandleResult getOilOverViewExport(OilOverViewVo oilOverView, String startTime, String endTime, TokenUser user) {

		// 获取表头
		String tableHeader = excelHeaderBuilderService.getOilOverViewHeader(user, startTime, endTime);

		// 获取表格行数
		List<List<String>> tableSheet = new ArrayList<>();


		List<OilStaBo> oilStaBoList = oilOverView.getOilStaBoList();

		// 拼接打印数据
		for (int i = 0; i < oilStaBoList.size(); i++) {
			List<String> tableRow = this.getStrings(oilStaBoList, i, user);
			tableSheet.add(tableRow);
		}
		return new ExportHandleResult(tableHeader, tableSheet);
	}

	/**
	 * 获取表格行数据
	 *
	 * @param oilStaBoList
	 * @param i
	 * @param user
	 * @return
	 */
	@NotNull
	private List<String> getStrings(List<OilStaBo> oilStaBoList, int i, TokenUser user) {
		List<String> tableRow = new ArrayList<>();
		OilStaBo oilStaBo = oilStaBoList.get(i);
		tableRow.add(i + 1 + "");
		tableRow.add(oilStaBo.getMachineName());
		tableRow.add(oilStaBo.getUserName());
		tableRow.add(String.format("%.2f", oilStaBo.getOilConsumption()));
		tableRow.add(MileageUtil.getMileageByPerfence(Double.toString(oilStaBo.getMileage()), user.getMileageUnit()).getMileage2String());
		tableRow.add(MileageUtil.getSpeedByPerfence(Double.toString(oilStaBo.getSpeedAvg()), user.getMileageUnit()).getSpeed2String());

		double fuelAvg = oilStaBo.getFuelAvg();
		// 公英里转换
		if (MileageConstant.PREFENCE_MI.equals(user.getMileageUnit())) {
			fuelAvg = BigDecimal.valueOf(oilStaBo.getFuelAvg()).multiply(BigDecimal.valueOf(1.609344)).doubleValue();
		}

		tableRow.add(String.format("%.2f", fuelAvg));
		tableRow.add(oilStaBo.getRefuelCount().toString());
		tableRow.add(String.format("%.2f", oilStaBo.getTotalRefuel()));
		tableRow.add(oilStaBo.getStealCount().toString());
		tableRow.add(String.format("%.2f", oilStaBo.getTotalSteal()));
		return tableRow;
	}

	/**
	 * 根据车辆获取油量信息
	 * @param reqDto
	 * @param user
	 * @param carDtos
	 * @return
	 */
	@Override
	public OilOverViewVo getOilOverViewVo(OilOverViewDto reqDto, TokenUser user, List<CarDto> carDtos) {
		OilOverViewVo oilOverViewVo = new OilOverViewVo();

		// 空集合直接返回
		if (carDtos.isEmpty()) {
			oilOverViewVo.setTotalMachineCount(0);
			oilOverViewVo.setOilStaBoList(new ArrayList<>());
			oilOverViewVo.setTotalOilConsumption(0.0);
			oilOverViewVo.setTotalMileage(0.0);
			oilOverViewVo.setTotalOilRefuel(0.0);
			oilOverViewVo.setTotalOilSteal(0.0);
			return oilOverViewVo;
		}

		// 创建BigDecimal集合，元素按顺序分别为：总油耗，总里程，总加油量，总偷油量
		AtomicReferenceArray<BigDecimal> totals = new AtomicReferenceArray<>(new BigDecimal[] {
				BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});

		Set<Long> entIds = carDtos.stream().map(CarDto::getEntId).collect(Collectors.toSet());
		Map<Long, String> deptNameMap = userService.getEntNameMap(entIds);
		// 按车辆获取油量信息
		List<OilStaBo> oilStaBoList = carDtos.parallelStream()
				.filter(car -> StringUtil.isNotBlank(car.getActiveTime()))
				.map(car -> processCar(reqDto, user, car, totals, deptNameMap))
				.collect(Collectors.toList());

		oilOverViewVo.setTotalMachineCount(oilStaBoList.size());

		// 根据页码和数量拆分list
		if (reqDto.getPageSize() != null && reqDto.getPageIndex() != null) {
			int endIndex = Integer.min(reqDto.getPageIndex() * reqDto.getPageSize(), oilStaBoList.size());
			oilStaBoList = oilStaBoList.subList((reqDto.getPageIndex() - 1) * reqDto.getPageSize(), endIndex);
		}

		oilOverViewVo.setOilStaBoList(oilStaBoList);
		oilOverViewVo.setTotalOilConsumption(totals.get(0).doubleValue());
		oilOverViewVo.setTotalMileage(totals.get(1).doubleValue());
		oilOverViewVo.setTotalOilRefuel(totals.get(2).doubleValue());
		oilOverViewVo.setTotalOilSteal(totals.get(3).doubleValue());
		return oilOverViewVo;
	}

	@NotNull
	private OilStaBo processCar(OilOverViewDto reqDto, TokenUser user, CarDto car, AtomicReferenceArray<BigDecimal> list, Map<Long, String> deptNameMap) {
//		String entName = getEntName(car.getEntId());
		String entName = deptNameMap.get(car.getEntId());
		OilStaReq req = BeanUtil.copyProperties(reqDto, OilStaReq.class);
		req.setCarId(car.getCarId());
		req.setFilterRepeat(false);
		req.setTimeZoneSecond(user.getTimeZone());
		OilStaBo staOil;
		try {
			if (MachineTypeID.oilStatisticMachineType.contains(car.getMachineType())) {
				staOil = this.getStaOilStatistics(req, user, car);
			} else {
				staOil = this.getStaOil(req, user, car);
			}
			staOil.setUserName(entName);
		} catch (Exception e) {
			OilStaBo oilStaBo = new OilStaBo(car.getCarId(), car.getImei());
			oilStaBo.setUserName(entName);
			oilStaBo.setMachineName(car.getMachineName());
			oilStaBo.setOilStas(new ArrayList<>());
			return oilStaBo;
		}
		list.updateAndGet(0, v -> v.add(BigDecimal.valueOf(staOil.getOilConsumption())));
		list.updateAndGet(1, v -> v.add(BigDecimal.valueOf(staOil.getMileageMeter())));
		list.updateAndGet(2, v -> v.add(BigDecimal.valueOf(staOil.getTotalRefuel())));
		list.updateAndGet(3, v -> v.add(BigDecimal.valueOf(staOil.getTotalSteal())));

		// 补充参数
		staOil.setMachineName(car.getMachineName());
		staOil.setOilStas(new ArrayList<>());
		return staOil;
	}


	@Override
	public void getStopDetailExport(String token, Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType, TokenUser userDtoToken){
		ExportResult exportResult = getStopDetailExportFeign(carId, startTime, endTime, acc, stopInterval, mapType, userDtoToken);
		if (CollectionUtils.isNotEmpty(exportResult.getResult()) && exportResult.getResult().size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response, exportResult.getTableHeaders(), DateTimeUtil.getNowTimeyyyyMMdd(), exportResult.getResult());
	}

	@Override
	public ExportResult getStopDetailExportFeign(Long carId, String startTime, String endTime, Boolean acc, Integer stopInterval, Integer mapType, TokenUser userDtoToken) {
		//校验
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		/** 判断是否单车用户 */
		if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
			carId = userDtoToken.getUserId();
		} else {
			Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		}

		//权限判断
		//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);

		PagableVO<StopDetail> pagableVO = this.getStopDetail(carId, startTime, endTime, acc, 1000, -1, stopInterval, mapType);
		if (CollUtil.isEmpty(pagableVO.getData())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		List<StopDetail> stopDetails = pagableVO.getData();
		//获取车牌号作为表头
		CarDto car = carService.getByCarId(carId);
		String tableHeaders = excelHeaderBuilderService.getStopDetailTableHeaders(userDtoToken, car, startTime, endTime, stopDetails);
		/*导出标题,国际化*/
		boolean isLocal = false;
		List<List<String>> result = new ArrayList<>();
		String lang = userDtoToken.getLang();
		if (lang.toUpperCase().contains("CN")) {
			isLocal = true;
		}
		List<String> items;
		SimpleDateFormat format = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		int xh = 1;
		for (StopDetail stopDetail : stopDetails) {
			items = new ArrayList<>();
			items.add(String.valueOf(xh++));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getStartTime(), userDtoToken.getTimeZone()));
			items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getEndTime(), userDtoToken.getTimeZone()));
			items.add(languageTransService.getDateTimeString(stopDetail.getStopTime(), lang));
			//地理位置
			String location = getLocalPositionUrl(stopDetail.getLat(), stopDetail.getLon());
			if (!isLocal) {
				location = getForeignPositionUrl(stopDetail.getLat(), stopDetail.getLon());
			}
			items.add(location);
			result.add(items);
		}
        return new ExportResult(result, tableHeaders);
	}

	/**
	 * 统一获取温度统计数据， 用于导出
	 *
	 * @author: saiuna
	 * @Date: 2020/9/22  11:23
	 */
	@Override
	public List<List<String>> getTempExportData(String token, Long carId, String startTime, String endTime, Integer mapType,
												Long interval) {
//        UserDto userDtoToken = getUser();
		TokenUser userDtoToken = UserContextHolder.getCurrentUser().get();
		//校验
		Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
		Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
		Integer timeZoneSecond = userDtoToken.getTimeZone();
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
		//权限判断
		CarDto car = carService.getByCarId(carId);
		if (car == null || car.getCarId() == null) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
		List<Position> statisDataList = this.queryTemperature(car.getImei(), startTime, endTime, mapType);
		//时间间隔为秒
		if (interval != null && interval > 0) {
			statisDataList = timeIntervalFilterFast(statisDataList, interval);
		}
		//校验经纬度
		for (Position pos : statisDataList) {
			if (pos.getLat() != null && pos.getLon() != null) {
				Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
				pos.setLatc(coor.getLatc());
				pos.setLonc(coor.getLonc());
			}
		}
		ExDataDTO startView = ExDataUtil.autoParseExData(statisDataList.get(0));
		ExDataDTO endView = ExDataUtil.autoParseExData(statisDataList.get(statisDataList.size() - 1));
		int count = Math.max(startView.getTempCount(), endView.getTempCount());
		List<List<String>> result = new ArrayList<>(statisDataList.size() + 1);
		String lang = userDtoToken.getLang().toUpperCase();
		//是否国内
		boolean isLocal = true;
		if (lang.contains("CN")) {
			String[] titles = {"序号", "时间"};
			List<String> temp = Arrays.asList(titles);
			List<String> list = new ArrayList<>(temp);
			if (count > 0) {
				for (int i = 0; i < count; i++) {
					list.add("温度" + i);
				}
			}
			list.add("位置");
			result.add(list);
		} else if (lang.contains("HK") || lang.contains("TW")) {
			isLocal = false;
			String[] titles = {"序號", "時間"};
			List<String> temp = Arrays.asList(titles);
			List<String> list = new ArrayList<>(temp);
			if (count > 0) {
				for (int i = 0; i < count; i++) {
					list.add("溫度" + i);
				}
			}
			list.add("位置");
			result.add(list);
		} else {
			isLocal = false;
			String[] titles = {"Number", "Time"};
			List<String> temp = Arrays.asList(titles);
			List<String> list = new ArrayList<>(temp);
			if (count > 0) {
				for (int i = 0; i < count; i++) {
					list.add("Temperature" + i);
				}
			}
			list.add("location");
			result.add(list);
		}
		SimpleDateFormat format = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		int j = 1;
		for (int i = 0; i < statisDataList.size(); i++) {
			ExDataDTO tempView = ExDataUtil.autoParseExData(statisDataList.get(i));
			tempView = tempView == null ? new ExDataDTO() : tempView;
			Position position = statisDataList.get(i);
			//时区转换
			String time = DateTimeUtil.convertUtc0ToLocalTime(format, position.getPointDt(), timeZoneSecond);
			//地理位置
			String location = getLocalPositionUrl(position.getLatc(), position.getLonc());
			if (!isLocal) {
				location = getForeignPositionUrl(position.getLatc(), position.getLonc());
			}

			if (count == 1) {
				String[] paramArray = {j + "", time, tempView.getTemperature0() + "°", location};
				result.add(Arrays.asList(paramArray));
			} else {
				String[] paramArray = {j + "", time};

				List<String> tList = Arrays.asList(paramArray);
				List<String> tempList = new ArrayList<>(tList);
				for (int k = 0; k < count; k++) {
					//目前至多为4温
					if (k == 4) {
						break;
					}
					Integer temp1 = RefectUtils.dynamicGet(tempView, "temperature" + k);
					String str = temp1 == null ? "--" : temp1 + "°";
					tempList.add(str);
				}
				tempList.add(location);
				result.add(tempList);
			}
			j++;
		}
		return result;
	}

	@Override
	public List<HistoricalTrackSegmentDTO> getHistoricalTrackSegmentDTOList(Long carId, String times, TokenUser userDtoToken) {
		if(CharSequenceUtil.isEmpty(times)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		String[] timeArr = times.split(",");
		// 暂只支持连续查询两个月的数据
		if(timeArr.length > 2){
			throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
		}
		CarDto car = carService.getByCarId(carId);
		Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
		for (String time : timeArr) {
			if(!DateTimeUtil.isValidDate(time, "yyyy-MM")){
				throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
			}
		}
		List<HistoricalTrackSegmentDTO> result = new ArrayList<>();
		Integer timeZoneSecond = userDtoToken.getTimeZone();
		String startTime;
		String endTime;
		List<String> imeis = Collections.singletonList(car.getImei());
		for (String time : timeArr) {
			startTime = time + "-01 00:00:00";
			endTime = com.swd.ljdw.location.util.DateTimeUtil.getLastDayOfMonth(time);
			endTime = endTime + " 23:59:59";
			List<PositionArchive> positionArchiveList = positionArchiveService.getByImeis(startTime, endTime, imeis);
			Map<String, List<PositionArchive>> dailyGroups = positionArchiveList.stream()
					.collect(Collectors.groupingBy(
							position -> {
								LocalDateTime dateTime = LocalDateTime.parse(position.getCreateTime(),
										DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
								return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
							}
					));
			dailyGroups.forEach((day, positions) -> {
				HistoricalTrackSegmentDTO dto = new HistoricalTrackSegmentDTO();
				dto.setDayTime(day);
				double totalMileage = positions.stream()
						.mapToDouble(PositionArchive::getMileages)
						.sum();
				dto.setDayMileage((int) Math.round(totalMileage));
				result.add(dto);
			});
			// 当天数据还未归档，需单独查询
			String localNowTime = DateTimeUtil.getLocalNowTime(timeZoneSecond);
			boolean exists = result.stream()
					.anyMatch(dto -> localNowTime.substring(0, 7).equals(dto.getDayTime()));
			if( time.equals(localNowTime.substring(0, 7)) && !exists){
				Integer todayMileage = mileageService.getTodayMileage(carId, timeZoneSecond);
				if(todayMileage > 0){
					result.add(HistoricalTrackSegmentDTO.builder().dayTime(localNowTime.substring(0, 10))
							.dayMileage(todayMileage).build());
				}
			}
		}
		return result;
	}

	public List<HistoricalTrackSegmentDTO> getHistoricalTrackSegmentDTOListV2(Long carId, String times, TokenUser userDtoToken) {
		if(CharSequenceUtil.isEmpty(times)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		String[] timeArr = times.split(",");
		// 暂只支持连续查询两个月的数据
		if(timeArr.length > 2){
			throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
		}
		CarDto car = carService.getByCarId(carId);
		Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
		for (String time : timeArr) {
			if(!DateTimeUtil.isValidDate(time, "yyyy-MM")){
				throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
			}
		}
		List<HistoricalTrackSegmentDTO> result = new ArrayList<>();
		HashMap<String, Integer> resMap = new HashMap<>();
		Integer timeZoneSecond = userDtoToken.getTimeZone();
		String startTime;
		String endTime;
		String imei = car.getImei();
		if(Objects.isNull(timeZoneSecond)){
			timeZoneSecond = 8 * 3600;
		}

		for (String time : timeArr) {
			startTime = time + "-01 00:00:00";
			endTime = com.swd.ljdw.location.util.DateTimeUtil.getLastDayOfMonth(time);
			endTime = endTime + " 23:59:59";



			// 转utc时间
			startTime = DateTimeUtil.getUTCTimeByTimeZone(timeZoneSecond, startTime);
			endTime = DateTimeUtil.getUTCTimeByTimeZone(timeZoneSecond, endTime);


			List<MileageDayStaFullInfoDto> singleCarDataOverview = mileageService.getSingleCarDataOverviewByDay(imei, startTime, endTime, null, timeZoneSecond,false);
			singleCarDataOverview.forEach(mileageDayStaFullInfoDto -> {
				String dayTime = mileageDayStaFullInfoDto.getDay();
				Integer newMileage = (int) Math.round(mileageDayStaFullInfoDto.getMileage());
				// 按天进行归档数据统计
				if (resMap.containsKey(dayTime)) {
					Integer oldMileage = resMap.get(dayTime);
					Integer totalMileage = oldMileage + newMileage;
					resMap.put(dayTime, totalMileage);
				} else {
					resMap.put(dayTime, newMileage);
				}
//				String day = mileageDayStaFullInfoDto.getDay();
//				HistoricalTrackSegmentDTO dto = new HistoricalTrackSegmentDTO();
//				dto.setDayTime(day);
//				double totalMileage = mileageDayStaFullInfoDto.getMileage();
//				dto.setDayMileage((int) Math.round(totalMileage));
//				result.add(dto);
			});
			result = resMap.entrySet().stream()
					.map(entry -> HistoricalTrackSegmentDTO.builder()
							.dayTime(entry.getKey())
							.dayMileage(entry.getValue())
							.build())
					.collect(Collectors.toList());

		}
		return result;
	}

	public static String getLocalPositionUrl(Double lat, Double lon) {
		if (lat == null || lon == null) {
			return "";
		}
		return PlatformConstant.interiorURL + PlatformConstant.latStr + lat + "&" + PlatformConstant.lngStr + lon;
	}

	public static String getForeignPositionUrl(Double lat, Double lon) {
		if (lat == null || lon == null) {
			return "";
		}
		return PlatformConstant.foreignURL + lat + "," + lon;
	}

	/**
	 * 提取exdata里的mac
	 * @param positions
	 */
	private void setMac(List<BluetoothPosition> positions) {
		if (CollectionUtils.isEmpty(positions)) {
			return;
		}
		positions.forEach(position -> {
			Map<String, String> exDataMap = position.getExDataMap();
			position.setMac(exDataMap.get("mac").replaceAll(":", ""));
		});
	}

	private List<Position> timeIntervalFilterFast(List<Position> positions, Long interval) {
		if (positions == null || positions.isEmpty() || interval == null || interval.equals(0L)) {
			return positions;
		}
		//查询数据开始结束时间
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		long startTimeQuery = 0;
		long endTimeQuery = 0;
		try {
			startTimeQuery = sdf.parse((positions.get(0).getPointDt())).getTime() / 1000;
			endTimeQuery = sdf.parse(positions.get(positions.size() - 1).getPointDt()).getTime() / 1000;

			long initialCapacity = (endTimeQuery - startTimeQuery) / interval + 2;
			List<Long> timeSpans = new ArrayList<>((int) initialCapacity);
			for (long i = startTimeQuery; i < endTimeQuery; i = i + interval) {
				timeSpans.add(i);
			}
			//按时间间隔进行数据的过滤
			List<Position> filterPositions = new ArrayList<>((int) initialCapacity);
			int i = 0;
			int dataIndex = 0;
			for (; i < timeSpans.size() - 1; i++) {
				long spanStart = timeSpans.get(i);
				long spanEnd = timeSpans.get(i + 1);
				for (int j = dataIndex; j < positions.size(); j++) {
					long dataTime = sdf.parse(positions.get(j).getPointDt()).getTime() / 1000;
					if (dataTime >= spanStart && dataTime < spanEnd) {
						filterPositions.add(positions.get(j));
						dataIndex = j + 1;
						break;
					}
					if (dataTime >= spanEnd) {
						// 无需校验接下来的数据时间
						dataIndex = j;
						break;
					}
				}
			}
			return filterPositions;
		} catch (ParseException e) {
			e.printStackTrace();
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
	}

	private Position recursionFindPreviousRunPoint(List<Position> findPositions) {
		Position previousPoint = null;
		for (int i = 0; i < findPositions.size() - 1; i++) {
			previousPoint = findPositions.get(i);
			boolean isStop = HistoryFilterUtil.checkIsStop(previousPoint);
			if (!isStop) {
				break;
			}
		}
		return previousPoint;
	}

	/**
	 * 获取历史回放数据
	 *
	 * @param result 回放数据结果
	 * @Return 表头
	 */
	public String queryFleetHistoryData(List<String[]> result, FleetTrackSharingReq historyTraceReq, TokenUser userToken, String speedUnit) {
		String startTime = historyTraceReq.getStartTime();
		String endTime = historyTraceReq.getEndTime();
		Integer timeZoneSecond = userToken.getTimeZone();
		CarDto car = carService.getByCarId(historyTraceReq.getCarId());
		String imei = car.getImei();
		//按时间升序排列
		List<Position> positions = getByImeiAndTime(imei, startTime, endTime, MapConstant.MAP_BAIDU);
		positions = HistoryFilterUtil.filterPositionByPointType(positions, historyTraceReq.getPointType());
		List<Position> trackPositions = historyFilterWebUtil.filterPosition(true, car, positions, historyTraceReq.getInterval(), false);
		if (CollectionUtils.isEmpty(trackPositions)) {
			return excelHeaderBuilderService.getFleetQueryHistoryTableHeaders(userToken, car, timeZoneSecond, startTime, endTime, 0, speedUnit);
		}
		Position position = trackPositions.get(trackPositions.size() - 1);
		Integer mileage = position.getMileage();

		if (CollectionUtils.isEmpty(trackPositions)) {
			String[] arr = new String[8];
			for (int i = 0; i < arr.length; i++) {
				arr[i] = "--";
			}
			result.add(arr);
		}
		BigDecimal allMileage = new BigDecimal("0.00");
		for (int i = 0; i < trackPositions.size(); i++) {
			int size = i + 1;
			Position pos = trackPositions.get(i);
			String[] arr = new String[8];
			arr[0] = String.valueOf(size);
			arr[1] = String.valueOf(DateTimeUtil.convertUtc0ToLocalTime(pos.getPointDt(), timeZoneSecond, userToken.getTimeScale()));
			arr[2] = String.valueOf(pos.getLonc());
			arr[3] = String.valueOf(pos.getLatc());
			arr[4] = DirectionUtil.getDirection(pos.getDir(), userToken.getLang());
			BigDecimal speed = BigDecimal.valueOf(pos.getSpeed());
			if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
				// 速度如果是mph则km/h 换算成mph
				SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
				speed = speedConvertDTO.getSpeed();
			}
			arr[5] = speed + speedUnit;
			arr[6] = getPointTypeStr(pos.getPointType());
			if (!Objects.isNull(pos.getSignalMile())){
				allMileage = allMileage.add(new BigDecimal(pos.getSignalMile()).divide(BigDecimal.valueOf(1000)));
			}
			if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
				// 速度如果是mph则km/h 换算成mph
				MileageConvertDTO mileageConvertDTO = mileageConvertService.km2Mi(allMileage);
				allMileage = mileageConvertDTO.getMileage();
			}
			arr[7] = allMileage + mileageConvertService.getMileagePerfence(userToken.getMileageUnit());
			result.add(arr);
		}
		//导出标题,国际化
		return excelHeaderBuilderService.getFleetQueryHistoryTableHeaders(userToken, car, timeZoneSecond, startTime, endTime, mileage, speedUnit);
	}

	@Override
	public RemoteMileageAnalysisResp getTodayFleetMileageAnalysis(CarDto carDto, Integer timeZoneSecond) {
		return getFleetMileageAnalysis(carDto, timeZoneSecond, DateTimeUtil.getLocalZeroTime(timeZoneSecond), DateTimeUtil.getUTCNowTime());
	}

	private static String getPointTypeStr(Integer pointType) {
		String pointTypeDesc = "";
		if (PointTypeConstant.POINT_TYPE_GPS.equals(pointType)) {
			pointTypeDesc = "GPS";
		}
		if (PointTypeConstant.POINT_TYPE_EBIDOU.equals(pointType)) {
			pointTypeDesc = "北斗";
		}
		if (PointTypeConstant.POINT_TYPE_CELL.equals(pointType)) {
			pointTypeDesc = "基站";
		}
		if (PointTypeConstant.POINT_TYPE_WIFI.equals(pointType)) {
			pointTypeDesc = "WIFI";
		}
		return pointTypeDesc;
	}

	public RemoteMileageAnalysisResp getFleetMileageAnalysis(CarDto car, Integer timeZoneSecond, String startTime, String endTime) {
		List<Position> positionDB = this.getByImeiAndTime(car.getImei(), startTime, endTime, null);
		positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<Position> trackPositions = historyFilterWebUtil.filterPosition(Boolean.TRUE, car, positionDB, 180L, true);
//		List<MileageDaySta> mileageDayStaList = DistanceStaUtil.getMileageDaySta(trackPositions, mileageDto);
		// 获取今日里程
		List<MileageDaySta> mileageAndStopCountList = DistanceStaUtil.mileageAndStopCountDaySta(trackPositions, timeZoneSecond);
		Integer todayMileages = 0;
		if (!CollectionUtils.isEmpty(mileageAndStopCountList) && mileageAndStopCountList.get(0).getMileage() != null) {
			MileageDaySta mileageDaySta = mileageAndStopCountList.get(0);
			todayMileages = mileageDaySta.getMileage();
		}
		List<Long> runDurationList = new LinkedList<>();
		Integer startRunPointIndex = null;
		Integer endRunPointIndex = null;
		Position startRunPoint = null;
		for (int i = 0; i < trackPositions.size(); i++) {
			// 静止点判断
			if (HistoryFilterWebUtil.checkIsStop(trackPositions.get(i))) {
				// 如果没有开始运动点，则跳过此静止点判断
				if (Objects.isNull(startRunPoint)) {
					continue;
				}
				// 如果静止的上一个点时运动点，则该点时运动结束点，运动结束点
				endRunPointIndex = i - 1;
				Position endRunPoint = trackPositions.get(endRunPointIndex);
				if (HistoryFilterWebUtil.checkIsStop(endRunPoint)) {
					// 计算此段运动行驶时长
					String startRunPointDt = startRunPoint.getPointDt();
					String endRunPointDt = endRunPoint.getPointDt();
					DateTime startRunPointDtTime = DateUtil.parse(startRunPointDt);
					DateTime endRunPointDtTime = DateUtil.parse(endRunPointDt);
					// 当前行驶持续时长
					Long runDuration = DateUtil.between(startRunPointDtTime, endRunPointDtTime, DateUnit.SECOND);
					runDurationList.add(runDuration);
					startRunPoint = null;
					startRunPointIndex = null;
				}
			} else {
				if (Objects.isNull(startRunPoint)) {
					startRunPoint = trackPositions.get(i);
					startRunPointIndex = i;
				}
				// 最后一个点是运动点，
				if (i == trackPositions.size() - 1) {
					endRunPointIndex = i;
					Position endRunPoint = trackPositions.get(endRunPointIndex);
					// 计算此段运动行驶时长
					String startRunPointDt = startRunPoint.getPointDt();
					String endRunPointDt = endRunPoint.getPointDt();
					DateTime startRunPointDtTime = DateUtil.parse(startRunPointDt);
					DateTime endRunPointDtTime = DateUtil.parse(endRunPointDt);
					// 当前行驶持续时长
					Long runDuration = DateUtil.between(startRunPointDtTime, endRunPointDtTime, DateUnit.SECOND);
					runDurationList.add(runDuration);
					startRunPoint = null;
				}
			}
		}
		// 当前行程里程,从最后停留点开始统计的当前行程的里程
		Integer currentMileages = 0;
		if (!Objects.isNull(startRunPointIndex) && Objects.isNull(endRunPointIndex)) {
			int size = endRunPointIndex - startRunPointIndex + 2;
			for (int j = startRunPointIndex.intValue(); j < size; j++) {
				currentMileages += trackPositions.get(j).getSignalMile();
			}
		}

		// 当前启动持续时间(秒）
		Long currentDuration = 0L;
		// 总持续时间（秒）
		Long allDuration = 0L;
		RemoteMileageAnalysisResp mileageAnalysisVO = new RemoteMileageAnalysisResp();
		mileageAnalysisVO.setCurrentMileages(currentMileages);
		if (!CollectionUtils.isEmpty(runDurationList)) {
			// 当前启动持续时间(秒）
			currentDuration = runDurationList.get(runDurationList.size() - 1);
			// 总持续时间（秒）
			allDuration = runDurationList.stream()
					.mapToLong(Long::longValue)
					.sum();
		}
		mileageAnalysisVO.setAllDuration(allDuration);
		mileageAnalysisVO.setCurrentDuration(currentDuration);
		mileageAnalysisVO.setCarId(car.getCarId());
		mileageAnalysisVO.setTodayMileages(todayMileages);
		return mileageAnalysisVO;
	}

	@Override
	public Position getLoadLastPositionByImei(String imei) {
		Position loadLastPositionByImei = null;
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		try {
			loadLastPositionByImei = positionTdengineDao.getLoadLastPositionByImei(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		return loadLastPositionByImei;
	}

	@Override
	public List<Position> getLoadListByImeiAndTime(String imei, String startTime, String endTime,Integer mapType,Integer offset, Integer pageSize) {
		List<Position> positions = Collections.emptyList();
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("offset", offset);
		params.put("pageSize", pageSize);
		try {
			positions = positionTdengineDao.getLoadListByImeiAndTime(params);
		} catch (Exception e) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), e.getMessage());
		}
		if (positions.size() > 0 && mapType != null) {
			//轨迹校准
			calibrateService.calPosition(positions, mapType);
		}
		return positions;
	}

	@Override
	public List<Position> getBluetoothLoadList(String imei, String mac, String startTime, String endTime, Integer mapType, Integer offset, Integer pageSize) {
		Map<String, Object> params = new HashMap<>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("offset", offset);
		params.put("pageSize", pageSize);
		params.put("mac", mac);
		try {
			List<Position> positions = bluetoothPositionTdengineDao.getLoadListByImeiAndTime(params);
			if (positions.size() > 0 && mapType != null) {
				//轨迹校准
				calibrateService.calPosition(positions, mapType);
			}
			return positions;
		} catch (Exception e) {
			log.error("查询tdengine异常，params: [{}]", params, e);
		}
		return Collections.emptyList();
	}


	@Override
	public List<Position> getByImeisAndTime(List<String> imeis, String startTime, String endTime) {
		if (CollectionUtils.isEmpty(imeis)){
			return Collections.emptyList();
		}
		Map<String,Object> params = new HashMap<>();
		params.put("imeis", getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		List<Position> positionsDB = Lists.newArrayList();
		try {
			List<Position> positionsDBTemp = positionTdengineDao.getByImeisAndTime(params);
			if (org.apache.commons.collections.CollectionUtils.isNotEmpty(positionsDBTemp)){
				positionsDB.addAll(positionsDBTemp);
			}
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", JSON.toJSONString(params), ex);
		}
		return positionsDB;
	}
	@Override
	public Position getOldTimePosition(String imei){
		try {
			return positionTdengineDao.getOldTimePosition(imei);
		} catch (Exception ex) {
			log.warn("TDengine查询异常：参数：{},{}", imei, ex);
		}
		return null;
	}

}