package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.LastPos;
import com.swd.ljdw.device.entity.pojo.LastPosDto;
import com.swd.ljdw.device.entity.pojo.LatLng;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 最后位置dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface LastPositionDao {
	
	/**
	 * 根据imei和时间批量查询总数
	 * @param params
	 * @return
	 */
	Integer getByImeisAndTimePageCount(Map<String,Object> params);
	
	/**
	 * 根据imei和时间批量查询分页
	 * @param params
	 * @return
	 */
	List<LastPos> getByImeisAndTimePage(Map<String,Object> params);

	List<LastPos> getByImeis(Map<String,Object> params);

	LastPos getByImei(@Param("imei") String imei);

	
	Integer deleteByImei(String imei);

	List<LastPos> listTimeout(Map<String,Object> params);

    // 设备离线消息更新
	Integer offlineUpdate(Map<String,Object> params);

    // 设备上线
	void insert(LastPos position);

    // 设备上线
	Integer onlineUpdate(LastPos position);


	/**
	 * 获取所有(已激活)设备 的最后定位点
	 * @param objectId 对象id
	 * @param objectType 对象类型 1.组织 2.部门
	 * @return List<LatLng>
	 */
	List<LatLng> getLasPosByUser(@Param("objectId") Long objectId,@Param("objectType") Integer objectType);

	/**
	 * 获取所有在线设备
	 * @return String
	 */
	List<String> getOnlinePage();

    @Deprecated
	void updateStopDt(LastPos lastPos);

    List<LastPosDto> selectLastOnlineImei(@Param("startTime") String startTime);

    // 延迟离线兜底
	void updateOnlineByImeiList(@Param("imeiList") List<String> delImeiList);

    @Deprecated
	void delByImeiList(@Param("imeiList") List<String> imeiList);
    
    void createTempTable();
	
	void insertTempData(@Param("batch") List<LastPos> batch);
	
	void updateFromTempTable();
	
	void clearTempTable();

    @Deprecated
	void delByImeiStr(@Param("imeiStr") String imeiStr);

	/**
	 * 根据imei批量查询
	 * @param imeis
	 * @return
	 */
	List<LastPos> listByImeis(@Param("imeis") List<String> imeis);

    // 告警更新
	/**
	 * 批量插入
	 * @param list
	 */
	void batchInsertLastPos(@Param("list") List<LastPos> list);

    // 告警更新
	/**
	 * 批量更新
	 * @param list
	 */
	void batchUpdateLastPos(@Param("list") List<LastPos> list);

	/**
	 * 根据时间范围统计设备数量
	 * @param start 开始时间
	 * @param end 结束时间
	 * @return 设备数量
	 */
	int countDeviceByRange (@Param("start") String start, @Param("end") String end);

	/**
	 * 根据时间范围查询imei列表
	 * @param start 开始时间
	 * @param end 结束时间
	 * @param offset 偏移量
	 * @param size 每页数量
	 * @return imei列表
	 */
	List<String> queryImeiListByTimePage (@Param("start") String start, @Param("end") String end, @Param("offset") int offset, @Param("size") int size);

	List<String> getHasPositionImeiList(@Param("imeiList") List<String> imeiList,
										@Param("startTime") String startTime,
										@Param("endTime") String endTime);
}