package com.swd.ljdw.location.mapper.tdengine;

import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.dto.third.GroupCarDto;
import com.swd.ljdw.location.entity.po.Position;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 历史轨迹dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface PositionTdengineDao {
	
	/**
	 * 轨迹查询
	 * @param params
	 * @return
	 */
	List<Position> getByImeiAndTime(Map<String,Object> params);

	List<Position> getTopByImeiAndTime(Map<String,Object> params);

	/**
	 * 含时区
	 * @author saiuna
	 * @Date: 2021/4/15  12:00
	 */
	List<Position> getByImeiTimeAndZone(Map<String,Object> params);
	
	List<Position> getByImeisAndTime(Map<String,Object> params);
	
	List<Position> getExDataByImeiAndTime(Map<String,Object> params);
	
	/**
	 * 获取超速详情
	 * @param params
	 * @return
	 */
	List<Position> getOverSpeedDetail(Map<String,Object> params);
	
	/**
	 * 获取超速详情总数
	 * @param params
	 * @return
	 */
	Integer getOverSpeedDetailCount(Map<String,Object> params);
	
	/**
	 * 里程按天分组统计
	 * @param params
	 * @return
	 */
	List<MileageDaySta> mileageStaByDay(Map<String,Object> params);
	
	List<MileageDaySta> overSpeedCountStaByDay(Map<String,Object> params);
	
	List<MileageDaySta> stopCountStaByDay(Map<String,Object> params);


	/**
	 * 按天分组和imeis进行帅选
	 * @param params
	 * @return
	 */
	List<MileageDaySta> mileageStaByDayAndTimeZone(Map<String,Object> params);

	List<MileageDaySta> overSpeedStaByDayAndTimeZone(Map<String,Object> params);

	List<MileageDaySta> stopCountStaByDayAndTimeZone(Map<String,Object> params);



	/**
	 * 获取停车详情
	 * @param params
	 * @return
	 */
	List<StopDetail> getStopDetail(Map<String,Object> params);                                                                                                                                                                                                                                                                
	
	/**
	 * 获取停车详情总数
	 * @param params
	 * @return
	 */
	Integer getStopDetailCount(Map<String,Object> params);
	
	/**
	 * 超速根据imei分组统计
	 * @param params
	 * @return
	 */
	List<GroupByCarSta> getOverSpeedGroupByImei(Map<String,Object> params);

	Integer getOverSpeedCountByImei(Map<String,Object> params);
	
	/**
	 * 停车根据imei分组统计
	 * @param params
	 * @return
	 */
	List<GroupByCarSta> getStopGroupByImei(Map<String,Object> params);
	
	/**
	 * 里程根据imei分组统计
	 * @param params
	 * @return
	 */
	List<GroupByCarSta> getMileageGroupByImei(Map<String,Object> params);

	/**
	 * 通过imei删除
	 * @param imei 格式：imei_+#{imei}
	 * @return
	 */
	Integer deleteByImei(String imei);
	/**
	 * 获取最后一个有轨迹的点
	 * @param params
	 * @return
	 */
	Position getLastHourPositionByImei(Map<String, Object>params);

	/**
	 * 获取特定时间的某一个点
	 * @param params 入参
	 * @return Position
	 */
	List<Position> getCertainTimePosition(Map<String, Object> params);

	List<Position> queryByParam(Map<String,Object> params);

	/**
	 * 5秒超时接口
	 * @author: saiuna
	 * @Date: 2021/1/7  17:50
	 */
	List<Position> getByMapWithTimeOut5(Map<String, Object> params);

	/**
	 * 5秒超时接口
	 * @author: saiuna
	 * @Date: 2021/1/7  17:50
	 */
	List<Position> getByMapWithTimeOut5Batch(Map<String, Object> params);

    Integer getAllCount();
	/**
	 * 超速根据imei 获取超速次数
	 * @param params
	 * @return
	 */
	List<GroupCarDto> getOverSpeedByImei(Map<String, Object> params);

	void insertBatch(Map<String,Object> params);

    Integer getByImeiAndTimeCount(Map<String, Object> params);

	List<Position> getSeqPageByImeiAndTime(Map<String, Object> params);

    Position getLoadLastPositionByImei(Map<String, Object> params);

	List<Position> getLoadListByImeiAndTime(Map<String, Object> params);

	Integer getCountByImeiAndTime(Map<String, Object> params);
	/**
	 * 获取指定时间的点位
	 * @param params
	 * @return
	 */
	List<Position> getTimesPosition(Map<String, Object> params);
	/**
	 * 分页获取点位
	 */
	List<PositionDistance> getByImeiAndTimePaged(Map<String, Object> params);


	List<Position> getByImeiAndTimePagedFormil(Map<String, Object> params);

	Position getOldTimePosition(String imei);

}