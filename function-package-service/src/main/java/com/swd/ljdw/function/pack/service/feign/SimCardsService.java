package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;

import java.util.List;

/**
 * @author zcone
 */
public interface SimCardsService {

    /**
     * 调用cmp批量卡续费接口
     * @param iccIds  iccId
     * @param tradeNo 交易编号
     */
    void batchRenewSimCards(List<String> iccIds, String tradeNo);

    /**
     * 调用cmp批量计算卡费用接口
     * @param iccIds iccId
     * @return CardFeeVO
     */
    List<CardFeeVO> calcCardFee(List<String> iccIds);

}
