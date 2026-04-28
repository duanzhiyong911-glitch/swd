package com.swd.ljdw.general.convertor;

import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrail;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description ImeiTrailConvertor
 * @Author wangyi
 * @Date 2025-01-02
 */
@Mapper
public interface ImeiTrailConvertor {
    ImeiTrailConvertor INSTANCE = Mappers.getMapper(ImeiTrailConvertor.class);
    
    ImeiTrail remote2ImeiTrail(RemoteImeiTrail remoteImeiTrail);
    
    List<ImeiTrail> remote2ImeiTrailList(List<RemoteImeiTrail> remoteImeiTrail);
}
