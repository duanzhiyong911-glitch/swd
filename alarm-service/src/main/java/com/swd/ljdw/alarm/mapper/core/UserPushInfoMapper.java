package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2022/2/8
 */
@Mapper
public interface UserPushInfoMapper {
    UserPushInfo getPushInfo(@Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

    int insertOrUpdate(UserPushInfo userPushInfo);

    List<UserPushInfo> getPushInfos(@Param("pushTypeDtos") List<GetByPushTypeDto> pushTypeDtos);
}
