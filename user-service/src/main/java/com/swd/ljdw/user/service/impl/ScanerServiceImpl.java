package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.pojo.BarCode;
import com.swd.ljdw.user.entity.pojo.Scanner;
import com.swd.ljdw.user.mapper.core.BarCodeDao;
import com.swd.ljdw.user.service.ScanerService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *  @author gsb
 *
 * @date 2020年7月6日  
 */
@Slf4j
@Service("scanerService")
public class ScanerServiceImpl implements ScanerService {
	
	@Autowired
	private BarCodeDao barCodeDao;

	@Override
	public void scanerHandle(Scanner scanner) {
		
		
	   String imei = scanner.getImei();
	   if (StringUtil.isBlank(imei)) {
		log.error("imei为空，数据={}", scanner);
		return;
		}
	    BarCode barCode = new BarCode();
	    barCode.setBarCode(scanner.getBarCode());
	    barCode.setLat(scanner.getLat());
	    barCode.setLon(scanner.getLon());
	    barCode.setJoinTime(scanner.getPointDt());
	    barCode.setImei(scanner.getImei());
		barCodeDao.insert(barCode);
   }

}
