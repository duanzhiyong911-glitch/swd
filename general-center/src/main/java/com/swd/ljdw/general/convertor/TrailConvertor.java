package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.general.qimen.RemoteTrail;
import com.swd.ljdw.general.entity.api.qimen.Trail;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description TrailConvertor
 * @Author wangyi
 * @Date 2025-01-02
 */
@Mapper
public interface TrailConvertor {
    TrailConvertor INSTANCE = Mappers.getMapper(TrailConvertor.class);
    
    Trail remote2Trail(RemoteTrail remoteTrail);
    
    List<Trail> remote2TrailList(List<RemoteTrail> remoteTrail);
}
