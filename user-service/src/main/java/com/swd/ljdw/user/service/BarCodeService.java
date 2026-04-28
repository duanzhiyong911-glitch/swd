/**
 * 
 */
package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.BarCode;

import java.util.List;

/**条形码Service
 *  @author gsb
 *
 * @date 2020年1月2日  
 */
public interface BarCodeService {
	
	
	/**
	 * 删除
	 * @param params
	 */
	void del(Integer barCodeId);
	
	/**
	 * 根据用户Id删除
	 * @param userId
	 */
	void delByIMEI(String imei);
	
	/**
	 * 根据barCodeId查找
	 * @param barCodeId
	 * @return
	 */
	BarCode getByBarCodeId(Integer barCodeId);
	
	/**
	 * 根据用户ID查询
	 * @param params
	 * @return
	 */
	List<BarCode> queryByUserIdPage(Long userId,Integer rowCount,Integer pageNO);
	
	/**
	 * 根据用户查询总数
	 * @param userId
	 * @return
	 */
	Integer queryByUserIdPageCount(Long userId);
	
	/**
	 * 根据车辆Id查询
	 * @param parmas
	 * @return
	 */
	List<BarCode> queryByIMEIPage(String imei,Integer rowCount,Integer pageNO);
	
	/**
	 * 查询历史
	 * @param carId
	 * @param startTime
	 * @param endTime
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<BarCode> query(String imei,String startTime,String endTime,String barCode,Integer rowCount,Integer pageNO);
	
	/**
	 * 查询总数
	 * @param carId
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	Integer queryCount(String imei,String startTime,String endTime,String barCode);
	
}
