package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.ProfitSharingSettingDTO;
import com.swd.ljdw.user.entity.pojo.ServiceProviderCarInfo;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * IServiceProviderService : 服务商 服务接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023 -01-26
 */
public interface IServiceProviderService {


    /**
     * 根据b端用户id查询服务商信息
     *
     * @param bisUserId b端用户id
     * @return the service provider dto
     */
    @Deprecated
    ServiceProviderDTO selectByBisUserId(Long bisUserId);

    /**
     * 根据b端用户id查询可用的服务商信息
     *
     * @param bisUserId b端用户id
     * @return the service provider dto
     */
    ServiceProviderDTO selectByBisUserIdEnable(Long bisUserId);

    /**
     * 根据用户id查询关联or最近一个下级关联的设备服务商
     *
     * @param bisUserId 用户id
     * @return 服务商id long
     */
    Long selectNearServiceProviderIdByBisUserId(Long bisUserId);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param pageNo                  页码
     * @param pageSize                行数
     * @param searchServiceProviderId 查询条件中的服务商id
     * @param userId                  the user id
     * @param currency                币种
     * @param showSub                 是否查询下级
     * @return page page vo
     */
    PageVO<ServiceProviderVO> selectPage(int pageNo, int pageSize, Long searchServiceProviderId,Long userId,
                                         String currency, boolean showSub);

    /**
     * Select list list.
     *
     * @param searchServiceProviderId the search service provider id
     * @param userId                  the user id
     * @param currency                the currency
     * @param showSub                 the show sub
     * @return the list
     */
    List<ServiceProviderVO> selectList(Long searchServiceProviderId,Long userId,
                                       String currency, boolean showSub);

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return ServiceProvider 对象
     */
    ServiceProviderDTO selectById(Long id);

    ServiceProviderDTO selectByIdEnable(Long id);

    /**
     * 插入记录
     *
     * @param serviceProvider 对象
     * @return int int
     */
    int insert(ServiceProvider serviceProvider);

    /**
     * 批量插入
     *
     * @param serviceProviderList 对象列表
     */
    void insertBatch(List<ServiceProvider> serviceProviderList);

    /**
     * 查直属下级服务商编辑信息
     *
     * @param parentId 父id
     * @return list list
     */
    List<ServiceProviderDTO> selectByParentId(Long parentId);

    /**
     * 查询一级服务商
     *
     * @param id 服务商id
     * @return ServiceProviderDTO service provider dto
     */
    ServiceProviderDTO selectTopServiceProvider(long id);

//    /**
//     * 保存
//     *
//     * @param addList    新增列表
//     * @param updateList 更新列表
//     * @param deleteList 删除列表
//     */
//    void saveAll(List<ServiceProviderAddVO> addList, List<ServiceProviderUpdateDto> updateList, List<ServiceProviderDTO> deleteList, int level, long parentId);

    /**
     * 新增
     *
     * @param addList            新增列表
     * @param opsServiceProvider 操作的服务商
     * @param errorMsgList       错误提示
     */
    void add(Long userId,List<ServiceProviderAddVO> addList,  ServiceProviderDTO opsServiceProvider, List<String> errorMsgList);

    /**
     * 根据imei获取直属服务商
     *
     * @param imei imei号
     * @return ServiceProviderTreeDTO service provider by imei
     */
    ServiceProviderDTO getServiceProviderByImei(String imei);

    /**
     * 检查服务商是否含有下级
     *
     * @param dto the dto
     * @return boolean boolean
     */
    boolean checkHasChild(ServiceProviderDTO dto);

    /**
     * 通过b端用户查询c端服务商用户树
     *
     * @param targetUserId 展开用户id
     * @param user         b端用户
     * @return List<TreeServiceProvider>      list
     */
    List<TreeServiceProvider> selectChildStructureByBisUserId(Long targetUserId, User user);

    /**
     * 通过服务商id查询服务商用户树
     *
     * @param targetServiceProviderId 服务商id
     * @param user                    当前登录用户
     * @return List<TreeServiceProvider>      list
     */
    List<TreeServiceProvider> selectChildStructureById(Long targetServiceProviderId, User user);

    /**
     * 通过服务商名称模糊查询
     *
     * @param user      b端用户
     * @param condition 查询条件
     * @return 服务商信息 list
     */
    List<ServiceProviderDTO> fuzzyQueryByName(User user, String condition);

    /**
     * 通过服务商id查询该服务商在服务商用户树的下级
     *
     * @param userId 服务商id
     * @return List<TreeServiceProvider>      service provider subordinate
     */
    List<Long> getServiceProviderSubordinate(Long userId);

    /**
     * 将分账金额累加至服务商的总分账金额中
     *
     * @param serviceProviderProfitDOs 分账信息
     * @param currency                 币种
     * @return 受影响行数 int
     */
    int addServiceProviderTotalBalance(List<ServiceProviderProfitDO> serviceProviderProfitDOs, String currency);

    /**
     * 根据币种为服务商增加累积金额
     *
     * @param serviceProviderId 服务商id
     * @param profit            累加金额
     * @param currency          币种
     * @return 受影响行数 int
     */
    int updateServiceProviderAccruingAmount(Long serviceProviderId, BigDecimal profit, String currency);

    /**
     * Select parent by id service provider dto.
     *
     * @param serviceProviderId the service provider id
     * @return the service provider dto
     */
    ServiceProviderDTO selectParentById(Long serviceProviderId);

    /**
     * 根据id列表更新录音显示状态
     *
     * @param id            id
     * @param voiceShowType 语音余量显示类型，0：M（默认），1：分钟，2：条数
     */
    void updateVoiceShowType(Long id, int voiceShowType);

    /**
     * 根据设备id集合获取服务商信息
     *
     * @param carIds 设备id集合
     * @return the service provider info by car ids
     */
    List<ServiceProvider> getServiceProviderInfoByCarIds(List<Long> carIds);


    /**
     * 根据bisUserId修改服务商名称
     *
     * @param bisUserId the bis user id
     * @param name      the name
     * @return int int
     */
    int updateServiceProviderNameByBisUserId(Long bisUserId,String name);

    /**
     * 根据服务商id获取账户变更记录
     *
     * @param accountChangeRecordsDTO 账户变更记录DTO
     * @return account change records
     */
    PageVO<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO);

    /**
     * 根据设备id获取服务商信息
     *
     * @param carId 设备id
     * @return the service provider info by car id
     */
    ServiceProvider getServiceProviderInfoByCarId(Long carId);


    /**
     * 根据设备id集合获取服务商信息
     *
     * @param carIds the car ids
     * @return service provider and car info by car ids
     */
    List<ServiceProviderCarInfo> getServiceProviderAndCarInfoByCarIds(List<Long> carIds);

    ProfitSharingSettingDTO getSettingRangeByServiceProviderId(Long opsUserId, Long targetServiceProviderId);

    /**
     * Gets setting range.
     *
     * @param opsUserId    the ops user id
     * @param targetUserId the target user id
     * @return the setting range
     */
    ProfitSharingSettingDTO getSettingRange(Long opsUserId, Long targetUserId);

    List<String> updateProportion(Long posUserId, ServiceProviderEditVO editVO);

    void addData();

}
