package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.RemoteGroupByCarSta;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface GroupByCarStaConvertor {
    GroupByCarStaConvertor INSTANCE = Mappers.getMapper(GroupByCarStaConvertor.class);

    GroupByCarSta remote2Local(RemoteGroupByCarSta remoteGroupByCarSta);
    List<GroupByCarSta> remoteList2Local(List<RemoteGroupByCarSta> remoteGroupByCarSta);
}
