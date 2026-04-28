package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.Terminal;

/**
 * @author admin
 */
public interface TerminalCacheService {

	Terminal getTypeByImei(String imei);
}
