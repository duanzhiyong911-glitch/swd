/**
 * 
 */
package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.BarCode;

import java.util.List;
import java.util.Map;

/**条形码Dao
 *  @author gsb
 *
 * @date 2020年1月2日  
 */
public interface BarCodeDao {
			

	/**
	 * 删除
	 * @param carId
	 */
	void del(Integer barCodeId);
	
	/**
	 * 根据barCodeId查找
	 * @param barCodeId
	 * @return
	 */
	BarCode getBybarCodeId(Integer barCodeId);
	
	/**
	 * 根据userId批量删除
	 * @param params
	 */
	void delByIMEI(Map<String, Object>params);
	
	/**
	 * 根据用户ID查询
	 * @param params
	 * @return
	 */
	List<BarCode> queryByUserIdPage(Map<String, Object> params);
	
	/**
	 * 根据用户查询总数
	 * @param params
	 * @return
	 */
	Integer queryByUserIdPageCount(Map<String, Object> params);
	
	/**
	 * 根据imei查询
	 * @param parmas
	 * @return
	 */
	List<BarCode> queryByIMEIPage(Map<String, Object> parmas);
	
	/**
	 * 查询条码历史详情
	 * @param params
	 * @return
	 */
	List<BarCode> query(Map<String, Object> params);
	
	/**
	 * 查询总数
	 * @param params
	 * @return
	 */
	Integer queryCount(Map<String, Object> params);

	/**
	 * 添加
	 * @param barCode
	 */
	void insert(BarCode barCode);

    void updateExperienceAccountTime(String time);
}
