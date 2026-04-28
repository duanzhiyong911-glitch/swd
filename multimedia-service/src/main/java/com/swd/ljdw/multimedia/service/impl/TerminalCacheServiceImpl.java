package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.multimedia.constant.EhcacheConstant;
import com.swd.ljdw.multimedia.entity.dto.Terminal;
import com.swd.ljdw.multimedia.service.EhcacheService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.TerminalCacheService;
import com.swd.ljdw.multimedia.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("terminalCacheService")
public class TerminalCacheServiceImpl implements TerminalCacheService {
    @Autowired
    private EhcacheService ehcacheService;
    @Autowired
    private RedisService redisService;

    @Override
    public Terminal getTypeByImei(String imei) {
        String ehKey = RedisConstant.TERMINAL_IMEI_HEAD + imei + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_TYPE;
        Object obj = ehcacheService.get(ehKey);
        if (obj != null) {
            return (Terminal) obj;
        }
        String type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_TYPE);
        if (StringUtil.isBlank(type)) {
            return null;
        }
        String[] types = type.split(",");
        Terminal terminal = new Terminal();
        terminal.setImei(imei);
        terminal.setMachineTypeId(Integer.parseInt(types[0]));
        terminal.setWireless(Integer.parseInt(types[1]) == 1 ? true : false);
        ehcacheService.put(ehKey, terminal);
        return terminal;
    }
}
