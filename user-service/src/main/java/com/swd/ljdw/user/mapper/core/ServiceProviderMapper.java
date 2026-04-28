package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.ServiceProviderCarInfo;
import com.swd.ljdw.user.entity.pojo.profit.*;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 服务提供者映射器
 * 服务商 Mapper 接口
 *
 * @author icxxo
 * @version 1.0
 * @date 2023 /01/28
 * @since 2023 -01-26
 */
public interface ServiceProviderMapper {
    /**
     * 按b端用户查询服务商,一对一关系
     *
     * @param bisUserId b端用户id
     * @return ServiceProviderDTO service provider dto
     */
    ServiceProviderDTO selectByBisUserId(long bisUserId);

    /**
     * 按b端用户查询可用的服务商,一对一关系
     *
     * @param bisUserId b端用户id
     * @return ServiceProviderDTO service provider dto
     */
    ServiceProviderDTO selectByBisUserIdEnable(long bisUserId);

    /**
     * 按b端用户查询服务商,一对一关系
     *
     * @param bisUserId b端用户id
     * @return ServiceProviderDTO service provider dto
     */
    ServiceProviderDTO selectByBisUserIdWithDelete(long bisUserId);

    /**
     * 按b端用户id列表查询服务商
     *
     * @param bisUserIds b端用户id
     * @return ServiceProviderDTO list
     */
    List<ServiceProviderDTO> selectByBisUserIds(@Param("ids") List<Long> bisUserIds);


    /**
     * 选择页面py父计数
     * 分页查询数量
     *
     * @param parentId 父级id
     * @return page long
     */
    Long selectPagePyParentCount(@Param("parentId") long parentId);


    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param serviceProviderId 服务商id
     * @param currency          币种
     * @return page list
     */
    List<ServiceProviderVO> selectPagePyServiceProviderId(@Param("serviceProviderId") long serviceProviderId, @Param("currency") String currency);

    /**
     * 选择列表py父
     * 查询列表
     *
     * @param parentId 父级id
     * @param currency 币种
     * @return page list
     */
    List<ServiceProviderVO> selectListPyParent(@Param("parentId") long parentId, @Param("currency") String currency);

    /**
     * 选择通过id
     * 根据主键查询
     *
     * @param id 主键id
     * @return ServiceProvider 对象
     */
    ServiceProviderDTO selectById(Long id);

    /**
     * 选择通过id
     * 根据主键查询
     *
     * @param id 主键id
     * @return ServiceProvider 对象
     */
    ServiceProviderDTO selectByIdEnable(Long id);

    /**
     * 选择由父id
     * 根据父id查询
     *
     * @param parentId 父id
     * @return ServiceProvider 对象
     */
    List<ServiceProviderDTO> selectByParentId(Long parentId);

    /**
     * 插入
     * 插入记录
     *
     * @param serviceProvider 对象
     * @return int int
     */
    int insert(ServiceProvider serviceProvider);


    /**
     * 插入批
     * 批量插入
     *
     * @param list 列表
     */
    void insertBatch(List<ServiceProvider> list);


    /**
     * 查询编辑通过父id
     * 查直属下级服务商编辑信息
     *
     * @param parentId 父id
     * @return list list
     */
    List<ServiceProviderEditVO> queryEditByParentId(@Param("parentId") long parentId);

    /**
     * 根据b端用户id列表修改成可用
     *
     * @param bisUserId b端用户id
     * @param parentId  the parent id
     * @param level     the level
     * @param date      日期
     */
    void updateEnableByBisUserId(@Param("bisUserId") Long bisUserId,@Param("parentId") Long parentId, @Param("level") int level,@Param("date") Date date);

    /**
     * 通过用户ids查询所关联的服务商的最小level值
     *
     * @param userIds 用户ids
     * @return level integer
     */
    Integer selectMinLevelByBisUserIds(@Param("userIds") List<Long> userIds);

    /**
     * 根据用户id和level层级查询服务商信息
     *
     * @param userIds 用户id
     * @param level   层级
     * @return List<ServiceProviderDTO> list
     */
    List<ServiceProviderDTO> selectServiceProviderIdsByBisUserIds(@Param("userIds") List<Long> userIds, @Param("level") Integer level);

