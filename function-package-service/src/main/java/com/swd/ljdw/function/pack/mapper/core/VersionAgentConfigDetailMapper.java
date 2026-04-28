package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.po.VersionAgentPrice;
import org.apache.ibatis.annotations.Mapper;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface VersionAgentConfigDetailMapper extends BaseMapper<VersionAgentConfigDetail> {
    List<VersionAgentPrice> getVersionAgentConfigDetail(@Param("versionIdList") List<Long> versionIdList, @Param("entId") Long entId, @Param("liftTime") Integer liftTime);

    void deleteByVersionAgentConfigId(@Param("versionAgentConfigIds")List<Long> versionAgentConfigIds);
}