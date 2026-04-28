package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.dto.mid.UpdateVersionAgentConfigDetailDTO;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfig;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface VersionAgentConfigMapper extends BaseMapper<VersionAgentConfig> {

    VersionAgentConfigVO getByAgentConfigId(@Param("id") Long id);

    Long getCount(@Param("entId") Long entId);

    List<VersionAgentConfigVO> getPage(@Param("entId") Long entId,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize);

    List<VersionAgentConfigVO> getChildList(@Param("entParentId") Long entParentId,
                                            @Param("versionId") Long versionId);

    List<VersionAgentConfigVO> getChildListBatch(@Param("entIds") List<Long> entIds,
                                            @Param("versionIds") List<Long> versionIds);

    BigDecimal getSingleVersionPeriodAgentPrice(@Param("entId") Long entId,
                                                @Param("versionId") Long versionId,
                                                @Param("periodId") Long periodId);

    List<UpdateVersionAgentConfigDetailDTO> getUpdateVersionAgentConfigDetailList(@Param("list") List<Long> entIdList);

    void pruneByEntIdList(@Param("list") List<Long> entIdList, @Param("updateTime") Date updateTime);

    /**
     * 根据版本id与企业id删除记录
     * @param entId
     * @return
     */
    int delByVersionIdAndEntIds(@Param("versionId") Long versionId,@Param("entIds") List<Long> entIds);

    /**
     * 根据版本id与企业id删除记录
     * @param entId
     * @return
     */
    List<VersionAgentConfigVO> getByVersionIdAndEntIds(@Param("versionId") Long versionId,@Param("entIds") List<Long> entIds);

    void updateEntParentId(@Param("targetEntId") Long targetEntId, @Param("parentEntId") Long parentEntId, @Param("entLevel") Integer entLevel, @Param("updateTime") Date updateTime);
}