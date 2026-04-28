package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionFunctionRuleDTO;
import com.swd.ljdw.function.pack.entity.po.VersionFunctionRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface VersionFunctionRuleMapper extends BaseMapper<VersionFunctionRule> {

    List<VersionFunctionRuleDTO> getListByVersionId(@Param("versionId") Long versionId);

}