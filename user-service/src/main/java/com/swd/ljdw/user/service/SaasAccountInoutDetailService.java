package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.dto.SaasAccountInoutDetailQueryDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetail;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailVO;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zcone
 */
public interface SaasAccountInoutDetailService extends IService<AccountInoutDetail> {

    /**
     * 通过ID查询账户收入明细表
     *
     * @param id 主键
     * @return 返参对象
     */
    SaasAccountInoutDetailVO getById(Long id);

    /**
     * 分页查询账户收支明细列表
     *
     * @param saasAccountInoutDetailQueryDTO 查询对象
     * @return 返参对象Page
     */
    Page<SaasAccountInoutDetailVO> getList(SaasAccountInoutDetailQueryDTO saasAccountInoutDetailQueryDTO);

    /**
     * 收支明细列表导出
     */
    void exportList(SaasAccountInoutDetailQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response);

    /**
     * 收支明细合计总额
     */
    SaasAccountInoutDetailBalanceVO getCalcBalance(SaasAccountInoutDetailQueryDTO queryDTO);

    /**
     * 生成并记录账户收支流水
     * @param accountId  账户id
     * @param busTradeNo 业务订单号
     * @param inoutType  收支类型
     * @param tradeType  交易类型
     * @param flowAmount 流水金额
     */
    void generateAndSaveOne(Long accountId, String busTradeNo, Integer inoutType, Integer tradeType, BigDecimal flowAmount);

    /**
     * 生成账户收支流水
     * @param accountId  账户id
     * @param busTradeNo 业务订单号
     * @param inoutType  收支类型
     * @param tradeType  交易类型
     * @param flowAmount 流水金额
     */
    AccountInoutDetail generateOne(Long accountId, String busTradeNo, Integer inoutType, Integer tradeType, BigDecimal flowAmount);

    /**
     * 批量生成并记录账户收支流水
     * @param enterpriseProfitDTOList 企业分账DTO
     * @param profitSharingDetailList 分账详单
     * @param inoutType               收支类型
     * @param tradeType               交易类型
     */
    void generateAndSaveBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList, List<SaasProfitSharingDetail> profitSharingDetailList, Integer inoutType, Integer tradeType);

}
