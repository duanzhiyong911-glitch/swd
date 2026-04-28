package com.swd.ljdw.user.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.pojo.profit.AccountBalanceVO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfoDTO;
import com.swd.ljdw.user.entity.vo.SaasAccountBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoListVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 账号信息表 Mapper 接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023-01-26
 */
public interface AccountInfoMapper extends BaseMapper<AccountInfo> {

    /**
     * 根据服务提供商id查询账户消息
     *
     * @param serviceProviderId 服务提供商id
     * @return 账户消息
     */
    List<AccountInfoDTO> selectAccountByServiceProviderId(long entId);


    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param offset      偏移量
     * @param pageSize    行数
     * @param accountInfo 实例类
     * @return page
     */
    List<AccountInfoDTO> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize, @Param("param") AccountInfo accountInfo);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param accountInfo 实例类
     * @return page
     */
    Long selectPageCount(@Param("param") AccountInfo accountInfo);
//
//    /**
//     * 根据主键查询
//     *
//     * @param id 主键id
//     * @return AccountInfo 对象
//     */
//    AccountInfoDTO selectById(Long id);

    /**
     * 根据服务商id和币种查询
     *
     * @param serviceProviderId 主键id
     * @param currency          币种
     * @return AccountInfo 对象
     */
    List<AccountInfoDTO> selectByServiceProviderIdAndCurrency(@Param("entId") Long entId, @Param("currency") String currency);

    /**
     * 插入记录
     *
     * @param accountInfo 对象
     * @return int
     */
    int insert(AccountInfo accountInfo);

    /**
     * 修改记录
     *
     * @param accountInfo 对象
     * @return int
     */
    int update(AccountInfo accountInfo);

    /**
     * 批量插入
     *
     * @param accountInfoList 对象列表
     */
    void insertBatch(List<AccountInfo> accountInfoList);

    /**
     * 批量更新状态
     *
     * @param status 状态，0：可用，1：不可用
     * @param ids    更新的ids
     */
    void updateStatusByBatch(@Param("status") int status, @Param("ids") List<Long> ids);

    /**
     * 根据币种查询服务商的账号余额
     *
     * @param serviceProviderIds 服务商id列表
     * @param currency           币种
     * @return BigDecimal
     */
    List<AccountBalanceVO> selectBalanceSum(@Param("ids") List<Long> serviceProviderIds, @Param("currency") String currency);

    /**
     * 查询分账账户
     * @param serviceProviderId 服务商id
     * @param currency          币种
     * @param accountType       账户类型
     * @return
     */
    AccountInfoDTO selectProfitAccount(@Param("entId") Long entId, @Param("currency") String currency, @Param("accountType") Integer accountType);

    /**
     * 增加账户余额
     * @param id            账户id
     * @param amount        增加金额
     * @param updateTime    更新时间
     * @return  影响行数
     */
    int addBalance(@Param("id") Long id, @Param("amount") BigDecimal amount, @Param("updateTime") Date updateTime);

    /**
     * 批量查询分账账户
     * @param serviceProviderIds    服务商id
     * @param currency              币种
     * @param accountType           账户类型
     * @return  List<AccountInfoDTO>
     */
    List<AccountInfoDTO> selectProfitAccountBatch(@Param("providerIds") Collection<Long> serviceProviderIds, @Param("currency") String currency, @Param("accountType") Integer accountType);

    /**
     * 给指定账户扣钱
     * @param accountInfo
     * @param amount
     * @return
     */
    int subBalance(@Param("id") Long id, @Param("amount") BigDecimal amount, @Param("updateTime") Date updateTime);

    /**
     * 查询余额总计-所有服务商账户余额之和
     * @param currency 币种
     * @return
     */
    BigDecimal countTotalBalance(String currency);

    /**
     * saas查询单个账户信息
     * @param entId 企业id
     * @param currency 币种
     * @return SaasAccountInfo
     */
    SaasAccountBalanceVO getSingleEntBalance(@Param("entId") Long entId,
                                             @Param("currency") String currency);

    /**
     * saas账户信息列表查询
     * @param entIdList 企业id列表
     * @param accountName 账户名称
     * @param currency 币种
     * @return SaasAccountInfo
     */
    Page<SaasAccountInfoListVO> getList(@Param("page") Page<SaasAccountInfoListVO> page, @Param("entIdList") List<Long> entIdList,
                                              @Param("accountName") String accountName,
                                              @Param("currency") String currency);

    Integer countAccountNotEmpty(Long entId);
}
