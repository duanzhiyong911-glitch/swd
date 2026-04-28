package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemoteGroupByCarSta;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface GroupByCarStaConvertor {
    GroupByCarStaConvertor INSTANCE = Mappers.getMapper(GroupByCarStaConvertor.class);

    RemoteGroupByCarSta local2Remote(GroupByCarSta remoteGroupByCarSta);
    List<RemoteGroupByCarSta> localList2Remote(List<GroupByCarSta> remoteGroupByCarSta);
}
