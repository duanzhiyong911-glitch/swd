package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.dto.SaasProfitSharingDetailQueryDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.vo.SaasProfitCalcAmountVO;
import com.swd.ljdw.user.entity.vo.SaasProfitSharingDetailListVO;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zcone
 */
public interface SaasProfitSharingDetailService extends IService<SaasProfitSharingDetail> {

    /**
     * 分账详单列表查询
     * @param queryDTO 查询dto
     * @return SaasProfitSharingDetailVO
     */
    IPage<SaasProfitSharingDetailListVO> getList(SaasProfitSharingDetailQueryDTO queryDTO);

    /**
     * 分账详单列表导出
     * @param queryDTO 查询dto
     */
    void exportList(SaasProfitSharingDetailQueryDTO queryDTO, Integer timeZoneSecond, String lang, HttpServletResponse response);

    /**
     * 分账详单合计金额
     * @param queryDTO 查询dto
     * @return SaasProfitCalcAmountVO
     */
    SaasProfitCalcAmountVO getCalcAmount(SaasProfitSharingDetailQueryDTO queryDTO);

    /**
     * 批量产生并保存分账详单
     * @param enterpriseProfitDTOList 企业分润
     * @param orderId                 订单id
     * @param totalAmount             分账总额
     * @return SaasProfitSharingDetail
     */
    List<SaasProfitSharingDetail> generateAndSaveBatch(List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList, Long orderId, BigDecimal totalAmount);

    void profitFreeze(SaasProfitSharingDetail profitSharingDetail);

}
