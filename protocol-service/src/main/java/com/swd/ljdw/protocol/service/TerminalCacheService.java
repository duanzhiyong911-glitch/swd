package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.pojo.Terminal;

import java.util.Date;
import java.util.List;


public interface TerminalCacheService {


	Date getActiveTimeByImei(String imei);

	Terminal getTypeByImei(String imei);

	List<String> getExcludeCellIds(String imei);

}
