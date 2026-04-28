package com.swd.ljdw.user.constant;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.service.GeoKeyService;
import com.swd.ljdw.user.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;


@Slf4j
@Component
public class GeoKeyConstant {

    @Autowired
    private GeoKeyService geoKeyService;

    @Autowired
    private RedisService redisService;

    @PostConstruct
    public void init() {
        try {
            List<GeoKey> all = geoKeyService.getAll();
            for (GeoKey geoKey:all) {
                redisService.add(RedisConstant.GEG_KEY+geoKey.getGeoKeyId(), geoKey.getAmount().toString());
            }
            log.info("---------加载GeoKey完毕，数量="+all.size());
        } catch (Exception e) {
            log.warn("加载GeoKey失败", e);
        }
    }
}
