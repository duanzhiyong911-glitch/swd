package com.swd.ljdw.user.service;


import com.swd.ljdw.user.entity.dto.geoKey.ToClientGeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.geoKey.ToClientGeoKey;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:09
 */
public interface ToClientGeoKeyService {


    /**
     * 获取可用Key
     */
    ToClientGeoKey getForClient(ToClientGeoKeyRequestDto geoKeyRequestDto);

}
