package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigVersion;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * Mapper 接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023 -01-26
 */
public interface ProfitSharingConfigVersionMapper {


    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return ProfitSharingConfig 对象
     */
    ProfitSharingConfigVersion selectById(@Param("id") Long id);

    /**
     * 根据企业（服务商）id查询
     *
     * @param entId 企业id
     * @return ProfitSharingConfig 对象
     */
    List<ProfitSharingConfigVersion> selectByServiceProviderId(@Param("entId") Long entId);

    /**
     * 指定时间下服务商的分账比例信息
     * @param entId 企业id
     * @param creatTime 创建时间
     * @return
     */
    List<ProfitSharingConfigVersion> selectByServiceProviderIdTimeDesc(@Param("entId") Long entId, @Param("creatTime") Date creatTime);

    /**
     * 插入记录
     *
     * @param profitSharingConfigVersion 对象
     * @return int int
     */
    int insert(ProfitSharingConfigVersion profitSharingConfigVersion);


}
