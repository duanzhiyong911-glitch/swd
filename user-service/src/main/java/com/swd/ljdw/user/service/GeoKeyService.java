package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.entity.pojo.GeoKeyClientLog;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeySpecificDto;
import com.swd.ljdw.user.entity.pojo.query.GeokeyReq;

import java.util.List;
import java.util.Map;

/**
 * GeoKeyservice
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface GeoKeyService {

	/**
	 * 是否存在key
	 * @Date: 2021/2/5  11:03
	 */
	Boolean isExistKey(String geoKey);
	/**
	 * 添加
	 * @param geoKey
	 * @return
	 */
	Integer insert(GeoKey geoKey);

	/**
	 * 根据GeoKeyid查询
	 * @param geoKeyId
	 * @return
	 */
	GeoKey getByGeoKeyId(Integer geoKeyId);

	List<GeoKey> getAll();
	/**
	 * 获取可用Key
	 */
	GeoKey getForClient(GeoKeyRequestDto geoKeyRequestDto);

	/**
	 * 获取特定可用Key
	 */
	GeoKey getSpecificGeoKey(GeoKeySpecificDto geoKeySpecificDto, TokenUser user);

	/**
	 * 更新
	 * @param geoKey
	 */
	void update(GeoKey geoKey);

	Integer updateAmount(Integer geoKeyId);

	/**
	 * 删除电子围栏
	 * @param geoKeyId
	 */
	void del(Integer geoKeyId);

	/**
	 * 分页查询总数
	 * @return
	 */
	Integer queryByPageCount(Integer clientType,Integer platformCode,Integer stop,Long entId);

	/**
	 * 查询分页数据
	 * @return
	 */
	List<GeoKey> queryByPage(Integer clientType,Integer platformCode,Integer stop,Integer rowCount,Integer pageNO,Long entId);

	/**
	 * 库存量重置，周期模式为天
	 */
	void resetGeoKeyByPeriod(Integer addressParsePlatform, Integer periodType, Integer amount);

	void insertGeoKeyClientLogs(List<GeoKeyClientLog> geoKeyClientLogs);


	Integer getListCount(Map<String, Object> map);
	/**
	 * 查询分页数据
	 * @return
	 * @param geokeyReq
	 */
	JsonResult<List<GeoKey>> getList(GeokeyReq geokeyReq, TokenUser user);

	List<GeoKey> getExportList(GeokeyReq geokeyReq,TokenUser user);
	/**
	 * 库存量重置，周期模式为天
	 */
	void resetGeoKeyByPeriodMaintain(Integer periodType);


	void resetGeoKeyDecr();

	GeoKey getCustomGeoKey(Long entId, Integer platformCode, Integer addressParsePlatform);

	GeoKey authCheck(TokenUser tokenUser, Integer functionId, Integer exportAmount);
}