package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.UserConfig;
import org.apache.ibatis.annotations.Param;

public interface UserConfigDao {

    UserConfig getByFkId(@Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

    void deleteByUserId(@Param("userId") Long userId);

    Integer insert(@Param("userConfig") UserConfig userConfig);

    void update(@Param("userConfig") UserConfig userConfig);

    Integer getPopKeepStill(@Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);
}
