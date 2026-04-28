package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.RemoteLastPosReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.device.entity.po.LastPos;
import com.swd.ljdw.device.entity.pojo.LatLng;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 最后位置service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface LastPositionService {  
	
	/**
	 * 根据imei和时间批量查询总数
	 * @param imeis
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	Integer getByImeisAndTimePageCount(List<String> imeis,String startTime,String endTime);
	
	/**
	 * 根据imei和时间批量查询分页
	 * @param imeis
	 * @param startTime
	 * @param endTime
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<LastPos> getByImeisAndTimePage(List<String> imeis, String startTime, String endTime, Integer rowCount, Integer pageNO);

	void deleteByImei(String imei);

	void offlineUpdate(String imei, String dataDt);

	void modify(LastPos lastPos);

	void insertBatch(HashMap<String, PositionDto> positionHashMap);

	/**
	 * 获取所有(已激活)设备 的最后定位点
	 * @param objectId 对象id
	 * @param objectType 对象类型 1.组织 2.部门
	 * @return List<LatLng>
	 */
	List<LatLng> getLasPosByUser(Long objectId, Integer objectType);

	List<String> getOnlinePage();

	void updateStopDt(RemoteLastPosReqDto reqDto);

	void delByImeiList(List<String> imeiList);
	
	void onlineUpdate(Set<Map.Entry<String, String>> entries);
	
	void delByImeiStr(String imeiStr);

	int countDeviceByRange (String start, String end);

	List<String> queryImeiListByTimePage (String start, String end, int offset, int size);

	/**
	 * 获取有定位数据的点位
	 */
	List<String>  getHasLastPositionImeiList(List<String> imeiList, String startTime, String endTime);

	List<LastPos> getByImeis(List<String> imeis);

	LastPos getByImei(String imei);
}