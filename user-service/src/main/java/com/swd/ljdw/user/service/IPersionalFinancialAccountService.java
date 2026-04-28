package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccount;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccountDTO;

import java.util.List;

/**
 * IPersionalFinancialAccountService : 个人金融账号表（银行卡、支付宝） 服务接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
public interface IPersionalFinancialAccountService extends IService<PersionalFinancialAccount> {

    /**
     * 将DTO转换成PO
     *
     * @param persionalFinancialAccountDTO DTO实体
     * @return DTO
     */
    PersionalFinancialAccount convert2Po(PersionalFinancialAccountDTO persionalFinancialAccountDTO);

    /**
     * 将DTO列表转换成PO列表
     *
     * @param persionalFinancialAccountDTOList DTO实体列表
     * @return List
     */
    List<PersionalFinancialAccount> convert2PoList(List<PersionalFinancialAccountDTO> persionalFinancialAccountDTOList);

    /**
     * 将PO转换成DTO
     *
     * @param persionalFinancialAccount DTO实体
     * @return DTO
     */
    PersionalFinancialAccountDTO convert2DTO(PersionalFinancialAccount persionalFinancialAccount);

    /**
     * 将PO列表转换成DTO列表
     *
     * @param persionalFinancialAccountList DTO实体列表
     * @return List
     */
    List<PersionalFinancialAccountDTO> convert2DTOList(List<PersionalFinancialAccount> persionalFinancialAccountList);

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return PersionalFinancialAccount 对象
     */
    PersionalFinancialAccount selectById(String id);

    /**
     * 根据条件查询
     *
     * @param persionalFinancialAccount 对象
     * @return PersionalFinancialAccount
     */
    PersionalFinancialAccount selectOne(PersionalFinancialAccount persionalFinancialAccount);


    /**
     * 插入记录
     *
     * @param persionalFinancialAccountDTO 对象
     * @return int
     */
    int insert(PersionalFinancialAccountDTO persionalFinancialAccountDTO);

    /**
     * 修改记录
     *
     * @param persionalFinancialAccountDTO 对象
     * @return int
     */
    int update(PersionalFinancialAccountDTO persionalFinancialAccountDTO);

    /**
     * 根据个人账号id（client_personal_account_ext主键id）查询
     * @param persionalAccountId
     * @return
     */
    List<PersionalFinancialAccount> selectByPersionalAccountId(Long persionalAccountId);

    /**
     * 根据个人账号id（client_personal_account_ext主键id）查询变更记录
     * @param persionalAccountId
     * @return
     */
    List<PersionalFinancialAccount> selectChangeRecords(Long persionalAccountId);


}
