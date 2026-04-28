package com.swd.ljdw.user.service.impl;


import com.swd.ljdw.user.constant.BizModelConstant;
import com.swd.ljdw.user.entity.dto.geoKey.ToClientGeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.geoKey.ToClientGeoKey;
import com.swd.ljdw.user.service.GeoKeyService;
import com.swd.ljdw.user.service.ToClientGeoKeyService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description C端APP-geoKey
 * @Author ZCone
 * @Since 2022/11/12 11:12
 */
@Service
public class ToClientGeoKeyServiceImpl implements ToClientGeoKeyService {


    @Autowired
    private GeoKeyService geoKeyService;

    @Override
    public ToClientGeoKey getForClient(ToClientGeoKeyRequestDto toClientGeoKeyRequestDto) {
        GeoKeyRequestDto geoKeyRequestDto = BeanUtil.copyToEntity(toClientGeoKeyRequestDto, GeoKeyRequestDto.class);
        geoKeyRequestDto.setBizModel(BizModelConstant.toC);
        GeoKey geoKey = geoKeyService.getForClient(geoKeyRequestDto);
        return BeanUtil.copyToEntity(geoKey, ToClientGeoKey.class);
    }
}
