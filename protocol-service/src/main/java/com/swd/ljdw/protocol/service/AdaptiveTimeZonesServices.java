package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdaptiveTimeZonesServices {

    private final RedisService redisService;

    /**
     * 判断是否过滤点位
     *
     * @param position
     * @return
     */
    public boolean isFilterPos(Position position) {
        return StringUtil.isNotBlank(position.getOriginalTime());
    }

    /**
     * 删除终端时区
     *
     * @param imei
     */
    public void deleteTimeZone(String imei) {
        redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_TIMEZONE);
        log.info("imei:{},删除自适应时区",imei);
    }

}