    /**
     * 检验服务商是否含有下级
     *
     * @param id 服务商id
     * @return service provider dto
     */
    ServiceProviderDTO selectOneByParentId(@Param("id") Long id);

    /**
     * 模糊查询服务商信息
     * @deprecated 该方法会返回停用和删除的服务商
     * @param condition 条件
     * @param level     等级
     * @return List<ServiceProviderDTO> list
     */
    @Deprecated
    List<ServiceProviderDTO> selectByFuzzyName(@Param("condition") String condition, @Param("level") Integer level);

    /**
     * 模糊查询可用的服务商信息
     *
     * @param condition 条件
     * @param level     等级
     * @return List<ServiceProviderDTO> list
     */
    List<ServiceProviderDTO> selectByFuzzyNameEnable(@Param("condition") String condition, @Param("level") Integer level);


    /**
     * Gets service provider subordinate.
     *
     * @param userId the user id
     * @return the service provider subordinate
     */
    List<Long> getServiceProviderSubordinate(@Param("userId")Long userId);

    /**
     * 更新服务商的总累积金额
     *
     * @param serviceProviderId 服务商id
     * @param profit            累加金额
     * @param updateTime        updateTime
     * @return 受影响行数 int
     */
    int updateServiceProviderAccruingAmountCNY(@Param("id") Long serviceProviderId, @Param("profit") BigDecimal profit, @Param("updateTime") Date updateTime);

    /**
     * 更新服务商的总累积金额（美元）
     *
     * @param serviceProviderId 服务商id
     * @param profit            累加金额
     * @param updateTime        updateTime
     * @return 受影响行数 int
     */
    int updateServiceProviderAccruingAmountUSD(@Param("id") Long serviceProviderId, @Param("profit") BigDecimal profit, @Param("updateTime") Date updateTime);

    /**
     * Select parent by id service provider dto.
     *
     * @param serviceProviderId the service provider id
     * @return the service provider dto
     */
    ServiceProviderDTO selectParentById(@Param("id") Long serviceProviderId);

    /**
     * 根据id列表更新录音显示状态
     *
     * @param id  id
     * @param voiceShowType 语音余量显示类型，0：M（默认），1：分钟，2：条数
     * @param updateTime 更新时间
     */
    void updateVoiceShowType(@Param("id") Long id, @Param("voiceShowType")  int voiceShowType, @Param("updateTime") Date updateTime);

    /**
     * 根据carId集合查询用户信息
     * @param carIds
     * @return
     */
    List<ServiceProvider> getServiceProviderInfoByCarIds(List<Long> carIds);

    /**
     * 根据bisUserId修改服务商名称
     * @param bisUserId
     * @param name
     * @return
     */
    int updateServiceProviderNameByBisUserId(@Param("bisUserId")Long bisUserId,@Param("name")String name);

    /**
     * 根据服务商id获取账户变更记录
     * @param accountChangeRecordsDTO 账户变更记录DTO
     * @return
     */
    List<AccountChangeRecordsVO> getAccountChangeRecords(@Param("param") AccountChangeRecordsDTO accountChangeRecordsDTO);

    /**
     * 根据服务商id获取账户变更记录总数
     * @param accountChangeRecordsDTO
     * @return
     */
    Long countAccountChangeRecords(@Param("param") AccountChangeRecordsDTO accountChangeRecordsDTO);

    /**
     * 根据设备id获取服务商信息
     * @param carId 设备id
     */
    ServiceProvider getServiceProviderInfoByCarId(@Param("carId")Long carId);

    /**
     * 根据设备id获取服务商信息
     * @param carIds 设备ids
     */
    List<ServiceProviderCarInfo> getServiceProviderAndCarInfoByCarIds(List<Long> carIds);

    List<ServiceProviderDTO> selectAll();

    ServiceProviderDTO selectByBisEntId(@Param("entId") Long entId);

    List<ServiceProviderDTO> selectByBisEntIds(@Param("ids")List<Long> longs);

    ServiceProviderDTO selectByBisEntIdWithDelete(Long entId);

    void updateEnableByBisEntId(@Param("entId")Long entId,@Param("parentId") Long parentId, @Param("level") int level,@Param("date") Date date);

    void insertEnt(ServiceProvider serviceProvider);
}
