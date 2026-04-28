package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoQueryDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoSaveDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoUpdateDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.vo.SaasAccountBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoListVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import com.swd.ljdw.user.enums.AccountTypeEnum;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @author zcone
 */
public interface SaasAccountInfoService extends IService<AccountInfo> {

    /**
     * 新增账户信息表
     *
     * @param saasAccountInfoSaveDTO 新增对象
     */
    void save(SaasAccountInfoSaveDTO saasAccountInfoSaveDTO);

    /**
     * 批量新增账户信息表
     *
     * @param saveDTOList 新增对象
     */
    void saveBatch(List<SaasAccountInfoSaveDTO> saveDTOList);

    /**
     * 更新账户信息表
     *
     * @param saasAccountInfoUpdateDTO 修改对象
     */
    void update(SaasAccountInfoUpdateDTO saasAccountInfoUpdateDTO);

    /**
     * 通过主键删除
     *
     * @param id 主键
     */
    void deleteById(Long id);

    /**
     * 通过ID查询账户信息表
     *
     * @param id 主键
     * @return 返参对象
     */
    SaasAccountInfoVO getById(Long id);

    /**
     * 分页查询账户信息表列表
     *
     * @param queryDTO 查询对象
     * @return 返参对象Page
     */
    Page<SaasAccountInfoListVO> getList(SaasAccountInfoQueryDTO queryDTO);

    /**
     * 账户信息列表导出
     */
    void exportList(SaasAccountInfoQueryDTO queryDTO, String lang, HttpServletResponse response);

    /**
     * 查询账号总额、可用余额、冻结金额
     */
    SaasAccountBalanceVO getAccountBalance(Long entId, String currency);

    /**
     * 获取企业的分润账户
     * @param entId	      企业id
     * @param currency	  币种
     * @param accountType 账户类型
     */
    SaasAccountInfoVO getProfitAccount(Long entId, String currency, Integer accountType);

    /**
     * 批量获取企业的分润账户
     * @param entIds	  企业id
     * @param currency	  币种
     * @param accountType 账户类型
     */
    List<SaasAccountInfoVO> getProfitAccountBatch(Set<Long> entIds, String currency, Integer accountType);

    /**
     * 批量给账户加钱
     * @param enterpriseProfitDTOList 企业分账DTO
     */
    int addBalanceBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList);

    /**
     * 给指定账户加钱
     * @param accountId	账户id
     * @param amount    金额
     * @return 影响行数
     */
    int addBalance(Long accountId, BigDecimal amount);

    /**
     * 给指定账户扣钱
     * @param accountId 账户id
     * @param amount    金额
     * @return int
     */
    int subBalance(Long accountId, BigDecimal amount);


}
