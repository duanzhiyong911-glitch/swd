package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfig;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigDTO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Mapper 接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023 -01-26
 */
public interface ProfitSharingConfigMapper {


    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return ProfitSharingConfig 对象
     */
    ProfitSharingConfigDTO selectById(Long id);
    List<ProfitSharingConfigDTO> selectByIds(@Param("ids") List<Long> list);

    /**
     * 根据企业（服务商）id查询
     *
     * @param entId 企业（服务商）id
     * @return ProfitSharingConfig 对象
     */
    List<ProfitSharingConfigDTO> selectByServiceProviderId(@Param("entId") Long entId);

    /**
     * 根据服务商ids查询
     *
     * @param list 服务商ids
     * @return ProfitSharingConfig 对象
     */
    List<ProfitSharingConfigDTO> selectByServiceProviderIds(@Param("list")List<Long> list);

    List<ProfitSharingConfigDTO> selectByServiceProviderIdSaas(@Param("entId")Long entId);

    /**
     * 根据服务商id查询
     *
     * @param serviceProviderId 服务商id
     * @param belongServiceId   the belong service id
     * @return ProfitSharingConfig 对象
     */
    ProfitSharingConfigDTO selectByServiceProviderIdAndBelongId(@Param("serviceProviderId") Long serviceProviderId,@Param("belongServiceId") Long belongServiceId);

    ProfitSharingConfigDTO selectByServiceProviderIdAndPackClassify(@Param("serviceProviderId") Long serviceProviderId,
                                                                    @Param("packClassify") Integer packClassify);

    /**
     * 插入记录
     *
     * @param profitSharingConfig 对象
     * @return int int
     */
    int insert(ProfitSharingConfig profitSharingConfig);

    /**
     * 修改记录
     *
     * @param profitSharingConfig 对象
     * @return int int
     */
    int update(ProfitSharingConfig profitSharingConfig);

    /**
     * 更新比例
     *
     * @param proportion 比例
     * @param updateTime 更新时间
     * @param entId      企业（服务商）id
     */
    void updateProportion(@Param("proportion") BigDecimal proportion, @Param("updateTime") Date updateTime,
                          @Param("entId") Long entId,
                          @Param("packClassify") int packClassify);

    /**
     * 更新比例
     *
     * @param proportion        比例
     * @param updateTime        更新时间
     * @param entId             企业（服务商）id
     * @param belongServiceId   所属链路id
     */
    void updateProportionByServiceIdAndBelongId(@Param("proportion") BigDecimal proportion, @Param("updateTime") Date updateTime,
                                                @Param("entId") Long entId, @Param("belongServiceId") Long belongServiceId);

    /**
     * 更新比例
     *
     * @param proportion        比例
     * @param updateTime        更新时间
     * @param id 配置id
     */
    void updateProportionById(@Param("proportion") BigDecimal proportion, @Param("updateTime") Date updateTime,
                              @Param("id") Long id);

    /**
     * 批量插入
     *
     * @param profitSharingConfigList 对象列表
     */
    void insertBatch(List<ProfitSharingConfig> profitSharingConfigList);

    /**
     * 批量删除
     *
     * @param ids 删除的id列表
     */
    void deleteByBatch(@Param("ids") List<Long> ids);

    /**
     * 按企业（服务商）id批量删除
     *
     * @param ids 删除的id列表
     */
    void deleteByServiceProviderIds(@Param("ids") List<Long> ids);

    /**
     * 根据B端用户查询一级服务商的id
     *
     * @param bidUserIds b端用户id
     * @return long
     */
    @Deprecated
    Long selectLevelOneByBisUserIds(@Param("ids") List<Long> bidUserIds);


    /**
     * Select config by bis user ids list.
     *
     * @param bidUserIds the bid user ids
     * @return the list
     */
    @Deprecated
    List<ProfitSharingConfigDTO> selectConfigByBisUserIds(@Param("ids") List<Long> bidUserIds);


    List<ProfitSharingConfigDTO> selectConfigByBisEntIds(@Param("ids")List<Long> voEntIds);

//    List<ProfitSharingConfigDTO> selectByServiceProviderIds(List<Long> serviceProviderIds);

    void updateByEntIdandType(@Param("entId") Long entId, @Param("type") Integer type,@Param("proportion") BigDecimal proportion);

    List<ProfitSharingConfigDTO> selectByServiceProviderIdsSaas(List<Long> serviceProviderIds);

}
