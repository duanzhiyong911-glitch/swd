package com.swd.ljdw.location.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.general.ExportHandleResult;
import com.swd.ljdw.api.pojo.general.ExportResult;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarDTO;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarVO;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.business.StopDetailResDto;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemoteMileageAnalysisResp;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.VoltageAnalysisReqDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.entity.dto.business.BussinessDaySta;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsDto;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;
import com.swd.ljdw.location.entity.dto.business.DrivingAnalysisDto;
import com.swd.ljdw.location.entity.dto.business.OilOverViewDto;
import com.swd.ljdw.location.entity.dto.business.OilOverViewVo;
import com.swd.ljdw.location.entity.dto.business.OilStaBo;
import com.swd.ljdw.location.entity.dto.business.OilStaReq;
import com.swd.ljdw.location.entity.dto.business.OverSpeedStaV2VO;
import com.swd.ljdw.location.entity.dto.business.SingleCarAlarmStaDto;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;
import com.swd.ljdw.location.entity.dto.mileage.DistanceStaStatisticsVo;
import com.swd.ljdw.location.entity.dto.position.HistoricalTrackSegmentDTO;
import com.swd.ljdw.location.entity.dto.position.HistoryTraceReq;
import com.swd.ljdw.location.entity.dto.position.PositionTempVO;
import com.swd.ljdw.location.entity.dto.position.PositionView;
import com.swd.ljdw.location.entity.dto.third.CarReq;
import com.swd.ljdw.location.entity.dto.third.ExcelBaseDto;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.dto.third.PagableVO;
import com.swd.ljdw.location.entity.fleet.FleetTrackSharingReq;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 位置轨迹service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PositionService {


	/**
	 * 轨迹查询
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<Position> getByImeiAndTime(String imei,String startTime,String endTime,Integer mapType);

	/**
	 * 批量查询设备点位
	 * @param imeis
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<Position> getByImeisAndTime(List<String> imeis, String startTime, String endTime);

	/**
	 * 温度统计轨迹查询
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<Position> queryTemperature(String imei,String startTime,String endTime,Integer mapType);

	List<Position> queryTemperature(PositionHistoryReqDto reqDto, TokenUser userDtoToken);
	/**
	 * 限制最大条数，在导出时使用
	 *
	 */
//	List<Position> getTopByImeiAndTime(String imei,String startTime,String endTime,Integer mapType);

	/**
	 * 获取超速详情
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<Position> getOverSpeedDetail(String imei,String startTime,String endTime,Integer rowCount, Integer pageNO);

	List<MileageDaySta> overSpeedCountStaByDay(String imei, String startTime, String endTime, Integer timeZoneSecond);
	

	List<MileageDaySta> overSpeedStaByDayAndTimeZone(List<String> imeis,String startTime,String endTime,Integer timeZoneSecond);

	/**
	 * 获取停车详情
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<StopDetail> getStopDetail(String imei, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopTime);

	/**
	 * 获取超速详情
	 * @param carId
	 * @param startTime
	 * @param endTime
	 * @param pageSize
	 * @param pageIndex
	 * @return
	 */
	List<Position> getOverSpeedDetail(Long carId,String startTime,String endTime,Integer pageSize, Integer pageIndex);
	
	/**
	 * 获取超速详情总数
	 * @param carId
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	Integer getOverSpeedDetailCount(Long carId,String startTime,String endTime);
	
	/**
     * 里程按天分组统计
     *
     * @param carId
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @return
     */
	List<MileageDaySta> mileageStaByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

	/**
	 * 超速根据imei分组统计
	 * @param imeis
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<GroupByCarSta> getOverSpeedGroupByImei(List<String> imeis, String startTime, String endTime);

	Integer getOverSpeedCountByImei(List<String> imeis,String startTime,String endTime);

	List<GroupByCarSta> getMileageImeiSta(List<String> imeis, String startTime, String endTime);
	/**
	 * 统计总览
	 * @param cars
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<StatusStaOverview> getStaOverview(List<CarDto> cars, String startTime, String endTime);
	
	void deleteByImei(String imei);


	List<PositionView> getHistoryPosition(String imei, String startTime, String endTime, Integer mapType, Boolean filter, CarDto car);

	List<Position> queryHistory(TrackParamDto trackParamDto,CarDto car);

	List<PositionView> queryOilByImei(String imei, String startTime, String endTime);

	List<PositionView> queryTempByImei(String imei, String startTime, String endTime);

	List<PositionTempVO> queryTempByImeiFour(String imei, String startTime, String endTime);

	void statisticDriveSapn(Long carId, List<CarMileageStaMore> staMoreList, Long intervalTime);

	/**
	 * feign调用-驾驶统计
	 * @param carId 车辆id
	 * @param timeSpans 时间段
	 * @param intervalTime 驾驶时长
	 * @return CarMileageStaMore
	 */
	List<CarMileageStaMore> statisticDriveSpanFeign(Long carId, String timeSpans, Long intervalTime);

	/**
	 * 获取最后一个有轨迹的点
	 * @param imei
	 * @return
	 */
	Position getLastHourPositionByImei(String imei);

	/**
	 * 获取某一个时间
	 * @param imei     imei号
	 * @param endTime  时间
	 * @param pageSize 页数大小
	 * @return Position
	 */
	List<Position> getCertainTimePosition(String imei ,String endTime, Integer pageSize);
	/**
	 * 运行概览-5秒超时
	 * @author: saiuna
	 * @Date: 2021/1/7  18:14
	 */
	List<StatusStaOverview> getStaOverviewData(List<CarDto> cars, String startTime, String endTime, Long diffDays);

	List<StatusStaOverview> getStaOverviewDataV2(TokenUser tokenUser,List<CarDto> cars, String startTime, String endTime, Long diffDays);

	List<Position> getByMapWithTimeOut5Batch(Map<String, Object> params);

	/**
	 *  用户查询归档数据 + 实时数据
	 * @author: saiuna
	 * @Date: 2021/1/28  15:05
	 */
	List<StatusStaOverview> getArchiveOverviewData(List<CarDto> cars, String startTime, String endTime);


	SingleCarAlarmStaDto getMileageOverViewByCarId(CarReq req);

	/**
	 * 获取日-概览统计统计
	 * @author saiuna
	 * @Date: 2021/3/2  10:00
	 * @return
	 */
	List<MileageDaySta> getStaOverViewByDay(List<CarDto> subCars, String startTime, String endTime, Long diffDays, Integer timeZoneSecond, Long days);

	
	/**
	 * 油量统计
	 * @author saiuna
	 * @Date: 2021/3/15  16:36
	 */
	OilStaBo getStaOil(OilStaReq req, TokenUser userDto);
	
	OilStaBo getStaOil(OilStaReq req, TokenUser userDto, CarDto car);
	
	/**
	 * 油量统计导出
	 */
	void getStaOilExport(TokenUser userDto, OilStaReq req, HttpServletResponse response);

    /**
     * 获取业务数据-大客户要的--
     */
	List<BussinessDaySta> getBussinessSta(UserDto userDto, Long userId, CarDto subCars, String startTime, String endTime, Integer timeZoneSecond, Integer mapType);

	/**
	 * 多线程批量获取详细地址
	 * @author saiuna
	 * @Date: 2021/9/13  16:32
	 */
	Map<String, String> getAddress(List<Position> positions, String lang, Boolean customUser);

	/**
	 * 回放轨迹导出
	 */
	void queryHistoryExport(HistoryTraceReq historyTraceReq, TokenUser userDtoToken, HttpServletResponse response);

	/**
	 * 导出是否需要导出地址
	 */
	Boolean exportNeedAddress(TokenUser userDtoToken);

	String queryHistoryData(List<String[]> result, HistoryTraceReq historyTraceReq, TokenUser userDtoToken);

	PagableVO<StopDetail> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType);

	/**
	 * feign调用-停留详单
	 * @param carId      车辆id
	 * @param startTime  开始时间
	 * @param endTime  结束时间
	 * @param acc acc状态
	 * @param rowCount 页数大小
	 * @param pageNO 页数
	 * @param stopInterval 停留时长
	 * @param mapType 地图类型
	 * @return StopDetailResDto
	 */
	StopDetailResDto getStopDetailFeign(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType);

    List<String> existsByTime(Long carId, String times, TokenUser userDtoToken);

	PageVO<DistanceStaResDto> distanceSta(DistanceStaReqDto distanceStaReqDto, Integer diffDay);

	Page<DistanceStaResV2Dto> distanceStaV2(DistanceStaReqV2Dto distanceStaReqV2DtoDto, Integer diffDay);


	/**
	 * feign调用-行程统计数量
	 * @param distanceStaReqDto 行程统计dto
	 * @return Integer
	 */
	Integer distanceStaCountFeign(DistanceStaReqDto distanceStaReqDto);

	/**
	 * feign调用-行程统计
	 * @param distanceStaReqDto 行程统计dto
	 * @return DistanceStaResDto
	 */
	List<DistanceStaResDto> distanceStaFeign(DistanceStaReqDto distanceStaReqDto);

	/**
	 * 行程统计导出
	 */
	void distanceStaExport(TokenUser userDto, Long carId, String startTime, String endTime, Long intervalTime, Integer mileage, Integer driveTime, HttpServletResponse response);

	/**
	 * 行程统计导出
	 */
	void distanceStaExportV2(TokenUser userDto, DistanceStaReqV2Dto distanceStaReqV2Dto, HttpServletResponse response);

	/**
	 * 里程统计概览
	 */
	MileageData mileageStaData(Long carId, String startTime, String endTime, TokenUser userDto);

	/**
	 * 超速统计详单
	 */
	OverSpeedStaResDto getOverSpeed(Long carId, String startTime, String endTime, Integer pageSize, Integer pageIndex, Integer mapType);

	/**
	 * 超速统计详单
	 */
	OverSpeedStaV2VO getOverSpeedV2(SpeedingDetailsReqDto speedingDetailsReqDto);

    String getAddressByOSM(Double lat, Double lon);

	/**
	 * @Deprecated 充电统计代码迁移至alarm-service
	 * 充电统计
	 * @param carPowerStatisticsDto 充电统计dto
	 * @param userDto              用户
	 * @return CarChargingStaVo
	 */
	@Deprecated
	JsonResult<List<CarPowerStatisticsVo>> getChargingSta(CarPowerStatisticsDto carPowerStatisticsDto, TokenUser userDto);

	/**
	 * @Deprecated 充电统计代码迁移至alarm-service
	 * 充电统计导出
	 * @param carPowerStatisticsDto 充电统计dto
	 * @param userDto              用户
	 */
	@Deprecated
	void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, TokenUser userDto, HttpServletResponse response);

	/**
	 * @Deprecated 充电统计代码迁移至alarm-service
	 * 单个设备充电统计
	 * @param carId 设备id
	 * @param startTime 开始时间
	 * @param endTime 结束时间
	 * @param mapType 地图类型
	 * @return CarPowerStatisticsVo
	 */
	@Deprecated
	List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType);

	PageVO<DistanceStaResDto> drivingAnalysisSta(DrivingAnalysisDto drivingAnalysisDto,TokenUser user);

	void insertBatch(List<Position> positions);

	void insertBluetoothBatch(List<BluetoothPosition> positions);

	DistanceStaStatisticsVo distanceStaStatistics(DistanceStaReqDto distanceStaDto);

	DistanceStaStatisticsV2Vo distanceStaStatisticsV2(DistanceStaReqV2Dto distanceStaDto);


	RemoteMileageAnalysisResp getTodayFleetMileageAnalysis(CarDto carDto, Integer timeZoneSecond);

	void queryFleetHistoryAndExport(FleetTrackSharingReq req, TokenUser user, HttpServletResponse response);

	List<Position> gainFilterPosition(String startTime, String endTime, CarDto car);

	/**
	 * 补偿运动点
	 * @param positions 点位
	 * @return Position
	 */
	List<Position> compensateRunPoint(List<Position> positions);

	List<Position> queryHistory(PositionHistoryReqDto reqDto);

	List<Position> voltageAnalysis(VoltageAnalysisReqDto reqDto);
    
    ExportResult getStopDetailExportFeign(Long carId, String startTime, String endTime, Boolean acc, Integer stopInterval, Integer mapType, TokenUser userDtoToken);
    
    List<List<String>> getTempExportData(String token, Long carId, String startTime, String endTime, Integer mapType, Long interval);
	
	ExportHandleResult getOilOverViewExport(OilOverViewVo oilOverView, String startTime, String endTime, TokenUser user);
	
	OilOverViewVo getOilOverViewVo(OilOverViewDto reqDto, TokenUser user, List<CarDto> treeCars);
	
	void getStopDetailExport(String token, Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType, TokenUser userDtoToken);

	void getIdlingDetailExport(Long carId, String startTime, String endTime, HttpServletResponse response, Integer stopInterval, TokenUser userDtoToken);
	
	/**
	 * 油量详单导出
	 *
	 * @param user
	 * @param oilStaBo
	 * @param req
	 * @param response
	 */
    void getOilDetailExport(TokenUser user, OilStaBo oilStaBo, OilStaReq req, HttpServletResponse response);
	
	OilOverViewVo getOilOverView(OilOverViewDto reqDto, TokenUser user);
	
	void getOilOverViewExport(OilOverViewDto reqDto, TokenUser user, HttpServletResponse response);

    List<RemoteZiSonCarVO> getMileageStaByZiSon(RemoteZiSonCarDTO remoteZiSonCarDTO);
	
	List<RemoteImeiTrail> batchGetImeiTrail(Set<String> imeiList, String startTime, String endTime, Integer mapType, Boolean filter);
	
	List<PositionDto> getTaoBaoPosition(String imei, String startTime, String endTime);

    Integer getByImeiAndTimeCount(String imei, String startTime, String endTime, Integer mapType);

	List<Position> getSeqPageByImeiAndTime(Map<String, Object> params);

	OilStaBo getStaOilV3(OilStaReq req, TokenUser userDto, CarDto car);

	OilStaBo getStaOilStatistics(OilStaReq req, TokenUser userDto, CarDto car);

	OilVolumeAnalysisRes getCalibrateTheOilLevel(OilStaReq req, CarDto car);

    void updateAuxiliaryFuelTankStatus();

	/**
	 * 日历获取历史轨迹段
	 * @param carId  车辆id
	 * @param times  搜索月份，格式：yyyy-MM,yyyy-MM
	 * @param userDtoToken 身份信息
	 * @return 日历获取历史轨迹段
	 */
	List<HistoricalTrackSegmentDTO> getHistoricalTrackSegmentDTOList(Long carId, String times, TokenUser userDtoToken);


	/**
	 * 日历获取历史轨迹段
	 * @param carId  车辆id
	 * @param times  搜索月份，格式：yyyy-MM,yyyy-MM
	 * @param userDtoToken 身份信息
	 * @return 日历获取历史轨迹段
	 */
	List<HistoricalTrackSegmentDTO> getHistoricalTrackSegmentDTOListV2(Long carId, String times, TokenUser userDtoToken);

	/**
	 * 获取最后载重值
	 * @param imei
	 * @return
	 */
	Position getLoadLastPositionByImei(String imei);

	/**
	 * 查询载重点位
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param mapType
	 * @return
	 */
	List<Position> getLoadListByImeiAndTime(String imei, String startTime, String endTime,Integer mapType, Integer offset, Integer pageSize);

	List<Position> getBluetoothLoadList(String imei, String mac, String startTime, String endTime, Integer mapType, Integer offset, Integer pageSize);


	ExcelBaseDto createDistanceStaExportData(TokenUser userDtoToken, Long carId, String startTime, String endTime, Long intervalTime, Integer mileage, Integer driveTime);

	Integer getCountByImeiAndTime(String imei, String startTime, String endTime, Integer mapType);

	List<PositionDistance> getByImeiAndTimeForDistanceSta(String imei, String startTime, String endTime, Integer mapType, Integer columnType);

	List<Position> getByImeiAndTimePagedForMil(String imei, String startTime, String endTime, Integer mapType, Integer columnType);

	Position getOldTimePosition(String imei);

}