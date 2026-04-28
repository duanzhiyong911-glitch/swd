package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.mapper.core.ProfitSharingDetailMapper;
import com.swd.ljdw.user.enums.CurrencyEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IProfitSharingDetailService;
import com.swd.ljdw.user.util.SplicingUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Service
public class ProfitSharingDetailServiceImpl implements IProfitSharingDetailService {

    @Autowired
    private ProfitSharingDetailMapper profitSharingDetailMapper;
    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }
    @Override
    public PageVO<ProfitSharingDetailDTO> selectPage(int offset, int pageSize, Long profitProviderId, Long profitSharingId, String orderId, String imei, Date beginTime, Date endTime, Long payParentId, String currency) {
        PageVO<ProfitSharingDetailDTO> pageVO = new PageVO<>();
        if (Objects.isNull(profitProviderId)) {
            return pageVO;
        }
        List<ProfitSharingDetailDTO> list = profitSharingDetailMapper.selectPage(offset, pageSize, profitProviderId, profitSharingId, orderId, imei, beginTime, endTime, payParentId, currency);
        Long total = profitSharingDetailMapper.selectPageCount(profitProviderId, profitSharingId, orderId, imei, beginTime, endTime, payParentId, currency);
        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public List<OrderSumAmountVO> sumProfitSharingDetailAmount(Long profitProviderId, Long profitSharingId, String orderId, String imei, Date beginTime, Date endTime, Long payParentId, String currency) {
        if (Objects.isNull(profitProviderId)) {
            return Collections.emptyList();
        }
        List<OrderSumAmountDTO> sumAmountDTOList = profitSharingDetailMapper.sumProfitSharingDetailAmount(profitProviderId, profitSharingId, orderId, imei, beginTime, endTime, payParentId, currency);
        if (CollectionUtils.isEmpty(sumAmountDTOList)) {
            // 构造默认返回值
            List<OrderSumAmountVO> sumAmountVOList = new ArrayList<>();
            OrderSumAmountVO vo = new OrderSumAmountVO();
            vo.setAmount(SplicingUtils.splicingMoneySymbol(0.0, currency));
            vo.setCurrency(StringUtil.isBlank(currency) ? CurrencyEnum.CNY.getCurrency() : currency);
            sumAmountVOList.add(vo);
            return sumAmountVOList;
        }
        // OrderSumAmountDTO 转化为 OrderSumAmountVO
        List<OrderSumAmountVO> sumAmountVOList = new ArrayList<>(sumAmountDTOList.size());
        for (OrderSumAmountDTO dto : sumAmountDTOList) {
            String amountStr = SplicingUtils.splicingMoneySymbol(dto.getAmount(), dto.getCurrency());
            OrderSumAmountVO vo = new OrderSumAmountVO();
            vo.setAmount(amountStr);
            vo.setCurrency(dto.getCurrency());
            sumAmountVOList.add(vo);
        }
        return sumAmountVOList;
    }

    @Override
    public List<ProfitSharingDetailDTO> selectList(Long profitProviderId, Long profitSharingId, String orderId, Date beginTime, Date endTime, String imei, Long payParentId, String currency) {
        if (Objects.isNull(profitProviderId)) {
            return Collections.emptyList();
        }
        Long count = profitSharingDetailMapper.selectPageCount(profitProviderId, profitSharingId, orderId, imei, beginTime, endTime, profitSharingId, currency);
        // 分批次查询，每次5k
        int batch = 0;
        int batchSize = 5000;
        List<ProfitSharingDetailDTO> resultList = new ArrayList<>(count.intValue());
        while (batch < count) {
            List<ProfitSharingDetailDTO> profitSharingDetailDTOS = profitSharingDetailMapper.selectPage(batch, batchSize, profitProviderId, profitSharingId, orderId, imei, beginTime, endTime, payParentId, currency);
            resultList.addAll(profitSharingDetailDTOS);
            batch += batchSize;
        }
        return resultList;
    }

    @Override
    public ProfitSharingDetailDTO selectById(Long id) {
        return profitSharingDetailMapper.selectById(id);
    }

    @Override
    public void deleteBatchIds(List<Long> ids) {
         profitSharingDetailMapper.deleteByBatch(ids);
    }

    @Override
    public int insert(ProfitSharingDetail profitSharingDetail) {
        profitSharingDetail.setId(snowflakeId());
        Date date= DateTimeUtil.getUTCDate();
        profitSharingDetail.setCreateTime(date);
        profitSharingDetail.setUpdateTime(date);
        return profitSharingDetailMapper.insert(profitSharingDetail);
    }

    @Override
    public void insertBatch(List<ProfitSharingDetail> profitSharingDetailList) {
        Date date= DateTimeUtil.getUTCDate();
        for (ProfitSharingDetail detail : profitSharingDetailList) {
            detail.setId(snowflakeId());
            detail.setCreateTime(date);
            detail.setUpdateTime(date);
        }
        profitSharingDetailMapper.insertBatch(profitSharingDetailList);
    }

    @Override
    public ProfitSharingDetail generateAndSaveOne(ProfitSharingConfigDTO profitConfig, Long orderId, String busTradeNo,
                                                  String imei, BigDecimal totalAmount, String currency, Long driverProviderId, String driverProviderName) {
        if (Objects.isNull(profitConfig)) {
            log.error("入参有误！生成分账详单失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        Long serviceProviderId = profitConfig.getEntId();
        String serviceProviderName = profitConfig.getEntName();
        // 分账比例必须在1~100之间
        BigDecimal proportion = profitConfig.getProportion();
        if (Objects.isNull(proportion) || proportion.compareTo(BigDecimal.valueOf(100)) > 0) {
            proportion = BigDecimal.valueOf(100);
        } else if (proportion.compareTo(BigDecimal.ONE) < 0) {
            proportion = BigDecimal.ONE;
        }
        // 计算获利
        BigDecimal amount = totalAmount.multiply(proportion).divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
        // 产生分账详单
        ProfitSharingDetail profitSharingDetail = new ProfitSharingDetail(null, orderId, serviceProviderId
                , serviceProviderName, totalAmount, amount, proportion, currency, imei, profitConfig.getBelongServiceId(),busTradeNo, driverProviderId
                , driverProviderName, null, null);
        this.insert(profitSharingDetail);
        return profitSharingDetail;
    }

    @Override
    public List<ProfitSharingDetail> generateAndSaveBatch(List<ServiceProviderProfitDO> serviceProviderProfitDOs, Long orderId, String busTradeNo, String imei, BigDecimal totalAmount,Long driverProviderId,String driverProviderName) {
        // 入参校验
        if (CollectionUtils.isEmpty(serviceProviderProfitDOs)) {
            log.error("入参有误！生成分账详单失败！");
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 产生分账详单
        List<ProfitSharingDetail> profitSharingDetailList = new ArrayList<>(serviceProviderProfitDOs.size());
        for (ServiceProviderProfitDO profitDO : serviceProviderProfitDOs) {
            ProfitSharingDetail profitSharingDetail = new ProfitSharingDetail(
                    null,
                    orderId,
                    profitDO.getServiceProviderId(),
                    profitDO.getServiceProviderName(),
                    totalAmount,
                    profitDO.getProfit(),
                    profitDO.getProportion(),
                    profitDO.getCurrency(),
                    imei,
                    profitDO.getBelongServiceId(),
                    busTradeNo,
                    driverProviderId,
                    driverProviderName,
                    null, null
            );
            profitSharingDetailList.add(profitSharingDetail);
        }
        this.insertBatch(profitSharingDetailList);
        return profitSharingDetailList;
    }

    @Override
    public boolean checkOrderProfit(Long orderId) {
        if (Objects.isNull(orderId)) {
            return false;
        }
        ProfitSharingDetailDTO detail = profitSharingDetailMapper.selectOneByOrderId(orderId);
        return Objects.nonNull(detail);
    }
}
