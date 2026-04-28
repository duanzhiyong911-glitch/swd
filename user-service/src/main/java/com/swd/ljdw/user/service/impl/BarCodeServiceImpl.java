/**
 * 
 */
package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.pojo.BarCode;
import com.swd.ljdw.user.mapper.core.BarCodeDao;
import com.swd.ljdw.user.service.BarCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  @author gsb
 *
 * @date 2020年1月2日  
 */
@Service("barCodeService")
public class BarCodeServiceImpl implements BarCodeService {
	
	@Autowired
	private BarCodeDao barCodeDao;


	@Override
	public void del(Integer barCodeId) {
		barCodeDao.del(barCodeId);
		
	}

	@Override
	public List<BarCode> queryByUserIdPage(Long userId, Integer rowCount, Integer pageNO) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("userId", userId);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return barCodeDao.queryByUserIdPage(params);
	}

	@Override
	public List<BarCode> queryByIMEIPage(String imei, Integer rowCount, Integer pageNO) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return barCodeDao.queryByIMEIPage(params);
	}

	@Override
	public void delByIMEI(String imei) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		
		barCodeDao.delByIMEI(params);
	}

	@Override
	public BarCode getByBarCodeId(Integer barCodeId) {
	
	  return  barCodeDao.getBybarCodeId(barCodeId); 
	}

	@Override
	public Integer queryByUserIdPageCount(Long userId) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("userId", userId);
		
		return barCodeDao.queryByUserIdPageCount(params);
	}

	@Override
	public List<BarCode> query(String imei, String startTime, String endTime,String barCode, Integer rowCount, Integer pageNO) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("barCode", barCode);
		
		return barCodeDao.query(params);
	}

	@Override
	public Integer queryCount(String imei, String startTime, String endTime,String barCode) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("imei", imei);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("barCode", barCode);
		
		return barCodeDao.queryCount(params);
	}

}
